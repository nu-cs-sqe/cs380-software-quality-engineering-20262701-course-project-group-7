package domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class F2Tests {

    // F2-01 (seed 0), F2-02 (seed 7)
    @ParameterizedTest
    @ValueSource(longs = {0, 7})
    void drawingNormalCardAddsItAndPassesTurn(long seed) {
        Deck deck = Deck.createStandardDeck(new Random(seed));
        Game game = new Game(deck, namesFor(2), new Random(seed));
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

    // F2-03
    @Test
    void fullRoundOfNormalDrawsReturnsToFirstPlayer() {
        Deck deck = Deck.createStandardDeck(new Random(0));
        Game game = new Game(deck, namesFor(5), new Random(0));
        game.setup();
        final int totalAfterSetup = totalCards(game, deck);
        List<Player> players = game.getPlayers();
        List<Integer> handSizesBefore = new ArrayList<>();
        for (Player player : players) {
            handSizesBefore.add(player.getHandSize());
        }

        for (int turn = 0; turn < 5; turn++) {
            deck.insertAt(CardType.ATTACK, 0);
            assertEquals(DrawResult.CARD_ADDED, game.drawCard());
        }

        for (int i = 0; i < players.size(); i++) {
            assertEquals(handSizesBefore.get(i) + 1, players.get(i).getHandSize());
        }
        assertSame(players.get(0), game.getCurrentPlayer());
        assertFalse(game.isGameOver());
        // This checks that all cards from the original deck is kept, +5 for the inserted ATTACK
        assertEquals(totalAfterSetup + 5, totalCards(game, deck));
    }

    // F2-04
    @Test
    void defusedKittenReinsertedAtTop() {
        Deck deck = Deck.createStandardDeck(new Random(0));
        Game game = new Game(deck, namesFor(2), new Random(0));
        game.setup();
        final int totalAfterSetup = totalCards(game, deck);
        Player first = game.getPlayers().get(0);
        final int defusesBeforeDraw = first.countInHand(CardType.DEFUSE);
        deck.insertAt(CardType.EXPLODING_KITTEN, 0);
        final int deckSizeBeforeDraw = deck.size();
        final int kittensBeforeDraw = deck.count(CardType.EXPLODING_KITTEN);

        DrawResult result = game.drawCard();

        assertEquals(DrawResult.DEFUSE_NEEDED, result);
        assertSame(first, game.getCurrentPlayer());

        game.reinsertExplodingKitten(0);

        assertEquals(defusesBeforeDraw - 1, first.countInHand(CardType.DEFUSE));
        assertEquals(List.of(CardType.DEFUSE), game.getDiscardedCards());
        assertEquals(deckSizeBeforeDraw, deck.size());
        assertEquals(kittensBeforeDraw, deck.count(CardType.EXPLODING_KITTEN));
        assertSame(game.getPlayers().get(1), game.getCurrentPlayer());
        // This checks that all cards from the original deck is kept, +1 for the inserted Kitten
        assertEquals(totalAfterSetup + 1, totalCards(game, deck));
    }

    // F2-05
    @Test
    void defusedKittenReinsertedAtBottom() {
        Deck deck = Deck.createStandardDeck(new Random(0));
        Game game = new Game(deck, namesFor(2), new Random(0));
        game.setup();
        final int totalAfterSetup = totalCards(game, deck);
        Player first = game.getPlayers().get(0);
        final int defusesBeforeDraw = first.countInHand(CardType.DEFUSE);
        deck.insertAt(CardType.EXPLODING_KITTEN, 0);
        final int deckSizeBeforeDraw = deck.size();
        final int kittensBeforeDraw = deck.count(CardType.EXPLODING_KITTEN);

        DrawResult result = game.drawCard();

        assertEquals(DrawResult.DEFUSE_NEEDED, result);
        assertSame(first, game.getCurrentPlayer());

        game.reinsertExplodingKitten(game.getDrawPileSize());

        assertEquals(defusesBeforeDraw - 1, first.countInHand(CardType.DEFUSE));
        assertEquals(List.of(CardType.DEFUSE), game.getDiscardedCards());
        assertEquals(deckSizeBeforeDraw, deck.size());
        assertEquals(kittensBeforeDraw, deck.count(CardType.EXPLODING_KITTEN));
        assertSame(game.getPlayers().get(1), game.getCurrentPlayer());
        // Checks that all cards from the original deck are kept, +1 for the inserted Kitten
        assertEquals(totalAfterSetup + 1, totalCards(game, deck));
    }

    // F2-06
    @Test
    void eliminationWithPlayersLeftPassesTurn() {
        Deck deck = Deck.createStandardDeck(new Random(0));
        Game game = new Game(deck, namesFor(3), new Random(0));
        game.setup();
        final int totalAfterSetup = totalCards(game, deck);
        Player first = game.getPlayers().get(0);
        int removedDefuses = 0;
        while (first.countInHand(CardType.DEFUSE) > 0) {
            first.removeFromHand(CardType.DEFUSE);
            removedDefuses++;
        }
        final List<CardType> handBeforeDraw = first.getHand();
        deck.insertAt(CardType.EXPLODING_KITTEN, 0);
        final int kittensBeforeDraw = deck.count(CardType.EXPLODING_KITTEN);

        DrawResult result = game.drawCard();

        assertEquals(DrawResult.PLAYER_ELIMINATED, result);
        assertEquals(0, first.getHandSize());
        assertEquals(handBeforeDraw, game.getDiscardedCards());
        assertEquals(kittensBeforeDraw - 1, deck.count(CardType.EXPLODING_KITTEN));
        List<Player> players = game.getPlayers();
        assertEquals(List.of(players.get(1), players.get(2)), game.getRemainingPlayers());
        assertSame(players.get(1), game.getCurrentPlayer());
        assertFalse(game.isGameOver());
        /* +1 for the inserted Kitten, minus the removed Defuses, -1 for the Kitten removed */
        assertEquals(totalAfterSetup + 1 - removedDefuses - 1, totalCards(game, deck));
    }

    // F2-07
    @Test
    void eliminatingLastPlayerInOrderWrapsToFirst() {
        Deck deck = Deck.createStandardDeck(new Random(0));
        Game game = new Game(deck, namesFor(5), new Random(0));
        game.setup();
        final int totalAfterSetup = totalCards(game, deck);
        for (int turn = 0; turn < 4; turn++) {
            deck.insertAt(CardType.ATTACK, 0);
            game.drawCard();
        }
        Player last = game.getCurrentPlayer();
        int removedDefuses = 0;
        while (last.countInHand(CardType.DEFUSE) > 0) {
            last.removeFromHand(CardType.DEFUSE);
            removedDefuses++;
        }
        deck.insertAt(CardType.EXPLODING_KITTEN, 0);

        DrawResult result = game.drawCard();

        assertEquals(DrawResult.PLAYER_ELIMINATED, result);
        List<Player> players = game.getPlayers();
        assertSame(players.get(4), last);
        assertEquals(players.subList(0, 4), game.getRemainingPlayers());
        assertSame(players.get(0), game.getCurrentPlayer());
        /* +4 for the inserted ATTACK, +1 for the inserted Kitten, minus the removed Defuses,
        -1 for the Kitten removed from the game */
        assertEquals(totalAfterSetup + 4 + 1 - removedDefuses - 1, totalCards(game, deck));
    }

    // F2-08
    @Test
    void eliminationLeavingOnePlayerEndsGame() {
        Deck deck = Deck.createStandardDeck(new Random(0));
        Game game = new Game(deck, namesFor(2), new Random(0));
        game.setup();
        final int totalAfterSetup = totalCards(game, deck);
        Player first = game.getPlayers().get(0);
        int removedDefuses = 0;
        while (first.countInHand(CardType.DEFUSE) > 0) {
            first.removeFromHand(CardType.DEFUSE);
            removedDefuses++;
        }
        deck.insertAt(CardType.EXPLODING_KITTEN, 0);

        DrawResult result = game.drawCard();

        assertEquals(DrawResult.PLAYER_ELIMINATED, result);
        assertEquals(0, first.getHandSize());
        assertTrue(game.isGameOver());
        assertSame(game.getPlayers().get(1), game.getWinner());
        /* +1 for the inserted Kitten, minus the removed Defuses, -1 for the Kitten removed
        from the game */
        assertEquals(totalAfterSetup + 1 - removedDefuses - 1, totalCards(game, deck));
    }

    // F2-09
    @Test
    void kittenReinsertedAtTopEliminatesNextPlayer() {
        Deck deck = Deck.createStandardDeck(new Random(0));
        Game game = new Game(deck, namesFor(2), new Random(0));
        game.setup();
        final int totalAfterSetup = totalCards(game, deck);
        final Player first = game.getPlayers().get(0);
        Player second = game.getPlayers().get(1);
        int removedDefuses = 0;
        while (second.countInHand(CardType.DEFUSE) > 0) {
            second.removeFromHand(CardType.DEFUSE);
            removedDefuses++;
        }
        deck.insertAt(CardType.EXPLODING_KITTEN, 0);

        DrawResult firstResult = game.drawCard();
        game.reinsertExplodingKitten(0);
        DrawResult secondResult = game.drawCard();

        assertEquals(DrawResult.DEFUSE_NEEDED, firstResult);
        assertEquals(DrawResult.PLAYER_ELIMINATED, secondResult);
        assertTrue(game.isGameOver());
        assertSame(first, game.getWinner());
        /* +1 for the inserted Kitten, minus the removed Defuses, -1 for the Kitten removed
        from the game */
        assertEquals(totalAfterSetup + 1 - removedDefuses - 1, totalCards(game, deck));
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
