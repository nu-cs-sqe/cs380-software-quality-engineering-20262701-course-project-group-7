package domain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class DiscardPileTest {
    @Test
    void emptyPileHasSizeZero() {
        assertEquals(0, new DiscardPile().size());
    }
}
