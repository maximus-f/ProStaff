package me.perotin.staffcompass.network;

import java.io.IOException;
import java.sql.*;
import java.util.*;

/** One server owns one row. Old snapshots cannot replace newer data after a restart. */
final class MySqlPresence {
    private static final String CREATE = """
            CREATE TABLE IF NOT EXISTS staffcompass_presence (
                server_id VARCHAR(48) CHARACTER SET ascii COLLATE ascii_bin PRIMARY KEY,
                sent_at BIGINT NOT NULL,
                payload BLOB NOT NULL
            ) ENGINE=InnoDB
            """;
    private static final String UPDATE = """
            INSERT INTO staffcompass_presence (server_id, sent_at, payload) VALUES (?, ?, ?)
            ON DUPLICATE KEY UPDATE payload = IF(sent_at < ?, ?, payload), sent_at = GREATEST(sent_at, ?)
            """;
    private final String url;
    private final Properties credentials = new Properties();
    private boolean initialized;

    MySqlPresence(Map<String, String> env) {
        url = env.getOrDefault("STAFFCOMPASS_JDBC_URL", "");
        if (!url.startsWith("jdbc:mysql://") || !env.containsKey("STAFFCOMPASS_DB_USER")
                || !env.containsKey("STAFFCOMPASS_DB_PASSWORD")) {
            throw new IllegalArgumentException("Set STAFFCOMPASS_JDBC_URL, STAFFCOMPASS_DB_USER and STAFFCOMPASS_DB_PASSWORD");
        }
        credentials.setProperty("user", env.get("STAFFCOMPASS_DB_USER"));
        credentials.setProperty("password", env.get("STAFFCOMPASS_DB_PASSWORD"));
        credentials.setProperty("connectTimeout", "3000");
        credentials.setProperty("socketTimeout", "4000");
    }

    /** Called by one worker at a time. A single atomic upsert publishes the entire local roster. */
    List<Snapshot> exchange(Snapshot local, Set<String> peers) throws SQLException, IOException {
        byte[] payload = Wire.encode(local);
        List<Snapshot> remote = new ArrayList<>();
        try (Connection conn = DriverManager.getConnection(url, credentials)) {
            if (!initialized) {
                try (var statement = conn.createStatement()) {
                    statement.executeUpdate(CREATE);
                    initialized = true;
                }
            }
            try (var update = conn.prepareStatement(UPDATE)) {
                update.setString(1, local.server());
                update.setLong(2, local.sentAt());
                update.setBytes(3, payload);
                update.setLong(4, local.sentAt());
                update.setBytes(5, payload);
                update.setLong(6, local.sentAt());
                update.executeUpdate();
            }
            try (var query = conn.prepareStatement("""
                    SELECT server_id, payload FROM staffcompass_presence
                    WHERE sent_at > ? AND server_id <> ? AND OCTET_LENGTH(payload) <= 30000
                    """)) {
                query.setLong(1, local.sentAt() - Presence.TTL_MS);
                query.setString(2, local.server());
                try (var rows = query.executeQuery()) {
                    while (rows.next()) {
                        String server = rows.getString(1);
                        if (!peers.contains(server)) continue;
                        try {
                            if (Wire.decode(rows.getBytes(2)) instanceof Snapshot snapshot
                                    && server.equals(snapshot.server())) remote.add(snapshot);
                        } catch (IOException ignored) {
                            // A corrupt peer row must not suppress healthy peers.
                        }
                    }
                }
            }
        }
        return List.copyOf(remote);
    }
}
