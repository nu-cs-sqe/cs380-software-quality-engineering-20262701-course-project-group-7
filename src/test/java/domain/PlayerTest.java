package domain;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.List;
import org.junit.jupiter.api.Test;


public class PlayerTest {
    @Test
    void getPlayerName_returnsAlice() {
        Player player = new Player("Alice");
        assertSame("Alice", player.getName());
    }

    @Test
    void getPlayerName_returnsA() {
        Player player = new Player("A");
        assertSame("A", player.getName());
    }

    @Test
    void addDefuseOnEmptyHand_sizeOne() {
        Player player = new Player("Alice");
        player.addToHand(CardType.DEFUSE);

        assertEquals(1, player.getHandSize());
        assertEquals(CardType.DEFUSE, player.getHand().get(0));
    }

    @Test
    void addTwoCardsOnEmptyHand_returnTwo() {
        Player player = new Player("Alice");
        player.addToHand(CardType.DEFUSE);
        player.addToHand(CardType.ATTACK);

        assertEquals(2, player.getHandSize());
        assertEquals(List.of(CardType.DEFUSE, CardType.ATTACK), player.getHand());

    }

    @Test
    void addDuplicateCardsOnEmptyHand_returnTwo() {
        Player player = new Player("Alice");
        player.addToHand(CardType.DEFUSE);
        player.addToHand(CardType.DEFUSE);

        assertEquals(2, player.getHandSize());
        assertEquals(2, player.countInHand(CardType.DEFUSE));
    }



    @Test
    void countEmptyHand_returnZero() {
        Player player = new Player("Alice");

        assertEquals(0, player.countInHand(CardType.DEFUSE));
    }

    @Test
    void countDefuseOnAttackHand_returnZero() {
        Player player = new Player("Alice");
        player.addToHand(CardType.ATTACK);

        assertEquals(0, player.countInHand(CardType.DEFUSE));
    }

    @Test
    void countDefuseAttackOnDiffuseAttackHand_returnOne() {
        Player player = new Player("Alice");
        player.addToHand(CardType.DEFUSE);
        player.addToHand(CardType.ATTACK);

        assertEquals(1, player.countInHand(CardType.DEFUSE));
        assertEquals(1, player.countInHand(CardType.ATTACK));
    }

    @Test
    void countDuplicateDefuse_returnTwo() {
        Player player = new Player("Alice");
        player.addToHand(CardType.DEFUSE);
        player.addToHand(CardType.ATTACK);
        player.addToHand(CardType.DEFUSE);

        assertEquals(2, player.countInHand(CardType.DEFUSE));
        assertEquals(List.of(CardType.DEFUSE, CardType.ATTACK, CardType.DEFUSE), player.getHand());
    }

    @Test
    void countWholeHand_returnTwo() {
        Player player = new Player("Alice");
        player.addToHand(CardType.ATTACK);
        player.addToHand(CardType.ATTACK);

        assertEquals(2, player.countInHand(CardType.ATTACK));
        assertEquals(List.of(CardType.ATTACK, CardType.ATTACK), player.getHand());
    }


    @Test
    void getHandOnNewPlayer_returnZero() {
        Player player = new Player("Alice");

        assertEquals(0, player.getHand().size());
    }

    @Test
    void getHandOnOneCardHand_returnHand() {
        Player player = new Player("Alice");
        player.addToHand(CardType.DEFUSE);

        assertEquals(List.of(CardType.DEFUSE), player.getHand());
    }

    @Test
    void getHandOnTwoCardHand_returnHand() {
        Player player = new Player("Alice");

        player.addToHand(CardType.ATTACK);
        player.addToHand(CardType.DEFUSE);
        List<CardType> result = player.getHand();
        assertEquals(List.of(CardType.ATTACK, CardType.DEFUSE), result);

        result.add(CardType.DEFUSE);
        assertEquals(2, player.getHandSize());
    }

    @Test
    void getEmptyHandSize_returnZero() {
        Player player = new Player("Alice");

        assertEquals(0, player.getHandSize());
    }

    // BVA Method 6, TC1
    @Test
    void removeFromHand_oneCardHand_emptiesHand() {
        Player player = createPlayerWith(CardType.DEFUSE);

        player.removeFromHand(CardType.DEFUSE);

        assertEquals(0, player.getHandSize());
    }

    // BVA Method 6, TC2
    @Test
    void removeFromHand_cardIsFirst_keepsOtherCardsInOrder() {
        Player player = createPlayerWith(CardType.DEFUSE, CardType.ATTACK, CardType.SKIP);

        player.removeFromHand(CardType.DEFUSE);

        assertEquals(List.of(CardType.ATTACK, CardType.SKIP), player.getHand());
    }

    // BVA Method 6, TC3
    @Test
    void removeFromHand_cardIsLast_keepsOtherCardsInOrder() {
        Player player = createPlayerWith(CardType.ATTACK, CardType.SKIP, CardType.DEFUSE);

        player.removeFromHand(CardType.DEFUSE);

        assertEquals(List.of(CardType.ATTACK, CardType.SKIP), player.getHand());
    }

    // BVA Method 6, TC4
    @Test
    void removeFromHand_twoCopies_removesOnlyOne() {
        Player player = createPlayerWith(CardType.DEFUSE, CardType.ATTACK, CardType.DEFUSE);

        player.removeFromHand(CardType.DEFUSE);

        assertEquals(2, player.getHandSize());
        assertEquals(1, player.countInHand(CardType.DEFUSE));
    }

    // BVA Method 7, TC1
    @Test
    void discardHand_emptyHand_returnsEmptyList() {
        Player player = createPlayerWith();

        List<CardType> discarded = player.discardHand();

        assertEquals(List.of(), discarded);
        assertEquals(0, player.getHandSize());
    }

    // BVA Method 7, TC2
    @Test
    void discardHand_oneCardHand_returnsCardAndEmptiesHand() {
        Player player = createPlayerWith(CardType.DEFUSE);

        List<CardType> discarded = player.discardHand();

        assertEquals(List.of(CardType.DEFUSE), discarded);
        assertEquals(0, player.getHandSize());
    }

    // BVA Method 7, TC3
    @Test
    void discardHand_cardsWithDuplicates_returnsAllInHandOrder() {
        Player player = createPlayerWith(CardType.ATTACK, CardType.SKIP, CardType.ATTACK);

        List<CardType> discarded = player.discardHand();

        assertEquals(List.of(CardType.ATTACK, CardType.SKIP, CardType.ATTACK), discarded);
        assertEquals(0, player.getHandSize());
    }

    private Player createPlayerWith(CardType... cards) {
        Player player = new Player("Alice");
        for (CardType card : cards) {
            player.addToHand(card);
        }
        return player;
    }
}

