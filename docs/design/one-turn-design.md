# One Turn Phase - Design

This section follows the user story and use case for the One Turn phase. It
lists the classes and methods this phase adds, and the cards they are designed
for.

## 1. Proposed deck for this game

The game uses the Original Edition deck with **Nope removed**. The 5 Nope
cards are replaced by 5 invented cards, so the deck keeps 56 cards.
The setup phase is therefore unchanged.
`CardType`, `Deck.createStandardDeck` and `game-setup-phase.md` rule 1 use this deck.
The effects of the invented cards are added in the Cards phase.

| Card | Count |
|------|-------|
| Exploding Kitten | 4 |
| Defuse | 6 |
| See the Future | 5 |
| Attack | 4 |
| Skip | 4 |
| Favor | 4 |
| Shuffle | 4 |
| Cat cards (Tacocat, Cattermelon, Hairy Potato Cat, Beard Cat, Rainbow-Ralphing Cat) | 4 each (20) |
| Win Condition Cards (invented, `DR_YIJI` and `UNCLE_BOB`) | 1 each (2) |
| Conceal, Dumpster Dive, Flip (invented, `CONCEAL`, `DUMPSTER_DIVE`, `FLIP`) | 1 each (3) |
| **Total** | **56** |

Dr. Yiji and Uncle Bob are two halves of one custom win condition. A player holding both can play
them together to win the game.

## 2. Capabilities and the cards that need them

**In this specific phase, only Exploding Kittens and Defuse is implemented since they are mandatory parts of each turn.**

Every new capability exists because they are either:
- Required to run each turn (as specified in User Story)
- Related to Exploding Kittens card or Defuse card
- Shared helper method for multiple cards in the deck.
    - This is designed such that in the next phase, independent development of cards would not accidentally create very similar/identical helper methods or become heavily dependent on methods that are simultaneously in development.
    - Helpers used by only one card are added together with that card in the Cards phase.

| Capability | Method | Class | Needed by | Phase |
|------------|--------|-------|-----------|-------|
| Whose turn it is | `getCurrentPlayer()` | `Game` | every turn | One Turn |
| Pass the turn | `endTurn()` | `Game` | every turn; Attack, Skip | One Turn |
| Draw to end a turn | `drawCard()` | `Game` | every turn | One Turn |
| Remove a player | `eliminate(Player)` | `Game` | Exploding Kitten | One Turn |
| Reinsert a card at a position | `insertAt(CardType, int)` | `Deck` | Defuse | One Turn |
| Use a Defuse | `reinsertExplodingKitten(int)` | `Game` | Defuse | One Turn |
| Discard cards | `add`, `addAll` | `DiscardPile` | Defuse, elimination, every played card | One Turn |
| Remove a card from a hand | `removeFromHand(CardType)` | `Player` | Defuse, every played card, Favor | One Turn |
| Empty a hand | `discardHand()` | `Player` | elimination | One Turn |
| End of game | `isGameOver()`, `getWinner()` | `Game` | elimination | One Turn |
| Shuffle the draw pile | `shuffle()` (exists) | `Deck` | Shuffle (used in Cards) | Setup |

## 3. Classes

### 3.1 `DrawResult` (enum, package `domain`)

**Responsibility:** tells the caller what happened when a card was drawn. This gets back to the UI to determine what to show accordingly.

| Value | Meaning | Next step for the UI |
|-------|---------|----------------------|
| `CARD_ADDED` | A card that is not an Exploding Kitten went to the hand; the turn ended. | Show the next player. |
| `DEFUSE_NEEDED` | An Exploding Kitten was drawn and the player has a Defuse. | Ask for a position, then call `reinsertExplodingKitten`. |
| `PLAYER_ELIMINATED` | An Exploding Kitten was drawn and the player has no Defuse. | Show the elimination, then check `isGameOver()`. |

### 3.2 `Deck` (additions)

| Member | Description |
|--------|-------------|
| `+ void insertAt(CardType type, int position)` | Inserts the card so that it becomes position `position` from the top: 0 is the top, `size()` is the bottom. The position is validated by the UI. |

### 3.3 `Player` (additions)

| Member | Description |
|--------|-------------|
| `+ void removeFromHand(CardType card)` | Removes one copy of `card`. The caller only removes cards the player holds. |
| `+ List<CardType> discardHand()` | Empties the hand and returns the removed cards. |

### 3.4 `DiscardPile` (class, package `domain`)

**Responsibility:** holds played and discarded cards.

| Member | Description |
|--------|-------------|
| `- List<CardType> cards` | Discarded cards, most recent last. |
| `+ void add(CardType card)` | Adds one card. |
| `+ void addAll(List<CardType> cards)` | Adds several cards (an eliminated player's hand). |
| `+ int size()` | Number of discarded cards. |
| `+ List<CardType> getCards()` | Unmodifiable copy, most recent last. |

### 3.5 `Game` (additions and changes)

| Member | Description |
|--------|-------------|
| `- final DiscardPile discardPile` | Created by `Game`. |
| `- int currentPlayerIndex` | Index of the current player among the remaining players; 0 after setup. |
| `+ Player getCurrentPlayer()` *(changed)* | Returns the remaining player at `currentPlayerIndex`. |
| `+ List<Player> getRemainingPlayers()` | Players not eliminated, in turn order. |
| `+ void endTurn()` | Passes the turn to the next remaining player. |
| `+ DrawResult drawCard()` | See Section 4. |
| `+ void reinsertExplodingKitten(int position)` | Called after `drawCard()` returns `DEFUSE_NEEDED`. Removes a Defuse from the current player's hand and discards it, puts the Exploding Kitten at `position` with `Deck.insertAt`, and ends the turn. |
| `+ void eliminate(Player player)` | Moves the player's hand to the discard pile and removes the player from the remaining players. The next player is the one who would have played after them. |
| `+ int getDrawPileSize()` | Number of cards in the draw pile, used by the UI to validate positions (0 to this size). |
| `+ boolean isGameOver()` | True when one player remains. |
| `+ Player getWinner()` | The remaining player; only meaningful once `isGameOver()` is true. |
| `+ List<CardType> getDiscardedCards()` | Copy of the discard pile, for display and tests. |
| `- void discardFromHand(CardType card)` | Removes `card` from the current player's hand and adds it to the discard pile. Used by `reinsertExplodingKitten` for the Defuse, and shared for many cards for the next phase. |

**Game is no longer declared final, so TurnController can be tested with a mocked Game.**

`Game` trusts its caller to use these methods in the right order. The only caller is the UI's `TurnController`, which
only asks for a position after `DEFUSE_NEEDED`, only enables Draw otherwise, and only calls `getWinner()` once `isGameOver()` is true.
The controller will be implemented with tests check that order.

## 4. `drawCard()` behavior

| Step | Action |
|------|--------|
| 1 | `card = deck.draw()`. |
| 2 | If `card` is not an Exploding Kitten: add it to the current player's hand, call `endTurn()`, return `CARD_ADDED`. |
| 3 | If the current player has a Defuse (`countInHand(DEFUSE) > 0`): return `DEFUSE_NEEDED`. The turn continues until `reinsertExplodingKitten` is called. |
| 4 | Otherwise: `eliminate(currentPlayer)`; the Exploding Kitten is removed from the game. Return `PLAYER_ELIMINATED`. |

## 5. UI (MVC with JavaFX)

The turn screen follows the same MVC structure as the setup UI.

The Cards phase changes some of these members (`showTurn`, `showHand`,
`showReinsertPrompt`, `showWinner` and the `TurnController` constructor) and
adds new ones. Their current behavior is in `cards-phase-design.md`, Section 6.

### 5.1 `TurnView` (class, package `ui.view`)

| Member | Description |
|--------|-------------|
| `+ Parent getRoot()` | Root node. |
| `+ void setOnRevealHand(Runnable handler)` | Called when Show hand is pressed. |
| `+ void setOnDraw(Runnable handler)` | Called when Draw is pressed. |
| `+ void setOnReinsert(Runnable handler)` | Called when the reinsert position is confirmed. |
| `+ void showTurn(String playerName)` | Starts a turn: shows whose turn it is and the Show hand button; hides the previous hand and the Draw button. |
| `+ void showHand(List<CardType> hand)` | Shows the active player's hand and the Draw button. Card names come from the bundle (Section 7). |
| `+ void showReinsertPrompt(int maxPosition)` | Asks for a position from 0 to `maxPosition`. |
| `+ String getEnteredPosition()` | The position text as typed. |
| `+ void showEliminated(String playerName)` | Shows that a player was eliminated. |
| `+ void showWinner(String playerName)` | Shows the winner and ends play. |
| `+ void showError(String message)`, `+ void clearError()` | Already translated messages. |
| `+ void updateText(ResourceBundle bundle)` | Sets all text from the bundle. |

### 5.2 `TurnController` (class, package `ui.controller`)

| Member | Description |
|--------|-------------|
| `+ TurnController(TurnView view, Game game, ResourceBundle bundle)` | Registers the handlers and starts the first turn with `view.showTurn(...)`. |
| `+ static boolean isValidPosition(String text, int drawPileSize)` | True if `text` is a whole number from 0 to `drawPileSize`. |
| `- void handleRevealHand()` | Calls `view.showHand(game.getCurrentPlayer().getHand())`. |
| `- void handleDraw()` | Calls `game.drawCard()` and responds to the `DrawResult`: start the next turn with `view.showTurn(...)` (hand hidden), show the reinsert prompt, or show the elimination and then either the winner (if `isGameOver()`) or the next turn. |
| `- void handleReinsert()` | Validates the entered position; shows an error and asks again if invalid, otherwise calls `game.reinsertExplodingKitten(position)` and starts the next turn with `view.showTurn(...)` (hand hidden). |

All controller methods will have BVA and will be tested with a mocked view.

## 6. Addition: `ScreenRouter`

A small router switches the window between the setup screen and the turn
screen so controllers do not create other screens.

### 6.1 `ScreenRouter` (interface, package `ui.navigation`)

| Member | Description |
|--------|-------------|
| `+ void showSetup()` | Shows the setup screen. |
| `+ void showTurn(Game game, ResourceBundle bundle)` | Shows the turn screen for a set-up game, in the language chosen during setup. |

NOTE: controllers depend on this interface.

### 6.2 `JavaFxScreenRouter` (class, package `ui.navigation`)

**Responsibility:** JavaFX wiring only. Holds the `Stage`, creates each
screen's view and controller, and replaces the scene's root.

| Member | Description |
|--------|-------------|
| `+ JavaFxScreenRouter(Stage stage)` | Stores the window. |
| `+ void showSetup()` | Creates `GameSetupView` and `GameSetupController` and shows the view. |
| `+ void showTurn(Game game, ResourceBundle bundle)` | Creates `TurnView` and `TurnController` and shows the view. |

It contains no logic, so it is excluded from coverage and mutation testing.

### 6.3 Changes to the setup screen

- `Main.start` creates `JavaFxScreenRouter` and calls `showSetup()`.
- `GameSetupController` receives the `ScreenRouter` in its constructor.
- After a successful setup, the setup screen shows the turn order (as now)
  and a Begin button. Its handler calls
  `router.showTurn(game, bundle)`, so the turn screen starts with the chosen
  language.
- `GameSetupView` gains `setOnBegin(Runnable handler)` to match the new begin button after showing player list.

## 7. Card names i18n

Card types are shown to players, and their names will be internationalized.

# User Story
As a player of Exploding Kittens,
I want the game to guide me through my turn (tapping a "Show Hand" button to reveal my hand, then drawing a card to end my turn),
so that I can take actions, follow the rules correctly, and pass play to the next player without tracking the rules manually.

## Acceptance Criteria
1. The game must clearly indicate whose turn it is. The player's hand stays hidden until the active player taps "Show Hand".
2. The turn ends by the active player drawing exactly one card from the top
3. If the drawn card is a regular card, it is added to the active player’s hand and the turn passes to the next player
4. If the drawn card is an Exploding Kitten
   1. If the player has a Defuse card, the Defuse is discarded, the Exploding Kitten is reinserted into the pile at a position the player chooses and the turn ends
   2. If the player has no Defuse card, the player is eliminated and their hand is discarded
5. If only one player remains, the game ends. Otherwise, the turn order advances to the next remaining player.

# Use Case 2: Play One Turn

## Actor
Player

## Preconditions
- A game has been set up
- It is the active player's turn
- The pile contains at least one card

## Main Flow:
1. System announces the active player and displays a "Show Hand" button.
2. Player taps "Show Hand".
3. System displays the player's hand.
4. System prompts the player to end their turn by drawing. (Playing action cards is not part of this phase.)
5. Player chooses to draw a card.
6. System removes the top card from the draw pile.
7. System determines the drawn card is not an Exploding Kitten.
8. System adds the card to the player's hand.
9. System ends the turn and advances to the next player in the turn order.
10. System checks for a winner (more than one player remains, so the game continues).

## Alternative Flow:
**7.a Drawn card is an Exploding Kitten and the player has a Defuse card:**

    1. System discards the player’s Defuse card.
    2. System asks the player where to reinsert the Exploding Kitten in the draw pile.
    3. Player enters a position.
    4. System inserts the Exploding Kitten at that position.
    5. Resume at Step 9.
**7.b Drawn card is an Exploding Kitten and the player has no Defuse card:**

    1. System eliminates the player, the Exploding Kitten card and moves the rest of their hand to the discard pile.
    2. System removes the player from the turn order.
    3. Resume at Step 10.
**7.c Player enters an invalid insertion position (in 5.a):**

    1.System indicates that the position is invalid.
    2.Resume at 7.a, Step 2.
**10.a Only one player remains:**

    1. System declares that player the winner.
    2. System ends the game.

## Postconditions:
- The active player’s turn has ended and the draw pile has one fewer card (or the same count if an Exploding Kitten was reinserted).
- The active player either holds one additional card, has used a Defuse and reinserted the Exploding Kitten, or has been eliminated.
- The turn order points to the next remaining player, or the game has ended with a winner.
