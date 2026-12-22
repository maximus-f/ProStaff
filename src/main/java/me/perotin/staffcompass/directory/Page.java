package me.perotin.staffcompass.directory;

import java.util.List;

public record Page<T>(int index, int count, List<T> items) {
    /** A shrinking directory clamps the viewer to the last nonempty page. */
    public static <T> Page<T> of(List<T> items, int requested, int capacity) {
        if (capacity < 1) throw new IllegalArgumentException("Empty page layout");
        int count = items.isEmpty() ? 1 : 1 + (items.size() - 1) / capacity;
        int index = Math.max(0, Math.min(requested, count - 1));
        int first = index * capacity;
        return new Page<>(index, count, List.copyOf(items.subList(first, Math.min(first + capacity, items.size()))));
    }
}
