package ui.controller;

import domain.Game;
import java.util.ResourceBundle;
import ui.view.TurnView;

public class TurnController {

    private final TurnView view;
    private final Game game;

    public TurnController(TurnView view, Game game, ResourceBundle bundle) {
        this.view = view;
        this.game = game;
        view.setOnRevealHand(this::handleRevealHand);
        view.setOnDraw(() -> {});
        view.setOnReinsert(() -> {});
        view.updateText(bundle);
        view.showTurn(game.getCurrentPlayer().getName());
    }

    public static boolean isValidPosition(String text, int drawPileSize) {
        try {
            int position = Integer.parseInt(text);
            return position >= 0 && position <= drawPileSize;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private void handleRevealHand() {
        view.showHand(game.getCurrentPlayer().getHand());
    }
}
