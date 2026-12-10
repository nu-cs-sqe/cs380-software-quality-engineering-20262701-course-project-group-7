package ui.controller;

import domain.CardType;
import domain.DrawResult;
import domain.Game;
import domain.Player;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.Set;
import ui.view.TurnView;

public class TurnController {

    private static final String INVALID_POSITION_KEY = "turn.position.invalid";
    private static final String CANNOT_PLAY_KEY = "turn.play.invalid";
    private static final String NO_TARGET_KEY = "turn.target.none";
    private static final Set<CardType> SINGLE_PLAY_CARDS = EnumSet.of(
            CardType.ATTACK, CardType.SKIP, CardType.FAVOR, CardType.SHUFFLE,
            CardType.SEE_THE_FUTURE, CardType.CONCEAL, CardType.FLIP, CardType.DUMPSTER_DIVE);
    private static final int PAIR_SIZE = 2;
    private static final Set<CardType> PAIR_CARDS = EnumSet.of(
            CardType.TACOCAT, CardType.CATTERMELON, CardType.HAIRY_POTATO_CAT,
            CardType.BEARD_CAT, CardType.RAINBOW_RALPHING_CAT);
    private static final Set<CardType> WIN_PAIR = EnumSet.of(CardType.DR_YIJI, CardType.UNCLE_BOB);

    private final TurnView view;
    private final Game game;
    private final String invalidPositionMessage;
    private final String cannotPlayMessage;
    private final String noTargetMessage;
    private final Map<CardType, Runnable> cardPlays;

    public TurnController(TurnView view, Game game, ResourceBundle bundle) {
        this.view = view;
        this.game = game;
        invalidPositionMessage = bundle.getString(INVALID_POSITION_KEY);
        cannotPlayMessage = bundle.getString(CANNOT_PLAY_KEY);
        noTargetMessage = bundle.getString(NO_TARGET_KEY);
        cardPlays = createCardPlays();
        view.setOnRevealHand(this::handleRevealHand);
        view.setOnDraw(this::handleDraw);
        view.setOnReinsert(this::handleReinsert);
        view.setOnPlayCard(this::handlePlayCard);
        view.setOnTargetChosen(this::handleTargetChosen);
        view.setOnStealChosen(this::handleStealChosen);
        view.setOnPassedToTarget(this::handlePassedToTarget);
        view.setOnCardGiven(this::handleCardGiven);
        view.setOnPassedBack(this::handlePassedBack);
        view.updateText(bundle);
        showCurrentPlayersTurn();
    }

    public static boolean isValidPosition(String text, int drawPileSize) {
        try {
            int position = Integer.parseInt(text);
            return position >= 0 && position <= drawPileSize;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public static boolean isPlayable(List<CardType> selected) {
        if (selected.size() == PAIR_SIZE) {
            return selected.containsAll(WIN_PAIR)
                    || (PAIR_CARDS.contains(selected.get(0)) && selected.get(1) == selected.get(0));
        }
        return selected.size() == 1 && SINGLE_PLAY_CARDS.contains(selected.get(0));
    }

    private void handlePlayCard() {
        List<CardType> selected = view.getSelectedCards();
        view.clearError();
        if (isPlayable(selected)) {
            cardPlays.get(selected.get(0)).run();
        } else {
            view.showError(cannotPlayMessage);
        }
    }

    private Map<CardType, Runnable> createCardPlays() {
        Map<CardType, Runnable> plays = new EnumMap<>(CardType.class);
        plays.put(CardType.SHUFFLE, this::playShuffle);
        plays.put(CardType.DR_YIJI, this::playWinPair);
        plays.put(CardType.UNCLE_BOB, this::playWinPair);
        plays.put(CardType.SKIP, this::playSkip);
        plays.put(CardType.ATTACK, this::playAttack);
        plays.put(CardType.CONCEAL, this::playConceal);
        plays.put(CardType.FLIP, this::playFlip);
        plays.put(CardType.SEE_THE_FUTURE, this::playSeeTheFuture);
        plays.put(CardType.DUMPSTER_DIVE, this::playDumpsterDive);
        plays.put(CardType.FAVOR, this::promptForTarget);
        for (CardType cat : PAIR_CARDS) {
            plays.put(cat, this::promptForTarget);
        }
        return plays;
    }

    private void playShuffle() {
        game.playShuffle();
        showCurrentHand();
    }

    private void playWinPair() {
        game.playWinPair();
        view.showWinner(game.getWinner().getName());
    }

    private void playSkip() {
        game.playSkip();
        showCurrentPlayersTurn();
    }

    private void playAttack() {
        game.playAttack();
        showCurrentPlayersTurn();
    }

    private void playConceal() {
        game.playConceal();
        showCurrentHand();
    }

    private void playFlip() {
        game.playFlip();
        showCurrentHand();
    }

    private void playSeeTheFuture() {
        List<CardType> future = game.playSeeTheFuture();
        showCurrentHand();
        view.showFuture(future);
    }

    private void playDumpsterDive() {
        boolean tookDefuse = game.playDumpsterDive();
        showCurrentHand();
        if (tookDefuse) {
            view.showReceivedCard(CardType.DEFUSE);
        }
    }

    private void promptForTarget() {
        List<Player> targets = availableTargets();
        if (targets.isEmpty()) {
            view.showError(noTargetMessage);
        } else {
            view.showTargetPrompt(namesOf(targets));
        }
    }

    private static List<String> namesOf(List<Player> players) {
        List<String> names = new ArrayList<>();
        for (Player player : players) {
            names.add(player.getName());
        }
        return names;
    }

    private void handleTargetChosen() {
        CardType played = view.getSelectedCards().get(0);
        Player target = chosenTarget();
        if (played == CardType.FAVOR) {
            view.showPassToTargetPrompt(target.getName());
        } else {
            view.showStealPrompt(target.getName(), target.getHandSize());
        }
    }

    private void handlePassedToTarget() {
        Player target = chosenTarget();
        view.showGivePrompt(target.getName(), target.getHand());
    }

    private void handleCardGiven() {
        game.playFavor(chosenTarget(), view.getGivenCard());
        view.showPassBackPrompt(game.getCurrentPlayer().getName());
    }

    private void handlePassedBack() {
        CardType given = view.getGivenCard();
        showCurrentHand();
        view.showReceivedCard(given);
    }

    private void handleStealChosen() {
        CardType cat = view.getSelectedCards().get(0);
        CardType taken = game.playCatPair(cat, chosenTarget());
        showCurrentHand();
        view.showReceivedCard(taken);
    }

    private Player chosenTarget() {
        String name = view.getChosenTarget();
        return game.getRemainingPlayers().stream()
                .filter(player -> player.getName().equals(name))
                .findFirst()
                .orElseThrow();
    }

    private List<Player> availableTargets() {
        Player current = game.getCurrentPlayer();
        List<Player> targets = new ArrayList<>();
        for (Player player : game.getRemainingPlayers()) {
            if (player != current && player.getHandSize() > 0) {
                targets.add(player);
            }
        }
        return targets;
    }

    private void handleRevealHand() {
        showCurrentHand();
    }

    private void handleDraw() {
        view.clearError();
        Player drawer = game.getCurrentPlayer();
        DrawResult result = game.drawCard();
        if (result == DrawResult.DEFUSE_NEEDED) {
            view.showReinsertPrompt(game.getDrawPileSize());
        } else if (result == DrawResult.PLAYER_ELIMINATED) {
            view.showEliminated(drawer.getName());
            if (game.isGameOver()) {
                view.showWinner(game.getWinner().getName());
            } else {
                showCurrentPlayersTurn();
            }
        } else {
            showCurrentPlayersTurn();
        }
    }

    private void handleReinsert() {
        String text = view.getEnteredPosition();
        view.clearError();
        int drawPileSize = game.getDrawPileSize();
        if (isValidPosition(text, drawPileSize)) {
            game.reinsertExplodingKitten(Integer.parseInt(text));
            showCurrentPlayersTurn();
        } else {
            view.showError(invalidPositionMessage);
            view.showReinsertPrompt(drawPileSize);
        }
    }

    private void showCurrentHand() {
        view.showHand(game.getCurrentPlayer().getHand());
    }

    private void showCurrentPlayersTurn() {
        view.showTurn(game.getCurrentPlayer().getName());
        int turnsOwed = game.getTurnsOwed();
        if (turnsOwed > 1) {
            view.showTurnsRemaining(turnsOwed);
        }
    }
}
