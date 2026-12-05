package ui.view;

import domain.CardType;
import java.text.MessageFormat;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class TurnView {

    private static final String CURRENT_TURN_KEY = "turn.current";
    private static final String SHOW_HAND_KEY = "turn.showHand";
    private static final String DRAW_KEY = "turn.draw";
    private static final String REINSERT_PROMPT_KEY = "turn.reinsert.prompt";
    private static final String REINSERT_CONFIRM_KEY = "turn.reinsert.confirm";
    private static final String CARD_KEY_PREFIX = "card.";
    private static final double SPACING = 10;
    private static final double PADDING = 20;
    private static final String CARD_STYLE =
            "-fx-border-color: gray; -fx-border-radius: 4; -fx-padding: 6;";

    private final Label turnLabel = new Label();
    private final Button showHandButton = new Button();
    private final FlowPane handPane = new FlowPane(SPACING, SPACING);
    private final Button drawButton = new Button();
    private final Label reinsertLabel = new Label();
    private final TextField positionField = new TextField();
    private final Button reinsertButton = new Button();
    private final VBox reinsertSection =
            new VBox(SPACING, reinsertLabel, new HBox(SPACING, positionField, reinsertButton));
    private final VBox root;
    private final Map<CardType, String> cardNames = new EnumMap<>(CardType.class);
    private String currentTurnPattern = "";
    private String reinsertPromptPattern = "";
    private String shownPlayerName = "";
    private List<CardType> shownHand = List.of();
    private int shownMaxPosition;

    public TurnView() {
        setShown(handPane, false);
        setShown(drawButton, false);
        setShown(reinsertSection, false);
        root = new VBox(SPACING, turnLabel, showHandButton, handPane, drawButton,
                reinsertSection);
        root.setPadding(new Insets(PADDING));
    }

    public Parent getRoot() {
        return root;
    }

    public void setOnRevealHand(Runnable handler) {
        showHandButton.setOnAction(event -> handler.run());
    }

    public void setOnDraw(Runnable handler) {
        drawButton.setOnAction(event -> handler.run());
    }

    public void setOnReinsert(Runnable handler) {
        reinsertButton.setOnAction(event -> handler.run());
    }

    public void showTurn(String playerName) {
        shownPlayerName = playerName;
        shownHand = List.of();
        renderTurnLabel();
        renderHand();
        setShown(showHandButton, true);
        setShown(handPane, false);
        setShown(drawButton, false);
        setShown(reinsertSection, false);
    }

    public void showHand(List<CardType> hand) {
        shownHand = List.copyOf(hand);
        renderHand();
        setShown(showHandButton, false);
        setShown(handPane, true);
        setShown(drawButton, true);
    }

    public void showReinsertPrompt(int maxPosition) {
        shownMaxPosition = maxPosition;
        renderReinsertLabel();
        positionField.clear();
        setShown(drawButton, false);
        setShown(reinsertSection, true);
    }

    public String getEnteredPosition() {
        return positionField.getText();
    }

    public void updateText(ResourceBundle bundle) {
        for (CardType card : CardType.values()) {
            cardNames.put(card, bundle.getString(CARD_KEY_PREFIX + card.name()));
        }
        currentTurnPattern = bundle.getString(CURRENT_TURN_KEY);
        showHandButton.setText(bundle.getString(SHOW_HAND_KEY));
        drawButton.setText(bundle.getString(DRAW_KEY));
        reinsertPromptPattern = bundle.getString(REINSERT_PROMPT_KEY);
        reinsertButton.setText(bundle.getString(REINSERT_CONFIRM_KEY));
        renderTurnLabel();
        renderHand();
        renderReinsertLabel();
    }

    private void renderTurnLabel() {
        turnLabel.setText(MessageFormat.format(currentTurnPattern, shownPlayerName));
    }

    private void renderReinsertLabel() {
        reinsertLabel.setText(MessageFormat.format(reinsertPromptPattern, shownMaxPosition));
    }

    private void renderHand() {
        handPane.getChildren().clear();
        for (CardType card : shownHand) {
            Label cardLabel = new Label(cardNames.get(card));
            cardLabel.setStyle(CARD_STYLE);
            handPane.getChildren().add(cardLabel);
        }
    }

    private static void setShown(Node node, boolean shown) {
        node.setVisible(shown);
        node.setManaged(shown);
    }
}
