package domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class F1Tests {

    // F1-01 to F1-06, one row for each.
    // Columns: players, seed, Kittens in deck, Defuses in hands and deck, deck size.
    @ParameterizedTest
    @CsvSource({
        "2, 0, 1, 4, 35",
        "2, 7, 1, 4, 35",
        "3, 0, 2, 5, 29",
        "4, 0, 3, 6, 23",
        "5, 0, 4, 6, 16",
        "5, 7, 4, 6, 16"
    })
    void setupMeetsUseCasePostconditions(int players, long seed, int kittensInDeck,
            int totalDefuses, int deckSize) {
        Deck deck = Deck.createStandardDeck(new Random(seed));
        List<String> names = namesFor(players);
        Game game = new Game(deck, names, new Random(seed));

        game.setup();

        assertTrue(game.isSetUp());
        assertHands(game.getPlayers());
        assertEquals(kittensInDeck, deck.count(CardType.EXPLODING_KITTEN));
        assertEquals(deckSize, deck.size());
        assertEquals(totalDefuses, defusesInHands(game.getPlayers())
                + deck.count(CardType.DEFUSE));
        assertTurnOrder(game, names);
    }

    private void assertHands(List<Player> players) {
        for (Player player : players) {
            assertEquals(8, player.getHandSize());
            assertEquals(CardType.DEFUSE, player.getHand().get(0));
            assertEquals(0, player.countInHand(CardType.EXPLODING_KITTEN));
        }
    }

    private void assertTurnOrder(Game game, List<String> names) {
        List<Player> players = game.getPlayers();
        for (int i = 0; i < names.size(); i++) {
            assertEquals(names.get(i), players.get(i).getName());
        }
        assertSame(players.get(0), game.getCurrentPlayer());
    }

    private int defusesInHands(List<Player> players) {
        int defuses = 0;
        for (Player player : players) {
            defuses += player.countInHand(CardType.DEFUSE);
        }
        return defuses;
    }

    private List<String> namesFor(int players) {
        List<String> names = new ArrayList<>();
        for (int i = 1; i <= players; i++) {
            names.add("Player " + i);
        }
        return names;
    }
}
