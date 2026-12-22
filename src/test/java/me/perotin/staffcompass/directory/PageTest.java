package me.perotin.staffcompass.directory;

import org.junit.Test;
import java.util.stream.IntStream;
import static org.junit.Assert.*;

public class PageTest {
    @Test public void exactBoundariesHaveNoTrailingBlankPage() {
        for (int size : new int[]{0, 1, 9, 10, 18}) {
            var list = IntStream.range(0, size).boxed().toList();
            var last = Page.of(list, 99, 9);
            assertEquals(size <= 9 ? 1 : 2, last.count());
            assertEquals(last.count() - 1, last.index());
            assertEquals(size == 0, last.items().isEmpty());
            assertEquals(list, IntStream.range(0, last.count())
                    .flatMap(i -> Page.of(list, i, 9).items().stream().mapToInt(Integer::intValue))
                    .boxed().toList());
        }
    }
}
