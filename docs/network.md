# Network setup

Use a trusted proxy with all backends protected from direct client connections. Install the same StaffCompass version on every backend. The proxy carries the standard BungeeCord plugin messages. On Velocity, enable `bungee-plugin-message-channel` in the advanced settings. The [Velocity documentation](https://docs.papermc.io/velocity/dev/plugin-messaging/) describes this compatibility channel.

## Two-server example

Match names exactly to the proxy configuration. On the hub, change these fields in the generated config.

```yaml
server: hub
network:
  peers: [survival]
  mysql: false
```

On the second server, reverse those names.

```yaml
server: survival
network:
  peers: [hub]
  mysql: false
```

Restart both backends after any server name, peer or database setting changes. Keep system clocks synchronized. Put a player on each backend and grant a visible staff member the listing permission. Wait at least five seconds and refresh the compass.

Every five seconds each occupied server broadcasts its public roster to online backends on the proxy. The peer list filters incoming server identifiers. It is **not an authentication mechanism**. All plugins and backends on the proxy must be trusted. Each snapshot replaces the previous one from that server. Duplicates and older updates are ignored. A missing server drops out after 15 seconds. A snapshot more than two seconds ahead is rejected. A player connected locally takes precedence over remote sightings.

Open menus remain snapshots until refreshed. A staff change can take a broadcast interval to appear remotely, or up to the expiry interval after an interruption. Cross-server messages are best effort. The destination checks availability on receipt. A delivery request is not a receipt. A transfer joins the target server at its normal spawn or saved location. The proxy retains final control over access.

The wire format limits each backend to 256 visible staff and 30,000 encoded bytes per snapshot. Use unique server names with letters, digits, periods, hyphens or underscores, at most 48 characters. The proxy reserves `ALL` and `ONLINE`. Standard player names and common cross-play prefixes using periods or hyphens are supported.

## Optional MySQL synchronization

Set `network.mysql` to true on participating servers for a second snapshot transport. Joining and direct requests still require the proxy. Provide a dedicated database, the server’s MySQL Connector/J driver and these environment variables.

| Variable | Value |
| --- | --- |
| `STAFFCOMPASS_JDBC_URL` | A JDBC URL such as `jdbc:mysql://db.example.org:3306/staffcompass?sslMode=VERIFY_IDENTITY` |
| `STAFFCOMPASS_DB_USER` | Dedicated database user |
| `STAFFCOMPASS_DB_PASSWORD` | Password supplied by the server host |

The plugin uses CREATE, SELECT, INSERT and UPDATE for `staffcompass_presence`. One row per backend stores its latest timestamp and public snapshot. Expired entries are ignored, and the last snapshot stays on disk until replaced or removed by the operator. Keep separate networks in separate databases. No legacy table is read, cleared or imported.

The worker runs at most one exchange at once. It retries on the next interval following a failure. A missing environment setting fails startup. A database outage logs a warning and leaves proxy delivery active.

## Troubleshooting

- **Empty directory** — Check listing permission, duty status and vanish settings locally first. Check the proxy channel and peer spellings on both backends.
- **No transfer** — Check the viewer’s join permission and the proxy’s target access rules.
- **Out-of-date entries** — Refresh the menu, compare server clocks and confirm a player is connected to carry plugin messages.
- **Commands conflict** — Try `/staffcompass:staff` and review the other plugin’s aliases.
