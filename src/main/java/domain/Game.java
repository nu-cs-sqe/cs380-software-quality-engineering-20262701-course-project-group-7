package domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Game {

    private static final int INITIAL_HAND_SIZE = 7;
    private static final int MAX_EXTRA_DEFUSES = 2;
    private static final int ATTACK_TURNS = 2;
    private static final String INSUFFICIENT_DECK_MESSAGE =
            "Deck does not contain enough cards for setup.";
    private static final String ALREADY_SET_UP_MESSAGE = "Game has already been set up.";
    private static final String NOT_SET_UP_MESSAGE = "Game has not been set up.";
    private static final int SEE_THE_FUTURE_COUNT = 3;
    private static final int MIN_CARDS_FOR_FLIP = 2;

    private final Deck deck;
    private final Random random;
    private final List<Player> players;
    private final DiscardPile discardPile;
    private boolean isSetUp = false;
    private List<Player> remainingPlayers;
    private int currentPlayerIndex;
    private int turnsOwed;

    public Game(Deck deck, List<String> playerNames, Random random) {
        this.deck = deck;
        this.random = random;
        this.players = createPlayers(playerNames);
        this.discardPile = new DiscardPile();
    }

    public void setup() {
        if (isSetUp) {
            throw new IllegalStateException(ALREADY_SET_UP_MESSAGE);
        }
        validateDeckForSetup();
        int removedDefuses = removeSpecialCards();
        giveGuaranteedDefuses();
        returnExtraDefuses(removedDefuses);
        deck.shuffle();
        dealInitialCards();
        returnExplodingKittens();
        deck.shuffle();
        isSetUp = true;
        remainingPlayers = new ArrayList<>(players);
        currentPlayerIndex = 0;
    }

    public boolean isSetUp() {
        return isSetUp;
    }

    public List<Player> getPlayers() {
        requireSetUp();
        return List.copyOf(players);
    }

    public Player getCurrentPlayer() {
        requireSetUp();
        return remainingPlayers.get(currentPlayerIndex);
    }

    public List<Player> getRemainingPlayers() {
        return List.copyOf(remainingPlayers);
    }

    public int getTurnsOwed() {
        return turnsOwed;
    }

    public DrawResult drawCard() {
        CardType card = deck.draw();
        Player current = getCurrentPlayer();
        if (card != CardType.EXPLODING_KITTEN) {
            current.addToHand(card);
            endTurn();
            return DrawResult.CARD_ADDED;
        }
        if (current.countInHand(CardType.DEFUSE) > 0) {
            return DrawResult.DEFUSE_NEEDED;
        }
        eliminate(current);
        return DrawResult.PLAYER_ELIMINATED;
    }

    public void reinsertExplodingKitten(int position) {
        discardFromHand(CardType.DEFUSE);
        deck.insertAt(CardType.EXPLODING_KITTEN, position);
        endTurn();
    }

    public void endTurn() {
        if (turnsOwed > 1) {
            turnsOwed--;
            return;
        }
        passTurnToNextPlayer(0);
    }

    public void eliminate(Player player) {
        discardPile.addAll(player.discardHand());
        remainingPlayers.remove(player);
        if (currentPlayerIndex >= remainingPlayers.size()) {
            currentPlayerIndex = 0;
        }
        turnsOwed = 0;
    }

    public boolean isGameOver() {
        return remainingPlayers.size() == 1;
    }

    public Player getWinner() {
        return getRemainingPlayers().get(0);
    }

    public int getDrawPileSize() {
        return deck.size();
    }

    public List<CardType> getDiscardedCards() {
        return discardPile.getCards();
    }

    public void playConceal() {
        discardFromHand(CardType.CONCEAL);
        int bottom = deck.size() - 1;
        if (bottom > 0) {
            deck.moveCard(0, bottom);
        }
    }

    public void playShuffle() {
        discardFromHand(CardType.SHUFFLE);
        deck.shuffle();
    }

    public void playWinPair() {
        discardFromHand(CardType.DR_YIJI);
        discardFromHand(CardType.UNCLE_BOB);
        Player winner = getCurrentPlayer();
        remainingPlayers.removeIf(player -> player != winner);
        currentPlayerIndex = 0;
    }

    public void playAttack() {
        discardFromHand(CardType.ATTACK);
        passTurnToNextPlayer(turnsOwed + ATTACK_TURNS);
    }

    public void playSkip() {
        discardFromHand(CardType.SKIP);
        endTurn();
    }

    public boolean playDumpsterDive() {
        discardFromHand(CardType.DUMPSTER_DIVE);
        if (!discardPile.remove(CardType.DEFUSE)) {
            return false;
        }
        getCurrentPlayer().addToHand(CardType.DEFUSE);
        return true;
    }

    public void playFavor(Player target, CardType card) {
        discardFromHand(CardType.FAVOR);
        takeCardFrom(target, card);
    }

    public CardType playCatPair(CardType cat, Player target) {
        discardFromHand(cat);
        discardFromHand(cat);
        int index = random.nextInt(target.getHandSize());
        CardType taken = target.getHand().get(index);
        takeCardFrom(target, taken);
        return taken;
    }

    public List<CardType> playSeeTheFuture() {
        discardFromHand(CardType.SEE_THE_FUTURE);
        return deck.peekTop(SEE_THE_FUTURE_COUNT);
    }

    public void playFlip() {
        discardFromHand(CardType.FLIP);
        if (getDrawPileSize() >= MIN_CARDS_FOR_FLIP) {
            deck.moveCard(0, 1);
        }
    }

    private void takeCardFrom(Player target, CardType card) {
        target.removeFromHand(card);
        getCurrentPlayer().addToHand(card);
    }

    private List<Player> createPlayers(List<String> names) {
        List<Player> newPlayers = new ArrayList<>();
        for (String name : names) {
            newPlayers.add(new Player(name));
        }
        return newPlayers;
    }

    private void validateDeckForSetup() {
        int defuses = deck.count(CardType.DEFUSE);
        int kittens = deck.count(CardType.EXPLODING_KITTEN);
        int ordinaryCards = deck.size() - defuses - kittens;
        int extraDefuses = Math.min(MAX_EXTRA_DEFUSES, defuses - players.size());
        int drawableCards = ordinaryCards + extraDefuses;
        if (defuses < players.size() || kittens < players.size() - 1
                || drawableCards < INITIAL_HAND_SIZE * players.size()) {
            throw new IllegalStateException(INSUFFICIENT_DECK_MESSAGE);
        }
    }

    private int removeSpecialCards() {
        deck.removeAll(CardType.EXPLODING_KITTEN);
        return deck.removeAll(CardType.DEFUSE);
    }

    private void giveGuaranteedDefuses() {
        for (Player player : players) {
            player.addToHand(CardType.DEFUSE);
        }
    }

    private void returnExtraDefuses(int removedDefuses) {
        int extraDefuses = Math.min(MAX_EXTRA_DEFUSES, removedDefuses - players.size());
        deck.add(CardType.DEFUSE, extraDefuses);
    }

    private void dealInitialCards() {
        for (Player player : players) {
            for (int i = 0; i < INITIAL_HAND_SIZE; i++) {
                player.addToHand(deck.draw());
            }
        }
    }

    private void requireSetUp() {
        if (!isSetUp) {
            throw new IllegalStateException(NOT_SET_UP_MESSAGE);
        }
    }

    private void returnExplodingKittens() {
        deck.add(CardType.EXPLODING_KITTEN, players.size() - 1);
    }

    private void passTurnToNextPlayer(int nextTurnsOwed) {
        currentPlayerIndex = (currentPlayerIndex + 1) % remainingPlayers.size();
        turnsOwed = nextTurnsOwed;
    }

    void discardFromHand(CardType card) {
        getCurrentPlayer().removeFromHand(card);
        discardPile.add(card);
    }
}
