package ui.controller;

public class TurnController {

    public static boolean isValidPosition(String text, int drawPileSize) {
        return Integer.parseInt(text) >= 0;
    }
}
