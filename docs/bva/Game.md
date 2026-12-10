# BVA Analysis for Game Class

Notes:
- The specification is `docs/design/game-setup-phase.md`. The UI validates the
  player count (2 to 5) and non-blank, case-sensitive unique names before
  calling `new Game(deck, playerNames, random)`, so the domain does not BVA or test
  invalid user input or nulls (team standards).
- `Game` keeps the given names and their order; `setup()` takes no arguments.
- Internal exception messages are plain English diagnostics, not locale keys.
- Drawable cards for dealing = ordinary cards + returned Defuses, where the
  returned Defuses = `min(2, defuses - players)`. Each player draws 7, so a
  2-player game needs 14 drawable cards.
- Preflight rejects a deck when `defuses < players`, `kittens < players - 1`,
  or `drawable < 7 * players`. A rejected `setup()` leaves the deck, the hands
  and `isSetUp()` unchanged, so the caller can replenish the deck and retry.

## Method 1: ```public void setup()```

### Step 1-3 Results

| Step | Input | Output |
|------|-------|--------|
| Step 1 | Deck contents; number of players and their names | Deck and hands after the official setup / `IllegalStateException` |
| Step 2 | Cases (not set up, already set up); Counts (players, cards per type); Boundaries (drawable cards below, at, above `7 * players`); Collection (deck contents); Exception | Mutated deck and hands / `IllegalStateException` |
| Step 3 | players: 2, 5 (boundaries) and 3, 4 (interior); defuses: 0, 1, 2, 3, 4, 6; kittens: 0, 1, 4; ordinary: 11, 12, 13, 14, 15 | 8-card hands and the official final deck, or `IllegalStateException` |

### Step 4:
##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|-------------------|-----------------|--------------|
| TC1 | standard deck, 2 players | each hand 8 cards starting with a Defuse, no Kittens in hands, input order kept, first player current; final deck 35 cards with 1 Kitten; 4 Defuses across hands and deck | y (setupFollowsOfficialRulesForEachPlayerCount) |
| TC2 | standard deck, 3 players | same shape as TC1; final deck 29 cards; 5 Defuses across hands and deck | y (setupFollowsOfficialRulesForEachPlayerCount) |
| TC3 | standard deck, 4 players | same shape as TC1; final deck 23 cards; 6 Defuses across hands and deck | y (setupFollowsOfficialRulesForEachPlayerCount) |
| TC4 | standard deck, 5 players | same shape as TC1; final deck 16 cards; 6 Defuses across hands and deck | y (setupFollowsOfficialRulesForEachPlayerCount) |
| TC5 | names `" A "` and `"a"` | names stored exactly, including whitespace and case | y (setupPreservesValidatedNamesExactly) |
| TC6 | caller changes and then clears the names list after construction | stored names and order unchanged | y (callerCannotChangeStoredNamesBeforeSetup) |
| TC7 | already set up, `setup()` called again | `IllegalStateException("Game has already been set up.")`; players, hands, deck and current player unchanged; still set up | y (repeatedSetupPreservesExistingState) |
| TC8 | empty deck (0 of every type) | insufficient-deck diagnostic; deck unchanged; not set up | y (setupRejectsEmptyDeckBeforeMutation) |
| TC9 | 2 players, 14 ordinary, 0 Defuses, 1 Kitten | insufficient-deck diagnostic; deck unchanged | y (setupRejectsInsufficientDefuses) |
| TC10 | 2 players, 14 ordinary, 1 Defuse, 1 Kitten | insufficient-deck diagnostic; deck unchanged | y (setupRejectsInsufficientDefuses) |
| TC11 | 2 players, 14 ordinary, 2 Defuses, 0 Kittens | insufficient-deck diagnostic; deck unchanged | y (setupRejectsInsufficientKittens) |
| TC12 | 2 players, 13 ordinary, 2 Defuses, 1 Kitten (13 drawable, one below the boundary) | insufficient-deck diagnostic; deck unchanged | y (setupRejectsOneFewerDrawableCardThanRequired) |
| TC13 | 2 players, 14 ordinary, 2 Defuses, 1 Kitten (exactly 14 drawable) | setup succeeds; each hand 8 cards with 1 Defuse; final deck 1 card with 1 Kitten | y (setupAcceptsDrawableCardBoundary) |
| TC14 | 2 players, 15 ordinary, 2 Defuses, 1 Kitten (15 drawable, just above) | setup succeeds; final deck 2 cards | y (setupAcceptsDrawableCardBoundary) |
| TC15 | 2 players, 13 ordinary, 3 Defuses, 1 Kitten (1 returned Defuse makes 14 drawable) | returned Defuse counts; setup succeeds; final deck 1 card; 3 Defuses across hands and deck | y (returnedDefusesCountTowardDrawableBoundary) |
| TC16 | 2 players, 12 ordinary, 4 Defuses, 1 Kitten (2 returned Defuses make 14 drawable) | both returned Defuses count; setup succeeds; final deck 1 card; 4 Defuses across hands and deck | y (returnedDefusesCountTowardDrawableBoundary) |
| TC17 | 2 players, 11 ordinary, 4 Defuses, 1 Kitten (13 drawable even with returns) | insufficient-deck diagnostic; deck unchanged | y (setupRejectsInsufficientDrawableCardsIncludingReturnedDefuses) |
| TC18 | 13 ordinary rejected, then 1 ordinary added and `setup()` retried | first call throws and does not mutate the deck; the retry succeeds and is set up | y (setupCanRetryAfterDeckIsReplenished) |
| TC19 | strict mock of a standard deck; 14 draws, the first one is a Defuse | official call order: remove Kittens, remove Defuses, give each player a Defuse, return extra Defuses, shuffle, 14 draws, return `players - 1` Kittens, shuffle; the dealt Defuse stays in hand (8 cards) | y (setupUsesOfficialCallOrderAndMayDealAdditionalDefuse) |
| TC20 | `Deck.draw()` throws during dealing | the same exception propagates; not set up; both queries reject; no rollback promised | y (setupPropagatesUnexpectedDrawFailure) |
| TC21 | `count(DEFUSE)` reports 6 but `removeAll(DEFUSE)` returns 3 | the returned count uses the actual removal result (1 extra), not the preflight count | y (extraDefusesUseActualRemovalCount) |

## Method 2: ```public Player getCurrentPlayer()```

### Step 1-3 Results

| Step | Input | Output |
|------|-------|--------|
| Step 1 | Remaining players list, currentPlayerIndex | `Player` at currentPlayerIndex / `IllegalStateException` |
| Step 2 | Cases (set up, not set up). List: Collection. Index: Array index. (size, index): Pair of Variables | `Player` / `IllegalStateException` |
| Step 3 | Not set up. Size: 1, >1 (2), max (5). Index: 0, size-1. Pair: index 0 and size 1 simultaneously; index 4 and size 5 simultaneously | `IllegalStateException`. A true object |

### Step 4:
##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|-------------------|-----------------|--------------|
| TC1 | Players [A], currentPlayerIndex = 0 | A | y |
| TC2 | Players [A, B], currentPlayerIndex = 0 | A | y |
| TC3 | Players [A, B], currentPlayerIndex = 1 | B | y |
| TC4 | Players [A, B, C, D, E], currentPlayerIndex = 0 | A | y |
| TC5 | Players [A, B, C, D, E], currentPlayerIndex = 4 | E | y |
| TC6 | Game created, not set up yet | `IllegalStateException("Game has not been set up.")` | y (queriesRejectAccessBeforeSetup) |

## Method 3: ```public List<Player> getPlayers()```

### Step 1-3 Results

| Step | Input | Output |
|------|-------|--------|
| Step 1 | none (instance query) | The players in turn order / `IllegalStateException` |
| Step 2 | Cases (set up, not set up); Collection (order, size, mutability of the returned list) | `List<Player>` / `IllegalStateException` / `UnsupportedOperationException` |
| Step 3 | not set up; set up for 2, 3, 4, 5 players; clearing the returned list | players in input order / `IllegalStateException` / `UnsupportedOperationException` |

### Step 4:
##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|-------------------|-----------------|--------------|
| TC1 | game created, not set up yet | `IllegalStateException("Game has not been set up.")` | y (queriesRejectAccessBeforeSetup) |
| TC2 | set up with 2, 3, 4 or 5 players | all players in input order, 8 cards each starting with a Defuse, no Kittens | y (setupFollowsOfficialRulesForEachPlayerCount) |
| TC3 | set up; caller calls `clear()` on the returned list | `UnsupportedOperationException`; stored players and order unchanged | y (playerQueriesDoNotAdvanceTurnOrExposeMutableList) |
| TC4 | names `" A "` and `"a"` | the entered names are returned exactly, in order | y (setupPreservesValidatedNamesExactly) |
| TC5 | caller changed and cleared the names list after construction | the stored names and order are unchanged | y (callerCannotChangeStoredNamesBeforeSetup) |
| TC6 | dealing failed during setup | `IllegalStateException("Game has not been set up.")` | y (setupPropagatesUnexpectedDrawFailure) |

## Method 4: ```public boolean isSetUp()```

### Step 1-3 Results

| Step | Input | Output |
|------|-------|--------|
| Step 1 | none (instance query) | Whether setup has completed |
| Step 2 | n/a | `boolean` |
| Step 3 | new game; after a successful setup; after a rejected setup; after a failed setup | `false`, `true` |

### Step 4:
##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|-------------------|-----------------|--------------|
| TC1 | new game, strict mock deck | `false` on two calls; construction and the query do not call the deck | y (isSetUpRemainsFalseWithoutInspectingDeck) |
| TC2 | set up with 2, 3, 4 or 5 players | `true` | y (setupFollowsOfficialRulesForEachPlayerCount) |
| TC3 | preflight rejected the deck (empty, or insufficient Defuses, Kittens or drawable cards) | `false` | y (setupRejectsEmptyDeckBeforeMutation, setupRejectsInsufficientDefuses, setupRejectsInsufficientKittens, setupRejectsOneFewerDrawableCardThanRequired, setupRejectsInsufficientDrawableCardsIncludingReturnedDefuses) |
| TC4 | rejected deck replenished, `setup()` retried | `true` | y (setupCanRetryAfterDeckIsReplenished) |
| TC5 | `setup()` called again after a successful setup | stays `true` | y (repeatedSetupPreservesExistingState) |
| TC6 | `Deck.draw()` threw during setup | `false` | y (setupPropagatesUnexpectedDrawFailure) |

## Method 5: ```public List<Player> getRemainingPlayers()```

### Step 1-3 Results

| Step | Input | Output |
|------|-------|--------|
| Step 1 | Remaining players list | List of remaining players, in turn order |
| Step 2 | Collection | Collection |
| Step 3 | Size: 1, >1 (2), max (5). Elements: first element, last element. Deleting: collection has one element | Size: 1, >1 (2), max (5). Elements: first element, last element |

### Step 4:
##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|------------------|-----------------|--------------|
| TC1 | Players `[A, B]`, no eliminations | `[A, B]` | y |
| TC2 | Players `[A, B]`, `B` eliminated | `[A]` | y |
| TC3 | Players `[A, B, C, D, E]`, no eliminations | `[A, B, C, D, E]` | y |

## Method 6: ```public void endTurn()```

### Step 1-3 Results

| Step | Input | Output |
|------|-------|--------|
| Step 1 | Remaining players list, `currentPlayerIndex`, `turnsOwed` | New `currentPlayerIndex`, new `turnsOwed` |
| Step 2 | List: Collection. Index: Array index. (size, index): Pair of Variables. `turnsOwed`: Count | Array index. Count |
| Step 3 | Size: 1, >1 (2), max (5). Index: 0, size-1. Pair: index 0 and size 1 simultaneously; index 4 and size 5 simultaneously. `turnsOwed`: 0 (normal turn), 1 (last turn given by an Attack), 2, >2 (4) | Index: 0, size-1, unchanged. `turnsOwed`: 0, decreases by 1 |

### Step 4:
##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|------------------|-----------------|--------------|
| TC1 | Players `[A]`, `currentPlayerIndex = 0`, call `endTurn()` | Current player is `A` | y |
| TC2 | Players `[A, B]`, `currentPlayerIndex = 0`, call `endTurn()` | Current player is `B` | y |
| TC3 | Players `[A, B]`, `currentPlayerIndex = 1`, call `endTurn()` | Current player is `A` | y |
| TC4 | Players `[A, B, C, D, E]`, `currentPlayerIndex = 0`, call `endTurn()` | Current player is `B` | y |
| TC5 | Players `[A, B, C, D, E]`, `currentPlayerIndex = 4`, call `endTurn()` | Current player is `A` | y |
| TC6 | Players `[A, B]`, `A` is current on a normal turn (`turnsOwed = 0`), call `endTurn()` | Current player is `B`; `getTurnsOwed()` is 0 | y |
| TC7 | Players `[A, B]`, `B` is current and owes 2 turns (first of 2 attacked turns), call `endTurn()` | `B` is still the current player; `getTurnsOwed()` is 1 | y |
| TC8 | Players `[A, B]`, `B` is current and owes 1 turn (last attacked turn), call `endTurn()` | Current player is `A`; `getTurnsOwed()` is 0 | y |
| TC9 | Players `[A, B, C]`, `C` is current and owes 4 turns, call `endTurn()` | `C` is still the current player; `getTurnsOwed()` is 3 | y |

TC6 to TC9 were added in the Cards phase, when Attack made a player take more
than one turn (`docs/design/cards-phase-design.md`, section 4.3). TC1 to TC5 are
all normal turns (`turnsOwed = 0`). The owed turns in TC7 to TC9 are set up by
playing Attack.

## Method 7: ```public DrawResult drawCard()```

### Step 1-3 Results

| Step | Input | Output |
|------|-------|--------|
| Step 1 | Card drawn, deck, current player's Defuse count and hand, remaining players list, `currentPlayerIndex` | `DrawResult`, updated hand, deck, remaining players and current player |
| Step 2 | Card drawn: Cases. Deck: Collection. Defuse count: Count. Hand: Collection. Remaining players: Collection. Index: Array index | Cases |
| Step 3 | Card: not an Exploding Kitten, Exploding Kitten. Deck size: 1, >1, max. Defuse count: 0, 1, >1, max. Hand: not empty, duplicate elements. Remaining players size: 2, >1, max. Index: 0, size-1 | CARD_ADDED, DEFUSE_NEEDED, PLAYER_ELIMINATED |

### Step 4:
##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|------------------|-----------------|--------------|
| TC1 | Players `[A, B]`, index 0, `A` hand not empty, deck full, draw non-Exploding Kitten | `CARD_ADDED`; card in `A`'s hand; current player is `B` | y |
| TC2 | Players `[A, B]`, index 1, deck size >1, draw non-Exploding Kitten | `CARD_ADDED`; current player is `A` | y |
| TC3 | Players `[A, B]`, deck size 1, draw non-Exploding Kitten | `CARD_ADDED`; deck is empty; current player is next | y |
| TC4 | Players `[A, B]`, `A` already holds the same card type as the one drawn | `CARD_ADDED`; `countInHand(type)` is 2 | y |
| TC5 | Players `[A, B]`, index 0, `A` has 1 Defuse, draw Exploding Kitten | `DEFUSE_NEEDED`; current player is still `A` | y |
| TC6 | Players `[A, B]`, index 0, `A` has 2 Defuse, draw Exploding Kitten | `DEFUSE_NEEDED`; Defuse count still 2 | y |
| TC7 | Players `[A, B]`, index 0, `A` has 6 Defuse, draw Exploding Kitten | `DEFUSE_NEEDED`; Defuse count still 6 | y |
| TC8 | Players `[A, B, C]`, index 0, `A` has 0 Defuse, draw Exploding Kitten | `PLAYER_ELIMINATED`; remaining players `[B, C]`; current player is `B` | y |
| TC9 | Players `[A, B]`, index 1, `B` has 0 Defuse, draw Exploding Kitten | `PLAYER_ELIMINATED`; remaining players `[A]`; current player is `A` | y |
| TC10 | Players `[A, B, C, D, E]`, index 4, `E` has 0 Defuse, draw Exploding Kitten | `PLAYER_ELIMINATED`; remaining players `[A, B, C, D]`; current player is `A` | y |

## Method 8: ```public void reinsertExplodingKitten(int position)```

### Step 1-3 Results

| Step | Input | Output |
|------|-------|--------|
| Step 1 | `position`, deck, current player's Defuse count and hand, remaining players list, `currentPlayerIndex` | Updated hand, discard pile, deck, current player |
| Step 2 | `position`: Interval [0, deck size]. Deck: Collection. Defuse count: Count. Remaining players: Collection. Index: Array index. (deck size, position): Pair of Variables | Deck: Collection. Defuse count: Count. Index: Array index |
| Step 3 | Position: 0, deck size. Deck size: 0, 1, >1, max. Defuse count: 1, >1, max. Remaining players size: >1, max. Index: 0, size-1. Pair: position 0 with deck size 0, position deck size with max deck size | Deck size: 1, >1, max+1. Defuse count: 0, 1, 5. Index: 0, size-1 |

### Step 4:
##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|------------------|-----------------|--------------|
| TC1 | Players `[A, B]`, index 0, `A` has 1 Defuse, deck size 0, position 0 | Kitten at position 0; `A` has 0 Defuse; deck size 1; current player is `B` | y |
| TC2 | Players `[A, B]`, index 0, `A` has 1 Defuse, deck size 1, position 0 | Kitten at top; deck size 2; current player is `B` | y |
| TC3 | Players `[A, B]`, index 0, `A` has 1 Defuse, deck size 1, position 1 | Kitten at bottom; deck size 2; current player is `B` | y |
| TC4 | Players `[A, B]`, index 0, `A` has 2 Defuse, deck size >1, position in the middle | Kitten at position; `A` has 1 Defuse; Defuse in discard pile | y |
| TC5 | Players `[A, B]`, index 0, `A` has 6 Defuse, deck at max size, position equal to deck size | Kitten at bottom; `A` has 5 Defuse; deck size max+1 | y |
| TC6 | Players `[A, B]`, index 1, `B` has 1 Defuse, deck size >1, position 0 | Current player is `A` | y |
| TC7 | Players `[A, B, C, D, E]`, index 4, `E` has 1 Defuse, deck size >1, position 0 | Current player is `A` | y |
| TC8 | Players `[A, B, C, D, E]`, index 0, `A` has 1 Defuse, deck at max size, position 0 | Kitten at top; current player is `B` | y |

## Method 9: ```public void eliminate(Player player)```

### Step 1-3 Results

| Step | Input | Output |
|------|-------|--------|
| Step 1 | `player`, player's hand, remaining players list, `currentPlayerIndex`, discard pile, `turnsOwed` | Updated remaining players, discard pile, eliminated player's hand, current player, `turnsOwed` |
| Step 2 | `player`: Pointer. Hand: Collection. Remaining players: Collection. Index of player: Array index | Collection. Array index |
| Step 3 | Player: a true object. Hand size: 0, 1, >1, max. Remaining players size: 2, >1, max. Index of player: 0, size-1, middle. `turnsOwed`: 0, >1 (the eliminated player was attacked) | Remaining players size: 1, >1, max-1. Eliminated player's hand size: 0. Current player: next player. `turnsOwed`: 0 |

### Step 4:
##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|------------------|-----------------|--------------|
| TC1 | Players `[A, B]`, eliminate `A` (index 0), `A` hand empty | Remaining players `[B]`; discard pile unchanged; A hand is empty | y |
| TC2 | Players `[A, B]`, eliminate `B` (index size-1), `B` hand has 1 card | Remaining players `[A]`; discard pile has 1 card; B hand is empty | y |
| TC3 | Players `[A, B, C]`, eliminate `B` (middle), `B` hand has more than 1 card | Remaining players `[A, C]`; all of `B`'s cards in discard pile; next player is `C`; B hand is empty | y |
| TC4 | Players `[A, B, C]`, eliminate `C` (index size-1), `C` is current player | Remaining players `[A, B]`; next player is `A` | y |
| TC5 | Players `[A, B, C, D, E]`, eliminate `A` (index 0), `A` hand at max size | Remaining players `[B, C, D, E]`; discard pile has max cards; next player is `B`; A hand is empty | y |
| TC6 | Players `[A, B, C, D, E]`, eliminate `E` (index size-1), `E` is current player | Remaining players `[A, B, C, D]`; next player is `A` | y |
| TC7 | Players `[A, B, C]`, `B` is current and owes 2 turns (attacked by `A`), eliminate `B` | Remaining players `[A, C]`; next player is `C`; `getTurnsOwed()` is 0, so `C` takes a normal turn | y |

TC7 was added in the Cards phase: the turns an Attack gave to an eliminated
player are not passed on (`docs/design/cards-phase-design.md`, section 4.3).

## Method 10: ```public int getDrawPileSize()```

### Step 1-3 Results

| Step | Input | Output |
|------|-------|--------|
| Step 1 | Draw pile | Number of cards in the draw pile |
| Step 2 | Draw pile: Collection | Count |
| Step 3 | Draw pile size: 0, 1, >1, max | Count: 0, 1, >1, max |

### Step 4:
##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|------------------|-----------------|--------------|
| TC1 | Draw pile empty | `0` | y |
| TC2 | Draw pile has 1 card | `1` | y |
| TC3 | Draw pile has 5 cards | `5` | y |
| TC4 | Draw pile at max size | Full deck size | y |

## Method 11: ```public boolean isGameOver()```

### Step 1-3 Results

| Step | Input | Output |
|------|-------|--------|
| Step 1 | Remaining players list | `true` when one player remains, otherwise `false` |
| Step 2 | Remaining players: Collection | Boolean |
| Step 3 | Size: 1, >1, max | Boolean: 0 (false), 1 (true) |

### Step 4:
##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|------------------|-----------------|--------------|
| TC1 | Remaining players `[A]` | `true` | y |
| TC2 | Remaining players `[A, B]` | `false` | y |
| TC3 | Remaining players `[A, B, C, D, E]` | `false` | y |

## Method 12: ```public Player getWinner()```

### Step 1-3 Results

| Step | Input | Output |
|------|-------|--------|
| Step 1 | Remaining players list | The remaining `Player` |
| Step 2 | Remaining players: Collection | Pointer |
| Step 3 | Size: 1. Elements: first element, last element | A true object |

### Step 4:
##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|------------------|-----------------|--------------|
| TC1 | Remaining players `[A]` | `A` | y |

## Method 13: ```public List<CardType> getDiscardedCards()```

### Step 1-3 Results

| Step | Input | Output |
|------|-------|--------|
| Step 1 | Discard pile | Unmodifiable snapshot of the discard pile / `UnsupportedOperationException` |
| Step 2 | Discard pile: Collection | Collection / `UnsupportedOperationException` |
| Step 3 | Size: 0, 1, >1, max. Contents: duplicate elements. Elements: first element, last element. Changing the contents: appending a single element to a non-empty collection, modifying the returned list | Size: 0, 1, >1, max. Contents: duplicate elements. Elements: first element, last element. `UnsupportedOperationException` |

### Step 4:
##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|------------------|-----------------|--------------|
| TC1 | Discard pile empty | Empty list | y |
| TC2 | Discard pile `[DEFUSE]` | `[DEFUSE]` | y |
| TC3 | Discard pile `[DEFUSE, SKIP, ATTACK]` | `[DEFUSE, SKIP, ATTACK]` in the same order | y |
| TC4 | Discard pile `[DEFUSE, DEFUSE]` | `[DEFUSE, DEFUSE]` | y |
| TC5 | Discard pile at max size | List of max size, same contents and order | y |
| TC6 | Discard pile `[DEFUSE]`, caller calls `add(SKIP)` on the returned list | `UnsupportedOperationException`; discard pile still `[DEFUSE]` | y |
| TC7 | Discard pile `[DEFUSE]`, snapshot taken, then `SKIP` is discarded | Snapshot is still `[DEFUSE]`; a new call returns `[DEFUSE, SKIP]` | y |

## Method 14: ```void discardFromHand(CardType card)```

Comment: This was bva as a public method but then was turned into package private syncing with design doc

### Step 1-3 Results

| Step | Input | Output |
|------|-------|--------|
| Step 1 | `card`, current player's hand, discard pile | Updated hand, updated discard pile |
| Step 2 | `card`: Cases. Hand: Collection. Discard pile: Collection | Collection |
| Step 3 | Card: each card type. Hand size: 1, >1, max. Hand contents: duplicate elements. Card position in hand: first element, last element. Discard pile size: 0, 1, >1, max. Subset of hand after removal: empty, same as the original minus one | Hand size: 0, decreases by 1. Discard pile size: 1, >1, max |

### Step 4:
##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|------------------|-----------------|--------------|
| TC1 | Hand `[DEFUSE]`, discard pile empty, discard `DEFUSE` | Hand empty; discard pile `[DEFUSE]` | y |
| TC2 | Hand `[DEFUSE, SKIP, ATTACK]`, discard `DEFUSE` | Hand `[SKIP, ATTACK]`; discard pile has `DEFUSE` | y |
| TC3 | Hand `[DEFUSE, SKIP, ATTACK]`, discard `ATTACK` | Hand `[DEFUSE, SKIP]`; discard pile has `ATTACK` | y |
| TC4 | Hand `[SKIP, SKIP]`, discard `SKIP` | Hand `[SKIP]`; discard pile has one `SKIP` | y |
| TC5 | Hand at max size, discard any card | Hand size max-1; discard pile size +1 | y |
| TC6 | Discard pile `[SKIP]`, hand `[DEFUSE, ATTACK]`, discard `DEFUSE` | Discard pile `[SKIP, DEFUSE]` | y |
| TC7 | Discard pile at max size minus 1, hand `[DEFUSE, ATTACK]`, discard `DEFUSE` | Discard pile at max size | y |
| TC8 | One test per card type | Card removed from hand; added to discard pile | y |

## Method 15: ```public void playShuffle()```

The specification is `docs/design/cards-phase-design.md`: discards
a `SHUFFLE` from the current player's hand, then shuffles the draw pile with
`deck.shuffle()`. The UI only calls it when the current player holds a
`SHUFFLE`, so a hand without one is not tested.
How the cards are shuffled is covered by `Deck.shuffle()` and tests, so these
cases check that `deck.shuffle()` is called with a mocked `Deck`.

### Step 1-3 Results

| Step | Input | Output |
|------|-------|--------|
| Step 1 | Current player's hand, discard pile, draw pile | Updated hand, updated discard pile, shuffled draw pile, current player |
| Step 2 | Hand: Collection. Discard pile: Collection. Current player: Pointer | Collection |
| Step 3 | Hand: one card, more than one card, duplicate `SHUFFLE`s, `SHUFFLE` first, `SHUFFLE` last. Discard pile: empty, not empty. Current player: first player, other player | Hand size decreases by 1. Discard pile gains `SHUFFLE` as its last card. `deck.shuffle()` called once. Current player unchanged |

### Step 4:
##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|------------------|-----------------|--------------|
| TC1 | Players `[A, B]`, `A` is current and holds `[SHUFFLE]`, discard pile empty | `A`'s hand empty; discard pile `[SHUFFLE]`; `deck.shuffle()` called once; `A` is still the current player | y |
| TC2 | `A` holds `[SHUFFLE, SHUFFLE, ATTACK]` | `A`'s hand `[SHUFFLE, ATTACK]`; discard pile `[SHUFFLE]` | y |
| TC3 | `A` holds `[DEFUSE, SKIP, SHUFFLE]`; discard pile `[ATTACK]` | `A`'s hand `[DEFUSE, SKIP]`; discard pile `[ATTACK, SHUFFLE]` | y |
| TC4 | Players `[A, B]`, `B` is current and holds `[SHUFFLE]`; `A` holds `[SHUFFLE]` | `B`'s hand empty; `A`'s hand still `[SHUFFLE]`; discard pile `[SHUFFLE]` | y |

## Method 16: ```public void playWinPair()```

The specification is `docs/design/cards-phase-design.md`: discards
a `DR_YIJI` and an `UNCLE_BOB` from the current player's hand, then removes
every other player from the remaining players, so the current player is the
only one left and wins. The UI only calls it when the current player holds both
cards, so a hand without them is not tested.

### Step 1-3 Results

| Step | Input | Output |
|------|-------|--------|
| Step 1 | Current player's hand, discard pile, remaining players, index of the current player | Updated hand, updated discard pile, remaining players, game over, winner, current player |
| Step 2 | Hand: Collection. Discard pile: Collection. Remaining players: Collection. Index of the current player: Array index | Collection. Boolean. Pointer |
| Step 3 | Hand: only the two cards, other cards too, `DR_YIJI` first, `UNCLE_BOB` first. Discard pile: empty, not empty. Remaining players size: 2, max (5). Index of the current player: 0, middle, size-1 | Hand size decreases by 2. Discard pile gains `DR_YIJI`, then `UNCLE_BOB`. Remaining players: only the current player. `isGameOver()` true. `getWinner()` and `getCurrentPlayer()` are the current player |

### Step 4:
##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|------------------|-----------------|--------------|
| TC1 | Players `[A, B]`, `A` is current and holds `[DR_YIJI, UNCLE_BOB]`, discard pile empty | `A`'s hand empty; discard pile `[DR_YIJI, UNCLE_BOB]`; remaining players `[A]`; `isGameOver()` true; `getWinner()` and `getCurrentPlayer()` are `A` | y |
| TC2 | `A` holds `[UNCLE_BOB, SKIP, DR_YIJI]` (`UNCLE_BOB` first, another card in between) | `A`'s hand `[SKIP]`; discard pile `[DR_YIJI, UNCLE_BOB]` | y |
| TC3 | Discard pile `[ATTACK]`; `A` holds `[DR_YIJI, UNCLE_BOB]` | Discard pile `[ATTACK, DR_YIJI, UNCLE_BOB]` | y |
| TC4 | Players `[A, B, C, D, E]`, `C` (middle) is current and holds `[DR_YIJI, UNCLE_BOB]` | Remaining players `[C]`; `getWinner()` and `getCurrentPlayer()` are `C`; the other players' hands are unchanged | y |
| TC5 | Players `[A, B, C, D, E]`, `E` (last) is current and holds `[DR_YIJI, UNCLE_BOB]` | Remaining players `[E]`; `getWinner()` and `getCurrentPlayer()` are `E` | y |

## Method 17: `public CardType playCatPair(CardType cat, Player target)`

The controller supplies a matching pair and another remaining player with a nonempty hand.

### Step 4: Each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|------------------|-----------------|--------------|
| TC1 | A holds only two `TACOCAT` cards; B holds only `SKIP`. | Return `SKIP`; A gains it, B is empty, both cats are discarded, and A keeps the turn. | y |
| TC2 | A holds only two `CATTERMELON` cards; B holds only `SKIP`. | Return `SKIP`; A gains it, B is empty, both cats are discarded, and A keeps the turn. | y |
| TC3 | A holds only two `HAIRY_POTATO_CAT` cards; B holds only `SKIP`. | Return `SKIP`; A gains it, B is empty, both cats are discarded, and A keeps the turn. | y |
| TC4 | A holds only two `BEARD_CAT` cards; B holds only `SKIP`. | Return `SKIP`; A gains it, B is empty, both cats are discarded, and A keeps the turn. | y |
| TC5 | A holds only two `RAINBOW_RALPHING_CAT` cards; B holds only `SKIP`. | Return `SKIP`; A gains it, B is empty, both cats are discarded, and A keeps the turn. | y |
| TC6 | B is current with three `TACOCAT`s; C holds `DEFUSE`, `ATTACK`, `SKIP`; A is not targeted; discard pile contains `ATTACK`; random index is 0. | Return and transfer only C's selected card; B retains one cat and the turn; A is unchanged; both played cats follow `ATTACK` in the discard pile. | y |
| TC7 | B is current with three `TACOCAT`s; C holds `DEFUSE`, `ATTACK`, `SKIP`; A is not targeted; discard pile contains `ATTACK`; random index is 2. | Return and transfer only C's selected card; B retains one cat and the turn; A is unchanged; both played cats follow `ATTACK` in the discard pile. | y |

## Method 18: ```public void playSkip()```

The specification is `docs/design/cards-phase-design.md`: discards
a `SKIP` from the current player's hand, then ends one turn with `endTurn()`.
On a normal turn the next remaining player becomes the current player. When the
player owes more than one turn from an Attack, the same player stays current and
owes one turn fewer. The UI only calls it when the current player holds a
`SKIP`, so a hand without one is not tested. How `endTurn()` picks the next
player and counts down `turnsOwed` is covered by Method 6, so these cases only
check that the turn passes on, or the owed turns go down, after the `SKIP` is
discarded.

### Step 1-3 Results

| Step | Input | Output |
|------|-------|--------|
| Step 1 | Current player's hand, discard pile, remaining players, index of the current player, `turnsOwed` | Updated hand, updated discard pile, current player, `turnsOwed` |
| Step 2 | Hand: Collection. Discard pile: Collection. Remaining players: Collection. Index of the current player: Array index. `turnsOwed`: Count | Collection. Pointer. Count |
| Step 3 | Hand: one card, more than one card, duplicate `SKIP`s, `SKIP` first, `SKIP` last. Discard pile: empty, not empty. Remaining players size: 2, max (5). Index of the current player: 0, middle, size-1. `turnsOwed`: 0 (normal turn), 1 (last turn given by an Attack), 2 (first of 2 attacked turns); more than 2 is covered by Method 6 TC9 | Hand size decreases by 1. Discard pile gains `SKIP` as its last card. Current player is the next remaining player, or the same player with `turnsOwed` decreased by 1 |

### Step 4:
##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|------------------|-----------------|--------------|
| TC1 | Players `[A, B]`, `A` is current and holds `[SKIP]`, discard pile empty | `A`'s hand empty; discard pile `[SKIP]`; `B` is the current player | y |
| TC2 | `A` holds `[SKIP, SKIP, ATTACK]` | `A`'s hand `[SKIP, ATTACK]`; discard pile `[SKIP]`; `B` is the current player | y |
| TC3 | Discard pile `[ATTACK]`; `A` holds `[DEFUSE, SKIP]` | `A`'s hand `[DEFUSE]`; discard pile `[ATTACK, SKIP]`; `B` is the current player | y |
| TC4 | Players `[A, B, C, D, E]`, `C` (middle) is current and holds `[SKIP]` | `C`'s hand empty; discard pile `[SKIP]`; `D` is the current player | y |
| TC5 | Players `[A, B, C, D, E]`, `E` (last) is current and holds `[SKIP]` | `E`'s hand empty; discard pile `[SKIP]`; `A` is the current player | y |
| TC6 | Players `[A, B]`, `A` plays Attack, so `B` is current, owes 2 turns and holds `[SKIP]` | `B`'s hand empty; discard pile `[ATTACK, SKIP]`; `B` is still the current player; `getTurnsOwed()` is 1 | y |
| TC7 | Players `[A, B]`, `B` is current, owes 1 turn (last attacked turn) and holds `[SKIP]` | `B`'s hand empty; discard pile ends with `SKIP`; `A` is the current player; `getTurnsOwed()` is 0 | y |

TC6 and TC7 were added when Attack was added (`docs/design/cards-phase-design.md`,
section 4.3). TC1 to TC5 are all normal turns (`turnsOwed = 0`). The owed turns
in TC6 and TC7 are set up by playing Attack.

## Method 19: ```public boolean playDumpsterDive()```

The specification is `docs/design/cards-phase-design.md`: discards
a `DUMPSTER_DIVE` from the current player's hand, then takes one `DEFUSE` from
the discard pile into the current player's hand with `DiscardPile.remove`.
Returns `true` if a `DEFUSE` was taken and `false` if the discard pile had none,
so the UI only shows a received card when there is one. The turn does not end.
The UI only calls it when the current player holds a `DUMPSTER_DIVE`, so a hand
without one is not tested. The deck has only one `DUMPSTER_DIVE`, so a hand
never holds two. Which copy `DiscardPile.remove` takes is covered by its own
BVA (Method 5 in `DiscardPile.md`).

### Step 1-3 Results

| Step | Input | Output |
|------|-------|--------|
| Step 1 | Current player's hand, discard pile, current player | Whether a `DEFUSE` was taken, updated hand, updated discard pile, current player |
| Step 2 | Hand: Collection. Discard pile: Collection (searching). Current player: Pointer | Boolean. Collection |
| Step 3 | Hand: only `DUMPSTER_DIVE`, other cards too, `DUMPSTER_DIVE` first, `DUMPSTER_DIVE` last. Discard pile `DEFUSE`s: none (empty pile), none (other cards only), one, more than one. Current player: first player, other player | `true`, `false`. Hand loses `DUMPSTER_DIVE` and gains `DEFUSE` as its last card only when `true`. Discard pile gains `DUMPSTER_DIVE` as its last card and loses one `DEFUSE` only when `true`. Current player unchanged |

### Step 4:
##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|------------------|-----------------|--------------|
| TC1 | Players `[A, B]`, `A` is current and holds `[DUMPSTER_DIVE]`, discard pile empty | Returns `false`; `A`'s hand empty; discard pile `[DUMPSTER_DIVE]`; `A` is still the current player | y |
| TC2 | Discard pile `[ATTACK, SKIP]`; `A` holds `[DUMPSTER_DIVE]` | Returns `false`; `A`'s hand empty; discard pile `[ATTACK, SKIP, DUMPSTER_DIVE]` | y |
| TC3 | Discard pile `[DEFUSE]`; `A` holds `[DUMPSTER_DIVE]` | Returns `true`; `A`'s hand `[DEFUSE]`; discard pile `[DUMPSTER_DIVE]`; `A` is still the current player | y |
| TC4 | Discard pile `[DEFUSE, ATTACK, DEFUSE]`; `A` holds `[SKIP, DUMPSTER_DIVE]` | Returns `true`; `A`'s hand `[SKIP, DEFUSE]`; discard pile has one `DEFUSE` left and `DUMPSTER_DIVE` last | y |
| TC5 | Players `[A, B]`, `B` is current and holds `[DUMPSTER_DIVE, ATTACK]`; `A` holds `[SKIP]`; discard pile `[DEFUSE]` | Returns `true`; `B`'s hand `[ATTACK, DEFUSE]`; `A`'s hand still `[SKIP]`; discard pile `[DUMPSTER_DIVE]`; `B` is still the current player | y |

## Method 20: ```public int getTurnsOwed()```

The specification is `docs/design/cards-phase-design.md`, section 4.3:
`turnsOwed` is the number of turns the current player was given by an Attack
and has not finished, including the current one. It is 0 on a normal turn and
after setup, so the last turn given by an Attack (1) can be told apart from a
normal turn (0). How it changes is covered by `endTurn` (Method 6),
`eliminate` (Method 9) and `playAttack` (Method 21); these cases only check the
value after setup and after an Attack.

### Step 1-3 Results

| Step | Input | Output |
|------|-------|--------|
| Step 1 | `turnsOwed` | `turnsOwed` |
| Step 2 | Count | Count |
| Step 3 | After setup, after an Attack | 0, >0 (2) |

### Step 4:
##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|------------------|-----------------|--------------|
| TC1 | Players `[A, B]`, right after setup | 0 | y |
| TC2 | Players `[A, B]`, `A` plays Attack | 2 | y |

## Method 21: ```public void playAttack()```

The specification is `docs/design/cards-phase-design.md`: discards an
`ATTACK` from the current player's hand, then ends all of the current player's
turns without drawing and passes the turn to the next remaining player, who
owes the current player's `turnsOwed` plus `ATTACK_TURNS` (2). On a normal turn
(`turnsOwed = 0`) the next player takes 2 turns. An attacked player who plays
Attack passes on their remaining turns, including the current one, plus 2, as
in the official rules' example: 4 on the first of 2 attacked turns, 3 on the
second. The UI only calls it when the current player holds an `ATTACK`, so a
hand without one is not tested.

### Step 1-3 Results

| Step | Input | Output |
|------|-------|--------|
| Step 1 | Current player's hand, discard pile, remaining players, index of the current player, `turnsOwed` | Updated hand, updated discard pile, current player, `turnsOwed` |
| Step 2 | Hand: Collection. Discard pile: Collection. Remaining players: Collection. Index of the current player: Array index. `turnsOwed`: Count | Collection. Pointer. Count |
| Step 3 | Hand: one card, more than one card, duplicate `ATTACK`s, `ATTACK` first, `ATTACK` last. Discard pile: empty, not empty. Remaining players size: 2, max (5). Index of the current player: 0, middle, size-1. `turnsOwed`: 0, 1, 2, >2 (4) | Hand size decreases by 1. Discard pile gains `ATTACK` as its last card. Current player is the next remaining player. `turnsOwed`: 2, 3, 4, 6 |

### Step 4:
##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|------------------|-----------------|--------------|
| TC1 | Players `[A, B]`, `A` is current on a normal turn and holds `[ATTACK]`, discard pile empty | `A`'s hand empty; discard pile `[ATTACK]`; `B` is the current player; `getTurnsOwed()` is 2 | y |
| TC2 | `A` holds `[ATTACK, ATTACK, SKIP]` | `A`'s hand `[ATTACK, SKIP]`; discard pile `[ATTACK]`; `B` is the current player; `getTurnsOwed()` is 2 | y |
| TC3 | Discard pile `[SKIP]`; `A` holds `[DEFUSE, ATTACK]` | `A`'s hand `[DEFUSE]`; discard pile `[SKIP, ATTACK]`; `B` is the current player | y |
| TC4 | Players `[A, B, C, D, E]`; `A` attacks, so `B` owes 2; `B` plays Attack on the first of the 2 turns | `C` is the current player; `getTurnsOwed()` is 4 | y |
| TC5 | Players `[A, B, C, D, E]`; `A` attacks, so `B` owes 2; `B` ends one turn, so `B` owes 1; `B` plays Attack on the second turn | `C` is the current player; `getTurnsOwed()` is 3 | y |
| TC6 | Players `[A, B, C, D, E]`; `A` attacks `B` (2), `B` attacks `C` (4); `C` plays Attack on the first of the 4 turns | `D` is the current player; `getTurnsOwed()` is 6 | y |
| TC7 | Players `[A, B, C, D, E]`, `E` (last) is current on a normal turn and holds `[ATTACK]` | `A` is the current player; `getTurnsOwed()` is 2 | y |
| TC8 | Players `[A, B]`; `A` attacks, so `B` owes 2; `B` plays Attack on the first turn | `A` is the current player again; `getTurnsOwed()` is 4 | y |

## Method 22: ```public void playFavor(Player target, CardType card)```

The specification is `docs/design/cards-phase-design.md`: discards a `FAVOR`
from the current player's hand, then moves one `card` from `target`'s hand to
the current player's hand. `card` is the card `target` chose to give in the UI.
The turn does not end. The UI only calls it when the current player holds a
`FAVOR`, `target` is another remaining player with at least one card, and
`card` is in `target`'s hand, so those cases are not tested. The card type of
`card` is not a separate case, since every type is moved the same way; TC5
uses `FAVOR` itself, since the played `FAVOR` must not be confused with the
received one.

### Step 1-3 Results

| Step | Input | Output |
|------|-------|--------|
| Step 1 | Current player's hand, `target`, `target`'s hand, `card`, discard pile, remaining players, current player | Updated hands of the current player and `target`, other players' hands, updated discard pile, current player |
| Step 2 | Hands: Collection. `target`: Pointer. `card`: Cases. Discard pile: Collection. Remaining players: Collection. Current player: Pointer | Collection. Pointer |
| Step 3 | Current player's hand: one card, more than one card, duplicate `FAVOR`s, `FAVOR` first, `FAVOR` last. `target`'s hand: one card, more than one card, duplicates of `card`, `card` first, `card` last. `card`: the same type as the played card (`FAVOR`), another type. Discard pile: empty, not empty. `target`: before the current player, after it, the last player. Remaining players size: 2, max (5) | Current player's hand loses one `FAVOR` and gains `card` as its last card. `target`'s hand loses one `card`. Discard pile gains `FAVOR` as its last card. Other players' hands unchanged. Current player unchanged |

### Step 4:
##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|------------------|-----------------|--------------|
| TC1 | Players `[A, B]`, `A` is current and holds `[FAVOR]`, `B` holds `[SKIP]`, discard pile empty; `B` gives `SKIP` | `A`'s hand `[SKIP]`; `B`'s hand empty; discard pile `[FAVOR]`; `A` is still the current player | y |
| TC2 | `A` holds `[FAVOR, FAVOR, ATTACK]`, `B` holds `[DEFUSE, SKIP]`; `B` gives `DEFUSE` (first) | `A`'s hand `[FAVOR, ATTACK, DEFUSE]`; `B`'s hand `[SKIP]`; discard pile `[FAVOR]` | y |
| TC3 | Discard pile `[SKIP]`; `A` holds `[ATTACK, FAVOR]`, `B` holds `[ATTACK, SKIP, CATTERMELON]`; `B` gives `CATTERMELON` (last) | `A`'s hand `[ATTACK, CATTERMELON]`; `B`'s hand `[ATTACK, SKIP]`; discard pile `[SKIP, FAVOR]` | y |
| TC4 | `A` holds `[FAVOR]`, `B` holds `[TACOCAT, DEFUSE, TACOCAT]`; `B` gives `TACOCAT` | `A`'s hand `[TACOCAT]`; `B`'s hand has one `TACOCAT` left: `[DEFUSE, TACOCAT]` | y |
| TC5 | `A` holds `[FAVOR]`, `B` holds `[FAVOR]`; `B` gives `FAVOR` | `A`'s hand `[FAVOR]` (the received one); `B`'s hand empty; discard pile `[FAVOR]` | y |
| TC6 | Players `[A, B, C, D, E]`, `C` (middle) is current and holds `[FAVOR]`; `A` (before `C`) holds `[SKIP]` and gives it | `C`'s hand `[SKIP]`; `A`'s hand empty; the other players' hands unchanged; `C` is still the current player | y |
| TC7 | Players `[A, B, C, D, E]`, `A` is current and holds `[FAVOR]`; `E` (last) holds `[SHUFFLE]` and gives it | `A`'s hand `[SHUFFLE]`; `E`'s hand empty; the other players' hands unchanged; `A` is still the current player | y |

## Method 23: `public void playConceal()`

The current player holds `CONCEAL` and another card, and the discard pile contains `ATTACK`.
Unless otherwise noted, only `CONCEAL` leaves the hand, it follows `ATTACK` in the discard pile,
and the same player continues without drawing or revealing a card.

### Step 4: Each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|------------------|-----------------|--------------|
| TC1 | Empty draw pile. | The pile stays empty. | y |
| TC2 | Draw pile holds only `SKIP`. | The pile still holds only `SKIP`. | y |
| TC3 | Draw pile is `[SKIP, FAVOR]`. | Draw order becomes `[FAVOR, SKIP]`. | y |
| TC4 | Draw pile is `[SKIP, FAVOR, FLIP, ATTACK]`. | Draw order becomes `[FAVOR, FLIP, ATTACK, SKIP]`. | y |
| TC5 | White-box case: strict mock deck reports size 1. | Read the size; do not call `moveCard(0, 0)`. | y |

## Method 24: `public List<CardType> playSeeTheFuture()`

### Step 1-3 Results

| Step | Input | Output |
|------|-------|--------|
| Step 1 | Current player's hand, discard pile | Top cards of the draw pile; updated hand and discard pile |
| Step 2 | Hand: Collection. Discard pile: Collection. Returned list: Collection | Collection |
| Step 3 | Hand contents: one SEE_THE_FUTURE, duplicate SEE_THE_FUTURE. Discard pile size: 0, 1. Returned list size: 0, >1 | Size: 0, >1. Discard pile size: 1 |

### Step 4:
##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|------------------|-----------------|--------------|
| TC1 | Hand has one SEE_THE_FUTURE, `deck.peekTop(3)` returns `[A, B, C]` | Returns `[A, B, C]`; `peekTop(3)` called once | y |
| TC2 | Hand has one SEE_THE_FUTURE, discard pile empty | SEE_THE_FUTURE removed from hand; discard pile `[SEE_THE_FUTURE]` | y |
| TC3 | Hand has two SEE_THE_FUTURE | One removed from hand, one remains; discard pile has one SEE_THE_FUTURE | y |
| TC4 | `deck.peekTop(3)` returns `[]` | Returns empty list | y |

## Method 25: `public void playFlip()`

### Step 1-3 Results

| Step | Input | Output |
|------|-------|--------|
| Step 1 | Current player's hand, draw pile size, deck, discard pile | Updated hand and discard pile; deck top two cards swapped when the draw pile has at least 2 cards |
| Step 2 | Hand: Collection. Draw pile size: Count. Discard pile: Collection. (draw pile size, 2): Interval boundary | Collection. Cases (swap, no swap) |
| Step 3 | Hand contents: one FLIP, duplicate FLIP. Draw pile size: 0, 1, 2, >2 (3), max (56). Discard pile size: 0, 1 | Discard pile size: 1. `moveCard(0, 1)` called, `moveCard` not called |

### Step 4:
##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|------------------|-----------------|--------------|
| TC1 | Hand has one FLIP, draw pile size 2 (at the boundary) | `moveCard(0, 1)` called once; FLIP removed from hand; discard pile `[FLIP]` | y |
| TC2 | Hand has one FLIP, draw pile size 1 (one below the boundary) | `moveCard` not called; FLIP removed from hand; discard pile `[FLIP]` | y |
| TC3 | Hand has one FLIP, draw pile size 0 | `moveCard` not called; FLIP removed from hand; discard pile `[FLIP]` | y |
| TC4 | Hand has one FLIP, draw pile size 3 (>2) | `moveCard(0, 1)` called once | y |
| TC5 | Hand has one FLIP, draw pile at max size (56) | `moveCard(0, 1)` called once | y |
| TC6 | Hand has two FLIP, draw pile size 2 | One FLIP removed, one remains; discard pile has one FLIP | y |