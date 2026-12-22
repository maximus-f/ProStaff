package me.perotin.staffcompass.network;

import me.perotin.staffcompass.directory.Member;
import java.util.List;

public record Snapshot(String server, long sentAt, List<Member> members) {
    public Snapshot {
        members = List.copyOf(members);
    }
}
