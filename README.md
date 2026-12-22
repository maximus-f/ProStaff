# StaffCompass

A permission-based staff directory for Spigot and Paper. This branch is a preview of the ProStaffList rewrite.

Build with `mvn clean verify`. Install the StaffCompass jar from `target/` on a test server.
Grant `staffcompass.listed` to a staff member and open `/staff` as a player.
Use `/sla` to inspect the setup and `/staffcompass reload` after editing config.yml.

## Upgrading from ProStaff

StaffCompass creates a separate configuration folder. It leaves the legacy MySQL database and ProStaff folder untouched.
Back up the old tables **before stopping** an old server. The old plugin can overwrite shared tables during shutdown.
Remove the old jar from every server and map legacy identities to listing and rank permissions.
The old API, interactive rank editor, chat and reports are retired.
