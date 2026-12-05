package ui.view;

import java.text.MessageFormat;
import java.util.ResourceBundle;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

public class TurnView {

    private static final String CURRENT_TURN_KEY = "turn.current";
    private static final String SHOW_HAND_KEY = "turn.showHand";
    private static final double SPACING = 10;
    private static final double PADDING = 20;

    private final Label turnLabel = new Label();
    private final Button showHandButton = new Button();
    private final VBox root;
    private String currentTurnPattern = "";
    private String shownPlayerName = "";

    public TurnView() {
        root = new VBox(SPACING, turnLabel, showHandButton);
        root.setPadding(new Insets(PADDING));
    }

    public Parent getRoot() {
        return root;
    }

    public void setOnRevealHand(Runnable handler) {
        showHandButton.setOnAction(event -> handler.run());
    }

    public void showTurn(String playerName) {
        shownPlayerName = playerName;
        renderTurnLabel();
    }

    public void updateText(ResourceBundle bundle) {
        currentTurnPattern = bundle.getString(CURRENT_TURN_KEY);
        showHandButton.setText(bundle.getString(SHOW_HAND_KEY));
        renderTurnLabel();
    }

    private void renderTurnLabel() {
        turnLabel.setText(MessageFormat.format(currentTurnPattern, shownPlayerName));
    }
}
