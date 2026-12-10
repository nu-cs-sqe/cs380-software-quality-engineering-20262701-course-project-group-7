package domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.Random;
import org.easymock.EasyMock;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class DeckTest {

    private Random mockRandom;

    @BeforeEach
    public void setUp() {
        mockRandom = EasyMock.createMock(Random.class);
    }

    // BVA Method 1, TC1
    @Test
    public void size_emptyDeck_returnsZero() {
        Deck deck = createDeckWith();

        assertEquals(0, deck.size());
    }

    // BVA Method 1, TC2
    @Test
    public void size_oneCard_returnsOne() {
        Deck deck = createDeckWith(CardType.ATTACK);

        assertEquals(1, deck.size());
    }

    // BVA Method 1, TC3
    @Test
    public void size_threeCards_returnsThree() {
        Deck deck = createDeckWith(CardType.ATTACK, CardType.SKIP, CardType.FAVOR);

        assertEquals(3, deck.size());
    }

    // BVA Method 2, TC2
    @Test
    public void add_zeroCards_leavesDeckEmpty() {
        Deck deck = createDeckWith();

        deck.add(CardType.UNCLE_BOB, 0);

        assertEquals(0, deck.size());
    }

    // BVA Method 3, TC1
    @Test
    public void draw_emptyDeck_throwsIllegalStateException() {
        Deck deck = createDeckWith();

        IllegalStateException exception = assertThrows(IllegalStateException.class, deck::draw);
        assertEquals("Cannot draw from an empty deck.", exception.getMessage());
    }

    // BVA Method 3, TC2
    @Test
    public void draw_oneCard_returnsItAndEmptiesDeck() {
        Deck deck = createDeckWith(CardType.FAVOR);

        assertEquals(CardType.FAVOR, deck.draw());
        assertEquals(0, deck.size());
    }

    // BVA Method 3, TC3
    @Test
    public void draw_threeCards_returnsTopCard() {
        Deck deck = createDeckWith(CardType.SKIP, CardType.ATTACK, CardType.FAVOR);

        assertEquals(CardType.SKIP, deck.draw());
        assertEquals(2, deck.size());
    }

    // BVA Method 3, TC4
    @Test
    public void draw_untilEmpty_returnsCardsInOrderThenThrows() {
        Deck deck = createDeckWith(CardType.SKIP, CardType.ATTACK, CardType.FAVOR);

        assertEquals(CardType.SKIP, deck.draw());
        assertEquals(CardType.ATTACK, deck.draw());
        assertEquals(CardType.FAVOR, deck.draw());
        IllegalStateException exception = assertThrows(IllegalStateException.class, deck::draw);
        assertEquals("Cannot draw from an empty deck.", exception.getMessage());
    }

    // BVA Method 3, TC7
    @Test
    public void draw_oneOfEachType_returnsEveryTypeInOrder() {
        Deck deck = createDeckWith(CardType.values());

        for (CardType expected : CardType.values()) {
            assertEquals(expected, deck.draw());
        }
    }

    // BVA Method 2, TC3
    @Test
    public void add_oneCardToEmptyDeck_drawReturnsThatCard() {
        Deck deck = createDeckWith();

        deck.add(CardType.CONCEAL, 1);

        assertEquals(1, deck.size());
        assertEquals(CardType.CONCEAL, deck.draw());
    }

    // BVA Method 2, TC4
    @Test
    public void add_threeCardsToNonEmptyDeck_addsThemToTheBottom() {
        Deck deck = createDeckWith(CardType.SKIP);

        deck.add(CardType.FLIP, 3);

        assertEquals(4, deck.size());
        assertEquals(CardType.SKIP, deck.draw());
        assertEquals(CardType.FLIP, deck.draw());
        assertEquals(CardType.FLIP, deck.draw());
        assertEquals(CardType.FLIP, deck.draw());
    }

    // BVA Method 2, TC1
    @Test
    public void add_negativeNumberOfCards_throwsAndLeavesDeckUnchanged() {
        Deck deck = createDeckWith(CardType.SKIP);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> deck.add(CardType.DR_YIJI, -1));
        assertEquals("Number of cards must not be negative.", exception.getMessage());
        assertEquals(1, deck.size());
        assertEquals(CardType.SKIP, deck.draw());
    }

    // BVA Method 4, TC1
    @Test
    public void count_emptyDeck_returnsZero() {
        Deck deck = createDeckWith();

        assertEquals(0, deck.count(CardType.FLIP));
    }

    // BVA Method 4, TC2
    @Test
    public void count_oneMatchingCard_returnsOne() {
        Deck deck = createDeckWith(CardType.CONCEAL);

        assertEquals(1, deck.count(CardType.CONCEAL));
    }

    // BVA Method 4, TC3
    @Test
    public void count_noMatchingCard_returnsZero() {
        Deck deck = createDeckWith(CardType.ATTACK, CardType.SKIP);

        assertEquals(0, deck.count(CardType.DEFUSE));
    }

    // BVA Method 4, TC4
    @Test
    public void count_matchOnTop_returnsOne() {
        Deck deck = createDeckWith(CardType.DR_YIJI, CardType.ATTACK, CardType.SKIP);

        assertEquals(1, deck.count(CardType.DR_YIJI));
    }

    // BVA Method 4, TC5
    @Test
    public void count_matchAtBottom_returnsOne() {
        Deck deck = createDeckWith(CardType.ATTACK, CardType.SKIP, CardType.UNCLE_BOB);

        assertEquals(1, deck.count(CardType.UNCLE_BOB));
    }

    // BVA Method 4, TC6
    @Test
    public void count_twoMatchingCards_returnsTwo() {
        Deck deck = createDeckWith(CardType.DEFUSE, CardType.ATTACK, CardType.DEFUSE);

        assertEquals(2, deck.count(CardType.DEFUSE));
    }

    // BVA Method 4, TC7
    @Test
    public void count_everyCardMatches_returnsDeckSize() {
        Deck deck = createDeckWith(CardType.DUMPSTER_DIVE, CardType.DUMPSTER_DIVE,
                CardType.DUMPSTER_DIVE);

        assertEquals(3, deck.count(CardType.DUMPSTER_DIVE));
    }

    // BVA Method 4, TC8
    @Test
    public void count_explodingKittenOnTop_returnsOne() {
        Deck deck = createDeckWith(CardType.EXPLODING_KITTEN, CardType.DEFUSE);

        assertEquals(1, deck.count(CardType.EXPLODING_KITTEN));
    }

    // BVA Method 4, TC9
    @Test
    public void count_twoDefusesAtBottom_returnsTwo() {
        Deck deck = createDeckWith(CardType.ATTACK, CardType.DEFUSE, CardType.DEFUSE);

        assertEquals(2, deck.count(CardType.DEFUSE));
    }

    // BVA Method 4, TC10
    @Test
    public void count_onlyCardIsAttack_returnsOne() {
        Deck deck = createDeckWith(CardType.ATTACK);

        assertEquals(1, deck.count(CardType.ATTACK));
    }

    // BVA Method 4, TC11
    @Test
    public void count_threeSkips_returnsThree() {
        Deck deck = createDeckWith(CardType.SKIP, CardType.FAVOR, CardType.SKIP, CardType.SKIP);

        assertEquals(3, deck.count(CardType.SKIP));
    }

    // BVA Method 4, TC12
    @Test
    public void count_noFavor_returnsZero() {
        Deck deck = createDeckWith(CardType.ATTACK, CardType.SKIP);

        assertEquals(0, deck.count(CardType.FAVOR));
    }

    // BVA Method 4, TC13
    @Test
    public void count_shuffleAtBottom_returnsOne() {
        Deck deck = createDeckWith(CardType.FAVOR, CardType.SHUFFLE);

        assertEquals(1, deck.count(CardType.SHUFFLE));
    }

    // BVA Method 4, TC14
    @Test
    public void count_onlySeeTheFutures_returnsTwo() {
        Deck deck = createDeckWith(CardType.SEE_THE_FUTURE, CardType.SEE_THE_FUTURE);

        assertEquals(2, deck.count(CardType.SEE_THE_FUTURE));
    }

    // BVA Method 4, TC15
    @Test
    public void count_noShuffleInEmptyDeck_returnsZero() {
        Deck deck = createDeckWith();

        assertEquals(0, deck.count(CardType.SHUFFLE));
    }

    // BVA Method 4, TC16
    @Test
    public void count_twoTacocats_returnsTwo() {
        Deck deck = createDeckWith(CardType.TACOCAT, CardType.CATTERMELON, CardType.TACOCAT);

        assertEquals(2, deck.count(CardType.TACOCAT));
    }

    // BVA Method 4, TC17
    @Test
    public void count_cattermelonAtBottom_returnsOne() {
        Deck deck = createDeckWith(CardType.TACOCAT, CardType.CATTERMELON);

        assertEquals(1, deck.count(CardType.CATTERMELON));
    }

    // BVA Method 4, TC18
    @Test
    public void count_hairyPotatoCatInMiddle_returnsOne() {
        Deck deck = createDeckWith(
                CardType.BEARD_CAT, CardType.HAIRY_POTATO_CAT, CardType.BEARD_CAT);

        assertEquals(1, deck.count(CardType.HAIRY_POTATO_CAT));
    }

    // BVA Method 4, TC20
    @Test
    public void count_oneOfEachType_returnsOneRainbowRalphingCat() {
        Deck deck = createDeckWith(CardType.values());

        assertEquals(1, deck.count(CardType.RAINBOW_RALPHING_CAT));
    }

    // BVA Method 2, TC5
    @Test
    public void add_officialCountOfExplodingKittenToEmptyDeck_addsAllCards() {
        Deck deck = createDeckWith();

        deck.add(CardType.EXPLODING_KITTEN, 4);

        assertEquals(4, deck.size());
        assertEquals(4, deck.count(CardType.EXPLODING_KITTEN));
    }

    // BVA Method 2, TC6
    @Test
    public void add_officialCountOfDefuseToNonEmptyDeck_addsAllCards() {
        Deck deck = createDeckWith(CardType.ATTACK);

        deck.add(CardType.DEFUSE, 6);

        assertEquals(7, deck.size());
        assertEquals(6, deck.count(CardType.DEFUSE));
        assertEquals(CardType.ATTACK, deck.draw());
    }

    // BVA Method 2, TC7
    @Test
    public void add_officialCountOfAttackToNonEmptyDeck_addsAllCards() {
        Deck deck = createDeckWith(CardType.SKIP, CardType.FAVOR);

        deck.add(CardType.ATTACK, 4);

        assertEquals(6, deck.size());
        assertEquals(4, deck.count(CardType.ATTACK));
        assertEquals(CardType.SKIP, deck.draw());
    }

    // BVA Method 2, TC8
    @Test
    public void add_officialCountOfSkipToEmptyDeck_addsAllCards() {
        Deck deck = createDeckWith();

        deck.add(CardType.SKIP, 4);

        assertEquals(4, deck.size());
        assertEquals(4, deck.count(CardType.SKIP));
    }

    // BVA Method 2, TC9
    @Test
    public void add_officialCountOfFavorToNonEmptyDeck_addsAllCards() {
        Deck deck = createDeckWith(CardType.CATTERMELON);

        deck.add(CardType.FAVOR, 4);

        assertEquals(5, deck.size());
        assertEquals(4, deck.count(CardType.FAVOR));
        assertEquals(CardType.CATTERMELON, deck.draw());
    }

    // BVA Method 2, TC10
    @Test
    public void add_officialCountOfShuffleToNonEmptyDeck_addsAllCards() {
        Deck deck = createDeckWith(CardType.DEFUSE, CardType.DEFUSE);

        deck.add(CardType.SHUFFLE, 4);

        assertEquals(6, deck.size());
        assertEquals(4, deck.count(CardType.SHUFFLE));
        assertEquals(CardType.DEFUSE, deck.draw());
    }

    // BVA Method 2, TC11
    @Test
    public void add_officialCountOfSeeTheFutureToEmptyDeck_addsAllCards() {
        Deck deck = createDeckWith();

        deck.add(CardType.SEE_THE_FUTURE, 5);

        assertEquals(5, deck.size());
        assertEquals(5, deck.count(CardType.SEE_THE_FUTURE));
    }

    // BVA Method 2, TC12
    @Test
    public void add_fiveDumpsterDivesToNonEmptyDeck_addsAllCards() {
        Deck deck = createDeckWith(CardType.TACOCAT);

        deck.add(CardType.DUMPSTER_DIVE, 5);

        assertEquals(6, deck.size());
        assertEquals(5, deck.count(CardType.DUMPSTER_DIVE));
        assertEquals(CardType.TACOCAT, deck.draw());
    }

    // BVA Method 2, TC13
    @Test
    public void add_officialCountOfTacocatToNonEmptyDeck_addsAllCards() {
        Deck deck = createDeckWith(CardType.ATTACK, CardType.SKIP, CardType.FAVOR);

        deck.add(CardType.TACOCAT, 4);

        assertEquals(7, deck.size());
        assertEquals(4, deck.count(CardType.TACOCAT));
        assertEquals(CardType.ATTACK, deck.draw());
    }

    // BVA Method 2, TC14
    @Test
    public void add_officialCountOfCattermelonToEmptyDeck_addsAllCards() {
        Deck deck = createDeckWith();

        deck.add(CardType.CATTERMELON, 4);

        assertEquals(4, deck.size());
        assertEquals(4, deck.count(CardType.CATTERMELON));
    }

    // BVA Method 2, TC15
    @Test
    public void add_officialCountOfHairyPotatoCatToNonEmptyDeck_addsAllCards() {
        Deck deck = createDeckWith(CardType.BEARD_CAT);

        deck.add(CardType.HAIRY_POTATO_CAT, 4);

        assertEquals(5, deck.size());
        assertEquals(4, deck.count(CardType.HAIRY_POTATO_CAT));
        assertEquals(CardType.BEARD_CAT, deck.draw());
    }

    // BVA Method 2, TC16
    @Test
    public void add_officialCountOfBeardCatToNonEmptyDeck_addsAllCards() {
        Deck deck = createDeckWith(CardType.ATTACK, CardType.ATTACK);

        deck.add(CardType.BEARD_CAT, 4);

        assertEquals(6, deck.size());
        assertEquals(4, deck.count(CardType.BEARD_CAT));
        assertEquals(CardType.ATTACK, deck.draw());
    }

    // BVA Method 2, TC17
    @Test
    public void add_officialCountOfRainbowRalphingCatToNonEmptyDeck_addsAllCards() {
        Deck deck = createDeckWith(CardType.SHUFFLE);

        deck.add(CardType.RAINBOW_RALPHING_CAT, 4);

        assertEquals(5, deck.size());
        assertEquals(4, deck.count(CardType.RAINBOW_RALPHING_CAT));
        assertEquals(CardType.SHUFFLE, deck.draw());
    }

    // BVA Method 2, TC18
    @Test
    public void add_cardTypeAlreadyInDeck_countsAllCopies() {
        Deck deck = createDeckWith(CardType.DEFUSE, CardType.DEFUSE);

        deck.add(CardType.DEFUSE, 1);

        assertEquals(3, deck.size());
        assertEquals(3, deck.count(CardType.DEFUSE));
    }

    // BVA Method 3, TC6
    @Test
    public void draw_duplicateTopCards_removesOnlyOneCopy() {
        Deck deck = createDeckWith(CardType.SKIP, CardType.SKIP, CardType.ATTACK);

        assertEquals(CardType.SKIP, deck.draw());
        assertEquals(2, deck.size());
        assertEquals(1, deck.count(CardType.SKIP));
    }

    // BVA Method 5, TC1
    @Test
    public void removeAll_emptyDeck_returnsZero() {
        Deck deck = createDeckWith();

        assertEquals(0, deck.removeAll(CardType.FLIP));
        assertEquals(0, deck.size());
    }

    // BVA Method 5, TC2
    @Test
    public void removeAll_onlyCardMatches_emptiesDeck() {
        Deck deck = createDeckWith(CardType.CONCEAL);

        assertEquals(1, deck.removeAll(CardType.CONCEAL));
        assertEquals(0, deck.size());
    }

    // BVA Method 5, TC3
    @Test
    public void removeAll_noMatch_leavesDeckUnchanged() {
        Deck deck = createDeckWith(CardType.ATTACK, CardType.SKIP);

        assertEquals(0, deck.removeAll(CardType.DEFUSE));
        assertEquals(2, deck.size());
        assertEquals(CardType.ATTACK, deck.draw());
        assertEquals(CardType.SKIP, deck.draw());
    }

    // BVA Method 5, TC4
    @Test
    public void removeAll_matchOnTop_removesIt() {
        Deck deck = createDeckWith(CardType.DR_YIJI, CardType.ATTACK, CardType.SKIP);

        assertEquals(1, deck.removeAll(CardType.DR_YIJI));
        assertEquals(2, deck.size());
        assertEquals(CardType.ATTACK, deck.draw());
        assertEquals(CardType.SKIP, deck.draw());
    }

    // BVA Method 5, TC5
    @Test
    public void removeAll_matchAtBottom_removesIt() {
        Deck deck = createDeckWith(CardType.ATTACK, CardType.SKIP, CardType.UNCLE_BOB);

        assertEquals(1, deck.removeAll(CardType.UNCLE_BOB));
        assertEquals(2, deck.size());
        assertEquals(CardType.ATTACK, deck.draw());
        assertEquals(CardType.SKIP, deck.draw());
    }

    // BVA Method 5, TC6
    @Test
    public void removeAll_scatteredMatches_removesAllAndKeepsOrder() {
        Deck deck = createDeckWith(
                CardType.DEFUSE, CardType.ATTACK, CardType.DEFUSE, CardType.SKIP, CardType.DEFUSE);

        assertEquals(3, deck.removeAll(CardType.DEFUSE));
        assertEquals(2, deck.size());
        assertEquals(CardType.ATTACK, deck.draw());
        assertEquals(CardType.SKIP, deck.draw());
    }

    // BVA Method 5, TC7
    @Test
    public void removeAll_adjacentMatches_removesBoth() {
        Deck deck = createDeckWith(
                CardType.ATTACK, CardType.DEFUSE, CardType.DEFUSE, CardType.SKIP);

        assertEquals(2, deck.removeAll(CardType.DEFUSE));
        assertEquals(2, deck.size());
        assertEquals(CardType.ATTACK, deck.draw());
        assertEquals(CardType.SKIP, deck.draw());
    }

    // BVA Method 5, TC8
    @Test
    public void removeAll_allButOneMatch_leavesOneCard() {
        Deck deck = createDeckWith(CardType.DEFUSE, CardType.DEFUSE, CardType.ATTACK);

        assertEquals(2, deck.removeAll(CardType.DEFUSE));
        assertEquals(1, deck.size());
        assertEquals(CardType.ATTACK, deck.draw());
    }

    // BVA Method 5, TC9
    @Test
    public void removeAll_everyCardMatches_emptiesDeck() {
        Deck deck = createDeckWith(CardType.DUMPSTER_DIVE, CardType.DUMPSTER_DIVE);

        assertEquals(2, deck.removeAll(CardType.DUMPSTER_DIVE));
        assertEquals(0, deck.size());
    }

    // BVA Method 5, TC10
    @Test
    public void removeAll_explodingKitten_removesEveryCopy() {
        Deck deck = createDeckWith(CardType.EXPLODING_KITTEN, CardType.DEFUSE);

        assertEquals(1, deck.removeAll(CardType.EXPLODING_KITTEN));
        assertEquals(1, deck.size());
        assertEquals(CardType.DEFUSE, deck.draw());
    }

    // BVA Method 5, TC11
    @Test
    public void removeAll_defuse_removesEveryCopy() {
        Deck deck = createDeckWith(CardType.DEFUSE, CardType.ATTACK, CardType.DEFUSE);

        assertEquals(2, deck.removeAll(CardType.DEFUSE));
        assertEquals(1, deck.size());
        assertEquals(CardType.ATTACK, deck.draw());
    }

    // BVA Method 5, TC12
    @Test
    public void removeAll_attack_removesEveryCopy() {
        Deck deck = createDeckWith(CardType.ATTACK);

        assertEquals(1, deck.removeAll(CardType.ATTACK));
        assertEquals(0, deck.size());
    }

    // BVA Method 5, TC13
    @Test
    public void removeAll_skip_removesEveryCopy() {
        Deck deck = createDeckWith(CardType.SKIP, CardType.FAVOR, CardType.SKIP, CardType.SKIP);

        assertEquals(3, deck.removeAll(CardType.SKIP));
        assertEquals(1, deck.size());
        assertEquals(CardType.FAVOR, deck.draw());
    }

    // BVA Method 5, TC14
    @Test
    public void removeAll_favor_removesEveryCopy() {
        Deck deck = createDeckWith(CardType.ATTACK, CardType.SKIP);

        assertEquals(0, deck.removeAll(CardType.FAVOR));
        assertEquals(2, deck.size());
        assertEquals(CardType.ATTACK, deck.draw());
        assertEquals(CardType.SKIP, deck.draw());
    }

    // BVA Method 5, TC15
    @Test
    public void removeAll_shuffle_removesEveryCopy() {
        Deck deck = createDeckWith(CardType.FAVOR, CardType.SHUFFLE);

        assertEquals(1, deck.removeAll(CardType.SHUFFLE));
        assertEquals(1, deck.size());
        assertEquals(CardType.FAVOR, deck.draw());
    }

    // BVA Method 5, TC16
    @Test
    public void removeAll_seeTheFuture_removesEveryCopy() {
        Deck deck = createDeckWith(CardType.SEE_THE_FUTURE, CardType.SEE_THE_FUTURE);

        assertEquals(2, deck.removeAll(CardType.SEE_THE_FUTURE));
        assertEquals(0, deck.size());
    }

    // BVA Method 5, TC17
    @Test
    public void removeAll_noShuffleInEmptyDeck_returnsZero() {
        Deck deck = createDeckWith();

        assertEquals(0, deck.removeAll(CardType.SHUFFLE));
        assertEquals(0, deck.size());
    }

    // BVA Method 5, TC18
    @Test
    public void removeAll_tacocat_removesEveryCopy() {
        Deck deck = createDeckWith(CardType.TACOCAT, CardType.CATTERMELON, CardType.TACOCAT);

        assertEquals(2, deck.removeAll(CardType.TACOCAT));
        assertEquals(1, deck.size());
        assertEquals(CardType.CATTERMELON, deck.draw());
    }

    // BVA Method 5, TC19
    @Test
    public void removeAll_cattermelon_removesEveryCopy() {
        Deck deck = createDeckWith(CardType.TACOCAT, CardType.CATTERMELON, CardType.BEARD_CAT);

        assertEquals(1, deck.removeAll(CardType.CATTERMELON));
        assertEquals(2, deck.size());
        assertEquals(CardType.TACOCAT, deck.draw());
        assertEquals(CardType.BEARD_CAT, deck.draw());
    }

    // BVA Method 5, TC20
    @Test
    public void removeAll_hairyPotatoCat_removesEveryCopy() {
        Deck deck = createDeckWith(CardType.HAIRY_POTATO_CAT, CardType.BEARD_CAT,
                CardType.HAIRY_POTATO_CAT, CardType.HAIRY_POTATO_CAT);

        assertEquals(3, deck.removeAll(CardType.HAIRY_POTATO_CAT));
        assertEquals(1, deck.size());
        assertEquals(CardType.BEARD_CAT, deck.draw());
    }

    // BVA Method 5, TC22
    @Test
    public void removeAll_oneOfEachType_removesOnlyRainbowRalphingCat() {
        Deck deck = createDeckWith(CardType.values());

        assertEquals(1, deck.removeAll(CardType.RAINBOW_RALPHING_CAT));
        assertEquals(CardType.values().length - 1, deck.size());
        assertEquals(0, deck.count(CardType.RAINBOW_RALPHING_CAT));
    }

    // BVA Method 6, TC1
    @Test
    public void createStandardDeck_validRandom_creates56CardsWithoutShuffling() {
        Deck deck = createStandardDeck();

        assertEquals(56, deck.size());
    }

    // BVA Method 6, TC2
    @Test
    public void createStandardDeck_validRandom_contains4ExplodingKittenCards() {
        Deck deck = createStandardDeck();

        assertEquals(4, deck.count(CardType.EXPLODING_KITTEN));
    }

    // BVA Method 6, TC3
    @Test
    public void createStandardDeck_validRandom_contains6DefuseCards() {
        Deck deck = createStandardDeck();

        assertEquals(6, deck.count(CardType.DEFUSE));
    }

    // BVA Method 6, TC4
    @Test
    public void createStandardDeck_validRandom_contains4AttackCards() {
        Deck deck = createStandardDeck();

        assertEquals(4, deck.count(CardType.ATTACK));
    }

    // BVA Method 6, TC5
    @Test
    public void createStandardDeck_validRandom_contains4SkipCards() {
        Deck deck = createStandardDeck();

        assertEquals(4, deck.count(CardType.SKIP));
    }

    // BVA Method 6, TC6
    @Test
    public void createStandardDeck_validRandom_contains4FavorCards() {
        Deck deck = createStandardDeck();

        assertEquals(4, deck.count(CardType.FAVOR));
    }

    // BVA Method 6, TC7
    @Test
    public void createStandardDeck_validRandom_contains4ShuffleCards() {
        Deck deck = createStandardDeck();

        assertEquals(4, deck.count(CardType.SHUFFLE));
    }

    // BVA Method 6, TC8
    @Test
    public void createStandardDeck_validRandom_contains5SeeTheFutureCards() {
        Deck deck = createStandardDeck();

        assertEquals(5, deck.count(CardType.SEE_THE_FUTURE));
    }

    // BVA Method 6, TC9
    @Test
    public void createStandardDeck_validRandom_contains1ConcealCard() {
        Deck deck = createStandardDeck();

        assertEquals(1, deck.count(CardType.CONCEAL));
    }

    // BVA Method 6, TC10
    @Test
    public void createStandardDeck_validRandom_contains4TacocatCards() {
        Deck deck = createStandardDeck();

        assertEquals(4, deck.count(CardType.TACOCAT));
    }

    // BVA Method 6, TC11
    @Test
    public void createStandardDeck_validRandom_contains4CattermelonCards() {
        Deck deck = createStandardDeck();

        assertEquals(4, deck.count(CardType.CATTERMELON));
    }

    // BVA Method 6, TC12
    @Test
    public void createStandardDeck_validRandom_contains4HairyPotatoCatCards() {
        Deck deck = createStandardDeck();

        assertEquals(4, deck.count(CardType.HAIRY_POTATO_CAT));
    }

    // BVA Method 6, TC13
    @Test
    public void createStandardDeck_validRandom_contains4BeardCatCards() {
        Deck deck = createStandardDeck();

        assertEquals(4, deck.count(CardType.BEARD_CAT));
    }

    // BVA Method 6, TC14
    @Test
    public void createStandardDeck_validRandom_contains4RainbowRalphingCatCards() {
        Deck deck = createStandardDeck();

        assertEquals(4, deck.count(CardType.RAINBOW_RALPHING_CAT));
    }

    // BVA Method 6, TC15
    @Test
    public void createStandardDeck_validRandom_contains1DumpsterDiveCard() {
        Deck deck = createStandardDeck();

        assertEquals(1, deck.count(CardType.DUMPSTER_DIVE));
    }

    // BVA Method 6, TC16
    @Test
    public void createStandardDeck_validRandom_contains1FlipCard() {
        Deck deck = createStandardDeck();

        assertEquals(1, deck.count(CardType.FLIP));
    }

    // BVA Method 6, TC17
    @Test
    public void createStandardDeck_validRandom_contains1DrYijiCard() {
        Deck deck = createStandardDeck();

        assertEquals(1, deck.count(CardType.DR_YIJI));
    }

    // BVA Method 6, TC18
    @Test
    public void createStandardDeck_validRandom_contains1UncleBobCard() {
        Deck deck = createStandardDeck();

        assertEquals(1, deck.count(CardType.UNCLE_BOB));
    }

    // BVA Method 2, TC19
    @Test
    public void add_fillsStandardDeckBackTo56_addsToTheBottom() {
        Deck deck = createStandardDeck();
        int kittens = 4;

        deck.removeAll(CardType.EXPLODING_KITTEN);
        deck.add(CardType.EXPLODING_KITTEN, kittens);

        assertEquals(56, deck.size());
        assertEquals(kittens, deck.count(CardType.EXPLODING_KITTEN));
        int cardsWithoutKittens = 52;
        for (int i = 0; i < cardsWithoutKittens; i++) {
            deck.draw();
        }
        for (int i = 0; i < kittens; i++) {
            assertEquals(CardType.EXPLODING_KITTEN, deck.draw());
        }
    }

    // BVA Method 3, TC5
    @Test
    public void draw_standardDeck_removesOneCopyOfTheDrawnType() {
        Deck deck = createStandardDeck();
        Deck untouchedDeck = Deck.createStandardDeck(mockRandom);

        CardType drawn = deck.draw();

        assertEquals(55, deck.size());
        assertEquals(untouchedDeck.count(drawn) - 1, deck.count(drawn));
    }

    // BVA Method 4, TC19
    @Test
    public void count_standardDeck_returnsFourBeardCats() {
        Deck deck = createStandardDeck();

        assertEquals(4, deck.count(CardType.BEARD_CAT));
    }

    // BVA Method 5, TC21
    @Test
    public void removeAll_standardDeck_removesAllFourBeardCats() {
        Deck deck = createStandardDeck();

        assertEquals(4, deck.removeAll(CardType.BEARD_CAT));
        assertEquals(52, deck.size());
        assertEquals(0, deck.count(CardType.BEARD_CAT));
    }

    // BVA Method 7, TC1
    @Test
    public void shuffle_emptyDeck_staysEmpty() {
        Deck deck = createDeckWith();

        deck.shuffle();

        assertEquals(0, deck.size());
    }

    // BVA Method 7, TC2
    @Test
    public void shuffle_oneCard_keepsThatCard() {
        Deck deck = createDeckWith(CardType.FAVOR);

        deck.shuffle();

        assertEquals(CardType.FAVOR, deck.draw());
    }

    // BVA Method 7, TC3
    @Test
    public void shuffle_randomReturnsUpperBound_keepsOrder() {
        EasyMock.expect(mockRandom.nextInt(3)).andStubReturn(2);
        EasyMock.expect(mockRandom.nextInt(2)).andStubReturn(1);
        Deck deck = createDeckWith(CardType.ATTACK, CardType.SKIP, CardType.FAVOR);

        deck.shuffle();

        assertEquals(CardType.ATTACK, deck.draw());
        assertEquals(CardType.SKIP, deck.draw());
        assertEquals(CardType.FAVOR, deck.draw());
    }

    // BVA Method 7, TC4
    @Test
    public void shuffle_randomReturnsZero_swapsEveryCardWithTheTop() {
        EasyMock.expect(mockRandom.nextInt(EasyMock.anyInt())).andStubReturn(0);
        Deck deck = createDeckWith(CardType.ATTACK, CardType.SKIP, CardType.FAVOR);

        deck.shuffle();

        assertEquals(CardType.SKIP, deck.draw());
        assertEquals(CardType.FAVOR, deck.draw());
        assertEquals(CardType.ATTACK, deck.draw());
    }

    // BVA Method 7, TC5
    @Test
    public void shuffle_standardDeck_keepsEveryCard() {
        EasyMock.expect(mockRandom.nextInt(EasyMock.anyInt())).andStubReturn(0);
        Deck deck = createStandardDeck();
        Deck untouchedDeck = Deck.createStandardDeck(mockRandom);

        deck.shuffle();

        assertEquals(56, deck.size());
        for (CardType type : CardType.values()) {
            assertEquals(untouchedDeck.count(type), deck.count(type));
        }
    }

    // BVA Method 8, TC1
    @Test
    public void insertAt_emptyDeckAtTop_cardBecomesOnlyCard() {
        Deck deck = createDeckWith();

        deck.insertAt(CardType.EXPLODING_KITTEN, 0);

        assertEquals(1, deck.size());
        assertEquals(CardType.EXPLODING_KITTEN, deck.draw());
    }

    // BVA Method 8, TC2
    @Test
    public void insertAt_oneCardAtTop_cardGoesAboveExistingCard() {
        Deck deck = createDeckWith(CardType.ATTACK);

        deck.insertAt(CardType.EXPLODING_KITTEN, 0);

        assertEquals(CardType.EXPLODING_KITTEN, deck.draw());
        assertEquals(CardType.ATTACK, deck.draw());
    }

    // BVA Method 8, TC3
    @Test
    public void insertAt_oneCardAtBottom_cardGoesBelowExistingCard() {
        Deck deck = createDeckWith(CardType.ATTACK);

        deck.insertAt(CardType.EXPLODING_KITTEN, 1);

        assertEquals(CardType.ATTACK, deck.draw());
        assertEquals(CardType.EXPLODING_KITTEN, deck.draw());
    }

    // BVA Method 8, TC4
    @Test
    public void insertAt_threeCardsAtTop_cardBecomesTopCard() {
        Deck deck = createDeckWith(CardType.ATTACK, CardType.SKIP, CardType.FAVOR);

        deck.insertAt(CardType.EXPLODING_KITTEN, 0);

        assertEquals(CardType.EXPLODING_KITTEN, deck.draw());
        assertEquals(CardType.ATTACK, deck.draw());
        assertEquals(CardType.SKIP, deck.draw());
        assertEquals(CardType.FAVOR, deck.draw());
    }

    // BVA Method 8, TC5
    @Test
    public void insertAt_threeCardsAtBottom_cardBecomesBottomCard() {
        Deck deck = createDeckWith(CardType.ATTACK, CardType.SKIP, CardType.FAVOR);

        deck.insertAt(CardType.EXPLODING_KITTEN, 3);

        assertEquals(CardType.ATTACK, deck.draw());
        assertEquals(CardType.SKIP, deck.draw());
        assertEquals(CardType.FAVOR, deck.draw());
        assertEquals(CardType.EXPLODING_KITTEN, deck.draw());
    }

    // BVA Method 8, TC6
    @Test
    public void insertAt_maximumDeckAtBottom_cardBecomesBottomOfFullDeck() {
        Deck deck = createStandardDeck();
        deck.draw();

        deck.insertAt(CardType.EXPLODING_KITTEN, 55);

        assertEquals(56, deck.size());
        assertEquals(4, deck.count(CardType.EXPLODING_KITTEN));
        for (int i = 0; i < 55; i++) {
            deck.draw();
        }
        assertEquals(CardType.EXPLODING_KITTEN, deck.draw());
    }

    // Method 9 (moveCard), TC1
    @Test
    void movingTheOnlyCardLeavesTheDeckUnchanged() {
        Deck deck = createDeckWith(CardType.ATTACK);

        deck.moveCard(0, 0);

        assertDrawOrder(deck, CardType.ATTACK);
    }

    // Method 9 (moveCard), TC2
    @Test
    void moveCardMovesTheTopCardToTheBottom() {
        Deck deck = createDeckWith(CardType.ATTACK, CardType.SKIP, CardType.FAVOR);

        deck.moveCard(0, 2);

        assertDrawOrder(deck, CardType.SKIP, CardType.FAVOR, CardType.ATTACK);
    }

    // Method 9 (moveCard), TC3
    @Test
    void moveCardMovesTheBottomCardToTheMiddle() {
        Deck deck = createDeckWith(CardType.ATTACK, CardType.SKIP, CardType.FAVOR);

        deck.moveCard(2, 1);

        assertDrawOrder(deck, CardType.ATTACK, CardType.FAVOR, CardType.SKIP);
    }

    // Method 9 (moveCard), TC4
    @Test
    void moveCardMovesTheMiddleCardToTheTop() {
        Deck deck = createDeckWith(CardType.ATTACK, CardType.SKIP, CardType.FAVOR);

        deck.moveCard(1, 0);

        assertDrawOrder(deck, CardType.SKIP, CardType.ATTACK, CardType.FAVOR);
    }

    // Method 10 (peekTop), TC1
    @Test
    void peekTopOfEmptyDeckWithZeroReturnsEmptyList() {
        assertEquals(List.of(), deckOf().peekTop(0));
    }

    // Method 10 (peekTop), TC2
    @Test
    void peekTopOfEmptyDeckWithOneReturnsEmptyList() {
        assertEquals(List.of(), deckOf().peekTop(1));
    }

    // Method 10 (peekTop), TC3
    @Test
    void peekTopOfSingleCardDeckReturnsThatCard() {
        assertEquals(List.of(CardType.ATTACK), deckOf(CardType.ATTACK).peekTop(1));
    }

    // Method 10 (peekTop), TC4
    @Test
    void peekTopZeroOnFiveCardDeckReturnsEmptyList() {
        assertEquals(List.of(), fiveCardDeck().peekTop(0));
    }

    // Method 10 (peekTop), TC5
    @Test
    void peekTopOneReturnsOnlyTopCard() {
        assertEquals(List.of(CardType.ATTACK), fiveCardDeck().peekTop(1));
    }

    // Method 10 (peekTop), TC6
    @Test
    void peekTopThreeReturnsTopThreeCardsTopFirst() {
        assertEquals(List.of(CardType.ATTACK, CardType.SKIP, CardType.DEFUSE),
                fiveCardDeck().peekTop(3));
    }

    // Method 10 (peekTop), TC7 (all but one)
    @Test
    void peekTopFourReturnsAllButBottomCard() {
        assertEquals(List.of(CardType.ATTACK, CardType.SKIP, CardType.DEFUSE,
                CardType.EXPLODING_KITTEN), fiveCardDeck().peekTop(4));
    }

    // Method 10 (peekTop), TC8 (same as the original)
    @Test
    void peekTopEqualToDeckSizeReturnsWholeDeck() {
        assertEquals(List.of(CardType.ATTACK, CardType.SKIP, CardType.DEFUSE,
                CardType.EXPLODING_KITTEN, CardType.ATTACK), fiveCardDeck().peekTop(5));
    }

    // Method 10 (peekTop), TC9 (one larger than the deck)
    @Test
    void peekTopLargerThanDeckReturnsWholeDeck() {
        assertEquals(List.of(CardType.ATTACK, CardType.SKIP, CardType.DEFUSE,
                CardType.EXPLODING_KITTEN, CardType.ATTACK), fiveCardDeck().peekTop(6));
    }

    // Method 10 (peekTop), TC10 (maximum size)
    @Test
    void peekTopOfFullDeckReturnsAllCardsInDrawOrder() {
        Deck deck = Deck.createStandardDeck(new Random(0));

        final List<CardType> top = deck.peekTop(56);

        assertEquals(56, top.size());
        for (CardType expected : top) {
            assertEquals(expected, deck.draw());
        }
    }

    // Method 10 (peekTop), TC11 (duplicates)
    @Test
    void peekTopKeepsDuplicateCards() {
        assertEquals(List.of(CardType.SKIP, CardType.SKIP),
                deckOf(CardType.SKIP, CardType.SKIP, CardType.ATTACK).peekTop(2));
    }

    // Method 10 (peekTop), TC12
    @Test
    void peekTopReturnsUnmodifiableList() {
        Deck deck = deckOf(CardType.ATTACK, CardType.SKIP, CardType.DEFUSE);

        assertThrows(UnsupportedOperationException.class,
                () -> deck.peekTop(2).add(CardType.SKIP));
        assertEquals(3, deck.size());
    }

    // Method 10 (peekTop), TC13: snapshot is independent of later draws
    @Test
    void peekTopSnapshotIsNotAffectedByLaterDraw() {
        Deck deck = deckOf(CardType.ATTACK, CardType.SKIP, CardType.DEFUSE);
        final List<CardType> snapshot = deck.peekTop(2);

        CardType drawn = deck.draw();

        assertEquals(List.of(CardType.ATTACK, CardType.SKIP), snapshot);
        assertEquals(CardType.ATTACK, drawn);
    }

    // Method 10 (peekTop), TC14: peeking does not remove cards
    @Test
    void peekTopDoesNotRemoveCards() {
        Deck deck = deckOf(CardType.ATTACK, CardType.SKIP, CardType.DEFUSE);

        deck.peekTop(3);

        assertEquals(3, deck.size());
        assertEquals(CardType.ATTACK, deck.draw());
    }

    private void assertDrawOrder(Deck deck, CardType... expected) {
        for (CardType card : expected) {
            assertEquals(card, deck.draw());
        }
        assertEquals(0, deck.size());
    }

    private Deck createDeckWith(CardType... cardsFromTop) {
        EasyMock.replay(mockRandom);
        Deck deck = new Deck(mockRandom);
        for (CardType card : cardsFromTop) {
            deck.add(card, 1);
        }
        return deck;
    }

    private Deck createStandardDeck() {
        EasyMock.replay(mockRandom);
        return Deck.createStandardDeck(mockRandom);
    }

    private Deck deckOf(CardType... topFirst) {
        Deck deck = new Deck(new Random(0));
        for (int i = 0; i < topFirst.length; i++) {
            deck.insertAt(topFirst[i], i);
        }
        return deck;
    }

    private Deck fiveCardDeck() {
        return deckOf(CardType.ATTACK, CardType.SKIP, CardType.DEFUSE,
                CardType.EXPLODING_KITTEN, CardType.ATTACK);
    }
}
