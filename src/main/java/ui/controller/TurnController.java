package ui.controller;

import domain.Game;
import java.util.ResourceBundle;
import ui.view.TurnView;

public class TurnController {

    public TurnController(TurnView view, Game game, ResourceBundle bundle) {
        view.setOnRevealHand(() -> {});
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
}
