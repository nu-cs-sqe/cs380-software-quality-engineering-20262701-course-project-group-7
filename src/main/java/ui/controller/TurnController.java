package ui.controller;

public class TurnController {

    public static boolean isValidPosition(String text, int drawPileSize) {
        int position = Integer.parseInt(text);
        return position >= 0 && position <= drawPileSize;
    }
}
