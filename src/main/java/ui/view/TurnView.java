package ui.view;

import domain.CardType;
import java.text.MessageFormat;
import java.util.ArrayList;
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
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class TurnView {

    private static final String CURRENT_TURN_KEY = "turn.current";
    private static final String SHOW_HAND_KEY = "turn.showHand";
    private static final String DRAW_KEY = "turn.draw";
    private static final String PLAY_KEY = "turn.play";
    private static final String REINSERT_PROMPT_KEY = "turn.reinsert.prompt";
    private static final String REINSERT_CONFIRM_KEY = "turn.reinsert.confirm";
    private static final String ELIMINATED_KEY = "turn.eliminated";
    private static final String WINNER_KEY = "turn.winner";
    private static final String FUTURE_KEY = "turn.future";
    private static final String RECEIVED_KEY = "turn.received";
    private static final String TURNS_REMAINING_KEY = "turn.remaining";
    private static final String TARGET_PROMPT_KEY = "turn.target.prompt";
    private static final String STEAL_PROMPT_KEY = "turn.steal.prompt";
    private static final String FACE_DOWN_CARD = "?";
    private static final String PASS_TO_TARGET_KEY = "turn.pass.toTarget";
    private static final String CONTINUE_KEY = "turn.pass.continue";
    private static final String GIVE_PROMPT_KEY = "turn.give.prompt";
    private static final String PASS_BACK_KEY = "turn.pass.back";
    private static final String CARD_SEPARATOR = ", ";
    private static final String CARD_KEY_PREFIX = "card.";
    private static final double SPACING = 10;
    private static final double PADDING = 20;
    private static final double ACTION_ROW_GAP = 20;
    private static final String ERROR_STYLE = "-fx-text-fill: red;";

    private final Label turnLabel = new Label();
    private final Label turnsRemainingLabel = new Label();
    private final Button showHandButton = new Button();
    private final FlowPane handPane = new FlowPane(SPACING, SPACING);
    private final List<ToggleButton> cardButtons = new ArrayList<>();
    private final Button playButton = new Button();
    private final Button drawButton = new Button();
    private final HBox actionRow = new HBox(SPACING, playButton, drawButton);
    private final Label reinsertLabel = new Label();
    private final TextField positionField = new TextField();
    private final Button reinsertButton = new Button();
    private final VBox reinsertSection =
            new VBox(SPACING, reinsertLabel, new HBox(SPACING, positionField, reinsertButton));
    private final Label targetLabel = new Label();
    private final FlowPane targetPane = new FlowPane(SPACING, SPACING);
    private final VBox targetSection = new VBox(SPACING, targetLabel, targetPane);
    private final Label stealLabel = new Label();
    private final FlowPane stealPane = new FlowPane(SPACING, SPACING);
    private final VBox stealSection = new VBox(SPACING, stealLabel, stealPane);
    private final Label passToTargetLabel = new Label();
    private final Button passedToTargetButton = new Button();
    private final VBox passToTargetSection =
            new VBox(SPACING, passToTargetLabel, passedToTargetButton);
    private final Label giveLabel = new Label();
    private final FlowPane givePane = new FlowPane(SPACING, SPACING);
    private final VBox giveSection = new VBox(SPACING, giveLabel, givePane);
    private final Label passBackLabel = new Label();
    private final Button passedBackButton = new Button();
    private final VBox passBackSection = new VBox(SPACING, passBackLabel, passedBackButton);
    private final Label futureLabel = new Label();
    private final Label receivedLabel = new Label();
    private final Label errorLabel = new Label();
    private final Label eliminatedLabel = new Label();
    private final Label winnerLabel = new Label();
    private final VBox root;
    private final Map<CardType, String> cardNames = new EnumMap<>(CardType.class);
    private String currentTurnPattern = "";
    private String reinsertPromptPattern = "";
    private String eliminatedPattern = "";
    private String winnerPattern = "";
    private String futurePattern = "";
    private String receivedPattern = "";
    private String turnsRemainingPattern = "";
    private String stealPromptPattern = "";
    private String chosenTargetName = "";
    private String stealTargetName = "";
    private String passToTargetPattern = "";
    private String passTargetName = "";
    private String givePromptPattern = "";
    private String giverName = "";
    private String passBackPattern = "";
    private String passBackName = "";
    private CardType givenCard = CardType.DEFUSE;
    private Runnable cardGivenHandler = () -> { };
    private Runnable targetChosenHandler = () -> { };
    private Runnable stealChosenHandler = () -> { };
    private String shownPlayerName = "";
    private List<CardType> shownHand = List.of();
    private int shownMaxPosition;
    private List<CardType> shownFuture = List.of();
    private CardType receivedCard = CardType.DEFUSE;
    private int turnsRemaining;
    private String eliminatedPlayerName = "";
    private String winnerName = "";

    public TurnView() {
        setShown(handPane, false);
        setShown(playButton, false);
        setShown(drawButton, false);
        setShown(reinsertSection, false);
        setShown(futureLabel, false);
        setShown(receivedLabel, false);
        setShown(targetSection, false);
        setShown(stealSection, false);
        setShown(passToTargetSection, false);
        setShown(giveSection, false);
        setShown(passBackSection, false);
        errorLabel.setStyle(ERROR_STYLE);
        setShown(errorLabel, false);
        setShown(eliminatedLabel, false);
        setShown(winnerLabel, false);
        setShown(turnsRemainingLabel, false);
        root = new VBox(SPACING, eliminatedLabel, winnerLabel, turnLabel, turnsRemainingLabel,
                showHandButton, handPane, actionRow, targetSection, stealSection,
                passToTargetSection, giveSection, passBackSection, futureLabel, receivedLabel,
                reinsertSection, errorLabel);
        actionRow.setPadding(new Insets(ACTION_ROW_GAP, 0, 0, 0));
        root.setPadding(new Insets(PADDING));
    }

    public Parent getRoot() {
        return root;
    }

    public void setOnRevealHand(Runnable handler) {
        showHandButton.setOnAction(event -> handler.run());
    }

    public void setOnPlayCard(Runnable handler) {
        playButton.setOnAction(event -> handler.run());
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
        setShown(turnsRemainingLabel, false);
        setShown(showHandButton, true);
        setShown(handPane, false);
        setShown(playButton, false);
        setShown(drawButton, false);
        setShown(reinsertSection, false);
        setShown(futureLabel, false);
        setShown(receivedLabel, false);
        setShown(targetSection, false);
        setShown(stealSection, false);
        setShown(passToTargetSection, false);
        setShown(giveSection, false);
        setShown(passBackSection, false);
    }

    public void showTurnsRemaining(int turns) {
        turnsRemaining = turns;
        renderTurnsRemainingLabel();
        setShown(turnsRemainingLabel, true);
    }

    public void showHand(List<CardType> hand) {
        shownHand = List.copyOf(hand);
        renderHand();
        setShown(showHandButton, false);
        setShown(handPane, true);
        setShown(playButton, true);
        setShown(drawButton, true);
        setShown(eliminatedLabel, false);
        setShown(futureLabel, false);
        setShown(receivedLabel, false);
        setShown(targetSection, false);
        setShown(stealSection, false);
        setShown(passToTargetSection, false);
        setShown(giveSection, false);
        setShown(passBackSection, false);
    }

    public void showFuture(List<CardType> topCards) {
        shownFuture = List.copyOf(topCards);
        renderFutureLabel();
        setShown(futureLabel, true);
    }

    public void showReceivedCard(CardType card) {
        receivedCard = card;
        renderReceivedLabel();
        setShown(receivedLabel, true);
    }

    public void setOnTargetChosen(Runnable handler) {
        targetChosenHandler = handler;
    }

    public void showTargetPrompt(List<String> playerNames) {
        targetPane.getChildren().clear();
        for (String name : playerNames) {
            Button targetButton = new Button(name);
            targetButton.setOnAction(event -> {
                chosenTargetName = name;
                targetChosenHandler.run();
            });
            targetPane.getChildren().add(targetButton);
        }
        handPane.setDisable(true);
        setShown(playButton, false);
        setShown(drawButton, false);
        setShown(targetSection, true);
    }

    public String getChosenTarget() {
        return chosenTargetName;
    }

    public void showPassToTargetPrompt(String targetName) {
        passTargetName = targetName;
        renderPassToTargetLabel();
        setShown(handPane, false);
        setShown(futureLabel, false);
        setShown(receivedLabel, false);
        setShown(targetSection, false);
        setShown(passToTargetSection, true);
    }

    public void setOnPassedToTarget(Runnable handler) {
        passedToTargetButton.setOnAction(event -> handler.run());
    }

    public void showGivePrompt(String targetName, List<CardType> targetHand) {
        giverName = targetName;
        renderGiveLabel();
        givePane.getChildren().clear();
        for (CardType card : targetHand) {
            Button cardButton = new Button(cardNames.get(card));
            cardButton.setOnAction(event -> {
                givenCard = card;
                cardGivenHandler.run();
            });
            givePane.getChildren().add(cardButton);
        }
        setShown(passToTargetSection, false);
        setShown(giveSection, true);
    }

    public void setOnCardGiven(Runnable handler) {
        cardGivenHandler = handler;
    }

    public CardType getGivenCard() {
        return givenCard;
    }

    public void setOnPassedBack(Runnable handler) {
        passedBackButton.setOnAction(event -> handler.run());
    }

    public void showPassBackPrompt(String playerName) {
        passBackName = playerName;
        renderPassBackLabel();
        setShown(giveSection, false);
        setShown(passBackSection, true);
    }

    public void setOnStealChosen(Runnable handler) {
        stealChosenHandler = handler;
    }

    public void showStealPrompt(String targetName, int handSize) {
        stealTargetName = targetName;
        renderStealLabel();
        stealPane.getChildren().clear();
        for (int i = 0; i < handSize; i++) {
            Button faceDownCard = new Button(FACE_DOWN_CARD);
            faceDownCard.setOnAction(event -> stealChosenHandler.run());
            stealPane.getChildren().add(faceDownCard);
        }
        setShown(targetSection, false);
        setShown(stealSection, true);
    }

    public List<CardType> getSelectedCards() {
        List<CardType> selected = new ArrayList<>();
        for (int i = 0; i < cardButtons.size(); i++) {
            if (cardButtons.get(i).isSelected()) {
                selected.add(shownHand.get(i));
            }
        }
        return selected;
    }

    public void showReinsertPrompt(int maxPosition) {
        shownMaxPosition = maxPosition;
        renderReinsertLabel();
        positionField.clear();
        setShown(playButton, false);
        setShown(drawButton, false);
        setShown(reinsertSection, true);
        setShown(futureLabel, false);
        setShown(receivedLabel, false);
        setShown(targetSection, false);
        setShown(stealSection, false);
        setShown(passToTargetSection, false);
        setShown(giveSection, false);
        setShown(passBackSection, false);
    }

    public String getEnteredPosition() {
        return positionField.getText();
    }

    public void showEliminated(String playerName) {
        eliminatedPlayerName = playerName;
        renderEliminatedLabel();
        setShown(eliminatedLabel, true);
    }

    public void showWinner(String playerName) {
        winnerName = playerName;
        renderWinnerLabel();
        setShown(winnerLabel, true);
        setShown(turnLabel, false);
        setShown(turnsRemainingLabel, false);
        setShown(showHandButton, false);
        setShown(handPane, false);
        setShown(playButton, false);
        setShown(drawButton, false);
        setShown(reinsertSection, false);
        setShown(futureLabel, false);
        setShown(receivedLabel, false);
        setShown(targetSection, false);
        setShown(stealSection, false);
        setShown(passToTargetSection, false);
        setShown(giveSection, false);
        setShown(passBackSection, false);
    }

    public void showError(String message) {
        errorLabel.setText(message);
        setShown(errorLabel, true);
    }

    public void clearError() {
        errorLabel.setText("");
        setShown(errorLabel, false);
    }

    public void updateText(ResourceBundle bundle) {
        for (CardType card : CardType.values()) {
            cardNames.put(card, bundle.getString(CARD_KEY_PREFIX + card.name()));
        }
        currentTurnPattern = bundle.getString(CURRENT_TURN_KEY);
        showHandButton.setText(bundle.getString(SHOW_HAND_KEY));
        playButton.setText(bundle.getString(PLAY_KEY));
        drawButton.setText(bundle.getString(DRAW_KEY));
        reinsertPromptPattern = bundle.getString(REINSERT_PROMPT_KEY);
        reinsertButton.setText(bundle.getString(REINSERT_CONFIRM_KEY));
        eliminatedPattern = bundle.getString(ELIMINATED_KEY);
        winnerPattern = bundle.getString(WINNER_KEY);
        futurePattern = bundle.getString(FUTURE_KEY);
        receivedPattern = bundle.getString(RECEIVED_KEY);
        targetLabel.setText(bundle.getString(TARGET_PROMPT_KEY));
        stealPromptPattern = bundle.getString(STEAL_PROMPT_KEY);
        passToTargetPattern = bundle.getString(PASS_TO_TARGET_KEY);
        passedToTargetButton.setText(bundle.getString(CONTINUE_KEY));
        givePromptPattern = bundle.getString(GIVE_PROMPT_KEY);
        passBackPattern = bundle.getString(PASS_BACK_KEY);
        passedBackButton.setText(bundle.getString(CONTINUE_KEY));
        turnsRemainingPattern = bundle.getString(TURNS_REMAINING_KEY);
        renderTurnLabel();
        renderHand();
        renderReinsertLabel();
        renderEliminatedLabel();
        renderWinnerLabel();
        renderFutureLabel();
        renderReceivedLabel();
        renderTurnsRemainingLabel();
        renderStealLabel();
        renderPassToTargetLabel();
        renderGiveLabel();
        renderPassBackLabel();
    }

    private void renderTurnLabel() {
        turnLabel.setText(MessageFormat.format(currentTurnPattern, shownPlayerName));
    }

    private void renderReinsertLabel() {
        reinsertLabel.setText(MessageFormat.format(reinsertPromptPattern, shownMaxPosition));
    }

    private void renderEliminatedLabel() {
        eliminatedLabel.setText(MessageFormat.format(eliminatedPattern, eliminatedPlayerName));
    }

    private void renderWinnerLabel() {
        winnerLabel.setText(MessageFormat.format(winnerPattern, winnerName));
    }

    private void renderFutureLabel() {
        List<String> names = new ArrayList<>();
        for (CardType card : shownFuture) {
            names.add(cardNames.get(card));
        }
        futureLabel.setText(MessageFormat.format(futurePattern,
                String.join(CARD_SEPARATOR, names)));
    }

    private void renderReceivedLabel() {
        receivedLabel.setText(MessageFormat.format(receivedPattern, cardNames.get(receivedCard)));
    }

    private void renderTurnsRemainingLabel() {
        turnsRemainingLabel.setText(MessageFormat.format(turnsRemainingPattern, turnsRemaining));
    }

    private void renderStealLabel() {
        stealLabel.setText(MessageFormat.format(stealPromptPattern, stealTargetName));
    }

    private void renderPassToTargetLabel() {
        passToTargetLabel.setText(MessageFormat.format(passToTargetPattern, passTargetName));
    }

    private void renderGiveLabel() {
        giveLabel.setText(MessageFormat.format(givePromptPattern, giverName));
    }

    private void renderPassBackLabel() {
        passBackLabel.setText(MessageFormat.format(passBackPattern, passBackName));
    }

    private void renderHand() {
        handPane.setDisable(false);
        handPane.getChildren().clear();
        cardButtons.clear();
        for (CardType card : shownHand) {
            ToggleButton cardButton = new ToggleButton(cardNames.get(card));
            cardButtons.add(cardButton);
            handPane.getChildren().add(cardButton);
        }
    }

    private static void setShown(Node node, boolean shown) {
        node.setVisible(shown);
        node.setManaged(shown);
    }
}
