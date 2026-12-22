package me.perotin.staffcompass.network;

import me.perotin.staffcompass.directory.*;
import java.io.*;
import java.util.*;

/** The same bounded snapshot payload is used on the proxy and in optional shared storage. */
public final class Wire {
    static final String CHANNEL = "StaffCompass1";
    private static final int MAX_BYTES = 30_000;
    private static final int MAX_MEMBERS = 256;

    private Wire() {}

    sealed interface Packet permits Snapshot, Request {}

    public record Request(String server, long sentAt, UUID recipient, String sender, String message) implements Packet {}

    static byte[] encode(Packet packet) throws IOException {
        var bytes = new ByteArrayOutputStream();
        try (var out = new DataOutputStream(bytes)) {
            if (packet instanceof Snapshot snapshot) {
                out.writeByte(1);
                out.writeUTF(snapshot.server());
                out.writeLong(snapshot.sentAt());
                check(snapshot.members().size() <= MAX_MEMBERS);
                out.writeShort(snapshot.members().size());
                for (var member : snapshot.members()) {
                    check(member.visible() && member.server().equals(snapshot.server()));
                    out.writeUTF(member.id().toString());
                    out.writeUTF(member.name());
                    out.writeUTF(member.rank());
                    out.writeInt(member.priority());
                    out.writeUTF(member.status().name());
                }
            } else if (packet instanceof Request request) {
                out.writeByte(2);
                out.writeUTF(request.server());
                out.writeLong(request.sentAt());
                out.writeUTF(request.recipient().toString());
                out.writeUTF(request.sender());
                out.writeUTF(request.message());
            } else throw new IOException("Unsupported message");
        }
        check(bytes.size() <= MAX_BYTES);
        return bytes.toByteArray();
    }

    static Packet decode(byte[] payload) throws IOException {
        check(payload.length <= MAX_BYTES);
        try (var in = new DataInputStream(new ByteArrayInputStream(payload))) {
            int type = in.readUnsignedByte();
            String server = in.readUTF();
            check(server.matches("[a-zA-Z0-9_.-]{1,48}"));
            long sentAt = in.readLong();
            if (type == 2) {
                UUID recipient = UUID.fromString(in.readUTF());
                String sender = playerName(in);
                String message = in.readUTF();
                check(!message.isBlank() && message.length() <= 256 && message.chars().noneMatch(Character::isISOControl));
                check(in.available() == 0);
                return new Request(server, sentAt, recipient, sender, message);
            }
            check(type == 1);
            int count = in.readUnsignedShort();
            check(count <= MAX_MEMBERS);
            var members = new ArrayList<Member>();
            for (int i = 0; i < count; i++) {
                UUID id = UUID.fromString(in.readUTF());
                String name = playerName(in);
                String rank = in.readUTF();
                check(rank.length() <= 64);
                int priority = in.readInt();
                Availability status = Availability.valueOf(in.readUTF());
                check(status != Availability.HIDDEN);
                members.add(new Member(id, name, rank, priority, server, status));
            }
            check(in.available() == 0);
            return new Snapshot(server, sentAt, members);
        } catch (IllegalArgumentException ex) {
            throw new IOException("Invalid presence entry", ex);
        }
    }

    private static String playerName(DataInputStream in) throws IOException {
        String name = in.readUTF();
        check(name.matches("[a-zA-Z0-9_.-]{1,32}"));
        return name;
    }

    static byte[] forward(String destination, byte[] payload) throws IOException {
        var bytes = new ByteArrayOutputStream();
        try (var out = new DataOutputStream(bytes)) {
            out.writeUTF("Forward");
            out.writeUTF(destination);
            out.writeUTF(CHANNEL);
            out.writeShort(payload.length);
            out.write(payload);
        }
        return bytes.toByteArray();
    }

    static Optional<Packet> forwarded(byte[] bytes) throws IOException {
        try (var in = new DataInputStream(new ByteArrayInputStream(bytes))) {
            if (!CHANNEL.equals(in.readUTF())) return Optional.empty();
            int length = in.readUnsignedShort();
            check(length == in.available() && length <= MAX_BYTES);
            return Optional.of(decode(in.readNBytes(length)));
        }
    }

    private static void check(boolean valid) throws IOException {
        if (!valid) throw new IOException("Invalid or oversized StaffCompass payload");
    }
}
