package me.perotin.staffcompass.directory;

import java.util.UUID;

/** A point-in-time value. No server, player or inventory objects cross thread boundaries. */
public record Member(UUID id, String name, String rank, int priority, String server, Availability status) {
    public boolean visible() {
        return status != Availability.HIDDEN;
    }
}
