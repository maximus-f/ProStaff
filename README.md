# StaffCompass

Find staff across a Minecraft network with `/staff`. Players see a paginated list of heads, ranks, availability and server names. They can request help or, with permission, join the staff member’s server.

**2.0 preview** · Formerly ProStaffList. This is a breaking rewrite. Read the [upgrade and test checklist](docs/validation.md) before replacing a legacy installation.

## Try it on one server

1. Build the branch with JDK 21 and Maven 3.9 using `mvn clean verify`. The jar targets Java 17 bytecode and the Spigot 1.19.4 API. Run the Java version required by your server.
2. Copy `target/StaffCompass-2.0.0-SNAPSHOT.jar` into the test server’s `plugins/` folder and restart. The default installation needs no proxy, database or permissions plugin.
3. Grant `staffcompass.listed` to a staff member. Operators are listed by default. As a second player, run `/staff` or `/sl`. The compass refreshes the current page.
4. Left-click an available staff head, click the prompt in chat, type your message and send it. The suggested command is visible to command-logging plugins. StaffCompass never listens to normal chat.

For example, with LuckPerms you can run these commands as an administrator when your group is called `moderator`.

```text
/lp group moderator permission set staffcompass.listed true
/lp group moderator permission set staffcompass.rank.mod true
```

## Commands and permissions

| Action | Permission | Default |
| --- | --- | --- |
| `/staff`, `/stafflist`, `/sl` | `staffcompass.use` | Everyone |
| Appear in the directory and set `/staff status <state>` | `staffcompass.listed` | Operators |
| `/staff msg <name> <message>` | `staffcompass.message` | Everyone |
| Right-click to join a peer server | `staffcompass.join` | Operators |
| `/staffcompass` or `/sla` for diagnostics and `/staffcompass reload` or `/prostaffreload` for settings | `staffcompass.admin` | Operators |

Player commands also require the use permission. The states `online` and `duty` accept messages. `away` and `busy` remain visible. `hidden` removes a player from this directory only. Status resets on disconnect, including server changes. Set `duty-only: true` to require explicit duty after every join.

## Configure the directory

Edit [config.yml](src/main/resources/config.yml) under `plugins/StaffCompass/`. The lowest matching rank priority wins. Ties follow configuration order. Unmatched listed players get the Staff label. Use either a permission or a LuckPerms group per rank. For example, `group: moderator` checks `group.moderator` via the permissions provider. Membership alone never grants listing.

Menu slots start at zero. Use one to six rows, distinct controls and at least one head slot. The title accepts `{page}` and `{pages}`. The head and lore accept `{name}`, `{rank}`, `{server}`, `{status}`, `{contact}` and `{join}`. Use `&` colors. A failed validation retains the current settings. Reopen an existing menu to see changes.

Visibility respects Bukkit’s viewer-specific `canSee` and boolean `vanished` metadata. A staff member hidden from any other local player is omitted from outgoing snapshots. Verify the vanish plugin on every backend before enabling network mode. Only installed plugins that expose these signals are covered.

Optional PlaceholderAPI placeholders are `%staffcompass_count%`, `%staffcompass_available%` and `%staffcompass_server%`. The first two count visible and contactable entries respectively. Queries need an online viewer with use permission on the server thread, otherwise they return an empty string.

## Connect a network

See [Network setup](docs/network.md) for BungeeCord, Velocity and optional MySQL. Legacy ranks can be mapped to permissions using the [upgrade guide](docs/validation.md). There is no dependency on legacy ProStaff tables, no built-in punishment or ticket system and no staff chat listener.
