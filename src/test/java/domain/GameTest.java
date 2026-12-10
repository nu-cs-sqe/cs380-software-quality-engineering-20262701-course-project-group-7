package domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import org.easymock.EasyMock;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class GameTest {

    // Method 18 (playConceal), TC1
    @Test
    void concealOnAnEmptyDrawPileOnlyDiscardsConceal() {
        assertConcealKeepsSmallPileUnchanged(0);
    }

    // Method 18 (playConceal), TC2
    @Test
    void concealKeepsSingletonDrawPileUnchanged() {
        assertConcealKeepsSmallPileUnchanged(1);
    }

    // Method 18 (playConceal), TC3
    @Test
    void concealMovesTheTopCardBelowTheSecondCard() {
        assertConcealDrawOrder(List.of(CardType.SKIP, CardType.FAVOR),
                List.of(CardType.FAVOR, CardType.SKIP));
    }

    // Method 18 (playConceal), TC4
    @Test
    void concealPreservesTheMiddleCards() {
        assertConcealDrawOrder(List.of(CardType.SKIP, CardType.FAVOR,
                CardType.FLIP, CardType.ATTACK),
                List.of(CardType.FAVOR, CardType.FLIP, CardType.ATTACK, CardType.SKIP));
    }

    private void assertConcealKeepsSmallPileUnchanged(int size) {
        Game game = setUpConcealGame();
        final Player current = game.getCurrentPlayer();
        deck.add(CardType.SKIP, size);

        game.playConceal();

        assertEquals(size, deck.size());
        assertEquals(size, deck.count(CardType.SKIP));
        assertConcealDiscard(game, current);
    }

    private void assertConcealDrawOrder(List<CardType> cards, List<CardType> expected) {
        Game game = setUpConcealGame();
        final Player current = game.getCurrentPlayer();
        for (CardType card : cards) {
            deck.add(card, 1);
        }

        game.playConceal();

        assertEquals(expected.size(), deck.size());
        for (CardType card : expected) {
            assertEquals(card, deck.draw());
        }
        assertConcealDiscard(game, current);
    }

    // Method 18 (playConceal), TC5
    @Test
    void concealDoesNotMoveTheOnlyCard() {
        Game game = setUpGameWithMockDeck(2);
        game.getCurrentPlayer().addToHand(CardType.CONCEAL);
        EasyMock.resetToStrict(deck);
        EasyMock.expect(deck.size()).andReturn(1);
        EasyMock.replay(deck);

        game.playConceal();

        EasyMock.verify(deck);
    }

    private Game setUpConcealGame() {
        deck = Deck.createStandardDeck(new Random(0));
        Game game = new Game(deck, namesFor(2), new Random(0));
        game.setup();
        while (deck.size() > 0) {
            deck.draw();
        }
        Player current = game.getCurrentPlayer();
        current.discardHand();
        current.addToHand(CardType.ATTACK);
        game.discardFromHand(CardType.ATTACK);
        current.addToHand(CardType.DEFUSE);
        current.addToHand(CardType.CONCEAL);
        return game;
    }

    private void assertConcealDiscard(Game game, Player current) {
        assertSame(current, game.getCurrentPlayer());
        assertEquals(List.of(CardType.DEFUSE), current.getHand());
        assertEquals(List.of(CardType.ATTACK, CardType.CONCEAL), game.getDiscardedCards());
    }

    @Test
    void isSetUpRemainsFalseWithoutInspectingDeck() {
        Deck deck = EasyMock.createStrictMock(Deck.class);
        EasyMock.replay(deck);
        Game game = new Game(deck, namesFor(2), new Random(0));

        assertFalse(game.isSetUp());
        assertFalse(game.isSetUp());
        EasyMock.verify(deck);
    }

    @ParameterizedTest
    @ValueSource(ints = {2, 3, 4, 5})
    void setupFollowsOfficialRulesForEachPlayerCount(int count) {
        Deck deck = Deck.createStandardDeck(new Random(0));
        List<String> names = namesFor(count);
        Game game = new Game(deck, names, new Random(0));

        game.setup();

        assertInitialPlayers(game, names);
        assertInitialDeck(deck, game.getPlayers());
    }

    @Test
    void setupPreservesValidatedNamesExactly() {
        Game game = new Game(Deck.createStandardDeck(new Random(0)), List.of(" A ", "a"),
                new Random(0));

        game.setup();

        assertEquals(" A ", game.getPlayers().get(0).getName());
        assertEquals("a", game.getPlayers().get(1).getName());
    }

    @Test
    void repeatedSetupPreservesExistingState() {
        Deck deck = Deck.createStandardDeck(new Random(0));
        Game game = new Game(deck, namesFor(2), new Random(0));
        game.setup();
        final Player current = game.getCurrentPlayer();
        final List<Player> players = game.getPlayers();
        final List<CardType> firstHand = current.getHand();
        final List<CardType> secondHand = players.get(1).getHand();
        final Map<CardType, Integer> counts = cardCounts(deck);
        final int size = deck.size();

        assertEquals("Game has already been set up.",
                assertThrows(IllegalStateException.class, game::setup).getMessage());

        assertTrue(game.isSetUp());
        assertSame(current, game.getCurrentPlayer());
        assertEquals(players, game.getPlayers());
        assertEquals(firstHand, current.getHand());
        assertEquals(secondHand, players.get(1).getHand());
        assertEquals(counts, cardCounts(deck));
        assertEquals(size, deck.size());
    }

    @Test
    void queriesRejectAccessBeforeSetup() {
        Game game = new Game(Deck.createStandardDeck(new Random(0)), namesFor(2), new Random(0));

        assertEquals("Game has not been set up.",
                assertThrows(IllegalStateException.class, game::getCurrentPlayer).getMessage());
        assertEquals("Game has not been set up.",
                assertThrows(IllegalStateException.class, game::getPlayers).getMessage());
    }

    @Test
    void playerQueriesDoNotAdvanceTurnOrExposeMutableList() {
        Game game = new Game(Deck.createStandardDeck(new Random(0)), namesFor(2), new Random(0));
        game.setup();
        Player first = game.getCurrentPlayer();

        assertThrows(UnsupportedOperationException.class, () -> game.getPlayers().clear());

        assertSame(first, game.getCurrentPlayer());
        assertSame(first, game.getCurrentPlayer());
        assertEquals(2, game.getPlayers().size());
    }

    @Test
    void callerCannotChangeStoredNamesBeforeSetup() {
        List<String> names = namesFor(2);
        Game game = new Game(Deck.createStandardDeck(new Random(0)), names, new Random(0));

        names.set(0, "Changed");
        names.clear();
        game.setup();

        assertEquals("Player 1", game.getCurrentPlayer().getName());
        assertEquals("Player 2", game.getPlayers().get(1).getName());
        assertEquals(2, game.getPlayers().size());
    }

    @Test
    void setupCanRetryAfterDeckIsReplenished() {
        Deck deck = customDeck(13, 2, 1);
        Game game = new Game(deck, namesFor(2), new Random(0));
        assertEquals("Deck does not contain enough cards for setup.",
                assertThrows(IllegalStateException.class, game::setup).getMessage());

        deck.add(CardType.ATTACK, 1);
        game.setup();

        assertTrue(game.isSetUp());
        assertEquals(8, game.getCurrentPlayer().getHandSize());
    }

    @Test
    void setupRejectsEmptyDeckBeforeMutation() {
        assertInsufficientDeck(new Deck(new Random(0)));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1})
    void setupRejectsInsufficientDefuses(int defuses) {
        assertInsufficientDeck(customDeck(14, defuses, 1));
    }

    @Test
    void setupRejectsInsufficientKittens() {
        assertInsufficientDeck(customDeck(14, 2, 0));
    }

    @Test
    void setupRejectsOneFewerDrawableCardThanRequired() {
        assertInsufficientDeck(customDeck(13, 2, 1));
    }

    @ParameterizedTest
    @ValueSource(ints = {14, 15})
    void setupAcceptsDrawableCardBoundary(int ordinaryCards) {
        Deck deck = customDeck(ordinaryCards, 2, 1);
        Game game = new Game(deck, namesFor(2), new Random(0));

        game.setup();

        assertTrue(game.isSetUp());
        assertEquals(ordinaryCards - 14 + 1, deck.size());
        assertEquals(1, deck.count(CardType.EXPLODING_KITTEN));
        for (Player player : game.getPlayers()) {
            assertEquals(8, player.getHandSize());
            assertEquals(1, player.countInHand(CardType.DEFUSE));
        }
    }

    @ParameterizedTest
    @ValueSource(ints = {3, 4})
    void returnedDefusesCountTowardDrawableBoundary(int defuses) {
        Deck deck = customDeck(16 - defuses, defuses, 1);
        Game game = new Game(deck, namesFor(2), new Random(0));

        game.setup();

        assertTrue(game.isSetUp());
        assertEquals(1, deck.size());
        int totalDefuses = deck.count(CardType.DEFUSE);
        for (Player player : game.getPlayers()) {
            assertEquals(8, player.getHandSize());
            totalDefuses += player.countInHand(CardType.DEFUSE);
        }
        assertEquals(defuses, totalDefuses);
    }

    @Test
    void setupRejectsInsufficientDrawableCardsIncludingReturnedDefuses() {
        assertInsufficientDeck(customDeck(11, 4, 1));
    }

    @Test
    void setupUsesOfficialCallOrderAndMayDealAdditionalDefuse() {
        Deck deck = mockDeckBeforeDealing();
        EasyMock.expect(deck.draw()).andReturn(CardType.DEFUSE);
        EasyMock.expect(deck.draw()).andReturn(CardType.ATTACK).times(13);
        deck.add(CardType.EXPLODING_KITTEN, 1);
        deck.shuffle();
        EasyMock.replay(deck);
        Game game = new Game(deck, namesFor(2), new Random(0));

        game.setup();

        assertEquals(2, game.getPlayers().get(0).countInHand(CardType.DEFUSE));
        assertEquals(8, game.getPlayers().get(0).getHandSize());
        assertEquals(8, game.getPlayers().get(1).getHandSize());
        EasyMock.verify(deck);
    }

    @Test
    void setupPropagatesUnexpectedDrawFailure() {
        Deck deck = mockDeckBeforeDealing();
        IllegalStateException failure = new IllegalStateException("Simulated draw failure");
        EasyMock.expect(deck.draw()).andThrow(failure);
        EasyMock.replay(deck);
        Game game = new Game(deck, namesFor(2), new Random(0));

        assertSame(failure, assertThrows(IllegalStateException.class, game::setup));

        assertFalse(game.isSetUp());
        assertEquals("Game has not been set up.",
                assertThrows(IllegalStateException.class, game::getCurrentPlayer).getMessage());
        assertEquals("Game has not been set up.",
                assertThrows(IllegalStateException.class, game::getPlayers).getMessage());
        EasyMock.verify(deck);
    }

    @Test
    void extraDefusesUseActualRemovalCount() {
        Deck deck = mockDeckWithRemovedDefuses(3);
        EasyMock.expect(deck.draw()).andReturn(CardType.ATTACK).times(14);
        deck.add(CardType.EXPLODING_KITTEN, 1);
        deck.shuffle();
        EasyMock.replay(deck);
        Game game = new Game(deck, namesFor(2), new Random(0));

        game.setup();

        assertTrue(game.isSetUp());
        EasyMock.verify(deck);
    }

    @Test
    void getCurrentPlayerReturnsSecondPlayerAfterOneEndTurn() {
        Game game = setUpGameWithMockDeck(2);

        game.endTurn();

        assertSame(game.getPlayers().get(1), game.getCurrentPlayer());
    }

    @Test
    void getCurrentPlayerReturnsOnlyRemainingPlayerAtIndexZero() {
        Game game = setUpGameWithMockDeck(2);
        Player a = game.getPlayers().get(0);
        Player b = game.getPlayers().get(1);

        game.eliminate(b);

        assertSame(a, game.getCurrentPlayer());
    }

    @Test
    void getCurrentPlayerReturnsFirstPlayerAtIndexZeroForTwoPlayers() {
        Game game = setUpGameWithMockDeck(2);

        assertSame(game.getPlayers().get(0), game.getCurrentPlayer());
    }

    @Test
    void getCurrentPlayerReturnsFirstPlayerAtIndexZeroForFivePlayers() {
        Game game = setUpGameWithMockDeck(5);

        assertSame(game.getPlayers().get(0), game.getCurrentPlayer());
    }

    @Test
    void getCurrentPlayerReturnsLastPlayerAtIndexFourForFivePlayers() {
        Game game = setUpGameWithMockDeck(5);

        for (int i = 0; i < 4; i++) {
            game.endTurn();
        }

        assertSame(game.getPlayers().get(4), game.getCurrentPlayer());
    }

    @Test
    void getRemainingPlayersReturnsAllPlayersWhenNoneEliminated() {
        Game game = setUpGameWithMockDeck(2);
        Player a = game.getPlayers().get(0);
        Player b = game.getPlayers().get(1);

        assertEquals(List.of(a, b), game.getRemainingPlayers());
    }

    @Test
    void getRemainingPlayersExcludesEliminatedPlayer() {
        Game game = setUpGameWithMockDeck(2);
        Player a = game.getPlayers().get(0);
        Player b = game.getPlayers().get(1);

        game.eliminate(b);

        assertEquals(List.of(a), game.getRemainingPlayers());
    }

    @Test
    void getRemainingPlayersReturnsAllFivePlayersInOrderWhenNoneEliminated() {
        Game game = setUpGameWithMockDeck(5);

        assertEquals(game.getPlayers(), game.getRemainingPlayers());
        assertEquals(5, game.getRemainingPlayers().size());
    }

    @Test
    void endTurnWrapsToFirstPlayerFromLastPlayerForTwoPlayers() {
        Game game = setUpGameWithMockDeck(2);
        game.endTurn();

        game.endTurn();

        assertSame(game.getPlayers().get(0), game.getCurrentPlayer());
    }

    @Test
    void endTurnWrapsToFirstPlayerFromLastPlayerForFivePlayers() {
        Game game = setUpGameWithMockDeck(5);
        for (int i = 0; i < 4; i++) {
            game.endTurn();
        }

        game.endTurn();

        assertSame(game.getPlayers().get(0), game.getCurrentPlayer());
    }

    @Test
    void endTurnMovesToSecondPlayerFromFirstPlayerForFivePlayers() {
        Game game = setUpGameWithMockDeck(5);

        game.endTurn();

        assertSame(game.getPlayers().get(1), game.getCurrentPlayer());
    }

    @Test
    void endTurnKeepsOnlyRemainingPlayerCurrent() {
        Game game = setUpGameWithMockDeck(2);
        game.eliminate(game.getPlayers().get(1));

        game.endTurn();

        assertSame(game.getPlayers().get(0), game.getCurrentPlayer());
    }

    @Test
    void drawCardAddsNonKittenToHandAndPassesTurn() {
        Game game = setUpGameWithMockDeck(2);
        Player a = game.getPlayers().get(0);
        stubNextDraw(CardType.SKIP);

        DrawResult result = game.drawCard();

        assertEquals(DrawResult.CARD_ADDED, result);
        assertEquals(1, a.countInHand(CardType.SKIP));
        assertEquals(9, a.getHandSize());
        Player b = game.getPlayers().get(1);
        assertSame(b, game.getCurrentPlayer());
        EasyMock.verify(deck);
    }

    @Test
    void drawCardWrapsTurnToFirstPlayerFromLastPlayer() {
        Game game = setUpGameWithMockDeck(2);
        game.endTurn();
        stubNextDraw(CardType.SKIP);

        assertEquals(DrawResult.CARD_ADDED, game.drawCard());

        assertSame(game.getPlayers().get(0), game.getCurrentPlayer());
    }

    @Test
    void drawCardCountsDuplicateOfCardAlreadyInHand() {
        Game game = setUpGameWithMockDeck(2);
        Player a = game.getPlayers().get(0);
        stubNextDraw(CardType.ATTACK);

        assertEquals(DrawResult.CARD_ADDED, game.drawCard());

        assertEquals(8, a.countInHand(CardType.ATTACK));
    }

    @Test
    void drawCardReturnsDefuseNeededAndKeepsTurnWhenPlayerHasOneDefuse() {
        Game game = setUpGameWithMockDeck(2);
        Player a = game.getPlayers().get(0);
        stubNextDraw(CardType.EXPLODING_KITTEN);

        DrawResult result = game.drawCard();

        assertEquals(DrawResult.DEFUSE_NEEDED, result);
        assertSame(a, game.getCurrentPlayer());
        assertEquals(1, a.countInHand(CardType.DEFUSE));
        assertEquals(8, a.getHandSize());
    }

    @Test
    void drawCardReturnsDefuseNeededWhenPlayerHasTwoDefuses() {
        Game game = setUpGameWithMockDeck(2);
        Player a = game.getPlayers().get(0);
        a.addToHand(CardType.DEFUSE);
        stubNextDraw(CardType.EXPLODING_KITTEN);

        assertEquals(DrawResult.DEFUSE_NEEDED, game.drawCard());

        assertEquals(2, a.countInHand(CardType.DEFUSE));
    }

    @Test
    void drawCardReturnsDefuseNeededWhenPlayerHasSixDefuses() {
        Game game = setUpGameWithMockDeck(2);
        Player a = game.getPlayers().get(0);
        for (int i = 0; i < 5; i++) {
            a.addToHand(CardType.DEFUSE);
        }
        stubNextDraw(CardType.EXPLODING_KITTEN);

        assertEquals(DrawResult.DEFUSE_NEEDED, game.drawCard());

        assertEquals(6, a.countInHand(CardType.DEFUSE));
    }

    @Test
    void drawCardEliminatesPlayerWithoutDefuse() {
        Game game = setUpGameWithMockDeck(3);
        Player a = game.getPlayers().get(0);
        a.removeFromHand(CardType.DEFUSE);
        stubNextDraw(CardType.EXPLODING_KITTEN);

        DrawResult result = game.drawCard();

        assertEquals(DrawResult.PLAYER_ELIMINATED, result);
        Player b = game.getPlayers().get(1);
        assertEquals(List.of(b, game.getPlayers().get(2)), game.getRemainingPlayers());
        assertSame(b, game.getCurrentPlayer());
    }

    @Test
    void drawCardEliminatingLastPlayerLeavesFirstPlayerCurrent() {
        Game game = setUpGameWithMockDeck(2);
        Player b = game.getPlayers().get(1);
        game.endTurn();
        b.removeFromHand(CardType.DEFUSE);
        stubNextDraw(CardType.EXPLODING_KITTEN);

        DrawResult result = game.drawCard();

        Player a = game.getPlayers().get(0);
        assertEquals(DrawResult.PLAYER_ELIMINATED, result);
        assertEquals(List.of(a), game.getRemainingPlayers());
        assertSame(a, game.getCurrentPlayer());
    }

    @Test
    void drawCardEliminatingLastOfFivePlayersWrapsToFirstPlayer() {
        Game game = setUpGameWithMockDeck(5);
        Player e = game.getPlayers().get(4);
        for (int i = 0; i < 4; i++) {
            game.endTurn();
        }
        e.removeFromHand(CardType.DEFUSE);
        stubNextDraw(CardType.EXPLODING_KITTEN);

        assertEquals(DrawResult.PLAYER_ELIMINATED, game.drawCard());

        assertEquals(4, game.getRemainingPlayers().size());
        assertSame(game.getPlayers().get(0), game.getCurrentPlayer());
    }

    @Test
    void reinsertExplodingKittenRemovesDefuseInsertsAtPositionAndPassesTurn() {
        Game game = setUpGameWithMockDeck(2);
        expectInsertAt(0);

        game.reinsertExplodingKitten(0);

        assertEquals(0, game.getPlayers().get(0).countInHand(CardType.DEFUSE));
        assertSame(game.getPlayers().get(1), game.getCurrentPlayer());
        EasyMock.verify(deck);
    }

    @Test
    void reinsertExplodingKittenForwardsPositionOne() {
        Game game = setUpGameWithMockDeck(2);
        expectInsertAt(1);

        game.reinsertExplodingKitten(1);

        EasyMock.verify(deck);
    }

    @Test
    void reinsertExplodingKittenDiscardsOneOfTwoDefuses() {
        Game game = setUpGameWithMockDeck(2);
        Player a = game.getPlayers().get(0);
        a.addToHand(CardType.DEFUSE);
        expectInsertAt(3);

        game.reinsertExplodingKitten(3);

        assertEquals(1, a.countInHand(CardType.DEFUSE));
        assertEquals(List.of(CardType.DEFUSE), game.getDiscardedCards());
        EasyMock.verify(deck);
    }

    @Test
    void reinsertExplodingKittenWithSixDefusesAndLargePosition() {
        Game game = setUpGameWithMockDeck(2);
        Player a = game.getPlayers().get(0);
        for (int i = 0; i < 5; i++) {
            a.addToHand(CardType.DEFUSE);
        }
        expectInsertAt(46);

        game.reinsertExplodingKitten(46);

        assertEquals(5, a.countInHand(CardType.DEFUSE));
        EasyMock.verify(deck);
    }

    @Test
    void reinsertExplodingKittenFromLastPlayerWrapsToFirstPlayer() {
        Game game = setUpGameWithMockDeck(2);
        game.endTurn();
        expectInsertAt(0);

        game.reinsertExplodingKitten(0);

        assertSame(game.getPlayers().get(0), game.getCurrentPlayer());
    }

    @Test
    void reinsertExplodingKittenFromFifthPlayerWrapsToFirstPlayer() {
        Game game = setUpGameWithMockDeck(5);
        for (int i = 0; i < 4; i++) {
            game.endTurn();
        }
        expectInsertAt(0);

        game.reinsertExplodingKitten(0);

        assertSame(game.getPlayers().get(0), game.getCurrentPlayer());
    }

    @Test
    void reinsertExplodingKittenFromFirstOfFivePlayersPassesToSecond() {
        Game game = setUpGameWithMockDeck(5);
        expectInsertAt(0);

        game.reinsertExplodingKitten(0);

        assertSame(game.getPlayers().get(1), game.getCurrentPlayer());
    }

    @Test
    void eliminatePlayerWithEmptyHandLeavesDiscardPileUnchanged() {
        Game game = setUpGameWithMockDeck(2);
        Player a = game.getPlayers().get(0);
        removeCards(a, CardType.DEFUSE, 1);
        removeCards(a, CardType.ATTACK, 7);

        game.eliminate(a);

        assertEquals(List.of(game.getPlayers().get(1)), game.getRemainingPlayers());
        assertEquals(List.of(), game.getDiscardedCards());
        assertEquals(0, a.getHandSize());
    }

    @Test
    void eliminateLastPlayerWithOneCardMovesItToDiscardPile() {
        Game game = setUpGameWithMockDeck(2);
        Player b = game.getPlayers().get(1);
        removeCards(b, CardType.DEFUSE, 1);
        removeCards(b, CardType.ATTACK, 6);

        game.eliminate(b);

        assertEquals(List.of(game.getPlayers().get(0)), game.getRemainingPlayers());
        assertEquals(List.of(CardType.ATTACK), game.getDiscardedCards());
        assertEquals(0, b.getHandSize());
    }

    @Test
    void eliminateMiddlePlayerMovesWholeHandAndPassesToNextPlayer() {
        Game game = setUpGameWithMockDeck(3);
        Player a = game.getPlayers().get(0);
        Player b = game.getPlayers().get(1);
        Player c = game.getPlayers().get(2);
        game.endTurn();
        List<CardType> bh = b.getHand();

        game.eliminate(b);

        assertEquals(List.of(a, c), game.getRemainingPlayers());
        assertEquals(bh, game.getDiscardedCards());
        assertSame(c, game.getCurrentPlayer());
        assertEquals(0, b.getHandSize());
    }

    @Test
    void eliminateFirstPlayerWithMaxHandMovesAllCardsToDiscardPile() {
        Game game = setUpGameWithMockDeck(5);
        Player a = game.getPlayers().get(0);
        for (int i = 0; i < 12; i++) {
            a.addToHand(CardType.ATTACK);
        }
        final List<CardType> aHand = a.getHand();

        game.eliminate(a);

        assertEquals(4, game.getRemainingPlayers().size());
        assertEquals(20, game.getDiscardedCards().size());
        assertEquals(aHand, game.getDiscardedCards());
        assertSame(game.getPlayers().get(1), game.getCurrentPlayer());
        assertEquals(0, a.getHandSize());
    }

    @Test
    void getDrawPileSizeReturnsZeroWhenDeckIsEmpty() {
        Game game = setUpGameWithMockDeck(2);
        stubDeckSize(0);

        assertEquals(0, game.getDrawPileSize());
        EasyMock.verify(deck);
    }

    @Test
    void getDrawPileSizeReturnsOneWhenDeckHasOneCard() {
        Game game = setUpGameWithMockDeck(2);
        stubDeckSize(1);

        assertEquals(1, game.getDrawPileSize());
        EasyMock.verify(deck);
    }

    @Test
    void getDrawPileSizeReturnsFiveWhenDeckHasFiveCards() {
        Game game = setUpGameWithMockDeck(2);
        stubDeckSize(5);

        assertEquals(5, game.getDrawPileSize());
        EasyMock.verify(deck);
    }

    @Test
    void getDrawPileSizeReturnsFullDeckSize() {
        Game game = setUpGameWithMockDeck(2);
        stubDeckSize(56);

        assertEquals(56, game.getDrawPileSize());
        EasyMock.verify(deck);
    }

    @Test
    void isGameOverReturnsTrueWhenOnePlayerRemains() {
        Game game = setUpGameWithMockDeck(2);
        game.eliminate(game.getPlayers().get(1));

        assertTrue(game.isGameOver());
    }

    @Test
    void isGameOverReturnsFalseWhenTwoPlayersRemain() {
        Game game = setUpGameWithMockDeck(2);

        assertFalse(game.isGameOver());
    }

    @Test
    void isGameOverReturnsFalseWhenFivePlayersRemain() {
        Game game = setUpGameWithMockDeck(5);

        assertFalse(game.isGameOver());
    }

    @Test
    void getWinnerReturnsTheOnlyRemainingPlayer() {
        Game game = setUpGameWithMockDeck(2);
        Player a = game.getPlayers().get(0);
        Player b = game.getPlayers().get(1);
        game.eliminate(b);

        assertSame(a, game.getWinner());
    }

    @Test
    void getDiscardedCardsKeepsDuplicateCards() {
        Game game = setUpGameWithMockDeck(2);
        game.getCurrentPlayer().addToHand(CardType.DEFUSE);

        game.discardFromHand(CardType.DEFUSE);
        game.discardFromHand(CardType.DEFUSE);

        assertEquals(List.of(CardType.DEFUSE, CardType.DEFUSE), game.getDiscardedCards());
    }

    @Test
    void getDiscardedCardsReturnsUnmodifiableList() {
        Game game = setUpGameWithMockDeck(2);
        game.discardFromHand(CardType.DEFUSE);

        assertThrows(UnsupportedOperationException.class,
                () -> game.getDiscardedCards().add(CardType.SKIP));
        assertEquals(List.of(CardType.DEFUSE), game.getDiscardedCards());
    }

    @Test
    void getDiscardedCardsSnapshotIsNotAffectedByLaterDiscards() {
        Game game = setUpGameWithMockDeck(2);
        game.discardFromHand(CardType.DEFUSE);
        List<CardType> snapshot = game.getDiscardedCards();

        game.discardFromHand(CardType.ATTACK);

        assertEquals(List.of(CardType.DEFUSE), snapshot);
        assertEquals(List.of(CardType.DEFUSE, CardType.ATTACK), game.getDiscardedCards());
    }

    private void assertInitialPlayers(Game game, List<String> names) {
        assertTrue(game.isSetUp());
        assertEquals(names.size(), game.getPlayers().size());
        assertSame(game.getPlayers().get(0), game.getCurrentPlayer());
        for (int i = 0; i < names.size(); i++) {
            Player player = game.getPlayers().get(i);
            assertEquals(names.get(i), player.getName());
            assertEquals(8, player.getHandSize());
            assertEquals(CardType.DEFUSE, player.getHand().get(0));
            assertEquals(0, player.countInHand(CardType.EXPLODING_KITTEN));
        }
    }

    @Test
    void discardFromHandMovesLastCardOutOfHand() {
        Game game = setUpGameWithMockDeck(2);
        Player a = game.getPlayers().get(0);
        removeCards(a, CardType.ATTACK, 7);

        game.discardFromHand(CardType.DEFUSE);

        assertEquals(0, a.getHandSize());
        assertEquals(List.of(CardType.DEFUSE), game.getDiscardedCards());
    }

    @Test
    void discardFromHandRemovesOnlyOneOfDuplicateCards() {
        Game game = setUpGameWithMockDeck(2);
        Player a = game.getPlayers().get(0);

        game.discardFromHand(CardType.ATTACK);

        assertEquals(6, a.countInHand(CardType.ATTACK));
        assertEquals(List.of(CardType.ATTACK), game.getDiscardedCards());
    }

    // Method 15 (playShuffle), TC1
    @Test
    void playShuffleDiscardsShuffleAndShufflesDrawPile() {
        Game game = setUpGameWithMockDeck(2);
        Player a = game.getPlayers().get(0);
        removeCards(a, CardType.DEFUSE, 1);
        removeCards(a, CardType.ATTACK, 7);
        a.addToHand(CardType.SHUFFLE);
        EasyMock.reset(deck);
        deck.shuffle();
        EasyMock.replay(deck);

        game.playShuffle();

        EasyMock.verify(deck);
        assertEquals(0, a.getHandSize());
        assertEquals(List.of(CardType.SHUFFLE), game.getDiscardedCards());
        assertSame(a, game.getCurrentPlayer());
    }

    // Method 15 (playShuffle), TC2
    @Test
    void playShuffleRemovesOnlyOneOfDuplicateShuffles() {
        Game game = setUpGameWithMockDeck(2);
        Player a = game.getPlayers().get(0);
        removeCards(a, CardType.DEFUSE, 1);
        removeCards(a, CardType.ATTACK, 7);
        a.addToHand(CardType.SHUFFLE);
        a.addToHand(CardType.SHUFFLE);
        a.addToHand(CardType.ATTACK);
        EasyMock.reset(deck);
        deck.shuffle();
        EasyMock.replay(deck);

        game.playShuffle();

        EasyMock.verify(deck);
        assertEquals(List.of(CardType.SHUFFLE, CardType.ATTACK), a.getHand());
        assertEquals(List.of(CardType.SHUFFLE), game.getDiscardedCards());
        assertSame(a, game.getCurrentPlayer());
    }

    // Method 15 (playShuffle), TC3
    @Test
    void playShuffleRemovesLastCardAndAddsItAfterEarlierDiscards() {
        Game game = setUpGameWithMockDeck(2);
        Player a = game.getPlayers().get(0);
        game.discardFromHand(CardType.ATTACK);
        removeCards(a, CardType.ATTACK, 6);
        a.addToHand(CardType.SKIP);
        a.addToHand(CardType.SHUFFLE);
        EasyMock.reset(deck);
        deck.shuffle();
        EasyMock.replay(deck);

        game.playShuffle();

        EasyMock.verify(deck);
        assertEquals(List.of(CardType.DEFUSE, CardType.SKIP), a.getHand());
        assertEquals(List.of(CardType.ATTACK, CardType.SHUFFLE), game.getDiscardedCards());
        assertSame(a, game.getCurrentPlayer());
    }

    // Method 15 (playShuffle), TC4
    @Test
    void playShuffleDiscardsCurrentPlayersShuffleNotAnotherPlayers() {
        Game game = setUpGameWithMockDeck(2);
        Player a = game.getPlayers().get(0);
        removeCards(a, CardType.DEFUSE, 1);
        removeCards(a, CardType.ATTACK, 7);
        a.addToHand(CardType.SHUFFLE);
        Player b = game.getPlayers().get(1);
        removeCards(b, CardType.DEFUSE, 1);
        removeCards(b, CardType.ATTACK, 7);
        b.addToHand(CardType.SHUFFLE);
        game.endTurn();
        EasyMock.reset(deck);
        deck.shuffle();
        EasyMock.replay(deck);

        game.playShuffle();

        EasyMock.verify(deck);
        assertEquals(0, b.getHandSize());
        assertEquals(List.of(CardType.SHUFFLE), a.getHand());
        assertEquals(List.of(CardType.SHUFFLE), game.getDiscardedCards());
        assertSame(b, game.getCurrentPlayer());
    }

    // Method 17 (playCatPair), TC1
    @Test
    void tacocatPairTakesTheOnlyTargetCard() {
        assertPairTakesOnlyTargetCard(CardType.TACOCAT);
    }

    // Method 17 (playCatPair), TC2
    @Test
    void cattermelonPairTakesTheOnlyTargetCard() {
        assertPairTakesOnlyTargetCard(CardType.CATTERMELON);
    }

    // Method 17 (playCatPair), TC3
    @Test
    void hairyPotatoCatPairTakesTheOnlyTargetCard() {
        assertPairTakesOnlyTargetCard(CardType.HAIRY_POTATO_CAT);
    }

    // Method 17 (playCatPair), TC4
    @Test
    void beardCatPairTakesTheOnlyTargetCard() {
        assertPairTakesOnlyTargetCard(CardType.BEARD_CAT);
    }

    // Method 17 (playCatPair), TC5
    @Test
    void rainbowRalphingCatPairTakesTheOnlyTargetCard() {
        assertPairTakesOnlyTargetCard(CardType.RAINBOW_RALPHING_CAT);
    }

    // Method 17 (playCatPair), TC6
    @Test
    void catPairTakesTheCardAtTheFirstRandomIndex() {
        assertPairTakesCardAtIndex(0);
    }

    // Method 17 (playCatPair), TC7
    @Test
    void catPairTakesTheCardAtTheLastRandomIndex() {
        assertPairTakesCardAtIndex(2);
    }

    private void assertPairTakesOnlyTargetCard(CardType cat) {
        Game game = setUpGameWithMockDeck(2);
        Player current = game.getCurrentPlayer();
        Player target = game.getPlayers().get(1);
        setHand(current, cat, cat);
        setHand(target, CardType.SKIP);

        assertEquals(CardType.SKIP, game.playCatPair(cat, target));

        assertEquals(List.of(CardType.SKIP), current.getHand());
        assertEquals(List.of(), target.getHand());
        assertEquals(List.of(cat, cat), game.getDiscardedCards());
        assertSame(current, game.getCurrentPlayer());
    }

    private void assertPairTakesCardAtIndex(int index) {
        Random random = EasyMock.createStrictMock(Random.class);
        EasyMock.expect(random.nextInt(3)).andReturn(index);
        EasyMock.replay(random);
        Game game = setUpGameWithMockDeck(3, random);
        Player bystander = game.getCurrentPlayer();
        final List<CardType> originalHand = bystander.getHand();
        game.endTurn();
        Player current = game.getCurrentPlayer();
        Player target = game.getPlayers().get(2);
        CardType cat = CardType.TACOCAT;
        game.discardFromHand(CardType.ATTACK);
        setHand(current, cat, cat, cat);
        setHand(target, CardType.DEFUSE, CardType.ATTACK, CardType.SKIP);
        List<CardType> remaining = new ArrayList<>(target.getHand());
        CardType expected = remaining.remove(index);

        assertEquals(expected, game.playCatPair(cat, target));

        EasyMock.verify(random);
        assertEquals(List.of(cat, expected), current.getHand());
        assertEquals(remaining, target.getHand());
        assertEquals(originalHand, bystander.getHand());
        assertEquals(List.of(CardType.ATTACK, cat, cat), game.getDiscardedCards());
        assertSame(current, game.getCurrentPlayer());
    }

    // Method 16 (playWinPair), TC1
    @Test
    void playWinPairDiscardsBothCardsAndCurrentPlayerWins() {
        Game game = setUpGameWithMockDeck(2);
        Player a = game.getPlayers().get(0);
        removeCards(a, CardType.DEFUSE, 1);
        removeCards(a, CardType.ATTACK, 7);
        a.addToHand(CardType.DR_YIJI);
        a.addToHand(CardType.UNCLE_BOB);

        game.playWinPair();

        assertEquals(0, a.getHandSize());
        assertEquals(List.of(CardType.DR_YIJI, CardType.UNCLE_BOB), game.getDiscardedCards());
        assertEquals(List.of(a), game.getRemainingPlayers());
        assertTrue(game.isGameOver());
        assertSame(a, game.getWinner());
        assertSame(a, game.getCurrentPlayer());
    }

    // Method 16 (playWinPair), TC2
    @Test
    void playWinPairDiscardsBothCardsInAnyOrderAndKeepsOtherCards() {
        Game game = setUpGameWithMockDeck(2);
        Player a = game.getPlayers().get(0);
        removeCards(a, CardType.DEFUSE, 1);
        removeCards(a, CardType.ATTACK, 7);
        a.addToHand(CardType.UNCLE_BOB);
        a.addToHand(CardType.SKIP);
        a.addToHand(CardType.DR_YIJI);

        game.playWinPair();

        assertEquals(List.of(CardType.SKIP), a.getHand());
        assertEquals(List.of(CardType.DR_YIJI, CardType.UNCLE_BOB), game.getDiscardedCards());
        assertEquals(List.of(a), game.getRemainingPlayers());
        assertTrue(game.isGameOver());
        assertSame(a, game.getWinner());
        assertSame(a, game.getCurrentPlayer());
    }

    // Method 16 (playWinPair), TC3
    @Test
    void playWinPairAddsBothCardsAfterEarlierDiscards() {
        Game game = setUpGameWithMockDeck(2);
        Player a = game.getPlayers().get(0);
        game.discardFromHand(CardType.ATTACK);
        removeCards(a, CardType.DEFUSE, 1);
        removeCards(a, CardType.ATTACK, 6);
        a.addToHand(CardType.DR_YIJI);
        a.addToHand(CardType.UNCLE_BOB);

        game.playWinPair();

        assertEquals(0, a.getHandSize());
        assertEquals(List.of(CardType.ATTACK, CardType.DR_YIJI, CardType.UNCLE_BOB),
                game.getDiscardedCards());
        assertEquals(List.of(a), game.getRemainingPlayers());
        assertTrue(game.isGameOver());
        assertSame(a, game.getWinner());
        assertSame(a, game.getCurrentPlayer());
    }

    // Method 16 (playWinPair), TC4
    @Test
    void playWinPairByMiddlePlayerLeavesOnlyThatPlayer() {
        Game game = setUpGameWithMockDeck(5);
        game.endTurn();
        game.endTurn();
        Player c = game.getCurrentPlayer();
        removeCards(c, CardType.DEFUSE, 1);
        removeCards(c, CardType.ATTACK, 7);
        c.addToHand(CardType.DR_YIJI);
        c.addToHand(CardType.UNCLE_BOB);
        List<Player> players = game.getPlayers();
        final List<List<CardType>> otherHands = List.of(players.get(0).getHand(),
                players.get(1).getHand(), players.get(3).getHand(), players.get(4).getHand());

        game.playWinPair();

        assertSame(players.get(2), c);
        assertEquals(List.of(c), game.getRemainingPlayers());
        assertTrue(game.isGameOver());
        assertSame(c, game.getWinner());
        assertSame(c, game.getCurrentPlayer());
        assertEquals(otherHands, List.of(players.get(0).getHand(),
                players.get(1).getHand(), players.get(3).getHand(), players.get(4).getHand()));
    }

    // Method 16 (playWinPair), TC5
    @Test
    void playWinPairByLastPlayerInOrderLeavesOnlyThatPlayer() {
        Game game = setUpGameWithMockDeck(5);
        game.endTurn();
        game.endTurn();
        game.endTurn();
        game.endTurn();
        Player e = game.getCurrentPlayer();
        removeCards(e, CardType.DEFUSE, 1);
        removeCards(e, CardType.ATTACK, 7);
        e.addToHand(CardType.DR_YIJI);
        e.addToHand(CardType.UNCLE_BOB);

        game.playWinPair();

        assertSame(game.getPlayers().get(4), e);
        assertEquals(List.of(e), game.getRemainingPlayers());
        assertTrue(game.isGameOver());
        assertSame(e, game.getWinner());
        assertSame(e, game.getCurrentPlayer());
    }

    @Test
    void playSkipDiscardsSkipAndPassesTurnToNextPlayer() {
        Game game = setUpGameWithMockDeck(2);
        Player a = game.getPlayers().get(0);
        removeCards(a, CardType.DEFUSE, 1);
        removeCards(a, CardType.ATTACK, 7);
        a.addToHand(CardType.SKIP);

        game.playSkip();

        assertEquals(0, a.getHandSize());
        assertEquals(List.of(CardType.SKIP), game.getDiscardedCards());
        assertSame(game.getPlayers().get(1), game.getCurrentPlayer());
    }

    @Test
    void playSkipRemovesOnlyOneOfDuplicateSkips() {
        Game game = setUpGameWithMockDeck(2);
        Player a = game.getPlayers().get(0);
        removeCards(a, CardType.DEFUSE, 1);
        removeCards(a, CardType.ATTACK, 7);
        a.addToHand(CardType.SKIP);
        a.addToHand(CardType.SKIP);
        a.addToHand(CardType.ATTACK);

        game.playSkip();

        assertEquals(List.of(CardType.SKIP, CardType.ATTACK), a.getHand());
        assertEquals(List.of(CardType.SKIP), game.getDiscardedCards());
        assertSame(game.getPlayers().get(1), game.getCurrentPlayer());
    }

    @Test
    void playSkipRemovesLastCardAndAddsItAfterEarlierDiscards() {
        Game game = setUpGameWithMockDeck(2);
        Player a = game.getPlayers().get(0);
        game.discardFromHand(CardType.ATTACK);
        removeCards(a, CardType.ATTACK, 6);
        a.addToHand(CardType.SKIP);

        game.playSkip();

        assertEquals(List.of(CardType.DEFUSE), a.getHand());
        assertEquals(List.of(CardType.ATTACK, CardType.SKIP), game.getDiscardedCards());
        assertSame(game.getPlayers().get(1), game.getCurrentPlayer());
    }

    @Test
    void playSkipByMiddlePlayerPassesTurnToNextPlayer() {
        Game game = setUpGameWithMockDeck(5);
        game.endTurn();
        game.endTurn();
        Player c = game.getCurrentPlayer();
        removeCards(c, CardType.DEFUSE, 1);
        removeCards(c, CardType.ATTACK, 7);
        c.addToHand(CardType.SKIP);

        game.playSkip();

        assertSame(game.getPlayers().get(2), c);
        assertEquals(0, c.getHandSize());
        assertEquals(List.of(CardType.SKIP), game.getDiscardedCards());
        assertSame(game.getPlayers().get(3), game.getCurrentPlayer());
    }

    @Test
    void playSkipByLastPlayerInOrderPassesTurnToFirstPlayer() {
        Game game = setUpGameWithMockDeck(5);
        game.endTurn();
        game.endTurn();
        game.endTurn();
        game.endTurn();
        Player e = game.getCurrentPlayer();
        removeCards(e, CardType.DEFUSE, 1);
        removeCards(e, CardType.ATTACK, 7);
        e.addToHand(CardType.SKIP);

        game.playSkip();

        assertSame(game.getPlayers().get(4), e);
        assertEquals(0, e.getHandSize());
        assertEquals(List.of(CardType.SKIP), game.getDiscardedCards());
        assertSame(game.getPlayers().get(0), game.getCurrentPlayer());
    }

    @Test
    void playSkipOnFirstOfTwoAttackedTurnsKeepsTheTurnAndOwesOneTurn() {
        Game game = setUpGameWithMockDeck(2);
        game.playAttack();
        Player b = game.getCurrentPlayer();
        removeCards(b, CardType.DEFUSE, 1);
        removeCards(b, CardType.ATTACK, 7);
        b.addToHand(CardType.SKIP);

        game.playSkip();

        assertSame(game.getPlayers().get(1), b);
        assertEquals(0, b.getHandSize());
        assertEquals(List.of(CardType.ATTACK, CardType.SKIP), game.getDiscardedCards());
        assertSame(b, game.getCurrentPlayer());
        assertEquals(1, game.getTurnsOwed());
    }

    @Test
    void playSkipOnLastAttackedTurnPassesTurnToNextPlayer() {
        Game game = setUpGameWithMockDeck(2);
        game.playAttack();
        game.endTurn();
        Player b = game.getCurrentPlayer();
        removeCards(b, CardType.DEFUSE, 1);
        removeCards(b, CardType.ATTACK, 7);
        b.addToHand(CardType.SKIP);

        game.playSkip();

        assertSame(game.getPlayers().get(1), b);
        assertEquals(0, b.getHandSize());
        assertEquals(List.of(CardType.ATTACK, CardType.SKIP), game.getDiscardedCards());
        assertSame(game.getPlayers().get(0), game.getCurrentPlayer());
        assertEquals(0, game.getTurnsOwed());
    }

    @Test
    void playDumpsterDiveWithEmptyDiscardPileTakesNothing() {
        Game game = setUpGameWithMockDeck(2);
        Player a = game.getPlayers().get(0);
        removeCards(a, CardType.DEFUSE, 1);
        removeCards(a, CardType.ATTACK, 7);
        a.addToHand(CardType.DUMPSTER_DIVE);

        assertFalse(game.playDumpsterDive());
        assertEquals(0, a.getHandSize());
        assertEquals(List.of(CardType.DUMPSTER_DIVE), game.getDiscardedCards());
        assertSame(a, game.getCurrentPlayer());
    }

    @Test
    void playDumpsterDiveWithoutDefuseInDiscardPileTakesNothing() {
        Game game = setUpGameWithMockDeck(2);
        Player a = game.getPlayers().get(0);
        a.addToHand(CardType.SKIP);
        game.discardFromHand(CardType.ATTACK);
        game.discardFromHand(CardType.SKIP);
        removeCards(a, CardType.DEFUSE, 1);
        removeCards(a, CardType.ATTACK, 6);
        a.addToHand(CardType.DUMPSTER_DIVE);

        assertFalse(game.playDumpsterDive());
        assertEquals(0, a.getHandSize());
        assertEquals(List.of(CardType.ATTACK, CardType.SKIP, CardType.DUMPSTER_DIVE),
                game.getDiscardedCards());
    }

    @Test
    void playDumpsterDiveTakesDefuseFromDiscardPile() {
        Game game = setUpGameWithMockDeck(2);
        Player a = game.getPlayers().get(0);
        game.discardFromHand(CardType.DEFUSE);
        removeCards(a, CardType.ATTACK, 7);
        a.addToHand(CardType.DUMPSTER_DIVE);

        assertTrue(game.playDumpsterDive());
        assertEquals(List.of(CardType.DEFUSE), a.getHand());
        assertEquals(List.of(CardType.DUMPSTER_DIVE), game.getDiscardedCards());
        assertSame(a, game.getCurrentPlayer());
    }

    @Test
    void playDumpsterDiveTakesOnlyOneOfSeveralDefuses() {
        Game game = setUpGameWithMockDeck(2);
        Player a = game.getPlayers().get(0);
        game.discardFromHand(CardType.DEFUSE);
        game.discardFromHand(CardType.ATTACK);
        a.addToHand(CardType.DEFUSE);
        game.discardFromHand(CardType.DEFUSE);
        removeCards(a, CardType.ATTACK, 6);
        a.addToHand(CardType.SKIP);
        a.addToHand(CardType.DUMPSTER_DIVE);

        assertTrue(game.playDumpsterDive());
        assertEquals(List.of(CardType.SKIP, CardType.DEFUSE), a.getHand());
        assertEquals(List.of(CardType.ATTACK, CardType.DEFUSE, CardType.DUMPSTER_DIVE),
                game.getDiscardedCards());
    }

    @Test
    void playDumpsterDiveGivesDefuseToCurrentPlayerNotAnotherPlayer() {
        Game game = setUpGameWithMockDeck(2);
        Player a = game.getPlayers().get(0);
        removeCards(a, CardType.DEFUSE, 1);
        removeCards(a, CardType.ATTACK, 7);
        a.addToHand(CardType.SKIP);
        game.endTurn();
        Player b = game.getCurrentPlayer();
        game.discardFromHand(CardType.DEFUSE);
        removeCards(b, CardType.ATTACK, 7);
        b.addToHand(CardType.DUMPSTER_DIVE);
        b.addToHand(CardType.ATTACK);

        assertTrue(game.playDumpsterDive());
        assertEquals(List.of(CardType.ATTACK, CardType.DEFUSE), b.getHand());
        assertEquals(List.of(CardType.SKIP), a.getHand());
        assertEquals(List.of(CardType.DUMPSTER_DIVE), game.getDiscardedCards());
        assertSame(b, game.getCurrentPlayer());
    }

    @Test
    void getTurnsOwedIsZeroAfterSetup() {
        Game game = setUpGameWithMockDeck(2);

        assertEquals(0, game.getTurnsOwed());
    }

    @Test
    void playAttackDiscardsAttackAndGivesNextPlayerTwoTurns() {
        Game game = setUpGameWithMockDeck(2);
        Player a = game.getPlayers().get(0);
        removeCards(a, CardType.DEFUSE, 1);
        removeCards(a, CardType.ATTACK, 6);

        game.playAttack();

        assertEquals(0, a.getHandSize());
        assertEquals(List.of(CardType.ATTACK), game.getDiscardedCards());
        assertSame(game.getPlayers().get(1), game.getCurrentPlayer());
        assertEquals(2, game.getTurnsOwed());
    }

    @Test
    void getTurnsOwedIsTwoAfterAttack() {
        Game game = setUpGameWithMockDeck(2);

        game.playAttack();

        assertEquals(2, game.getTurnsOwed());
    }

    @Test
    void playAttackRemovesOnlyOneOfDuplicateAttacks() {
        Game game = setUpGameWithMockDeck(2);
        Player a = game.getPlayers().get(0);
        removeCards(a, CardType.DEFUSE, 1);
        removeCards(a, CardType.ATTACK, 5);
        a.addToHand(CardType.SKIP);

        game.playAttack();

        assertEquals(List.of(CardType.ATTACK, CardType.SKIP), a.getHand());
        assertEquals(List.of(CardType.ATTACK), game.getDiscardedCards());
        assertSame(game.getPlayers().get(1), game.getCurrentPlayer());
        assertEquals(2, game.getTurnsOwed());
    }

    @Test
    void playAttackRemovesLastCardAndAddsItAfterEarlierDiscards() {
        Game game = setUpGameWithMockDeck(2);
        Player a = game.getPlayers().get(0);
        a.addToHand(CardType.SKIP);
        game.discardFromHand(CardType.SKIP);
        removeCards(a, CardType.ATTACK, 7);
        a.addToHand(CardType.ATTACK);

        game.playAttack();

        assertEquals(List.of(CardType.DEFUSE), a.getHand());
        assertEquals(List.of(CardType.SKIP, CardType.ATTACK), game.getDiscardedCards());
        assertSame(game.getPlayers().get(1), game.getCurrentPlayer());
    }

    @Test
    void endTurnOnNormalTurnPassesTurnWithNoTurnsOwed() {
        Game game = setUpGameWithMockDeck(2);

        game.endTurn();

        assertSame(game.getPlayers().get(1), game.getCurrentPlayer());
        assertEquals(0, game.getTurnsOwed());
    }

    @Test
    void endTurnOnFirstOfTwoAttackedTurnsKeepsSamePlayer() {
        Game game = setUpGameWithMockDeck(2);
        game.playAttack();

        game.endTurn();

        assertSame(game.getPlayers().get(1), game.getCurrentPlayer());
        assertEquals(1, game.getTurnsOwed());
    }

    @Test
    void endTurnOnLastAttackedTurnPassesTurnWithNoTurnsOwed() {
        Game game = setUpGameWithMockDeck(2);
        game.playAttack();
        game.endTurn();

        game.endTurn();

        assertSame(game.getPlayers().get(0), game.getCurrentPlayer());
        assertEquals(0, game.getTurnsOwed());
    }

    @Test
    void endTurnWithFourTurnsOwedKeepsSamePlayer() {
        Game game = setUpGameWithMockDeck(3);
        game.playAttack();
        game.playAttack();

        game.endTurn();

        assertSame(game.getPlayers().get(2), game.getCurrentPlayer());
        assertEquals(3, game.getTurnsOwed());
    }

    @Test
    void eliminateAttackedPlayerGivesNextPlayerNormalTurn() {
        Game game = setUpGameWithMockDeck(3);
        game.playAttack();
        Player b = game.getCurrentPlayer();

        game.eliminate(b);

        List<Player> players = game.getPlayers();
        assertEquals(List.of(players.get(0), players.get(2)), game.getRemainingPlayers());
        assertSame(players.get(2), game.getCurrentPlayer());
        assertEquals(0, game.getTurnsOwed());
    }

    @Test
    void playAttackOnFirstOfTwoAttackedTurnsGivesNextPlayerFourTurns() {
        Game game = setUpGameWithMockDeck(5);
        game.playAttack();

        game.playAttack();

        assertSame(game.getPlayers().get(2), game.getCurrentPlayer());
        assertEquals(4, game.getTurnsOwed());
    }

    @Test
    void playAttackOnSecondOfTwoAttackedTurnsGivesNextPlayerThreeTurns() {
        Game game = setUpGameWithMockDeck(5);
        game.playAttack();
        game.endTurn();

        game.playAttack();

        assertSame(game.getPlayers().get(2), game.getCurrentPlayer());
        assertEquals(3, game.getTurnsOwed());
    }

    @Test
    void playAttackOnFirstOfFourAttackedTurnsGivesNextPlayerSixTurns() {
        Game game = setUpGameWithMockDeck(5);
        game.playAttack();
        game.playAttack();

        game.playAttack();

        assertSame(game.getPlayers().get(3), game.getCurrentPlayer());
        assertEquals(6, game.getTurnsOwed());
    }

    @Test
    void playAttackByLastPlayerInOrderGivesFirstPlayerTwoTurns() {
        Game game = setUpGameWithMockDeck(5);
        game.endTurn();
        game.endTurn();
        game.endTurn();
        game.endTurn();

        game.playAttack();

        assertSame(game.getPlayers().get(0), game.getCurrentPlayer());
        assertEquals(2, game.getTurnsOwed());
    }

    @Test
    void playAttackBackInTwoPlayerGameGivesAttackerFourTurns() {
        Game game = setUpGameWithMockDeck(2);
        game.playAttack();

        game.playAttack();

        assertSame(game.getPlayers().get(0), game.getCurrentPlayer());
        assertEquals(4, game.getTurnsOwed());
    }

    @Test
    void playFavorDiscardsFavorAndTakesTheGivenCard() {
        Game game = setUpGameWithMockDeck(2);
        Player a = game.getPlayers().get(0);
        Player b = game.getPlayers().get(1);
        setHand(a, CardType.FAVOR);
        setHand(b, CardType.SKIP);

        game.playFavor(b, CardType.SKIP);

        assertEquals(List.of(CardType.SKIP), a.getHand());
        assertEquals(0, b.getHandSize());
        assertEquals(List.of(CardType.FAVOR), game.getDiscardedCards());
        assertSame(a, game.getCurrentPlayer());
    }

    @Test
    void playFavorRemovesOnlyOneFavorAndTakesTheFirstCard() {
        Game game = setUpGameWithMockDeck(2);
        Player a = game.getPlayers().get(0);
        Player b = game.getPlayers().get(1);
        setHand(a, CardType.FAVOR, CardType.FAVOR, CardType.ATTACK);
        setHand(b, CardType.DEFUSE, CardType.SKIP);

        game.playFavor(b, CardType.DEFUSE);

        assertEquals(List.of(CardType.FAVOR, CardType.ATTACK, CardType.DEFUSE), a.getHand());
        assertEquals(List.of(CardType.SKIP), b.getHand());
        assertEquals(List.of(CardType.FAVOR), game.getDiscardedCards());
    }

    @Test
    void playFavorTakesTheLastCardAndAddsFavorAfterEarlierDiscards() {
        Game game = setUpGameWithMockDeck(2);
        Player a = game.getPlayers().get(0);
        setHand(a, CardType.SKIP);
        game.discardFromHand(CardType.SKIP);
        setHand(a, CardType.ATTACK, CardType.FAVOR);
        Player b = game.getPlayers().get(1);
        setHand(b, CardType.ATTACK, CardType.SKIP, CardType.CATTERMELON);

        game.playFavor(b, CardType.CATTERMELON);

        assertEquals(List.of(CardType.ATTACK, CardType.CATTERMELON), a.getHand());
        assertEquals(List.of(CardType.ATTACK, CardType.SKIP), b.getHand());
        assertEquals(List.of(CardType.SKIP, CardType.FAVOR), game.getDiscardedCards());
    }

    @Test
    void playFavorTakesOnlyOneOfDuplicateCards() {
        Game game = setUpGameWithMockDeck(2);
        Player a = game.getPlayers().get(0);
        Player b = game.getPlayers().get(1);
        setHand(a, CardType.FAVOR);
        setHand(b, CardType.TACOCAT, CardType.DEFUSE, CardType.TACOCAT);

        game.playFavor(b, CardType.TACOCAT);

        assertEquals(List.of(CardType.TACOCAT), a.getHand());
        assertEquals(List.of(CardType.DEFUSE, CardType.TACOCAT), b.getHand());
    }

    @Test
    void playFavorCanTakeFavorFromTheTarget() {
        Game game = setUpGameWithMockDeck(2);
        Player a = game.getPlayers().get(0);
        Player b = game.getPlayers().get(1);
        setHand(a, CardType.FAVOR);
        setHand(b, CardType.FAVOR);

        game.playFavor(b, CardType.FAVOR);

        assertEquals(List.of(CardType.FAVOR), a.getHand());
        assertEquals(0, b.getHandSize());
        assertEquals(List.of(CardType.FAVOR), game.getDiscardedCards());
    }

    @Test
    void playFavorByMiddlePlayerTakesFromPlayerBefore() {
        Game game = setUpGameWithMockDeck(5);
        game.endTurn();
        game.endTurn();
        List<Player> players = game.getPlayers();
        Player c = game.getCurrentPlayer();
        setHand(c, CardType.FAVOR);
        setHand(players.get(0), CardType.SKIP);
        List<List<CardType>> otherHands = List.of(List.copyOf(players.get(1).getHand()),
                List.copyOf(players.get(3).getHand()), List.copyOf(players.get(4).getHand()));

        game.playFavor(players.get(0), CardType.SKIP);

        assertEquals(otherHands, List.of(players.get(1).getHand(),
                players.get(3).getHand(), players.get(4).getHand()));
        assertSame(players.get(2), c);
        assertEquals(List.of(CardType.SKIP), c.getHand());
        assertEquals(0, players.get(0).getHandSize());
        assertSame(c, game.getCurrentPlayer());
    }

    @Test
    void playFavorTakesFromLastPlayerInOrder() {
        Game game = setUpGameWithMockDeck(5);
        List<Player> players = game.getPlayers();
        Player a = game.getCurrentPlayer();
        setHand(a, CardType.FAVOR);
        setHand(players.get(4), CardType.SHUFFLE);
        List<List<CardType>> otherHands = List.of(List.copyOf(players.get(1).getHand()),
                List.copyOf(players.get(2).getHand()), List.copyOf(players.get(3).getHand()));

        game.playFavor(players.get(4), CardType.SHUFFLE);

        assertEquals(otherHands, List.of(players.get(1).getHand(),
                players.get(2).getHand(), players.get(3).getHand()));
        assertSame(players.get(0), a);
        assertEquals(List.of(CardType.SHUFFLE), a.getHand());
        assertEquals(0, players.get(4).getHandSize());
        assertSame(a, game.getCurrentPlayer());
    }

    @Test
    void playSeeTheFutureReturnsTopCardsFromDeck() {
        Game game = setUpGameWithMockDeck(2);
        game.getCurrentPlayer().addToHand(CardType.SEE_THE_FUTURE);
        final List<CardType> top = List.of(CardType.ATTACK, CardType.SKIP, CardType.DEFUSE);
        stubPeekTop(top);

        assertEquals(top, game.playSeeTheFuture());
        EasyMock.verify(deck);
    }

    @Test
    void playSeeTheFutureMovesCardFromHandToDiscardPile() {
        Game game = setUpGameWithMockDeck(2);
        Player a = game.getCurrentPlayer();
        a.addToHand(CardType.SEE_THE_FUTURE);
        stubPeekTop(List.of());

        game.playSeeTheFuture();

        assertEquals(0, a.countInHand(CardType.SEE_THE_FUTURE));
        assertEquals(List.of(CardType.SEE_THE_FUTURE), game.getDiscardedCards());
    }

    @Test
    void playSeeTheFutureDiscardsOnlyOneOfDuplicateCards() {
        Game game = setUpGameWithMockDeck(2);
        Player a = game.getCurrentPlayer();
        a.addToHand(CardType.SEE_THE_FUTURE);
        a.addToHand(CardType.SEE_THE_FUTURE);
        stubPeekTop(List.of());

        game.playSeeTheFuture();

        assertEquals(1, a.countInHand(CardType.SEE_THE_FUTURE));
        assertEquals(List.of(CardType.SEE_THE_FUTURE), game.getDiscardedCards());
    }

    @Test
    void playSeeTheFutureReturnsEmptyListWhenDeckHasNoCards() {
        Game game = setUpGameWithMockDeck(2);
        game.getCurrentPlayer().addToHand(CardType.SEE_THE_FUTURE);
        stubPeekTop(List.of());

        assertEquals(List.of(), game.playSeeTheFuture());
    }

    @Test
    void playFlipSwapsTopTwoCardsWhenDrawPileHasTwoCards() {
        Game game = setUpGameWithMockDeck(2);
        Player a = game.getCurrentPlayer();
        a.addToHand(CardType.FLIP);
        stubFlipWithSwap(2);

        game.playFlip();

        assertEquals(0, a.countInHand(CardType.FLIP));
        assertEquals(List.of(CardType.FLIP), game.getDiscardedCards());
        EasyMock.verify(deck);
    }

    @Test
    void playFlipDoesNotSwapWhenDrawPileHasOneCard() {
        Game game = setUpGameWithMockDeck(2);
        Player a = game.getCurrentPlayer();
        a.addToHand(CardType.FLIP);
        stubFlipWithoutSwap(1);

        game.playFlip();

        assertEquals(0, a.countInHand(CardType.FLIP));
        assertEquals(List.of(CardType.FLIP), game.getDiscardedCards());
        EasyMock.verify(deck);
    }

    @Test
    void playFlipDoesNotSwapWhenDrawPileIsEmpty() {
        Game game = setUpGameWithMockDeck(2);
        Player a = game.getCurrentPlayer();
        a.addToHand(CardType.FLIP);
        stubFlipWithoutSwap(0);

        game.playFlip();

        assertEquals(List.of(CardType.FLIP), game.getDiscardedCards());
        EasyMock.verify(deck);
    }

    @Test
    void playFlipSwapsWhenDrawPileHasThreeCards() {
        Game game = setUpGameWithMockDeck(2);
        game.getCurrentPlayer().addToHand(CardType.FLIP);
        stubFlipWithSwap(3);

        game.playFlip();

        EasyMock.verify(deck);
    }

    @Test
    void playFlipSwapsWhenDrawPileIsFull() {
        Game game = setUpGameWithMockDeck(2);
        game.getCurrentPlayer().addToHand(CardType.FLIP);
        stubFlipWithSwap(56);

        game.playFlip();

        EasyMock.verify(deck);
    }

    @Test
    void playFlipDiscardsOnlyOneOfDuplicateCards() {
        Game game = setUpGameWithMockDeck(2);
        Player a = game.getCurrentPlayer();
        a.addToHand(CardType.FLIP);
        a.addToHand(CardType.FLIP);
        stubFlipWithSwap(2);

        game.playFlip();

        assertEquals(1, a.countInHand(CardType.FLIP));
        assertEquals(List.of(CardType.FLIP), game.getDiscardedCards());
    }

    private void setHand(Player player, CardType... cards) {
        player.discardHand();
        for (CardType card : cards) {
            player.addToHand(card);
        }
    }

    private void assertInitialDeck(Deck deck, List<Player> players) {
        int count = players.size();
        int extraDefuses = Math.min(2, 6 - count);
        int totalDefuses = deck.count(CardType.DEFUSE);
        for (Player player : players) {
            totalDefuses += player.countInHand(CardType.DEFUSE);
        }
        assertEquals(count + extraDefuses, totalDefuses);
        assertEquals(count - 1, deck.count(CardType.EXPLODING_KITTEN));
        assertEquals(46 + extraDefuses - 7 * count + count - 1, deck.size());
    }

    private Deck mockDeckBeforeDealing() {
        return mockDeckWithRemovedDefuses(6);
    }

    private Deck mockDeckWithRemovedDefuses(int defuses) {
        Deck deck = EasyMock.createStrictMock(Deck.class);
        EasyMock.expect(deck.count(CardType.DEFUSE)).andReturn(6);
        EasyMock.expect(deck.count(CardType.EXPLODING_KITTEN)).andReturn(4);
        EasyMock.expect(deck.size()).andReturn(56);
        EasyMock.expect(deck.removeAll(CardType.EXPLODING_KITTEN)).andReturn(4);
        EasyMock.expect(deck.removeAll(CardType.DEFUSE)).andReturn(defuses);
        deck.add(CardType.DEFUSE, Math.min(2, defuses - 2));
        deck.shuffle();
        return deck;
    }

    private void assertInsufficientDeck(Deck deck) {
        Game game = new Game(deck, namesFor(2), new Random(0));
        final Map<CardType, Integer> counts = cardCounts(deck);
        final int size = deck.size();

        assertEquals("Deck does not contain enough cards for setup.",
                assertThrows(IllegalStateException.class, game::setup).getMessage());

        assertFalse(game.isSetUp());
        assertEquals(size, deck.size());
        assertEquals(counts, cardCounts(deck));
    }

    private Map<CardType, Integer> cardCounts(Deck deck) {
        Map<CardType, Integer> counts = new EnumMap<>(CardType.class);
        for (CardType type : CardType.values()) {
            counts.put(type, deck.count(type));
        }
        return counts;
    }

    private Deck customDeck(int ordinary, int defuses, int kittens) {
        Deck deck = new Deck(new Random(0));
        deck.add(CardType.ATTACK, ordinary);
        deck.add(CardType.DEFUSE, defuses);
        deck.add(CardType.EXPLODING_KITTEN, kittens);
        return deck;
    }

    private List<String> namesFor(int count) {
        List<String> names = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            names.add("Player " + (i + 1));
        }
        return names;
    }

    private Deck deck;

    private Game setUpGameWithMockDeck(int playerCount) {
        return setUpGameWithMockDeck(playerCount, new Random(0));
    }

    private Game setUpGameWithMockDeck(int playerCount, Random random) {
        deck = EasyMock.createNiceMock(Deck.class);
        EasyMock.expect(deck.count(CardType.DEFUSE)).andReturn(6).anyTimes();
        EasyMock.expect(deck.count(CardType.EXPLODING_KITTEN)).andReturn(4).anyTimes();
        EasyMock.expect(deck.size()).andReturn(56).anyTimes();
        EasyMock.expect(deck.removeAll(CardType.EXPLODING_KITTEN)).andReturn(4).anyTimes();
        EasyMock.expect(deck.removeAll(CardType.DEFUSE)).andReturn(6).anyTimes();
        EasyMock.expect(deck.draw()).andReturn(CardType.ATTACK).anyTimes();
        EasyMock.replay(deck);

        Game game = new Game(deck, namesFor(playerCount), random);
        game.setup();
        return game;
    }

    private void stubNextDraw(CardType card) {
        EasyMock.reset(deck);
        EasyMock.expect(deck.draw()).andReturn(card);
        EasyMock.replay(deck);
    }

    private void expectInsertAt(int position) {
        EasyMock.reset(deck);
        deck.insertAt(CardType.EXPLODING_KITTEN, position);
        EasyMock.replay(deck);
    }

    private void removeCards(Player player, CardType type, int times) {
        for (int i = 0; i < times; i++) {
            player.removeFromHand(type);
        }
    }

    private void stubDeckSize(int size) {
        EasyMock.reset(deck);
        EasyMock.expect(deck.size()).andReturn(size);
        EasyMock.replay(deck);
    }

    private void stubPeekTop(List<CardType> cards) {
        EasyMock.reset(deck);
        EasyMock.expect(deck.peekTop(3)).andReturn(cards);
        EasyMock.replay(deck);
    }

    private void stubFlipWithSwap(int size) {
        EasyMock.resetToStrict(deck);
        EasyMock.expect(deck.size()).andReturn(size);
        deck.moveCard(0, 1);
        EasyMock.replay(deck);
    }

    private void stubFlipWithoutSwap(int size) {
        EasyMock.resetToStrict(deck);
        EasyMock.expect(deck.size()).andReturn(size);
        EasyMock.replay(deck);
    }
}
