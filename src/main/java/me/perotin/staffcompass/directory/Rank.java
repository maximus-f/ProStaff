package me.perotin.staffcompass.directory;

import java.util.List;
import java.util.function.Predicate;

public record Rank(String permission, String label, int priority) {
    public static Rank resolve(List<Rank> ranks, Predicate<String> granted) {
        Rank best = new Rank("", "Staff", Integer.MAX_VALUE);
        for (Rank rank : ranks) {
            if (rank.priority < best.priority && granted.test(rank.permission)) best = rank;
        }
        return best;
    }
}
