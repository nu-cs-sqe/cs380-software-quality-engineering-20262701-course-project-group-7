package domain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;

class DiscardPileTest {
    @Test
    void emptyPileHasSizeZero() {
        assertEquals(0, new DiscardPile().size());
    }

    @Test
    void emptyPileReturnsAnEmptySnapshot() {
        assertEquals(List.of(), new DiscardPile().getCards());
    }
}
