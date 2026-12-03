package domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class F2Tests {

    // F2-01 (seed 0), F2-02 (seed 7)
    @ParameterizedTest
    @ValueSource(longs = {0, 7})
    void drawingNormalCardAddsItAndPassesTurn(long seed) {
        Deck deck = Deck.createStandardDeck(new Random(seed));
        Game game = new Game(deck, namesFor(2));
        game.setup();
        final int totalAfterSetup = totalCards(game, deck);
        Player first = game.getPlayers().get(0);
        List<CardType> expectedHand = first.getHand();
        expectedHand.add(CardType.ATTACK);
        deck.insertAt(CardType.ATTACK, 0);
        final int deckSizeBeforeDraw = deck.size();

        DrawResult result = game.drawCard();

        assertEquals(DrawResult.CARD_ADDED, result);
        assertEquals(expectedHand, first.getHand());
        assertEquals(deckSizeBeforeDraw - 1, deck.size());
        assertSame(game.getPlayers().get(1), game.getCurrentPlayer());
        assertFalse(game.isGameOver());
        // This checks that all cards from the original deck is kept, +1 for the inserted ATTACK
        assertEquals(totalAfterSetup + 1, totalCards(game, deck));
    }

    private int totalCards(Game game, Deck deck) {
        int total = deck.size() + game.getDiscardedCards().size();
        for (Player player : game.getPlayers()) {
            total += player.getHandSize();
        }
        return total;
    }

    private List<String> namesFor(int players) {
        List<String> names = new ArrayList<>();
        for (int i = 1; i <= players; i++) {
            names.add("Player " + i);
        }
        return names;
    }
}
