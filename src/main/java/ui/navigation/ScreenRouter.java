package ui.navigation;

import domain.Game;
import java.util.ResourceBundle;

public interface ScreenRouter {

    void showSetup();

    void showTurn(Game game, ResourceBundle bundle);
}
