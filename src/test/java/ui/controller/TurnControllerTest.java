package ui.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import domain.CardType;
import domain.Deck;
import domain.DrawResult;
import domain.Game;
import domain.Player;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.ResourceBundle;
import org.easymock.Capture;
import org.easymock.EasyMock;
import org.junit.jupiter.api.Test;
import ui.view.TurnView;

class TurnControllerTest {

    private static final ResourceBundle ENGLISH =
            ResourceBundle.getBundle("message", Locale.ENGLISH);
    private static final ResourceBundle CHINESE =
            ResourceBundle.getBundle("message", Locale.CHINESE);

    // POS-01
    @Test
    void isValidPositionReturnsTrueForTopOfPile() {
        assertTrue(TurnController.isValidPosition("0", 10));
    }

    // POS-02
    @Test
    void isValidPositionReturnsTrueForBottomOfPile() {
        assertTrue(TurnController.isValidPosition("10", 10));
    }

    // POS-03
    @Test
    void isValidPositionReturnsTrueForMiddleOfPile() {
        assertTrue(TurnController.isValidPosition("5", 10));
    }

    // POS-04
    @Test
    void isValidPositionReturnsFalseForNegativePosition() {
        assertFalse(TurnController.isValidPosition("-1", 10));
    }

    // POS-05
    @Test
    void isValidPositionReturnsFalseForPositionPastBottomOfPile() {
        assertFalse(TurnController.isValidPosition("11", 10));
    }

    // POS-06
    @Test
    void isValidPositionReturnsTrueForOnlyPositionOfEmptyPile() {
        assertTrue(TurnController.isValidPosition("0", 0));
    }

    // POS-07
    @Test
    void isValidPositionReturnsFalseForPositionPastBottomOfEmptyPile() {
        assertFalse(TurnController.isValidPosition("1", 0));
    }

    // POS-08
    @Test
    void isValidPositionReturnsFalseForEmptyText() {
        assertFalse(TurnController.isValidPosition("", 10));
    }

    // POS-09
    @Test
    void isValidPositionReturnsFalseForBlankText() {
        assertFalse(TurnController.isValidPosition(" ", 10));
    }

    // POS-10
    @Test
    void isValidPositionReturnsFalseForNonNumericText() {
        assertFalse(TurnController.isValidPosition("abc", 10));
    }

    // POS-11
    @Test
    void isValidPositionReturnsFalseForDecimal() {
        assertFalse(TurnController.isValidPosition("2.5", 10));
    }

    // POS-12
    @Test
    void isValidPositionReturnsFalseForNumberWithLeadingSpace() {
        assertFalse(TurnController.isValidPosition(" 3", 10));
    }

    // POS-13
    @Test
    void isValidPositionReturnsFalseForNumberTooLargeForInt() {
        assertFalse(TurnController.isValidPosition("99999999999", 10));
    }

    // PLAYABLE-01
    @Test
    void isPlayableReturnsTrueForSingleAttack() {
        assertTrue(TurnController.isPlayable(List.of(CardType.ATTACK)));
    }

    // PLAYABLE-02
    @Test
    void isPlayableReturnsTrueForSingleSkip() {
        assertTrue(TurnController.isPlayable(List.of(CardType.SKIP)));
    }

    // PLAYABLE-03
    @Test
    void isPlayableReturnsTrueForSingleFavor() {
        assertTrue(TurnController.isPlayable(List.of(CardType.FAVOR)));
    }

    // PLAYABLE-04
    @Test
    void isPlayableReturnsTrueForSingleShuffle() {
        assertTrue(TurnController.isPlayable(List.of(CardType.SHUFFLE)));
    }

    // PLAYABLE-05
    @Test
    void isPlayableReturnsTrueForSingleSeeTheFuture() {
        assertTrue(TurnController.isPlayable(List.of(CardType.SEE_THE_FUTURE)));
    }

    // PLAYABLE-06
    @Test
    void isPlayableReturnsTrueForSingleConceal() {
        assertTrue(TurnController.isPlayable(List.of(CardType.CONCEAL)));
    }

    // PLAYABLE-07
    @Test
    void isPlayableReturnsTrueForSingleFlip() {
        assertTrue(TurnController.isPlayable(List.of(CardType.FLIP)));
    }

    // PLAYABLE-08
    @Test
    void isPlayableReturnsTrueForSingleDumpsterDive() {
        assertTrue(TurnController.isPlayable(List.of(CardType.DUMPSTER_DIVE)));
    }

    // PLAYABLE-09
    @Test
    void isPlayableReturnsFalseForSingleDefuse() {
        assertFalse(TurnController.isPlayable(List.of(CardType.DEFUSE)));
    }

    // PLAYABLE-10
    @Test
    void isPlayableReturnsFalseForSingleTacocat() {
        assertFalse(TurnController.isPlayable(List.of(CardType.TACOCAT)));
    }

    // PLAYABLE-11
    @Test
    void isPlayableReturnsFalseForSingleDrYiji() {
        assertFalse(TurnController.isPlayable(List.of(CardType.DR_YIJI)));
    }

    // PLAYABLE-12
    @Test
    void isPlayableReturnsFalseForSingleUncleBob() {
        assertFalse(TurnController.isPlayable(List.of(CardType.UNCLE_BOB)));
    }

    // PLAYABLE-13
    @Test
    void isPlayableReturnsTrueForTwoTacocats() {
        assertTrue(TurnController.isPlayable(List.of(CardType.TACOCAT, CardType.TACOCAT)));
    }

    // PLAYABLE-14
    @Test
    void isPlayableReturnsTrueForTwoCattermelons() {
        assertTrue(TurnController.isPlayable(List.of(CardType.CATTERMELON, CardType.CATTERMELON)));
    }

    // PLAYABLE-15
    @Test
    void isPlayableReturnsTrueForTwoHairyPotatoCats() {
        assertTrue(TurnController.isPlayable(
                List.of(CardType.HAIRY_POTATO_CAT, CardType.HAIRY_POTATO_CAT)));
    }

    // PLAYABLE-16
    @Test
    void isPlayableReturnsTrueForTwoBeardCats() {
        assertTrue(TurnController.isPlayable(List.of(CardType.BEARD_CAT, CardType.BEARD_CAT)));
    }

    // PLAYABLE-17
    @Test
    void isPlayableReturnsTrueForTwoRainbowRalphingCats() {
        assertTrue(TurnController.isPlayable(
                List.of(CardType.RAINBOW_RALPHING_CAT, CardType.RAINBOW_RALPHING_CAT)));
    }

    // PLAYABLE-18
    @Test
    void isPlayableReturnsFalseForTwoDifferentCats() {
        assertFalse(TurnController.isPlayable(List.of(CardType.TACOCAT, CardType.BEARD_CAT)));
    }

    // PLAYABLE-19
    @Test
    void isPlayableReturnsFalseForCatAndAttack() {
        assertFalse(TurnController.isPlayable(List.of(CardType.TACOCAT, CardType.ATTACK)));
    }

    // PLAYABLE-20
    @Test
    void isPlayableReturnsFalseForTwoSkips() {
        assertFalse(TurnController.isPlayable(List.of(CardType.SKIP, CardType.SKIP)));
    }

    // PLAYABLE-21
    @Test
    void isPlayableReturnsTrueForDrYijiThenUncleBob() {
        assertTrue(TurnController.isPlayable(List.of(CardType.DR_YIJI, CardType.UNCLE_BOB)));
    }

    // PLAYABLE-22
    @Test
    void isPlayableReturnsTrueForUncleBobThenDrYiji() {
        assertTrue(TurnController.isPlayable(List.of(CardType.UNCLE_BOB, CardType.DR_YIJI)));
    }

    // PLAYABLE-23
    @Test
    void isPlayableReturnsFalseForDrYijiAndSkip() {
        assertFalse(TurnController.isPlayable(List.of(CardType.DR_YIJI, CardType.SKIP)));
    }

    // PLAYABLE-24
    @Test
    void isPlayableReturnsFalseForNothingSelected() {
        assertFalse(TurnController.isPlayable(List.of()));
    }

    // PLAYABLE-25
    @Test
    void isPlayableReturnsFalseForThreeTacocats() {
        assertFalse(TurnController.isPlayable(
                List.of(CardType.TACOCAT, CardType.TACOCAT, CardType.TACOCAT)));
    }

    // PLAYABLE-26
    @Test
    void isPlayableReturnsFalseForSkipAndWinPair() {
        assertFalse(TurnController.isPlayable(
                List.of(CardType.SKIP, CardType.DR_YIJI, CardType.UNCLE_BOB)));
    }

    // CTRL-01
    @Test
    void constructorRegistersHandlersThenShowsTextAndFirstTurn() {
        TurnView view = EasyMock.createStrictMock(TurnView.class);
        Game game = EasyMock.createMock(Game.class);
        EasyMock.expect(game.getTurnsOwed()).andStubReturn(0);
        EasyMock.expect(game.getCurrentPlayer()).andReturn(new Player("Ana"));
        view.setOnRevealHand(EasyMock.anyObject());
        view.setOnDraw(EasyMock.anyObject());
        view.setOnReinsert(EasyMock.anyObject());
        view.setOnPlayCard(EasyMock.anyObject());
        view.setOnTargetChosen(EasyMock.anyObject());
        view.setOnStealChosen(EasyMock.anyObject());
        view.setOnPassedToTarget(EasyMock.anyObject());
        view.setOnCardGiven(EasyMock.anyObject());
        view.setOnPassedBack(EasyMock.anyObject());
        view.updateText(ENGLISH);
        view.showTurn("Ana");
        EasyMock.replay(view, game);

        new TurnController(view, game, ENGLISH);

        EasyMock.verify(view, game);
    }

    // CTRL-02
    @Test
    void constructorShowsTextInTheBundleChosenAtSetup() {
        TurnView view = EasyMock.createStrictMock(TurnView.class);
        Game game = EasyMock.createMock(Game.class);
        EasyMock.expect(game.getTurnsOwed()).andStubReturn(0);
        EasyMock.expect(game.getCurrentPlayer()).andReturn(new Player("Ana"));
        view.setOnRevealHand(EasyMock.anyObject());
        view.setOnDraw(EasyMock.anyObject());
        view.setOnReinsert(EasyMock.anyObject());
        view.setOnPlayCard(EasyMock.anyObject());
        view.setOnTargetChosen(EasyMock.anyObject());
        view.setOnStealChosen(EasyMock.anyObject());
        view.setOnPassedToTarget(EasyMock.anyObject());
        view.setOnCardGiven(EasyMock.anyObject());
        view.setOnPassedBack(EasyMock.anyObject());
        view.updateText(CHINESE);
        view.showTurn("Ana");
        EasyMock.replay(view, game);

        new TurnController(view, game, CHINESE);

        EasyMock.verify(view, game);
    }

    // REVEAL-01
    @Test
    void revealHandShowsCurrentPlayersWholeHandInOrder() {
        Player ana = new Player("Ana");
        ana.addToHand(CardType.DEFUSE);
        ana.addToHand(CardType.TACOCAT);
        ana.addToHand(CardType.TACOCAT);
        ana.addToHand(CardType.ATTACK);
        ana.addToHand(CardType.SKIP);
        ana.addToHand(CardType.FAVOR);
        ana.addToHand(CardType.SHUFFLE);
        ana.addToHand(CardType.FLIP);
        Game game = EasyMock.createMock(Game.class);
        EasyMock.expect(game.getTurnsOwed()).andStubReturn(0);
        EasyMock.expect(game.getCurrentPlayer()).andReturn(ana).times(2);
        TurnView view = EasyMock.createStrictMock(TurnView.class);
        Capture<Runnable> revealHandler = EasyMock.newCapture();
        view.setOnRevealHand(EasyMock.capture(revealHandler));
        view.setOnDraw(EasyMock.anyObject());
        view.setOnReinsert(EasyMock.anyObject());
        view.setOnPlayCard(EasyMock.anyObject());
        view.setOnTargetChosen(EasyMock.anyObject());
        view.setOnStealChosen(EasyMock.anyObject());
        view.setOnPassedToTarget(EasyMock.anyObject());
        view.setOnCardGiven(EasyMock.anyObject());
        view.setOnPassedBack(EasyMock.anyObject());
        view.updateText(ENGLISH);
        view.showTurn("Ana");
        view.showHand(List.of(CardType.DEFUSE, CardType.TACOCAT, CardType.TACOCAT,
                CardType.ATTACK, CardType.SKIP, CardType.FAVOR, CardType.SHUFFLE,
                CardType.FLIP));
        EasyMock.replay(view, game);
        new TurnController(view, game, ENGLISH);

        revealHandler.getValue().run();

        EasyMock.verify(view, game);
    }

    // REVEAL-02
    @Test
    void revealHandShowsHandOfWhoeverIsCurrentPlayerNow() {
        Player ana = new Player("Ana");
        ana.addToHand(CardType.SKIP);
        Player ben = new Player("Ben");
        ben.addToHand(CardType.DEFUSE);
        ben.addToHand(CardType.BEARD_CAT);
        Game game = EasyMock.createStrictMock(Game.class);
        EasyMock.expect(game.getTurnsOwed()).andStubReturn(0);
        EasyMock.expect(game.getCurrentPlayer()).andReturn(ana).andReturn(ben);
        TurnView view = EasyMock.createStrictMock(TurnView.class);
        Capture<Runnable> revealHandler = EasyMock.newCapture();
        view.setOnRevealHand(EasyMock.capture(revealHandler));
        view.setOnDraw(EasyMock.anyObject());
        view.setOnReinsert(EasyMock.anyObject());
        view.setOnPlayCard(EasyMock.anyObject());
        view.setOnTargetChosen(EasyMock.anyObject());
        view.setOnStealChosen(EasyMock.anyObject());
        view.setOnPassedToTarget(EasyMock.anyObject());
        view.setOnCardGiven(EasyMock.anyObject());
        view.setOnPassedBack(EasyMock.anyObject());
        view.updateText(ENGLISH);
        view.showTurn("Ana");
        view.showHand(List.of(CardType.DEFUSE, CardType.BEARD_CAT));
        EasyMock.replay(view, game);
        new TurnController(view, game, ENGLISH);

        revealHandler.getValue().run();

        EasyMock.verify(view, game);
    }

    // DRAW-01
    @Test
    void drawThatAddsOneCardStartsNextPlayersTurn() {
        Player ana = new Player("Ana");
        Player ben = new Player("Ben");
        Game game = EasyMock.createMock(Game.class);
        EasyMock.expect(game.getTurnsOwed()).andStubReturn(0);
        EasyMock.expect(game.getCurrentPlayer()).andReturn(ana).times(2).andReturn(ben);
        EasyMock.expect(game.drawCard()).andReturn(DrawResult.CARD_ADDED);
        TurnView view = EasyMock.createStrictMock(TurnView.class);
        view.setOnRevealHand(EasyMock.anyObject());
        Capture<Runnable> drawHandler = EasyMock.newCapture();
        view.setOnDraw(EasyMock.capture(drawHandler));
        view.setOnReinsert(EasyMock.anyObject());
        view.setOnPlayCard(EasyMock.anyObject());
        view.setOnTargetChosen(EasyMock.anyObject());
        view.setOnStealChosen(EasyMock.anyObject());
        view.setOnPassedToTarget(EasyMock.anyObject());
        view.setOnCardGiven(EasyMock.anyObject());
        view.setOnPassedBack(EasyMock.anyObject());
        view.updateText(ENGLISH);
        view.showTurn("Ana");
        view.clearError();
        view.showTurn("Ben");
        EasyMock.replay(view, game);
        new TurnController(view, game, ENGLISH);

        drawHandler.getValue().run();

        EasyMock.verify(view, game);
    }

    // DRAW-02
    @Test
    void drawThatNeedsDefuseShowsReinsertPrompt() {
        Game game = EasyMock.createMock(Game.class);
        EasyMock.expect(game.getTurnsOwed()).andStubReturn(0);
        EasyMock.expect(game.getCurrentPlayer()).andReturn(new Player("Ana")).times(2);
        EasyMock.expect(game.drawCard()).andReturn(DrawResult.DEFUSE_NEEDED);
        EasyMock.expect(game.getDrawPileSize()).andReturn(20);
        TurnView view = EasyMock.createStrictMock(TurnView.class);
        view.setOnRevealHand(EasyMock.anyObject());
        Capture<Runnable> drawHandler = EasyMock.newCapture();
        view.setOnDraw(EasyMock.capture(drawHandler));
        view.setOnReinsert(EasyMock.anyObject());
        view.setOnPlayCard(EasyMock.anyObject());
        view.setOnTargetChosen(EasyMock.anyObject());
        view.setOnStealChosen(EasyMock.anyObject());
        view.setOnPassedToTarget(EasyMock.anyObject());
        view.setOnCardGiven(EasyMock.anyObject());
        view.setOnPassedBack(EasyMock.anyObject());
        view.updateText(ENGLISH);
        view.showTurn("Ana");
        view.clearError();
        view.showReinsertPrompt(20);
        EasyMock.replay(view, game);
        new TurnController(view, game, ENGLISH);

        drawHandler.getValue().run();

        EasyMock.verify(view, game);
    }

    // DRAW-03
    @Test
    void drawThatEliminatesPlayerShowsEliminationThenNextTurn() {
        Player ana = new Player("Ana");
        Player ben = new Player("Ben");
        Game game = EasyMock.createStrictMock(Game.class);
        EasyMock.expect(game.getTurnsOwed()).andStubReturn(0);
        EasyMock.expect(game.getCurrentPlayer()).andReturn(ana).times(2);
        EasyMock.expect(game.drawCard()).andReturn(DrawResult.PLAYER_ELIMINATED);
        EasyMock.expect(game.isGameOver()).andReturn(false);
        EasyMock.expect(game.getCurrentPlayer()).andReturn(ben);
        TurnView view = EasyMock.createStrictMock(TurnView.class);
        view.setOnRevealHand(EasyMock.anyObject());
        Capture<Runnable> drawHandler = EasyMock.newCapture();
        view.setOnDraw(EasyMock.capture(drawHandler));
        view.setOnReinsert(EasyMock.anyObject());
        view.setOnPlayCard(EasyMock.anyObject());
        view.setOnTargetChosen(EasyMock.anyObject());
        view.setOnStealChosen(EasyMock.anyObject());
        view.setOnPassedToTarget(EasyMock.anyObject());
        view.setOnCardGiven(EasyMock.anyObject());
        view.setOnPassedBack(EasyMock.anyObject());
        view.updateText(ENGLISH);
        view.showTurn("Ana");
        view.clearError();
        view.showEliminated("Ana");
        view.showTurn("Ben");
        EasyMock.replay(view, game);
        new TurnController(view, game, ENGLISH);

        drawHandler.getValue().run();

        EasyMock.verify(view, game);
    }

    // DRAW-04
    @Test
    void drawThatEliminatesSecondToLastPlayerShowsWinner() {
        Player ana = new Player("Ana");
        Player ben = new Player("Ben");
        Game game = EasyMock.createStrictMock(Game.class);
        EasyMock.expect(game.getTurnsOwed()).andStubReturn(0);
        EasyMock.expect(game.getCurrentPlayer()).andReturn(ana).times(2);
        EasyMock.expect(game.drawCard()).andReturn(DrawResult.PLAYER_ELIMINATED);
        EasyMock.expect(game.isGameOver()).andReturn(true);
        EasyMock.expect(game.getWinner()).andReturn(ben);
        TurnView view = EasyMock.createStrictMock(TurnView.class);
        view.setOnRevealHand(EasyMock.anyObject());
        Capture<Runnable> drawHandler = EasyMock.newCapture();
        view.setOnDraw(EasyMock.capture(drawHandler));
        view.setOnReinsert(EasyMock.anyObject());
        view.setOnPlayCard(EasyMock.anyObject());
        view.setOnTargetChosen(EasyMock.anyObject());
        view.setOnStealChosen(EasyMock.anyObject());
        view.setOnPassedToTarget(EasyMock.anyObject());
        view.setOnCardGiven(EasyMock.anyObject());
        view.setOnPassedBack(EasyMock.anyObject());
        view.updateText(ENGLISH);
        view.showTurn("Ana");
        view.clearError();
        view.showEliminated("Ana");
        view.showWinner("Ben");
        EasyMock.replay(view, game);
        new TurnController(view, game, ENGLISH);

        drawHandler.getValue().run();

        EasyMock.verify(view, game);
    }

    // REINSERT-01
    @Test
    void reinsertAtTopReinsertsKittenThenStartsNextTurn() {
        Player ana = new Player("Ana");
        Game game = EasyMock.createStrictMock(Game.class);
        EasyMock.expect(game.getTurnsOwed()).andStubReturn(0);
        EasyMock.expect(game.getCurrentPlayer()).andReturn(ana);
        EasyMock.expect(game.getDrawPileSize()).andReturn(20);
        game.reinsertExplodingKitten(0);
        Player ben = new Player("Ben");
        EasyMock.expect(game.getCurrentPlayer()).andReturn(ben);
        TurnView view = EasyMock.createStrictMock(TurnView.class);
        view.setOnRevealHand(EasyMock.anyObject());
        view.setOnDraw(EasyMock.anyObject());
        Capture<Runnable> reinsertHandler = EasyMock.newCapture();
        view.setOnReinsert(EasyMock.capture(reinsertHandler));
        view.setOnPlayCard(EasyMock.anyObject());
        view.setOnTargetChosen(EasyMock.anyObject());
        view.setOnStealChosen(EasyMock.anyObject());
        view.setOnPassedToTarget(EasyMock.anyObject());
        view.setOnCardGiven(EasyMock.anyObject());
        view.setOnPassedBack(EasyMock.anyObject());
        view.updateText(ENGLISH);
        view.showTurn("Ana");
        EasyMock.expect(view.getEnteredPosition()).andReturn("0");
        view.clearError();
        view.showTurn("Ben");
        EasyMock.replay(view, game);
        new TurnController(view, game, ENGLISH);

        reinsertHandler.getValue().run();

        EasyMock.verify(view, game);
    }

    // REINSERT-02
    @Test
    void reinsertAtBottomReinsertsKittenAtDrawPileSize() {
        Player ana = new Player("Ana");
        Game game = EasyMock.createStrictMock(Game.class);
        EasyMock.expect(game.getTurnsOwed()).andStubReturn(0);
        EasyMock.expect(game.getCurrentPlayer()).andReturn(ana);
        EasyMock.expect(game.getDrawPileSize()).andReturn(20);
        game.reinsertExplodingKitten(20);
        Player ben = new Player("Ben");
        EasyMock.expect(game.getCurrentPlayer()).andReturn(ben);
        TurnView view = EasyMock.createStrictMock(TurnView.class);
        view.setOnRevealHand(EasyMock.anyObject());
        view.setOnDraw(EasyMock.anyObject());
        Capture<Runnable> reinsertHandler = EasyMock.newCapture();
        view.setOnReinsert(EasyMock.capture(reinsertHandler));
        view.setOnPlayCard(EasyMock.anyObject());
        view.setOnTargetChosen(EasyMock.anyObject());
        view.setOnStealChosen(EasyMock.anyObject());
        view.setOnPassedToTarget(EasyMock.anyObject());
        view.setOnCardGiven(EasyMock.anyObject());
        view.setOnPassedBack(EasyMock.anyObject());
        view.updateText(ENGLISH);
        view.showTurn("Ana");
        EasyMock.expect(view.getEnteredPosition()).andReturn("20");
        view.clearError();
        view.showTurn("Ben");
        EasyMock.replay(view, game);
        new TurnController(view, game, ENGLISH);

        reinsertHandler.getValue().run();

        EasyMock.verify(view, game);
    }

    // REINSERT-03
    @Test
    void reinsertAtInvalidPositionShowsErrorAndPromptsAgain() {
        Game game = EasyMock.createStrictMock(Game.class);
        EasyMock.expect(game.getTurnsOwed()).andStubReturn(0);
        EasyMock.expect(game.getCurrentPlayer()).andReturn(new Player("Ana"));
        EasyMock.expect(game.getDrawPileSize()).andReturn(20);
        TurnView view = EasyMock.createStrictMock(TurnView.class);
        view.setOnRevealHand(EasyMock.anyObject());
        view.setOnDraw(EasyMock.anyObject());
        Capture<Runnable> reinsertHandler = EasyMock.newCapture();
        view.setOnReinsert(EasyMock.capture(reinsertHandler));
        view.setOnPlayCard(EasyMock.anyObject());
        view.setOnTargetChosen(EasyMock.anyObject());
        view.setOnStealChosen(EasyMock.anyObject());
        view.setOnPassedToTarget(EasyMock.anyObject());
        view.setOnCardGiven(EasyMock.anyObject());
        view.setOnPassedBack(EasyMock.anyObject());
        view.updateText(ENGLISH);
        view.showTurn("Ana");
        EasyMock.expect(view.getEnteredPosition()).andReturn("21");
        view.clearError();
        view.showError(ENGLISH.getString("turn.position.invalid"));
        view.showReinsertPrompt(20);
        EasyMock.replay(view, game);
        new TurnController(view, game, ENGLISH);

        reinsertHandler.getValue().run();

        EasyMock.verify(view, game);
    }

    // REINSERT-04
    @Test
    void reinsertAtInvalidPositionShowsErrorInChosenLanguage() {
        Game game = EasyMock.createMock(Game.class);
        EasyMock.expect(game.getTurnsOwed()).andStubReturn(0);
        EasyMock.expect(game.getCurrentPlayer()).andReturn(new Player("Ana"));
        EasyMock.expect(game.getDrawPileSize()).andReturn(20);
        TurnView view = EasyMock.createMock(TurnView.class);
        view.setOnRevealHand(EasyMock.anyObject());
        view.setOnDraw(EasyMock.anyObject());
        Capture<Runnable> reinsertHandler = EasyMock.newCapture();
        view.setOnReinsert(EasyMock.capture(reinsertHandler));
        view.setOnPlayCard(EasyMock.anyObject());
        view.setOnTargetChosen(EasyMock.anyObject());
        view.setOnStealChosen(EasyMock.anyObject());
        view.setOnPassedToTarget(EasyMock.anyObject());
        view.setOnCardGiven(EasyMock.anyObject());
        view.setOnPassedBack(EasyMock.anyObject());
        view.updateText(CHINESE);
        view.showTurn("Ana");
        EasyMock.expect(view.getEnteredPosition()).andReturn("21");
        view.clearError();
        view.showError(CHINESE.getString("turn.position.invalid"));
        view.showReinsertPrompt(20);
        EasyMock.replay(view, game);
        new TurnController(view, game, CHINESE);

        reinsertHandler.getValue().run();

        EasyMock.verify(view, game);
    }

    // REINSERT-05
    @Test
    void reinsertAfterInvalidAttemptClearsErrorAndReinserts() {
        Player ana = new Player("Ana");
        Game game = EasyMock.createStrictMock(Game.class);
        EasyMock.expect(game.getTurnsOwed()).andStubReturn(0);
        EasyMock.expect(game.getCurrentPlayer()).andReturn(ana);
        EasyMock.expect(game.getDrawPileSize()).andReturn(20);
        EasyMock.expect(game.getDrawPileSize()).andReturn(20);
        game.reinsertExplodingKitten(5);
        Player ben = new Player("Ben");
        EasyMock.expect(game.getCurrentPlayer()).andReturn(ben);
        TurnView view = EasyMock.createStrictMock(TurnView.class);
        view.setOnRevealHand(EasyMock.anyObject());
        view.setOnDraw(EasyMock.anyObject());
        Capture<Runnable> reinsertHandler = EasyMock.newCapture();
        view.setOnReinsert(EasyMock.capture(reinsertHandler));
        view.setOnPlayCard(EasyMock.anyObject());
        view.setOnTargetChosen(EasyMock.anyObject());
        view.setOnStealChosen(EasyMock.anyObject());
        view.setOnPassedToTarget(EasyMock.anyObject());
        view.setOnCardGiven(EasyMock.anyObject());
        view.setOnPassedBack(EasyMock.anyObject());
        view.updateText(ENGLISH);
        view.showTurn("Ana");
        EasyMock.expect(view.getEnteredPosition()).andReturn("21");
        view.clearError();
        view.showError(ENGLISH.getString("turn.position.invalid"));
        view.showReinsertPrompt(20);
        EasyMock.expect(view.getEnteredPosition()).andReturn("5");
        view.clearError();
        view.showTurn("Ben");
        EasyMock.replay(view, game);
        new TurnController(view, game, ENGLISH);

        reinsertHandler.getValue().run();
        reinsertHandler.getValue().run();

        EasyMock.verify(view, game);
    }

    // PLAY-01
    @Test
    void playUnplayableSelectionShowsError() {
        Game game = EasyMock.createStrictMock(Game.class);
        EasyMock.expect(game.getTurnsOwed()).andStubReturn(0);
        EasyMock.expect(game.getCurrentPlayer()).andReturn(new Player("Ana"));
        TurnView view = EasyMock.createStrictMock(TurnView.class);
        view.setOnRevealHand(EasyMock.anyObject());
        view.setOnDraw(EasyMock.anyObject());
        view.setOnReinsert(EasyMock.anyObject());
        Capture<Runnable> playHandler = EasyMock.newCapture();
        view.setOnPlayCard(EasyMock.capture(playHandler));
        view.setOnTargetChosen(EasyMock.anyObject());
        view.setOnStealChosen(EasyMock.anyObject());
        view.setOnPassedToTarget(EasyMock.anyObject());
        view.setOnCardGiven(EasyMock.anyObject());
        view.setOnPassedBack(EasyMock.anyObject());
        view.updateText(ENGLISH);
        view.showTurn("Ana");
        EasyMock.expect(view.getSelectedCards()).andReturn(List.of(CardType.DEFUSE));
        view.clearError();
        view.showError(ENGLISH.getString("turn.play.invalid"));
        EasyMock.replay(view, game);
        new TurnController(view, game, ENGLISH);

        playHandler.getValue().run();

        EasyMock.verify(view, game);
    }

    // PLAY-02
    @Test
    void playUnplayableSelectionShowsErrorInChosenLanguage() {
        Game game = EasyMock.createMock(Game.class);
        EasyMock.expect(game.getTurnsOwed()).andStubReturn(0);
        EasyMock.expect(game.getCurrentPlayer()).andReturn(new Player("Ana"));
        TurnView view = EasyMock.createMock(TurnView.class);
        view.setOnRevealHand(EasyMock.anyObject());
        view.setOnDraw(EasyMock.anyObject());
        view.setOnReinsert(EasyMock.anyObject());
        Capture<Runnable> playHandler = EasyMock.newCapture();
        view.setOnPlayCard(EasyMock.capture(playHandler));
        view.setOnTargetChosen(EasyMock.anyObject());
        view.setOnStealChosen(EasyMock.anyObject());
        view.setOnPassedToTarget(EasyMock.anyObject());
        view.setOnCardGiven(EasyMock.anyObject());
        view.setOnPassedBack(EasyMock.anyObject());
        view.updateText(CHINESE);
        view.showTurn("Ana");
        EasyMock.expect(view.getSelectedCards()).andReturn(List.of(CardType.DEFUSE));
        view.clearError();
        view.showError(CHINESE.getString("turn.play.invalid"));
        EasyMock.replay(view, game);
        new TurnController(view, game, CHINESE);

        playHandler.getValue().run();

        EasyMock.verify(view, game);
    }

    // PLAY-03
    @Test
    void playShuffleShufflesThenShowsUpdatedHand() {
        Player ana = new Player("Ana");
        ana.addToHand(CardType.DEFUSE);
        ana.addToHand(CardType.TACOCAT);
        Game game = EasyMock.createStrictMock(Game.class);
        EasyMock.expect(game.getTurnsOwed()).andStubReturn(0);
        EasyMock.expect(game.getCurrentPlayer()).andReturn(ana);
        game.playShuffle();
        EasyMock.expect(game.getCurrentPlayer()).andReturn(ana);
        TurnView view = EasyMock.createStrictMock(TurnView.class);
        view.setOnRevealHand(EasyMock.anyObject());
        view.setOnDraw(EasyMock.anyObject());
        view.setOnReinsert(EasyMock.anyObject());
        Capture<Runnable> playHandler = EasyMock.newCapture();
        view.setOnPlayCard(EasyMock.capture(playHandler));
        view.setOnTargetChosen(EasyMock.anyObject());
        view.setOnStealChosen(EasyMock.anyObject());
        view.setOnPassedToTarget(EasyMock.anyObject());
        view.setOnCardGiven(EasyMock.anyObject());
        view.setOnPassedBack(EasyMock.anyObject());
        view.updateText(ENGLISH);
        view.showTurn("Ana");
        EasyMock.expect(view.getSelectedCards()).andReturn(List.of(CardType.SHUFFLE));
        view.clearError();
        view.showHand(List.of(CardType.DEFUSE, CardType.TACOCAT));
        EasyMock.replay(view, game);
        new TurnController(view, game, ENGLISH);

        playHandler.getValue().run();

        EasyMock.verify(view, game);
    }

    // PLAY-04
    @Test
    void playWinPairShowsWinner() {
        Player ana = new Player("Ana");
        Game game = EasyMock.createStrictMock(Game.class);
        EasyMock.expect(game.getTurnsOwed()).andStubReturn(0);
        EasyMock.expect(game.getCurrentPlayer()).andReturn(ana);
        game.playWinPair();
        EasyMock.expect(game.getWinner()).andReturn(ana);
        TurnView view = EasyMock.createStrictMock(TurnView.class);
        view.setOnRevealHand(EasyMock.anyObject());
        view.setOnDraw(EasyMock.anyObject());
        view.setOnReinsert(EasyMock.anyObject());
        Capture<Runnable> playHandler = EasyMock.newCapture();
        view.setOnPlayCard(EasyMock.capture(playHandler));
        view.setOnTargetChosen(EasyMock.anyObject());
        view.setOnStealChosen(EasyMock.anyObject());
        view.setOnPassedToTarget(EasyMock.anyObject());
        view.setOnCardGiven(EasyMock.anyObject());
        view.setOnPassedBack(EasyMock.anyObject());
        view.updateText(ENGLISH);
        view.showTurn("Ana");
        EasyMock.expect(view.getSelectedCards())
                .andReturn(List.of(CardType.DR_YIJI, CardType.UNCLE_BOB));
        view.clearError();
        view.showWinner("Ana");
        EasyMock.replay(view, game);
        new TurnController(view, game, ENGLISH);

        playHandler.getValue().run();

        EasyMock.verify(view, game);
    }

    // PLAY-05
    @Test
    void playSkipStartsNextPlayersTurn() {
        Game game = EasyMock.createStrictMock(Game.class);
        EasyMock.expect(game.getTurnsOwed()).andStubReturn(0);
        EasyMock.expect(game.getCurrentPlayer()).andReturn(new Player("Ana"));
        game.playSkip();
        EasyMock.expect(game.getCurrentPlayer()).andReturn(new Player("Ben"));
        TurnView view = EasyMock.createStrictMock(TurnView.class);
        view.setOnRevealHand(EasyMock.anyObject());
        view.setOnDraw(EasyMock.anyObject());
        view.setOnReinsert(EasyMock.anyObject());
        Capture<Runnable> playHandler = EasyMock.newCapture();
        view.setOnPlayCard(EasyMock.capture(playHandler));
        view.setOnTargetChosen(EasyMock.anyObject());
        view.setOnStealChosen(EasyMock.anyObject());
        view.setOnPassedToTarget(EasyMock.anyObject());
        view.setOnCardGiven(EasyMock.anyObject());
        view.setOnPassedBack(EasyMock.anyObject());
        view.updateText(ENGLISH);
        view.showTurn("Ana");
        EasyMock.expect(view.getSelectedCards()).andReturn(List.of(CardType.SKIP));
        view.clearError();
        view.showTurn("Ben");
        EasyMock.replay(view, game);
        new TurnController(view, game, ENGLISH);

        playHandler.getValue().run();

        EasyMock.verify(view, game);
    }

    // PLAY-06
    @Test
    void playAttackStartsNextPlayersTurn() {
        Game game = EasyMock.createStrictMock(Game.class);
        EasyMock.expect(game.getTurnsOwed()).andStubReturn(0);
        EasyMock.expect(game.getCurrentPlayer()).andReturn(new Player("Ana"));
        game.playAttack();
        EasyMock.expect(game.getCurrentPlayer()).andReturn(new Player("Ben"));
        TurnView view = EasyMock.createStrictMock(TurnView.class);
        view.setOnRevealHand(EasyMock.anyObject());
        view.setOnDraw(EasyMock.anyObject());
        view.setOnReinsert(EasyMock.anyObject());
        Capture<Runnable> playHandler = EasyMock.newCapture();
        view.setOnPlayCard(EasyMock.capture(playHandler));
        view.setOnTargetChosen(EasyMock.anyObject());
        view.setOnStealChosen(EasyMock.anyObject());
        view.setOnPassedToTarget(EasyMock.anyObject());
        view.setOnCardGiven(EasyMock.anyObject());
        view.setOnPassedBack(EasyMock.anyObject());
        view.updateText(ENGLISH);
        view.showTurn("Ana");
        EasyMock.expect(view.getSelectedCards()).andReturn(List.of(CardType.ATTACK));
        view.clearError();
        view.showTurn("Ben");
        EasyMock.replay(view, game);
        new TurnController(view, game, ENGLISH);

        playHandler.getValue().run();

        EasyMock.verify(view, game);
    }

    // PLAY-07
    @Test
    void playConcealThenShowsUpdatedHand() {
        Player ana = new Player("Ana");
        ana.addToHand(CardType.DEFUSE);
        Game game = EasyMock.createStrictMock(Game.class);
        EasyMock.expect(game.getTurnsOwed()).andStubReturn(0);
        EasyMock.expect(game.getCurrentPlayer()).andReturn(ana);
        game.playConceal();
        EasyMock.expect(game.getCurrentPlayer()).andReturn(ana);
        TurnView view = EasyMock.createStrictMock(TurnView.class);
        view.setOnRevealHand(EasyMock.anyObject());
        view.setOnDraw(EasyMock.anyObject());
        view.setOnReinsert(EasyMock.anyObject());
        Capture<Runnable> playHandler = EasyMock.newCapture();
        view.setOnPlayCard(EasyMock.capture(playHandler));
        view.setOnTargetChosen(EasyMock.anyObject());
        view.setOnStealChosen(EasyMock.anyObject());
        view.setOnPassedToTarget(EasyMock.anyObject());
        view.setOnCardGiven(EasyMock.anyObject());
        view.setOnPassedBack(EasyMock.anyObject());
        view.updateText(ENGLISH);
        view.showTurn("Ana");
        EasyMock.expect(view.getSelectedCards()).andReturn(List.of(CardType.CONCEAL));
        view.clearError();
        view.showHand(List.of(CardType.DEFUSE));
        EasyMock.replay(view, game);
        new TurnController(view, game, ENGLISH);

        playHandler.getValue().run();

        EasyMock.verify(view, game);
    }

    // PLAY-08
    @Test
    void playFlipThenShowsUpdatedHand() {
        Player ana = new Player("Ana");
        ana.addToHand(CardType.DEFUSE);
        Game game = EasyMock.createStrictMock(Game.class);
        EasyMock.expect(game.getTurnsOwed()).andStubReturn(0);
        EasyMock.expect(game.getCurrentPlayer()).andReturn(ana);
        game.playFlip();
        EasyMock.expect(game.getCurrentPlayer()).andReturn(ana);
        TurnView view = EasyMock.createStrictMock(TurnView.class);
        view.setOnRevealHand(EasyMock.anyObject());
        view.setOnDraw(EasyMock.anyObject());
        view.setOnReinsert(EasyMock.anyObject());
        Capture<Runnable> playHandler = EasyMock.newCapture();
        view.setOnPlayCard(EasyMock.capture(playHandler));
        view.setOnTargetChosen(EasyMock.anyObject());
        view.setOnStealChosen(EasyMock.anyObject());
        view.setOnPassedToTarget(EasyMock.anyObject());
        view.setOnCardGiven(EasyMock.anyObject());
        view.setOnPassedBack(EasyMock.anyObject());
        view.updateText(ENGLISH);
        view.showTurn("Ana");
        EasyMock.expect(view.getSelectedCards()).andReturn(List.of(CardType.FLIP));
        view.clearError();
        view.showHand(List.of(CardType.DEFUSE));
        EasyMock.replay(view, game);
        new TurnController(view, game, ENGLISH);

        playHandler.getValue().run();

        EasyMock.verify(view, game);
    }

    // PLAY-09
    @Test
    void playSeeTheFutureShowsUpdatedHandThenTopCards() {
        Player ana = new Player("Ana");
        ana.addToHand(CardType.DEFUSE);
        Game game = EasyMock.createStrictMock(Game.class);
        EasyMock.expect(game.getTurnsOwed()).andStubReturn(0);
        EasyMock.expect(game.getCurrentPlayer()).andReturn(ana);
        EasyMock.expect(game.playSeeTheFuture())
                .andReturn(List.of(CardType.ATTACK, CardType.SKIP, CardType.DEFUSE));
        EasyMock.expect(game.getCurrentPlayer()).andReturn(ana);
        TurnView view = EasyMock.createStrictMock(TurnView.class);
        view.setOnRevealHand(EasyMock.anyObject());
        view.setOnDraw(EasyMock.anyObject());
        view.setOnReinsert(EasyMock.anyObject());
        Capture<Runnable> playHandler = EasyMock.newCapture();
        view.setOnPlayCard(EasyMock.capture(playHandler));
        view.setOnTargetChosen(EasyMock.anyObject());
        view.setOnStealChosen(EasyMock.anyObject());
        view.setOnPassedToTarget(EasyMock.anyObject());
        view.setOnCardGiven(EasyMock.anyObject());
        view.setOnPassedBack(EasyMock.anyObject());
        view.updateText(ENGLISH);
        view.showTurn("Ana");
        EasyMock.expect(view.getSelectedCards()).andReturn(List.of(CardType.SEE_THE_FUTURE));
        view.clearError();
        view.showHand(List.of(CardType.DEFUSE));
        view.showFuture(List.of(CardType.ATTACK, CardType.SKIP, CardType.DEFUSE));
        EasyMock.replay(view, game);
        new TurnController(view, game, ENGLISH);

        playHandler.getValue().run();

        EasyMock.verify(view, game);
    }

    // PLAY-10
    @Test
    void playDumpsterDiveThatTookDefuseShowsUpdatedHandThenDefuse() {
        Player ana = new Player("Ana");
        ana.addToHand(CardType.DEFUSE);
        Game game = EasyMock.createStrictMock(Game.class);
        EasyMock.expect(game.getTurnsOwed()).andStubReturn(0);
        EasyMock.expect(game.getCurrentPlayer()).andReturn(ana);
        EasyMock.expect(game.playDumpsterDive()).andReturn(true);
        EasyMock.expect(game.getCurrentPlayer()).andReturn(ana);
        TurnView view = EasyMock.createStrictMock(TurnView.class);
        view.setOnRevealHand(EasyMock.anyObject());
        view.setOnDraw(EasyMock.anyObject());
        view.setOnReinsert(EasyMock.anyObject());
        Capture<Runnable> playHandler = EasyMock.newCapture();
        view.setOnPlayCard(EasyMock.capture(playHandler));
        view.setOnTargetChosen(EasyMock.anyObject());
        view.setOnStealChosen(EasyMock.anyObject());
        view.setOnPassedToTarget(EasyMock.anyObject());
        view.setOnCardGiven(EasyMock.anyObject());
        view.setOnPassedBack(EasyMock.anyObject());
        view.updateText(ENGLISH);
        view.showTurn("Ana");
        EasyMock.expect(view.getSelectedCards()).andReturn(List.of(CardType.DUMPSTER_DIVE));
        view.clearError();
        view.showHand(List.of(CardType.DEFUSE));
        view.showReceivedCard(CardType.DEFUSE);
        EasyMock.replay(view, game);
        new TurnController(view, game, ENGLISH);

        playHandler.getValue().run();

        EasyMock.verify(view, game);
    }

    // PLAY-11
    @Test
    void playDumpsterDiveWithoutDefuseShowsOnlyUpdatedHand() {
        Player ana = new Player("Ana");
        ana.addToHand(CardType.TACOCAT);
        Game game = EasyMock.createStrictMock(Game.class);
        EasyMock.expect(game.getTurnsOwed()).andStubReturn(0);
        EasyMock.expect(game.getCurrentPlayer()).andReturn(ana);
        EasyMock.expect(game.playDumpsterDive()).andReturn(false);
        EasyMock.expect(game.getCurrentPlayer()).andReturn(ana);
        TurnView view = EasyMock.createStrictMock(TurnView.class);
        view.setOnRevealHand(EasyMock.anyObject());
        view.setOnDraw(EasyMock.anyObject());
        view.setOnReinsert(EasyMock.anyObject());
        Capture<Runnable> playHandler = EasyMock.newCapture();
        view.setOnPlayCard(EasyMock.capture(playHandler));
        view.setOnTargetChosen(EasyMock.anyObject());
        view.setOnStealChosen(EasyMock.anyObject());
        view.setOnPassedToTarget(EasyMock.anyObject());
        view.setOnCardGiven(EasyMock.anyObject());
        view.setOnPassedBack(EasyMock.anyObject());
        view.updateText(ENGLISH);
        view.showTurn("Ana");
        EasyMock.expect(view.getSelectedCards()).andReturn(List.of(CardType.DUMPSTER_DIVE));
        view.clearError();
        view.showHand(List.of(CardType.TACOCAT));
        EasyMock.replay(view, game);
        new TurnController(view, game, ENGLISH);

        playHandler.getValue().run();

        EasyMock.verify(view, game);
    }

    // TARGET-01
    @Test
    void playCatPairPromptsForOtherPlayersWithCards() {
        Player ana = new Player("Ana");
        ana.addToHand(CardType.TACOCAT);
        ana.addToHand(CardType.TACOCAT);
        Player ben = new Player("Ben");
        ben.addToHand(CardType.SKIP);
        Player cy = new Player("Cy");
        cy.addToHand(CardType.ATTACK);
        Game game = EasyMock.createStrictMock(Game.class);
        EasyMock.expect(game.getTurnsOwed()).andStubReturn(0);
        EasyMock.expect(game.getCurrentPlayer()).andReturn(ana);
        EasyMock.expect(game.getCurrentPlayer()).andReturn(ana);
        EasyMock.expect(game.getRemainingPlayers()).andReturn(List.of(ana, ben, cy));
        TurnView view = EasyMock.createStrictMock(TurnView.class);
        view.setOnRevealHand(EasyMock.anyObject());
        view.setOnDraw(EasyMock.anyObject());
        view.setOnReinsert(EasyMock.anyObject());
        Capture<Runnable> playHandler = EasyMock.newCapture();
        view.setOnPlayCard(EasyMock.capture(playHandler));
        view.setOnTargetChosen(EasyMock.anyObject());
        view.setOnStealChosen(EasyMock.anyObject());
        view.setOnPassedToTarget(EasyMock.anyObject());
        view.setOnCardGiven(EasyMock.anyObject());
        view.setOnPassedBack(EasyMock.anyObject());
        view.updateText(ENGLISH);
        view.showTurn("Ana");
        EasyMock.expect(view.getSelectedCards())
                .andReturn(List.of(CardType.TACOCAT, CardType.TACOCAT));
        view.clearError();
        view.showTargetPrompt(List.of("Ben", "Cy"));
        EasyMock.replay(view, game);
        new TurnController(view, game, ENGLISH);

        playHandler.getValue().run();

        EasyMock.verify(view, game);
    }

    // TARGET-02
    @Test
    void playCatPairDoesNotPromptForPlayerWithNoCards() {
        Player ana = new Player("Ana");
        ana.addToHand(CardType.TACOCAT);
        ana.addToHand(CardType.TACOCAT);
        Player cy = new Player("Cy");
        cy.addToHand(CardType.ATTACK);
        Game game = EasyMock.createStrictMock(Game.class);
        EasyMock.expect(game.getTurnsOwed()).andStubReturn(0);
        EasyMock.expect(game.getCurrentPlayer()).andReturn(ana);
        EasyMock.expect(game.getCurrentPlayer()).andReturn(ana);
        Player ben = new Player("Ben");
        EasyMock.expect(game.getRemainingPlayers()).andReturn(List.of(ana, ben, cy));
        TurnView view = EasyMock.createStrictMock(TurnView.class);
        view.setOnRevealHand(EasyMock.anyObject());
        view.setOnDraw(EasyMock.anyObject());
        view.setOnReinsert(EasyMock.anyObject());
        Capture<Runnable> playHandler = EasyMock.newCapture();
        view.setOnPlayCard(EasyMock.capture(playHandler));
        view.setOnTargetChosen(EasyMock.anyObject());
        view.setOnStealChosen(EasyMock.anyObject());
        view.setOnPassedToTarget(EasyMock.anyObject());
        view.setOnCardGiven(EasyMock.anyObject());
        view.setOnPassedBack(EasyMock.anyObject());
        view.updateText(ENGLISH);
        view.showTurn("Ana");
        EasyMock.expect(view.getSelectedCards())
                .andReturn(List.of(CardType.TACOCAT, CardType.TACOCAT));
        view.clearError();
        view.showTargetPrompt(List.of("Cy"));
        EasyMock.replay(view, game);
        new TurnController(view, game, ENGLISH);

        playHandler.getValue().run();

        EasyMock.verify(view, game);
    }

    // TARGET-03
    @Test
    void playCatPairWithNoTargetShowsError() {
        Player ana = new Player("Ana");
        ana.addToHand(CardType.TACOCAT);
        ana.addToHand(CardType.TACOCAT);
        Game game = EasyMock.createStrictMock(Game.class);
        EasyMock.expect(game.getTurnsOwed()).andStubReturn(0);
        EasyMock.expect(game.getCurrentPlayer()).andReturn(ana);
        EasyMock.expect(game.getCurrentPlayer()).andReturn(ana);
        EasyMock.expect(game.getRemainingPlayers())
                .andReturn(List.of(ana, new Player("Ben"), new Player("Cy")));
        TurnView view = EasyMock.createStrictMock(TurnView.class);
        view.setOnRevealHand(EasyMock.anyObject());
        view.setOnDraw(EasyMock.anyObject());
        view.setOnReinsert(EasyMock.anyObject());
        Capture<Runnable> playHandler = EasyMock.newCapture();
        view.setOnPlayCard(EasyMock.capture(playHandler));
        view.setOnTargetChosen(EasyMock.anyObject());
        view.setOnStealChosen(EasyMock.anyObject());
        view.setOnPassedToTarget(EasyMock.anyObject());
        view.setOnCardGiven(EasyMock.anyObject());
        view.setOnPassedBack(EasyMock.anyObject());
        view.updateText(ENGLISH);
        view.showTurn("Ana");
        EasyMock.expect(view.getSelectedCards())
                .andReturn(List.of(CardType.TACOCAT, CardType.TACOCAT));
        view.clearError();
        view.showError(ENGLISH.getString("turn.target.none"));
        EasyMock.replay(view, game);
        new TurnController(view, game, ENGLISH);

        playHandler.getValue().run();

        EasyMock.verify(view, game);
    }

    // TARGET-04
    @Test
    void playCatPairWithNoTargetShowsErrorInChosenLanguage() {
        Player ana = new Player("Ana");
        ana.addToHand(CardType.TACOCAT);
        ana.addToHand(CardType.TACOCAT);
        Game game = EasyMock.createMock(Game.class);
        EasyMock.expect(game.getTurnsOwed()).andStubReturn(0);
        EasyMock.expect(game.getCurrentPlayer()).andStubReturn(ana);
        EasyMock.expect(game.getRemainingPlayers())
                .andReturn(List.of(ana, new Player("Ben"), new Player("Cy")));
        TurnView view = EasyMock.createMock(TurnView.class);
        view.setOnRevealHand(EasyMock.anyObject());
        view.setOnDraw(EasyMock.anyObject());
        view.setOnReinsert(EasyMock.anyObject());
        Capture<Runnable> playHandler = EasyMock.newCapture();
        view.setOnPlayCard(EasyMock.capture(playHandler));
        view.setOnTargetChosen(EasyMock.anyObject());
        view.setOnStealChosen(EasyMock.anyObject());
        view.setOnPassedToTarget(EasyMock.anyObject());
        view.setOnCardGiven(EasyMock.anyObject());
        view.setOnPassedBack(EasyMock.anyObject());
        view.updateText(CHINESE);
        view.showTurn("Ana");
        EasyMock.expect(view.getSelectedCards())
                .andReturn(List.of(CardType.TACOCAT, CardType.TACOCAT));
        view.clearError();
        view.showError(CHINESE.getString("turn.target.none"));
        EasyMock.replay(view, game);
        new TurnController(view, game, CHINESE);

        playHandler.getValue().run();

        EasyMock.verify(view, game);
    }

    // TARGET-05
    @Test
    void playFavorPromptsForTarget() {
        Player ana = new Player("Ana");
        ana.addToHand(CardType.FAVOR);
        Player ben = new Player("Ben");
        ben.addToHand(CardType.SKIP);
        Game game = EasyMock.createStrictMock(Game.class);
        EasyMock.expect(game.getTurnsOwed()).andStubReturn(0);
        EasyMock.expect(game.getCurrentPlayer()).andReturn(ana);
        EasyMock.expect(game.getCurrentPlayer()).andReturn(ana);
        EasyMock.expect(game.getRemainingPlayers()).andReturn(List.of(ana, ben));
        TurnView view = EasyMock.createStrictMock(TurnView.class);
        view.setOnRevealHand(EasyMock.anyObject());
        view.setOnDraw(EasyMock.anyObject());
        view.setOnReinsert(EasyMock.anyObject());
        Capture<Runnable> playHandler = EasyMock.newCapture();
        view.setOnPlayCard(EasyMock.capture(playHandler));
        view.setOnTargetChosen(EasyMock.anyObject());
        view.setOnStealChosen(EasyMock.anyObject());
        view.setOnPassedToTarget(EasyMock.anyObject());
        view.setOnCardGiven(EasyMock.anyObject());
        view.setOnPassedBack(EasyMock.anyObject());
        view.updateText(ENGLISH);
        view.showTurn("Ana");
        EasyMock.expect(view.getSelectedCards()).andReturn(List.of(CardType.FAVOR));
        view.clearError();
        view.showTargetPrompt(List.of("Ben"));
        EasyMock.replay(view, game);
        new TurnController(view, game, ENGLISH);

        playHandler.getValue().run();

        EasyMock.verify(view, game);
    }

    // STEAL-01
    @Test
    void chooseTargetForCatPairShowsTargetsCardsFaceDown() {
        Player ben = new Player("Ben");
        ben.addToHand(CardType.SKIP);
        Player cy = new Player("Cy");
        cy.addToHand(CardType.ATTACK);
        cy.addToHand(CardType.SKIP);
        cy.addToHand(CardType.DEFUSE);
        Game game = EasyMock.createStrictMock(Game.class);
        EasyMock.expect(game.getTurnsOwed()).andStubReturn(0);
        Player ana = new Player("Ana");
        EasyMock.expect(game.getCurrentPlayer()).andReturn(ana);
        EasyMock.expect(game.getRemainingPlayers()).andReturn(List.of(ana, ben, cy));
        TurnView view = EasyMock.createStrictMock(TurnView.class);
        view.setOnRevealHand(EasyMock.anyObject());
        view.setOnDraw(EasyMock.anyObject());
        view.setOnReinsert(EasyMock.anyObject());
        view.setOnPlayCard(EasyMock.anyObject());
        Capture<Runnable> targetHandler = EasyMock.newCapture();
        view.setOnTargetChosen(EasyMock.capture(targetHandler));
        view.setOnStealChosen(EasyMock.anyObject());
        view.setOnPassedToTarget(EasyMock.anyObject());
        view.setOnCardGiven(EasyMock.anyObject());
        view.setOnPassedBack(EasyMock.anyObject());
        view.updateText(ENGLISH);
        view.showTurn("Ana");
        EasyMock.expect(view.getSelectedCards())
                .andReturn(List.of(CardType.TACOCAT, CardType.TACOCAT));
        EasyMock.expect(view.getChosenTarget()).andReturn("Cy");
        view.showStealPrompt("Cy", 3);
        EasyMock.replay(view, game);
        new TurnController(view, game, ENGLISH);

        targetHandler.getValue().run();

        EasyMock.verify(view, game);
    }

    // STEAL-02
    @Test
    void chooseFirstOtherPlayerForCatPairShowsTheirCardsFaceDown() {
        Player ben = new Player("Ben");
        ben.addToHand(CardType.SKIP);
        Player cy = new Player("Cy");
        cy.addToHand(CardType.ATTACK);
        cy.addToHand(CardType.SKIP);
        cy.addToHand(CardType.DEFUSE);
        Game game = EasyMock.createStrictMock(Game.class);
        EasyMock.expect(game.getTurnsOwed()).andStubReturn(0);
        Player ana = new Player("Ana");
        EasyMock.expect(game.getCurrentPlayer()).andReturn(ana);
        EasyMock.expect(game.getRemainingPlayers()).andReturn(List.of(ana, ben, cy));
        TurnView view = EasyMock.createStrictMock(TurnView.class);
        view.setOnRevealHand(EasyMock.anyObject());
        view.setOnDraw(EasyMock.anyObject());
        view.setOnReinsert(EasyMock.anyObject());
        view.setOnPlayCard(EasyMock.anyObject());
        Capture<Runnable> targetHandler = EasyMock.newCapture();
        view.setOnTargetChosen(EasyMock.capture(targetHandler));
        view.setOnStealChosen(EasyMock.anyObject());
        view.setOnPassedToTarget(EasyMock.anyObject());
        view.setOnCardGiven(EasyMock.anyObject());
        view.setOnPassedBack(EasyMock.anyObject());
        view.updateText(ENGLISH);
        view.showTurn("Ana");
        EasyMock.expect(view.getSelectedCards())
                .andReturn(List.of(CardType.TACOCAT, CardType.TACOCAT));
        EasyMock.expect(view.getChosenTarget()).andReturn("Ben");
        view.showStealPrompt("Ben", 1);
        EasyMock.replay(view, game);
        new TurnController(view, game, ENGLISH);

        targetHandler.getValue().run();

        EasyMock.verify(view, game);
    }

    // STEAL-03
    @Test
    void pickFaceDownCardTakesCardWithChosenCatThenShowsHandAndReceivedCard() {
        Player ana = new Player("Ana");
        ana.addToHand(CardType.SKIP);
        Player ben = new Player("Ben");
        Game game = EasyMock.createStrictMock(Game.class);
        EasyMock.expect(game.getTurnsOwed()).andStubReturn(0);
        EasyMock.expect(game.getCurrentPlayer()).andReturn(ana);
        EasyMock.expect(game.getRemainingPlayers()).andReturn(List.of(ana, ben));
        EasyMock.expect(game.playCatPair(CardType.BEARD_CAT, ben)).andReturn(CardType.SKIP);
        EasyMock.expect(game.getCurrentPlayer()).andReturn(ana);
        TurnView view = EasyMock.createStrictMock(TurnView.class);
        view.setOnRevealHand(EasyMock.anyObject());
        view.setOnDraw(EasyMock.anyObject());
        view.setOnReinsert(EasyMock.anyObject());
        view.setOnPlayCard(EasyMock.anyObject());
        view.setOnTargetChosen(EasyMock.anyObject());
        Capture<Runnable> stealHandler = EasyMock.newCapture();
        view.setOnStealChosen(EasyMock.capture(stealHandler));
        view.setOnPassedToTarget(EasyMock.anyObject());
        view.setOnCardGiven(EasyMock.anyObject());
        view.setOnPassedBack(EasyMock.anyObject());
        view.updateText(ENGLISH);
        view.showTurn("Ana");
        EasyMock.expect(view.getSelectedCards())
                .andReturn(List.of(CardType.BEARD_CAT, CardType.BEARD_CAT));
        EasyMock.expect(view.getChosenTarget()).andReturn("Ben");
        view.showHand(List.of(CardType.SKIP));
        view.showReceivedCard(CardType.SKIP);
        EasyMock.replay(view, game);
        new TurnController(view, game, ENGLISH);

        stealHandler.getValue().run();

        EasyMock.verify(view, game);
    }

    // FAVOR-01
    @Test
    void chooseTargetForFavorAsksToPassDeviceToTarget() {
        Player ana = new Player("Ana");
        Player ben = new Player("Ben");
        ben.addToHand(CardType.SKIP);
        Game game = EasyMock.createStrictMock(Game.class);
        EasyMock.expect(game.getTurnsOwed()).andStubReturn(0);
        EasyMock.expect(game.getCurrentPlayer()).andReturn(ana);
        EasyMock.expect(game.getRemainingPlayers()).andReturn(List.of(ana, ben));
        TurnView view = EasyMock.createStrictMock(TurnView.class);
        view.setOnRevealHand(EasyMock.anyObject());
        view.setOnDraw(EasyMock.anyObject());
        view.setOnReinsert(EasyMock.anyObject());
        view.setOnPlayCard(EasyMock.anyObject());
        Capture<Runnable> targetHandler = EasyMock.newCapture();
        view.setOnTargetChosen(EasyMock.capture(targetHandler));
        view.setOnStealChosen(EasyMock.anyObject());
        view.setOnPassedToTarget(EasyMock.anyObject());
        view.setOnCardGiven(EasyMock.anyObject());
        view.setOnPassedBack(EasyMock.anyObject());
        view.updateText(ENGLISH);
        view.showTurn("Ana");
        EasyMock.expect(view.getSelectedCards()).andReturn(List.of(CardType.FAVOR));
        EasyMock.expect(view.getChosenTarget()).andReturn("Ben");
        view.showPassToTargetPrompt("Ben");
        EasyMock.replay(view, game);
        new TurnController(view, game, ENGLISH);

        targetHandler.getValue().run();

        EasyMock.verify(view, game);
    }

    // FAVOR-02
    @Test
    void targetHasDeviceShowsTargetsHandToGiveFrom() {
        Player ben = new Player("Ben");
        ben.addToHand(CardType.SKIP);
        ben.addToHand(CardType.DEFUSE);
        Game game = EasyMock.createStrictMock(Game.class);
        EasyMock.expect(game.getTurnsOwed()).andStubReturn(0);
        Player ana = new Player("Ana");
        EasyMock.expect(game.getCurrentPlayer()).andReturn(ana);
        EasyMock.expect(game.getRemainingPlayers()).andReturn(List.of(ana, ben));
        TurnView view = EasyMock.createStrictMock(TurnView.class);
        view.setOnRevealHand(EasyMock.anyObject());
        view.setOnDraw(EasyMock.anyObject());
        view.setOnReinsert(EasyMock.anyObject());
        view.setOnPlayCard(EasyMock.anyObject());
        view.setOnTargetChosen(EasyMock.anyObject());
        view.setOnStealChosen(EasyMock.anyObject());
        Capture<Runnable> passedHandler = EasyMock.newCapture();
        view.setOnPassedToTarget(EasyMock.capture(passedHandler));
        view.setOnCardGiven(EasyMock.anyObject());
        view.setOnPassedBack(EasyMock.anyObject());
        view.updateText(ENGLISH);
        view.showTurn("Ana");
        EasyMock.expect(view.getChosenTarget()).andReturn("Ben");
        view.showGivePrompt("Ben", List.of(CardType.SKIP, CardType.DEFUSE));
        EasyMock.replay(view, game);
        new TurnController(view, game, ENGLISH);

        passedHandler.getValue().run();

        EasyMock.verify(view, game);
    }

    // FAVOR-03
    @Test
    void targetGivesCardPlaysFavorThenAsksToPassDeviceBack() {
        Player ana = new Player("Ana");
        Player ben = new Player("Ben");
        ben.addToHand(CardType.SKIP);
        Game game = EasyMock.createStrictMock(Game.class);
        EasyMock.expect(game.getTurnsOwed()).andStubReturn(0);
        EasyMock.expect(game.getCurrentPlayer()).andReturn(ana);
        EasyMock.expect(game.getRemainingPlayers()).andReturn(List.of(ana, ben));
        game.playFavor(ben, CardType.SKIP);
        EasyMock.expect(game.getCurrentPlayer()).andReturn(ana);
        TurnView view = EasyMock.createStrictMock(TurnView.class);
        view.setOnRevealHand(EasyMock.anyObject());
        view.setOnDraw(EasyMock.anyObject());
        view.setOnReinsert(EasyMock.anyObject());
        view.setOnPlayCard(EasyMock.anyObject());
        view.setOnTargetChosen(EasyMock.anyObject());
        view.setOnStealChosen(EasyMock.anyObject());
        view.setOnPassedToTarget(EasyMock.anyObject());
        Capture<Runnable> givenHandler = EasyMock.newCapture();
        view.setOnCardGiven(EasyMock.capture(givenHandler));
        view.setOnPassedBack(EasyMock.anyObject());
        view.updateText(ENGLISH);
        view.showTurn("Ana");
        EasyMock.expect(view.getChosenTarget()).andReturn("Ben");
        EasyMock.expect(view.getGivenCard()).andReturn(CardType.SKIP);
        view.showPassBackPrompt("Ana");
        EasyMock.replay(view, game);
        new TurnController(view, game, ENGLISH);

        givenHandler.getValue().run();

        EasyMock.verify(view, game);
    }

    // FAVOR-04
    @Test
    void deviceBackShowsUpdatedHandThenReceivedCard() {
        Player ana = new Player("Ana");
        ana.addToHand(CardType.ATTACK);
        ana.addToHand(CardType.SKIP);
        Game game = EasyMock.createStrictMock(Game.class);
        EasyMock.expect(game.getTurnsOwed()).andStubReturn(0);
        EasyMock.expect(game.getCurrentPlayer()).andReturn(ana);
        EasyMock.expect(game.getCurrentPlayer()).andReturn(ana);
        TurnView view = EasyMock.createStrictMock(TurnView.class);
        view.setOnRevealHand(EasyMock.anyObject());
        view.setOnDraw(EasyMock.anyObject());
        view.setOnReinsert(EasyMock.anyObject());
        view.setOnPlayCard(EasyMock.anyObject());
        view.setOnTargetChosen(EasyMock.anyObject());
        view.setOnStealChosen(EasyMock.anyObject());
        view.setOnPassedToTarget(EasyMock.anyObject());
        view.setOnCardGiven(EasyMock.anyObject());
        Capture<Runnable> passedBackHandler = EasyMock.newCapture();
        view.setOnPassedBack(EasyMock.capture(passedBackHandler));
        view.updateText(ENGLISH);
        view.showTurn("Ana");
        EasyMock.expect(view.getGivenCard()).andReturn(CardType.SKIP);
        view.showHand(List.of(CardType.ATTACK, CardType.SKIP));
        view.showReceivedCard(CardType.SKIP);
        EasyMock.replay(view, game);
        new TurnController(view, game, ENGLISH);

        passedBackHandler.getValue().run();

        EasyMock.verify(view, game);
    }

    // TURNS-01
    @Test
    void normalTurnDoesNotShowTurnsRemaining() {
        Game game = EasyMock.createMock(Game.class);
        EasyMock.expect(game.getCurrentPlayer()).andReturn(new Player("Ana"));
        EasyMock.expect(game.getTurnsOwed()).andStubReturn(0);
        TurnView view = EasyMock.createStrictMock(TurnView.class);
        view.setOnRevealHand(EasyMock.anyObject());
        view.setOnDraw(EasyMock.anyObject());
        view.setOnReinsert(EasyMock.anyObject());
        view.setOnPlayCard(EasyMock.anyObject());
        view.setOnTargetChosen(EasyMock.anyObject());
        view.setOnStealChosen(EasyMock.anyObject());
        view.setOnPassedToTarget(EasyMock.anyObject());
        view.setOnCardGiven(EasyMock.anyObject());
        view.setOnPassedBack(EasyMock.anyObject());
        view.updateText(ENGLISH);
        view.showTurn("Ana");
        EasyMock.replay(view, game);

        new TurnController(view, game, ENGLISH);

        EasyMock.verify(view, game);
    }

    // TURNS-02
    @Test
    void attackShowsTurnsRemainingForNextPlayer() {
        Game game = EasyMock.createStrictMock(Game.class);
        EasyMock.expect(game.getCurrentPlayer()).andReturn(new Player("Ana"));
        EasyMock.expect(game.getTurnsOwed()).andReturn(0);
        game.playAttack();
        EasyMock.expect(game.getCurrentPlayer()).andReturn(new Player("Ben"));
        EasyMock.expect(game.getTurnsOwed()).andReturn(2);
        TurnView view = EasyMock.createStrictMock(TurnView.class);
        view.setOnRevealHand(EasyMock.anyObject());
        view.setOnDraw(EasyMock.anyObject());
        view.setOnReinsert(EasyMock.anyObject());
        Capture<Runnable> playHandler = EasyMock.newCapture();
        view.setOnPlayCard(EasyMock.capture(playHandler));
        view.setOnTargetChosen(EasyMock.anyObject());
        view.setOnStealChosen(EasyMock.anyObject());
        view.setOnPassedToTarget(EasyMock.anyObject());
        view.setOnCardGiven(EasyMock.anyObject());
        view.setOnPassedBack(EasyMock.anyObject());
        view.updateText(ENGLISH);
        view.showTurn("Ana");
        EasyMock.expect(view.getSelectedCards()).andReturn(List.of(CardType.ATTACK));
        view.clearError();
        view.showTurn("Ben");
        view.showTurnsRemaining(2);
        EasyMock.replay(view, game);
        new TurnController(view, game, ENGLISH);

        playHandler.getValue().run();

        EasyMock.verify(view, game);
    }

    // TURNS-03
    @Test
    void lastAttackedTurnDoesNotShowTurnsRemaining() {
        Player ana = new Player("Ana");
        Game game = EasyMock.createStrictMock(Game.class);
        EasyMock.expect(game.getCurrentPlayer()).andReturn(ana);
        EasyMock.expect(game.getTurnsOwed()).andReturn(2);
        EasyMock.expect(game.getCurrentPlayer()).andReturn(ana);
        EasyMock.expect(game.drawCard()).andReturn(DrawResult.CARD_ADDED);
        EasyMock.expect(game.getCurrentPlayer()).andReturn(ana);
        EasyMock.expect(game.getTurnsOwed()).andReturn(1);
        TurnView view = EasyMock.createStrictMock(TurnView.class);
        view.setOnRevealHand(EasyMock.anyObject());
        Capture<Runnable> drawHandler = EasyMock.newCapture();
        view.setOnDraw(EasyMock.capture(drawHandler));
        view.setOnReinsert(EasyMock.anyObject());
        view.setOnPlayCard(EasyMock.anyObject());
        view.setOnTargetChosen(EasyMock.anyObject());
        view.setOnStealChosen(EasyMock.anyObject());
        view.setOnPassedToTarget(EasyMock.anyObject());
        view.setOnCardGiven(EasyMock.anyObject());
        view.setOnPassedBack(EasyMock.anyObject());
        view.updateText(ENGLISH);
        view.showTurn("Ana");
        view.showTurnsRemaining(2);
        view.clearError();
        view.showTurn("Ana");
        EasyMock.replay(view, game);
        new TurnController(view, game, ENGLISH);

        drawHandler.getValue().run();

        EasyMock.verify(view, game);
    }

    // FLOW-01
    @Test
    void oneTurnWithRealGameDefusesKittenAndPassesTurn() {
        Deck deck = Deck.createStandardDeck(new Random(0));
        Game game = new Game(deck, List.of("Ana", "Ben"), new Random(0));
        game.setup();
        deck.insertAt(CardType.EXPLODING_KITTEN, 0);
        TurnView view = EasyMock.createStrictMock(TurnView.class);
        Capture<Runnable> revealHandler = EasyMock.newCapture();
        view.setOnRevealHand(EasyMock.capture(revealHandler));
        Capture<Runnable> drawHandler = EasyMock.newCapture();
        view.setOnDraw(EasyMock.capture(drawHandler));
        Capture<Runnable> reinsertHandler = EasyMock.newCapture();
        view.setOnReinsert(EasyMock.capture(reinsertHandler));
        view.setOnPlayCard(EasyMock.anyObject());
        view.setOnTargetChosen(EasyMock.anyObject());
        view.setOnStealChosen(EasyMock.anyObject());
        view.setOnPassedToTarget(EasyMock.anyObject());
        view.setOnCardGiven(EasyMock.anyObject());
        view.setOnPassedBack(EasyMock.anyObject());
        view.updateText(ENGLISH);
        view.showTurn("Ana");
        view.showHand(game.getPlayers().get(0).getHand());
        view.clearError();
        view.showReinsertPrompt(35);
        EasyMock.expect(view.getEnteredPosition()).andReturn("0");
        view.clearError();
        view.showTurn("Ben");
        EasyMock.replay(view);
        new TurnController(view, game, ENGLISH);

        revealHandler.getValue().run();
        drawHandler.getValue().run();
        reinsertHandler.getValue().run();

        EasyMock.verify(view);
        assertSame(game.getPlayers().get(1), game.getCurrentPlayer());
        assertEquals(36, game.getDrawPileSize());
    }
}
