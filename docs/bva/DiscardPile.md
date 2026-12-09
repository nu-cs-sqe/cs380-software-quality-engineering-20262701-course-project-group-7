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

## Method 5: `public boolean remove(CardType card)`

Contract: [Cards phase design, section 4.2](../design/cards-phase-design.md#42-discardpile-additions).
Removes one copy of `card` and returns `true`, or returns `false` and leaves the
pile unchanged if it has no `card`. `remove` treats every card type the same
way, so the card type is not a separate case; the tests use `DEFUSE`, the only
card the game takes back (Dumpster Dive). The pile has no capacity, so there is
no maximum size.

### Step 1-3 Results

| Step | Input | Output |
|------|-------|--------|
| Step 1 | `card`, cards in the pile | Whether a card was removed, cards left in the pile |
| Step 2 | Pile: Collection (sizes, searching, deleting) | Boolean. Collection |
| Step 3 | Pile size: 0, 1, >1. Matches: none, one, more than one (duplicates). Match position: first, last | `true`, `false`. Pile size: unchanged, decreases by 1. The other cards keep their order |

### Step 4
##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|---|---|---|---|
| TC12 | Remove `DEFUSE` from an empty pile | Returns `false`; pile is still empty | Yes (`removeFromEmptyPileReturnsFalse`) |
| TC13 | Remove `DEFUSE` from `[DEFUSE]` | Returns `true`; pile is empty | Yes (`removeOnlyCardReturnsTrueAndEmptiesPile`) |
| TC14 | Remove `DEFUSE` from `[ATTACK]` | Returns `false`; pile still contains `[ATTACK]` | Yes (`removeMissingCardFromOneCardPileReturnsFalse`) |
| TC15 | Remove `DEFUSE` from `[ATTACK, SKIP]` | Returns `false`; pile still contains `[ATTACK, SKIP]` | Yes (`removeMissingCardFromLargerPileReturnsFalse`) |
| TC16 | Remove `DEFUSE` from `[DEFUSE, ATTACK, SKIP]` (match first) | Returns `true`; pile contains `[ATTACK, SKIP]` | Yes (`removeFirstCardKeepsOrderOfOthers`) |
| TC17 | Remove `DEFUSE` from `[ATTACK, SKIP, DEFUSE]` (match last) | Returns `true`; pile contains `[ATTACK, SKIP]` | Yes (`removeLastCardKeepsOrderOfOthers`) |
| TC18 | Remove `DEFUSE` from `[DEFUSE, ATTACK, DEFUSE]` (duplicates) | Returns `true`; only one `DEFUSE` is removed, the first one: pile contains `[ATTACK, DEFUSE]` | Yes (`removeDuplicateCardRemovesOnlyTheFirstCopy`) |
