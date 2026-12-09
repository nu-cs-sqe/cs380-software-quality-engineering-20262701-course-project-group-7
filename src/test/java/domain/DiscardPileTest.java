package domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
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

    @Test
    void snapshotRejectsCardReplacement() {
        DiscardPile pile = new DiscardPile();
        pile.add(CardType.DEFUSE);
        List<CardType> snapshot = pile.getCards();

        assertThrows(UnsupportedOperationException.class, () -> {
            snapshot.set(0, CardType.ATTACK);
        });

        assertEquals(List.of(CardType.DEFUSE), pile.getCards());
    }

    @Test
    void snapshotDoesNotChangeAfterAnotherDiscard() {
        DiscardPile pile = new DiscardPile();
        pile.add(CardType.DEFUSE);
        List<CardType> snapshot = pile.getCards();

        pile.add(CardType.ATTACK);

        assertEquals(List.of(CardType.DEFUSE), snapshot);
        assertEquals(List.of(CardType.DEFUSE, CardType.ATTACK), pile.getCards());
    }

    @Test
    void addToEmptyPileStoresOneCard() {
        DiscardPile pile = new DiscardPile();

        pile.add(CardType.DEFUSE);

        assertEquals(List.of(CardType.DEFUSE), pile.getCards());
        assertEquals(1, pile.size());
    }

    @Test
    void addKeepsDuplicatesInInsertionOrder() {
        DiscardPile pile = new DiscardPile();
        pile.add(CardType.DEFUSE);

        pile.add(CardType.ATTACK);
        pile.add(CardType.DEFUSE);

        assertEquals(List.of(CardType.DEFUSE, CardType.ATTACK, CardType.DEFUSE), pile.getCards());
        assertEquals(3, pile.size());
    }

    @Test
    void addAllWithNoCardsLeavesPileUnchanged() {
        DiscardPile pile = new DiscardPile();
        pile.add(CardType.DEFUSE);

        pile.addAll(List.of());

        assertEquals(List.of(CardType.DEFUSE), pile.getCards());
    }

    @Test
    void addAllWithOneCardStoresThatCard() {
        DiscardPile pile = new DiscardPile();

        pile.addAll(List.of(CardType.ATTACK));

        assertEquals(List.of(CardType.ATTACK), pile.getCards());
    }

    @Test
    void addAllAppendsInOrderAndKeepsItsOwnCards() {
        DiscardPile pile = new DiscardPile();
        pile.add(CardType.DEFUSE);
        List<CardType> hand = new ArrayList<>(List.of(CardType.ATTACK, CardType.DEFUSE));
        List<CardType> expected = List.of(CardType.DEFUSE, CardType.ATTACK, CardType.DEFUSE);

        pile.addAll(hand);
        assertEquals(expected, pile.getCards());

        hand.clear();
        assertEquals(expected, pile.getCards());
    }

    @Test
    void removeFromEmptyPileReturnsFalse() {
        DiscardPile pile = new DiscardPile();

        assertFalse(pile.remove(CardType.DEFUSE));
        assertEquals(List.of(), pile.getCards());
    }

    @Test
    void removeOnlyCardReturnsTrueAndEmptiesPile() {
        DiscardPile pile = new DiscardPile();
        pile.add(CardType.DEFUSE);

        assertTrue(pile.remove(CardType.DEFUSE));
        assertEquals(List.of(), pile.getCards());
    }

    @Test
    void removeMissingCardFromOneCardPileReturnsFalse() {
        DiscardPile pile = new DiscardPile();
        pile.add(CardType.ATTACK);

        assertFalse(pile.remove(CardType.DEFUSE));
        assertEquals(List.of(CardType.ATTACK), pile.getCards());
    }

    @Test
    void removeMissingCardFromLargerPileReturnsFalse() {
        DiscardPile pile = new DiscardPile();
        pile.add(CardType.ATTACK);
        pile.add(CardType.SKIP);

        assertFalse(pile.remove(CardType.DEFUSE));
        assertEquals(List.of(CardType.ATTACK, CardType.SKIP), pile.getCards());
    }

    @Test
    void removeFirstCardKeepsOrderOfOthers() {
        DiscardPile pile = new DiscardPile();
        pile.add(CardType.DEFUSE);
        pile.add(CardType.ATTACK);
        pile.add(CardType.SKIP);

        assertTrue(pile.remove(CardType.DEFUSE));
        assertEquals(List.of(CardType.ATTACK, CardType.SKIP), pile.getCards());
    }

    @Test
    void removeLastCardKeepsOrderOfOthers() {
        DiscardPile pile = new DiscardPile();
        pile.add(CardType.ATTACK);
        pile.add(CardType.SKIP);
        pile.add(CardType.DEFUSE);

        assertTrue(pile.remove(CardType.DEFUSE));
        assertEquals(List.of(CardType.ATTACK, CardType.SKIP), pile.getCards());
    }

    @Test
    void removeDuplicateCardRemovesOnlyTheFirstCopy() {
        DiscardPile pile = new DiscardPile();
        pile.add(CardType.DEFUSE);
        pile.add(CardType.ATTACK);
        pile.add(CardType.DEFUSE);

        assertTrue(pile.remove(CardType.DEFUSE));
        assertEquals(List.of(CardType.ATTACK, CardType.DEFUSE), pile.getCards());
    }
}
