package ui.navigation;

import domain.Game;
import java.util.Random;
import java.util.ResourceBundle;
import javafx.stage.Stage;
import ui.controller.GameSetupController;
import ui.controller.TurnController;
import ui.view.GameSetupView;
import ui.view.TurnView;

public class JavaFxScreenRouter implements ScreenRouter {

    private final Stage stage;

    public JavaFxScreenRouter(Stage stage) {
        this.stage = stage;
    }

    @Override
    public void showSetup() {
        GameSetupView view = new GameSetupView();
        new GameSetupController(view, new Random(), this);
        stage.getScene().setRoot(view.getRoot());
    }

    @Override
    public void showTurn(Game game, ResourceBundle bundle) {
        TurnView view = new TurnView();
        new TurnController(view, game, bundle);
        stage.getScene().setRoot(view.getRoot());
    }
}
