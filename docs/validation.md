# Upgrade and release checklist

## Preserve the old installation

1. Before any old ProStaff process stops, take a database backup of `StaffRanks` and `StaffRankMembers` and copy the old config. The old release rewrites those tables during shutdown. Record the names, powers, colors and membership pairs from a verified backup.
2. Test on separate servers with a separate database. Reproduce each rank as a label and numeric priority. Give each member the listing permission and the corresponding rank node or permission group. Reconcile UUIDs and resolve duplicates before switching over.
3. Remove the old jar from every backend during the cutover. Install StaffCompass in a fresh folder. Compare the new visible staff and rank order to the backup. Preserve the old files until validation is complete.
4. For rollback, stop StaffCompass. Restore the old plugin and config against a **separate restored copy** of the backup. Never point a stale backend at the only usable copy.

The plugin identity, permission nodes and configuration format changed. No automatic data migration runs. Custom command names, the old Java API, rank editor, standalone chat, player lookup and reports have been retired. The old `/sla` alias now opens setup diagnostics.

## Verify before distributing

Automated checks run under `mvn clean verify`. The database integration test only runs if `STAFFCOMPASS_TEST_MYSQL=true` is supplied alongside the three database variables. This test writes randomized rows and needs a disposable schema. CI provisions MySQL 8.4.

These manual checks still require a live environment. Record the exact server build, JVM, proxy version and integration versions used.

- [ ] On a clean Paper or Spigot server, run `/staff`, `/sl` and `/stafflist` without any external services. Test 0, 1, 9, 10 and 18 visible staff.
- [ ] Use two viewers at once. Test empty clicks, drags, shift-clicks, number keys, closing while paging and reopening after a disconnect. No GUI items should move to a player inventory.
- [ ] Remove a listed permission or vanish after the menu opens. Refresh and attempt contact from a stale view. Repeat with the actual vanish plugin and a viewer who has bypass permissions.
- [ ] Confirm message suggestions, authorization and busy status. Verify ordinary chat is unaffected. Set an overlapping control slot and confirm reload leaves the old layout working.
- [ ] Verify LuckPerms inheritance, effective rank order, PlaceholderAPI counts and an installation without either plugin.
- [ ] Repeat the two-server example on BungeeCord and Velocity. Test simultaneous viewers, a server switch, a disconnect, a backend with zero players, a missed broadcast and a stale backend restart.
- [ ] Test MySQL disabled, enabled and unavailable. Check that the proxy still refreshes during an outage and that an older server snapshot cannot replace a newer one.
- [ ] Verify package contents and publish only the combinations tested. Document any differences from the preview.

## Pilot

Invite three independent owners to install the plugin. Record whether each can reach a working directory in five minutes unaided. Ask which staff workflow they replaced and check back after two weeks. Prioritize recurring problems with finding and reaching staff.
