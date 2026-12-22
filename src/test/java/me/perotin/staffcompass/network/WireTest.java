package me.perotin.staffcompass.network;

import me.perotin.staffcompass.directory.*;
import org.junit.Test;
import java.io.*;
import java.util.*;
import static org.junit.Assert.*;

public class WireTest {
    private final UUID id = UUID.randomUUID();
    private final Member member = new Member(id, "Alex", "&bMod", 2, "hub", Availability.BUSY);
    private final Snapshot snapshot = new Snapshot("hub", 100, List.of(member));

    @Test public void forwardedRosterAndDirectRequestRoundTrip() throws Exception {
        for (Wire.Packet packet : List.<Wire.Packet>of(snapshot, new Wire.Request("hub", 101, id, "Sam", "Hi!"))) {
            byte[] bytes = Wire.forward("games", Wire.encode(packet));
            var input = new DataInputStream(new ByteArrayInputStream(bytes));
            assertEquals("Forward", input.readUTF());
            assertEquals("games", input.readUTF());
            assertEquals(packet, Wire.forwarded(input.readAllBytes()).orElseThrow());
        }
    }

    @Test public void rejectsTruncationAndUnknownVersions() throws Exception {
        byte[] bytes = Wire.encode(snapshot);
        assertThrows(IOException.class, () -> Wire.decode(Arrays.copyOf(bytes, bytes.length - 1)));
        bytes[0] = 99;
        assertThrows(IOException.class, () -> Wire.decode(bytes));
        assertThrows(IOException.class, () -> Wire.decode(new byte[32000]));
    }

    @Test public void hiddenStaffAreNeverSerialized() {
        var hidden = new Member(id, "Sam", "Mod", 2, "hub", Availability.HIDDEN);
        assertThrows(IOException.class, () -> Wire.encode(new Snapshot("hub", 1, List.of(hidden))));
    }
}
