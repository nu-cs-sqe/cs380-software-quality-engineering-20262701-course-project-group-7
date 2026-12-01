# BVA Analysis for DiscardPile

Contract: [One Turn design, section 3.4](../design/one-turn-design-draft.md#34-discardpile-class-package-domain).
Card inputs are non-null. Card types are stored as given; their effects are outside this class.

## Method 1: `public int size()`

### Step 4

| Test Case # | System under test | Expected output | Implemented? |
|---|---|---|---|
| TC1 | Newly created pile | Returns `0` | Yes (`emptyPileHasSizeZero`) |
| TC2 | Pile with one added card | Returns `1` | Yes (`addToEmptyPileStoresOneCard`) |
| TC3 | Pile after adding three cards, including a duplicate | Returns `3` | Yes (`addKeepsDuplicatesInInsertionOrder`) |

## Method 2: `public List<CardType> getCards()`

### Step 4

| Test Case # | System under test | Expected output | Implemented? |
|---|---|---|---|
| TC4 | Newly created pile | Returns an empty list | Yes (`emptyPileReturnsAnEmptySnapshot`) |
| TC5 | Attempt to replace an element of a one-card result | Throws `UnsupportedOperationException`; pile is unchanged | Yes (`snapshotRejectsCardReplacement`) |
| TC6 | Take a one-card snapshot and then add a second card | First result still contains only the first card; fresh result contains both | Yes (`snapshotDoesNotChangeAfterAnotherDiscard`) |

## Method 3: `public void add(CardType card)`

### Step 4

| Test Case # | System under test | Expected output | Implemented? |
|---|---|---|---|
| TC7 | Add `DEFUSE` to an empty pile | Pile contains `[DEFUSE]` | Yes (`addToEmptyPileStoresOneCard`) |
| TC8 | Add `ATTACK` and then `DEFUSE` to a pile containing `[DEFUSE]` | Pile contains `[DEFUSE, ATTACK, DEFUSE]` | Yes (`addKeepsDuplicatesInInsertionOrder`) |

## Method 4: `public void addAll(List<CardType> cards)`

### Step 4

| Test Case # | System under test | Expected output | Implemented? |
|---|---|---|---|
| TC9 | Add an empty list to `[DEFUSE]` | Pile still contains `[DEFUSE]` | Yes (`addAllWithNoCardsLeavesPileUnchanged`) |
| TC10 | Add `[ATTACK]` to an empty pile | Pile contains `[ATTACK]` | Yes (`addAllWithOneCardStoresThatCard`) |
| TC11 | Add `[ATTACK, DEFUSE]` to `[DEFUSE]`, then clear the input list | Pile contains `[DEFUSE, ATTACK, DEFUSE]` before and after the input changes | Yes (`addAllAppendsInOrderAndKeepsItsOwnCards`) |
