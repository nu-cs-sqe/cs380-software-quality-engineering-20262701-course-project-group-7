# TurnController BVA Analysis

## Scope

The design is in `docs/design/one-turn-design.md` (Section 5.2), with the Cards
phase additions in `docs/design/cards-phase-design.md` (Section 6.2).
`TurnController` has two purposes:

1. **Validate user input:** `isValidPosition` checks the position the player
   types when reinserting an Exploding Kitten, and `isPlayable` checks the cards
   the player selects before pressing Play. These are the only places in the
   turn UI where user input is validated. See below for assumptions.
2. **Connect the view to the model:** the constructor and the handlers call the
   right view and `Game` methods in the right order. They will be tested with
   mocks to ensure that they call the correct methods.

Assumptions for the input check:

- The text for reinsert position comes from a JavaFX text field, so it is never `null`.
- `drawPileSize` comes from `Game.getDrawPileSize()`, so it is never negative.
  It can be 0 though, with 2 players, the drawn Exploding Kitten may have been the last
  card in the draw pile.
- The text is not trimmed, so surrounding spaces make it invalid.

## Method under test: `static boolean isValidPosition(String text, int drawPileSize)`

### Step 1–3 Results

| Step | Input | Output |
|------|-------|--------|
| Step 1 | The typed text, the size of the draw pile | Whether the text is a whole number from 0 to `drawPileSize` |
| Step 2 | Text: String. `drawPileSize`: Count. Position (the number in the text): Interval [0, `drawPileSize`] | Boolean |
| Step 3 | Text: empty, blank, not a number, a decimal, a number with a space around it, a number too large for an `int`. `drawPileSize`: 0, >0. Position: −1, 0, middle, `drawPileSize`, `drawPileSize` + 1 | `true`, `false` |

### Step 4: Test cases (each-choice)

| ID | Input (text, drawPileSize) | Expected output | Implemented? |
|----|----------------------------|-----------------|--------------|
| POS-01 | `"0"`, 10 (top of the pile) | `true` | :white_check_mark: |
| POS-02 | `"10"`, 10 (bottom of the pile) | `true` | :white_check_mark: |
| POS-03 | `"5"`, 10 (middle) | `true` | :white_check_mark: |
| POS-04 | `"-1"`, 10 (one below the top) | `false` | :white_check_mark: |
| POS-05 | `"11"`, 10 (one below the bottom) | `false` | :white_check_mark: |
| POS-06 | `"0"`, 0 (empty draw pile; the only position) | `true` | :white_check_mark: |
| POS-07 | `"1"`, 0 (empty draw pile; one below the bottom) | `false` | :white_check_mark: |
| POS-08 | `""`, 10 (empty) | `false` | :white_check_mark: |
| POS-09 | `" "`, 10 (blank) | `false` | :white_check_mark: |
| POS-10 | `"abc"`, 10 (not a number) | `false` | :white_check_mark: |
| POS-11 | `"2.5"`, 10 (decimal) | `false` | :white_check_mark: |
| POS-12 | `" 3"`, 10 (leading space) | `false`; the text is not trimmed | :white_check_mark: |
| POS-13 | `"99999999999"`, 10 (too large for an `int`) | `false` | :white_check_mark: |

## Method under test: `static boolean isPlayable(List<CardType> selected)`

- `selected` comes from `TurnView.getSelectedCards()`, so it is never `null`,
  it only holds cards in the current player's hand, and each card in the hand
  is in it at most once.
- `EXPLODING_KITTEN` is never in a hand, so it is never selected and not tested.
- There is one copy of each invented card, so two of the same cannot be
  selected and is not tested.

### Step 1–3 Results

| Step | Input | Output |
|------|-------|--------|
| Step 1 | The selected cards | Whether they form one play (cards-phase design, Section 2) |
| Step 2 | Selected cards: Collection. Each card: Cases | Boolean |
| Step 3 | Size: 0, 1, 2, 3. One card: each of the 8 single-play cards, `DEFUSE`, a cat card, `DR_YIJI`, `UNCLE_BOB`. Two cards: the same cat card (each of the 5 cat types), two different cat cards, a cat card and another card, two of the same non-cat card, `DR_YIJI` and `UNCLE_BOB` (both orders), `DR_YIJI` and another card. Three cards: three of the same cat card, a single-play card followed by `DR_YIJI` and `UNCLE_BOB` | `true`, `false` |

### Step 4: Test cases (each-choice)

| ID | Input (selected) | Expected output | Implemented? |
|----|------------------|-----------------|--------------|
| PLAYABLE-01 | `[ATTACK]` | `true` | :white_check_mark: |
| PLAYABLE-02 | `[SKIP]` | `true` | :white_check_mark: |
| PLAYABLE-03 | `[FAVOR]` | `true` | :white_check_mark: |
| PLAYABLE-04 | `[SHUFFLE]` | `true` | :white_check_mark: |
| PLAYABLE-05 | `[SEE_THE_FUTURE]` | `true` | :white_check_mark: |
| PLAYABLE-06 | `[CONCEAL]` | `true` | :white_check_mark: |
| PLAYABLE-07 | `[FLIP]` | `true` | :white_check_mark: |
| PLAYABLE-08 | `[DUMPSTER_DIVE]` | `true` | :white_check_mark: |
| PLAYABLE-09 | `[DEFUSE]` | `false` (a Defuse is only used when an Exploding Kitten is drawn) | :white_check_mark: |
| PLAYABLE-10 | `[TACOCAT]` (a single cat card case) | `false` | :white_check_mark: |
| PLAYABLE-11 | `[DR_YIJI]` | `false` | :white_check_mark: |
| PLAYABLE-12 | `[UNCLE_BOB]` | `false` | :white_check_mark: |
| PLAYABLE-13 | `[TACOCAT, TACOCAT]` | `true` | :white_check_mark: |
| PLAYABLE-14 | `[CATTERMELON, CATTERMELON]` | `true` | :white_check_mark: |
| PLAYABLE-15 | `[HAIRY_POTATO_CAT, HAIRY_POTATO_CAT]` | `true` | :white_check_mark: |
| PLAYABLE-16 | `[BEARD_CAT, BEARD_CAT]` | `true` | :white_check_mark: |
| PLAYABLE-17 | `[RAINBOW_RALPHING_CAT, RAINBOW_RALPHING_CAT]` | `true` | :white_check_mark: |
| PLAYABLE-18 | `[TACOCAT, BEARD_CAT]` (two different cat cards) | `false` | :white_check_mark: |
| PLAYABLE-19 | `[TACOCAT, ATTACK]` (a cat card and another card) | `false` | :white_check_mark: |
| PLAYABLE-20 | `[SKIP, SKIP]` (two of the same non-cat card) | `false` | :white_check_mark: |
| PLAYABLE-21 | `[DR_YIJI, UNCLE_BOB]` | `true` | :white_check_mark: |
| PLAYABLE-22 | `[UNCLE_BOB, DR_YIJI]` | `true` | :white_check_mark: |
| PLAYABLE-23 | `[DR_YIJI, SKIP]` | `false` | :white_check_mark: |
| PLAYABLE-24 | `[]` (nothing selected) | `false` | :white_check_mark: |
| PLAYABLE-25 | `[TACOCAT, TACOCAT, TACOCAT]` | `false` | :white_check_mark: |
| PLAYABLE-26 | `[SKIP, DR_YIJI, UNCLE_BOB]` (starts with a single-play card) | `false` | :white_check_mark: |

## Handlers

These cases use a mocked `TurnView` (EasyMock, strict where the order matters)
and a mocked `Game`, to check that the controller calls the expected methods.
The private handlers are reached by capturing the handler the constructor
registers on the view and running it. `Player`s are real objects (e.g.
`new Player("Ana")`) returned by the mocked `Game` since we only need it for data, not behavior.

### Method under test: `TurnController(TurnView view, Game game, ResourceBundle bundle)`

The view needs the bundle before it can show any text, so the constructor
passes it to `updateText` before starting the first turn.

| ID | State of the system | Expected output | Implemented? |
|----|---------------------|-----------------|--------------|
| CTRL-01 | English bundle; `game.getCurrentPlayer()` is Ana | In order: `setOnRevealHand`, `setOnDraw`, `setOnReinsert`, `setOnPlayCard`, `setOnTargetChosen`, `setOnStealChosen`, `setOnPassedToTarget`, `setOnCardGiven`, `setOnPassedBack`, `updateText` with the English bundle, `showTurn("Ana")` | :white_check_mark: |
| CTRL-02 | Chinese bundle (the language chosen at setup); `game.getCurrentPlayer()` is Ana | `updateText` with the Chinese bundle | :white_check_mark: |

### Method under test: `handleRevealHand()` (via `setOnRevealHand`)

The hand of the current player is never empty in this phase (every player
starts with 8 cards, and only a used Defuse leaves a hand before the player is
eliminated) so an empty hand is not tested. REVEAL-02 uses shortened hands because
it only checks whose hand is shown.

| ID | State of the system | Expected output | Implemented? |
|----|---------------------|-----------------|--------------|
| REVEAL-01 | Current player Ana holds `[DEFUSE, TACOCAT, TACOCAT, ATTACK, SKIP, FAVOR, SHUFFLE, FLIP]` (8 cards after setup, with a duplicate) | `showHand` with that hand, in the same order | :white_check_mark: |
| REVEAL-02 | Ana and Ben are players; Ben is the current player and holds `[DEFUSE, BEARD_CAT]`, Ana holds `[SKIP]` | `showHand([DEFUSE, BEARD_CAT])`; the current player's hand is shown, not another player's | :white_check_mark: |

### Method under test: `handleDraw()` (via `setOnDraw`)

`Game` decides what happens when a card is drawn and returns it as a
`DrawResult`, and the controller only shows the result. The cases cover each
`DrawResult` value, and for `PLAYER_ELIMINATED` both values of
`game.isGameOver()`. The eliminated player is the player who drew, so the
controller reads the current player before calling `drawCard()`. After an
elimination or a card added, `game.getCurrentPlayer()` is already the next
player. Every draw first clears the previous error, such as one left by Play on invalid cards.

| ID | State of the system | Expected output | Implemented? |
|----|---------------------|-----------------|--------------|
| DRAW-01 | Ana is the current player; `drawCard()` returns `CARD_ADDED`; Ben is the current player afterwards | In order: `clearError()`, `showTurn("Ben")` | :white_check_mark: |
| DRAW-02 | Ana is the current player; `drawCard()` returns `DEFUSE_NEEDED`; `getDrawPileSize()` is 20 | `showReinsertPrompt(20)`; `showTurn` not called | :white_check_mark: |
| DRAW-03 | Ana, Ben and Cy are players; Ana is the current player; `drawCard()` returns `PLAYER_ELIMINATED`; `isGameOver()` is false; Ben is the current player afterwards | In order: `showEliminated("Ana")`, `showTurn("Ben")` | :white_check_mark: |
| DRAW-04 | Ana and Ben are players; Ana is the current player; `drawCard()` returns `PLAYER_ELIMINATED`; `isGameOver()` is true; `getWinner()` is Ben | In order: `showEliminated("Ana")`, `showWinner("Ben")`; `showTurn` not called | :white_check_mark: |

### Method under test: `handleReinsert()` (via `setOnReinsert`)

Called when the player confirms a reinsert position after `DEFUSE_NEEDED`. The
input is checked with `isValidPosition` against `game.getDrawPileSize()`, so
the cases only need one valid and one invalid position of each kind that
changes what the handler does. The position boundaries are covered by `isValidPosition` tests. 
Every attempt first clears the previous error. "English text" and
"Chinese text" mean the value of `turn.position.invalid` in
`message.properties` and `message_zh.properties`.

| ID | State of the system | Expected output | Implemented? |
|----|---------------------|-----------------|--------------|
| REINSERT-01 | Ana is the current player; entered `"0"` (top); `getDrawPileSize()` is 20; Ben is the current player afterwards | In order: `getEnteredPosition()`, `clearError()`, `game.reinsertExplodingKitten(0)`, `showTurn("Ben")` | :white_check_mark: |
| REINSERT-02 | Entered `"20"` (bottom); `getDrawPileSize()` is 20 | `game.reinsertExplodingKitten(20)` | :white_check_mark: |
| REINSERT-03 | Entered `"21"`; `getDrawPileSize()` is 20 | In order: `getEnteredPosition()`, `clearError()`, `showError(English text)`, `showReinsertPrompt(20)`; `reinsertExplodingKitten` and `showTurn` not called | :white_check_mark: |
| REINSERT-04 | Chinese bundle; entered `"21"`; `getDrawPileSize()` is 20 | `showError(Chinese text)` | :white_check_mark: |
| REINSERT-05 | Entered `"21"`, then `"5"` on the next attempt; `getDrawPileSize()` is 20 | First attempt: `showError(English text)`, `showReinsertPrompt(20)`. Second attempt: `clearError()`, `game.reinsertExplodingKitten(5)`, `showTurn` of the next player; the error from the first attempt is cleared | :white_check_mark: |

### Method under test: `handlePlayCard()` (via `setOnPlayCard`)

Called when Play is pressed. The selection is read with `getSelectedCards()`
and checked with `isPlayable`, whose cases above cover every kind of
selection, so the cases only need one selection that cannot be played and each
card that the controller plays. Each card calls only its `Game` play method;
the card effects are tested in `GameTest`. After Attack and Skip the next turn
starts, after Dr. Yiji and Uncle Bob the winner is shown, and after any other
card the updated hand is shown (design Section 5, steps 3 and 5). The updated
hand is shown first, and See the Future's cards or a received card after it.
Showing the hand hides what an earlier play showed, so for example the top
cards seen before a Shuffle are not left on screen. Every attempt first clears
the previous error. "English
text" and "Chinese text" mean the value of `turn.play.invalid` in
`message.properties` and `message_zh.properties`.

| ID | State of the system | Expected output | Implemented? |
|----|---------------------|-----------------|--------------|
| PLAY-01 | Selected `[DEFUSE]` | In order: `getSelectedCards()`, `clearError()`, `showError(English text)`; no `Game` play method and `showHand` not called, so the cards stay in the hand | :white_check_mark: |
| PLAY-02 | Chinese bundle; selected `[DEFUSE]` | `showError(Chinese text)` | :white_check_mark: |
| PLAY-03 | Ana is the current player; selected `[SHUFFLE]`; Ana holds `[DEFUSE, TACOCAT]` after the play | In order: `getSelectedCards()`, `clearError()`, `game.playShuffle()`, `showHand([DEFUSE, TACOCAT])` | :white_check_mark: |
| PLAY-04 | Selected `[DR_YIJI, UNCLE_BOB]`; `getWinner()` is Ana afterwards | In order: `getSelectedCards()`, `clearError()`, `game.playWinPair()`, `showWinner("Ana")` | :white_check_mark: |
| PLAY-05 | Ana is the current player; selected `[SKIP]`; Ben is the current player afterwards | In order: `getSelectedCards()`, `clearError()`, `game.playSkip()`, `showTurn("Ben")` | :white_check_mark: |
| PLAY-06 | Ana is the current player; selected `[ATTACK]`; Ben is the current player afterwards | In order: `getSelectedCards()`, `clearError()`, `game.playAttack()`, `showTurn("Ben")` | :white_check_mark: |
| PLAY-07 | Ana is the current player; selected `[CONCEAL]`; Ana holds `[DEFUSE]` after the play | In order: `getSelectedCards()`, `clearError()`, `game.playConceal()`, `showHand([DEFUSE])` | :white_check_mark: |
| PLAY-08 | Ana is the current player; selected `[FLIP]`; Ana holds `[DEFUSE]` after the play | In order: `getSelectedCards()`, `clearError()`, `game.playFlip()`, `showHand([DEFUSE])` | :white_check_mark: |
| PLAY-09 | Ana is the current player; selected `[SEE_THE_FUTURE]`; `playSeeTheFuture()` returns `[ATTACK, SKIP, DEFUSE]`; Ana holds `[DEFUSE]` after the play | In order: `getSelectedCards()`, `clearError()`, `game.playSeeTheFuture()`, `showHand([DEFUSE])`, `showFuture([ATTACK, SKIP, DEFUSE])` | :white_check_mark: |
| PLAY-10 | Ana is the current player; selected `[DUMPSTER_DIVE]`; `playDumpsterDive()` returns true; Ana holds `[DEFUSE]` after the play | In order: `getSelectedCards()`, `clearError()`, `game.playDumpsterDive()`, `showHand([DEFUSE])`, `showReceivedCard(DEFUSE)` | :white_check_mark: |
| PLAY-11 | Ana is the current player; selected `[DUMPSTER_DIVE]`; `playDumpsterDive()` returns false; Ana holds `[TACOCAT]` after the play | In order: `getSelectedCards()`, `clearError()`, `game.playDumpsterDive()`, `showHand([TACOCAT])`; `showReceivedCard` not called | :white_check_mark: |

### Method under test: `handlePlayCard()` for Favor and cat pairs (via `setOnPlayCard`)

Favor and a cat pair need another player to take a card from. The targets are
the other remaining players who have at least one card (`availableTargets()`), 
in turn order. The current player is never
a target, even with cards in hand. An eliminated player is never a target either. When there is no
target, the player is told and the cards stay in the han,
otherwise the target prompt is shown and no `Game` play method is called yet.
"English text" and "Chinese text" mean the value of `turn.target.none` in
`message.properties` and `message_zh.properties`.

| ID | State of the system | Expected output | Implemented? |
|----|---------------------|-----------------|--------------|
| TARGET-01 | Remaining players Ana, Ben, Cy; Ana is the current player and holds `[TACOCAT, TACOCAT]`; Ben holds `[SKIP]`, Cy holds `[ATTACK]`; selected `[TACOCAT, TACOCAT]` | In order: `getSelectedCards()`, `clearError()`, `showTargetPrompt(["Ben", "Cy"])`; Ana is not a target | :white_check_mark: |
| TARGET-02 | As TARGET-01, but Ben holds no cards | `showTargetPrompt(["Cy"])`; Ben is not a target | :white_check_mark: |
| TARGET-03 | Remaining players Ana, Ben, Cy; Ana is the current player; Ben and Cy hold no cards; selected `[TACOCAT, TACOCAT]` | In order: `getSelectedCards()`, `clearError()`, `showError(English text)`; `showTargetPrompt` and `showHand` not called, so the cards stay in the hand | :white_check_mark: |
| TARGET-04 | Chinese bundle; otherwise as TARGET-03 | `showError(Chinese text)` | :white_check_mark: |
| TARGET-05 | Remaining players Ana and Ben; Ana is the current player; Ben holds `[SKIP]`; selected `[FAVOR]` | In order: `getSelectedCards()`, `clearError()`, `showTargetPrompt(["Ben"])` | :white_check_mark: |

### Method under test: `handleTargetChosen()` for a cat pair (via `setOnTargetChosen`)

Called when the current player chooses a target. The target is found by name
among the remaining players (`chosenTarget()`); names are unique, checked at
setup. For a cat pair, the target's cards are shown face down so the player
can pick one. The cases choose the first and the last other player.

| ID | State of the system | Expected output | Implemented? |
|----|---------------------|-----------------|--------------|
| STEAL-01 | Remaining players Ana, Ben, Cy; Ana is the current player; selected `[TACOCAT, TACOCAT]`; chosen target `"Cy"`, who holds `[ATTACK, SKIP, DEFUSE]` | `showStealPrompt("Cy", 3)` | :white_check_mark: |
| STEAL-02 | As STEAL-01, but the chosen target is `"Ben"`, who holds `[SKIP]` | `showStealPrompt("Ben", 1)` | :white_check_mark: |

### Method under test: `handleStealChosen()` (via `setOnStealChosen`)

Called when the player picks a face-down card. `Game` chooses the card taken
with its `Random`, so the face-down card picked is only a display (design
Section 6.1). The updated hand is shown first and then the received card, 
since showing the hand hides an earlier received card.

| ID | State of the system | Expected output | Implemented? |
|----|---------------------|-----------------|--------------|
| STEAL-03 | Remaining players Ana and Ben; Ana is the current player; selected `[BEARD_CAT, BEARD_CAT]`; chosen target `"Ben"`; `playCatPair(BEARD_CAT, Ben)` returns `SKIP`; Ana holds `[SKIP]` afterwards | In order: `game.playCatPair(BEARD_CAT, Ben)`, `showHand([SKIP])`, `showReceivedCard(SKIP)` | :white_check_mark: |

### Favor: `handleTargetChosen()`, `handlePassedToTarget()`, `handleCardGiven()` and `handlePassedBack()`

Favor needs the target to choose the card, so the device is passed to the
target and back. Each step is a handler reached
through the matching `setOn...` registered by the constructor. The card
played is read from `getSelectedCards()` when the target is chosen, so
`handleTargetChosen()` tells Favor from a cat pair. 
The view keeps the chosen target and the given card until the
next `showHand` or `showTurn`, so each step reads them from the view again.
Favor does not end the turn.

| ID | State of the system | Expected output | Implemented? |
|----|---------------------|-----------------|--------------|
| FAVOR-01 | Remaining players Ana and Ben; Ana is the current player; selected `[FAVOR]`; chosen target `"Ben"` | In order: `getSelectedCards()`, `getChosenTarget()`, `showPassToTargetPrompt("Ben")`; `showStealPrompt` not called | :white_check_mark: |
| FAVOR-02 | Remaining players Ana and Ben; chosen target `"Ben"`, who holds `[SKIP, DEFUSE]`; Ben confirms he has the device | `showGivePrompt("Ben", [SKIP, DEFUSE])` | :white_check_mark: |
| FAVOR-03 | Remaining players Ana and Ben; Ana is the current player; chosen target `"Ben"`; Ben gives `SKIP` | In order: `game.playFavor(Ben, SKIP)`, `showPassBackPrompt("Ana")` | :white_check_mark: |
| FAVOR-04 | Ana is the current player and holds `[ATTACK, SKIP]` after the play; the given card is `SKIP`; Ana confirms she has the device back | In order: `showHand([ATTACK, SKIP])`, `showReceivedCard(SKIP)` | :white_check_mark: |

### Method under test: `showCurrentPlayersTurn()` (via the constructor and the handlers)

Every new turn starts through this method: the constructor, `handleDraw`,
`handleReinsert`, Skip and Attack. It shows whose turn
it is, and also how many turns the current player has left when
`game.getTurnsOwed()` is more than 1, happens after an Attack.
`getTurnsOwed()` is 0 on a normal turn and 1 on the last turn given by an
Attack (`Game` BVA, Method 20), so the boundary is between 1 and 2. The
turns left are shown after `showTurn`, since `showTurn` hides what the previous turn showed. The cases
above that start a new turn (the constructor, `handleDraw`, `handleReinsert`,
Skip and Attack) are not repeated for the turns left. Their tests only add a
`getTurnsOwed()` call that returns 0.

| ID | State of the system | Expected output | Implemented? |
|----|---------------------|-----------------|--------------|
| TURNS-01 | Ana is the current player on a normal turn; `getTurnsOwed()` is 0 | `showTurn("Ana")`; `showTurnsRemaining` not called | :white_check_mark: |
| TURNS-02 | Ana is the current player; selected `[ATTACK]`; Ben is the current player afterwards and `getTurnsOwed()` is 2 | In order: `game.playAttack()`, `showTurn("Ben")`, `showTurnsRemaining(2)` | :white_check_mark: |
| TURNS-03 | Ana was attacked and is the current player; `drawCard()` returns `CARD_ADDED`; Ana is still the current player afterwards and `getTurnsOwed()` is 1 (her last attacked turn) | `showTurn("Ana")`; `showTurnsRemaining` not called | :white_check_mark: |

## Integration with the real domain classes

The cases above use a mocked `Game`. This case uses the real `Game`, `Deck` 
and `Player` with a mocked view (like START-06 for `GameSetupController`), and presses all three 
buttons available in this phase.  It covers "the UI path from a button press to `Game`" listed under "Not
covered here" in `docs/integration_test/F2-one-turn.md`.

The game is set up with `Deck.createStandardDeck(new Random(0))`, and an
Exploding Kitten is put on top of the draw pile with `insertAt`. After setup, a 2 player 
game has 35 cards in the draw pile and every player holds a Defuse.

| ID | State of the system | Expected output | Implemented? |
|----|---------------------|-----------------|--------------|
| FLOW-01 | Real game with Ana and Ben, set up; Exploding Kitten put on top of the draw pile; Ana is the current player. Show Hand is pressed, then Draw, then the position `"0"` is confirmed | In order: `showTurn("Ana")`; `showHand` with Ana's hand; `clearError()`, `showReinsertPrompt(35)` (the Kitten was drawn, so the pile is back to 35); `getEnteredPosition()`, `clearError()`, `showTurn("Ben")`. Afterwards Ben is the current player and the draw pile has 36 cards | :white_check_mark: |
