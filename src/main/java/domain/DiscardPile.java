package domain;

import java.util.ArrayList;
import java.util.List;

public final class DiscardPile {
    private final List<CardType> cards = new ArrayList<>();

    public int size() {
        return cards.size();
    }

    public List<CardType> getCards() {
        // Callers may keep this snapshot across turns without seeing later discards.
        return List.copyOf(cards);
    }

    public void add(CardType card) {
        cards.add(card);
    }

    public void addAll(List<CardType> discardedCards) {
        cards.addAll(discardedCards);
    }

    public boolean remove(CardType card) {
        return cards.remove(card);
    }
}