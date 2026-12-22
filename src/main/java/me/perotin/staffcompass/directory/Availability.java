package me.perotin.staffcompass.directory;

public enum Availability {
    ONLINE, DUTY, AWAY, BUSY, HIDDEN;

    public boolean acceptsMessages() {
        return this == ONLINE || this == DUTY;
    }
}
