package ui;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;
import ui.navigation.JavaFxScreenRouter;

public class Main extends Application {

    private static final int SCREEN_WIDTH = 500;
    private static final int SCREEN_HEIGHT = 400;

    @Override
    public void start(Stage stage) {
        stage.setScene(new Scene(new Pane(), SCREEN_WIDTH, SCREEN_HEIGHT));
        new JavaFxScreenRouter(stage).showSetup();
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
