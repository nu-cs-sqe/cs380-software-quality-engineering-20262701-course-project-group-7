package ui.controller;

import domain.CardType;
import domain.DrawResult;
import domain.Game;
import domain.Player;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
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

    public TurnController(TurnView view, Game game, ResourceBundle bundle) {
        this.view = view;
        this.game = game;
        invalidPositionMessage = bundle.getString(INVALID_POSITION_KEY);
        cannotPlayMessage = bundle.getString(CANNOT_PLAY_KEY);
        noTargetMessage = bundle.getString(NO_TARGET_KEY);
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
        if (!isPlayable(selected)) {
            view.showError(cannotPlayMessage);
        } else if (selected.get(0) == CardType.SHUFFLE) {
            game.playShuffle();
            view.showHand(game.getCurrentPlayer().getHand());
        } else if (selected.containsAll(WIN_PAIR)) {
            game.playWinPair();
            view.showWinner(game.getWinner().getName());
        } else if (selected.get(0) == CardType.SKIP) {
            game.playSkip();
            showCurrentPlayersTurn();
        } else if (selected.get(0) == CardType.ATTACK) {
            game.playAttack();
            showCurrentPlayersTurn();
        } else if (selected.get(0) == CardType.CONCEAL) {
            game.playConceal();
            view.showHand(game.getCurrentPlayer().getHand());
        } else if (selected.get(0) == CardType.FLIP) {
            game.playFlip();
            view.showHand(game.getCurrentPlayer().getHand());
        } else if (selected.get(0) == CardType.SEE_THE_FUTURE) {
            List<CardType> future = game.playSeeTheFuture();
            view.showHand(game.getCurrentPlayer().getHand());
            view.showFuture(future);
        } else if (selected.get(0) == CardType.DUMPSTER_DIVE) {
            boolean tookDefuse = game.playDumpsterDive();
            view.showHand(game.getCurrentPlayer().getHand());
            if (tookDefuse) {
                view.showReceivedCard(CardType.DEFUSE);
            }
        } else if (selected.get(0) == CardType.FAVOR || PAIR_CARDS.contains(selected.get(0))) {
            List<Player> targets = availableTargets();
            if (targets.isEmpty()) {
                view.showError(noTargetMessage);
            } else {
                List<String> targetNames = new ArrayList<>();
                for (Player target : targets) {
                    targetNames.add(target.getName());
                }
                view.showTargetPrompt(targetNames);
            }
        }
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
        view.showHand(game.getCurrentPlayer().getHand());
        view.showReceivedCard(given);
    }

    private void handleStealChosen() {
        CardType cat = view.getSelectedCards().get(0);
        CardType taken = game.playCatPair(cat, chosenTarget());
        view.showHand(game.getCurrentPlayer().getHand());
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
        view.showHand(game.getCurrentPlayer().getHand());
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

    private void showCurrentPlayersTurn() {
        view.showTurn(game.getCurrentPlayer().getName());
        int turnsOwed = game.getTurnsOwed();
        if (turnsOwed > 1) {
            view.showTurnsRemaining(turnsOwed);
        }
    }
}
