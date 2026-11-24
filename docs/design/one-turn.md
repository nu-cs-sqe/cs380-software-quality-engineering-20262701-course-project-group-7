# One Turn Phase - Design Doc

## Additional game rules that the design follows beyond acceptance criteria

1. **Supported Action Cards in this phase:** `SKIP` (ends the active player's turn immediately without drawing), `SHUFFLE` (shuffles the draw pile in place), and `SEE_THE_FUTURE` (reveals up to the top 3 cards of the draw pile without removing them). `DEFUSE` is triggered automatically when drawing an `EXPLODING_KITTEN` and cannot be played manually. `NOPE`, `ATTACK`, `FAVOR`, and standalone Cat cards are not playable in this phase and are rejected if selected.
2. **Valid Exploding Kitten reinsertion range:** Index `0` represents the top of the draw pile, and index `deck.size()` represents the bottom of the draw pile (inclusive range `[0, deck.size()]`).
3. **Discard pile tracking:** Played action cards, spent `DEFUSE` cards, fatally drawn `EXPLODING_KITTEN` cards, and eliminated players' hands are moved into a discard pile.
4. **Pending Defuse placement lock:** When an active player draws an `EXPLODING_KITTEN` and consumes a `DEFUSE`, the game enters a pending placement state until a valid reinsertion index is provided. No other turn actions can be executed while in this state.
5. **Elimination and circular turn order:** When an active player is eliminated, they are removed from `players`, and turn order advances to the next remaining player without skipping anyone.

## Classes

### 1. `CardType` (enum, package `domain`)

**Responsibility:** identifies the kind of a card and whether it can be played directly as an action card during a turn.

Values: `EXPLODING_KITTEN`, `DEFUSE`, `ATTACK`, `SKIP`, `FAVOR`, `SHUFFLE`, `SEE_THE_FUTURE`, `NOPE`, `TACOCAT`, `CATTERMELON`, `HAIRY_POTATO_CAT`, `BEARD_CAT`, `RAINBOW_RALPHING_CAT`.

| Member | Description |
|--------|-------------|
| `+ boolean isPlayableActionCard()` | Returns `true` for `SKIP`, `SHUFFLE`, and `SEE_THE_FUTURE`; `false` for all other card types. |

### 2. `Deck` (class, package `domain`)

**Responsibility:** holds the draw pile and its order, supporting drawing, peeking, shuffling, and reinserting cards. *(Retains all members from the Setup Phase, plus the additions below.)*

| Member | Description |
|--------|-------------|
| `- List<CardType> cards` | Index `0` is the top of the deck. |
| `- Random random` | Injected for shuffling. |
| `+ void insertAt(int index, CardType card)` | Inserts `card` at `index` (`0` = top, `size()` = bottom). Throws `IllegalArgumentException` if `card == null` or `index < 0` or `index > size()`. |
| `+ List<CardType> peekTop(int count)` | Returns an unmodifiable list of up to `count` cards from the top of the deck without removing them. Throws `IllegalArgumentException` if `count < 0`. |
| `+ boolean isEmpty()` | Returns `true` if the deck has 0 cards. |

### 3. `Player` (class, package `domain`)

**Responsibility:** represents an active participant and manages the cards in their hand. *(Retains all members from the Setup Phase, plus the additions below.)*

| Member | Description |
|--------|-------------|
| `- String name` | Player's unique non-empty name. |
| `- List<CardType> hand` | Player's current hand. |
| `+ boolean hasCard(CardType type)` | Returns `true` if `hand` contains at least one card of `type`. |
| `+ void removeFromHand(CardType type)` | Removes one instance of `type` from `hand`. Throws `IllegalArgumentException("Player does not hold that card.")` if not present. |
| `+ List<CardType> clearHand()` | Removes and returns all cards in `hand` (used to discard an eliminated player's hand). |

### 4. `DrawResult` (enum, package `domain`)

**Responsibility:** communicates the outcome of ending a turn by drawing a card so the UI can branch appropriately.

Values:
- `SAFE_CARD_DRAWN`: A non-Exploding Kitten card was drawn and added to the active player's hand; turn has advanced.
- `EXPLODING_KITTEN_DEFUSED`: An Exploding Kitten was drawn and a Defuse was discarded; game is awaiting `insertExplodingKitten(int)`.
- `PLAYER_ELIMINATED`: An Exploding Kitten was drawn with no Defuse; the player was eliminated and turn has advanced (or game ended).

### 5. `Game` (class, package `domain`)

**Responsibility:** enforces turn rules, resolves action cards and card draws, manages eliminations, and tracks turn order and win conditions. *(Retains all setup members from the Setup Phase, plus the additions below.)*

| Member | Description |
|--------|-------------|
| `- List<CardType> discardPile` | Holds played cards, spent Defuses, exploded Kittens, and eliminated hands. |
| `- boolean awaitingKittenPlacement` | `true` after a player defuses an Exploding Kitten until `insertExplodingKitten` completes. |
| `+ List<CardType> playCard(CardType card)` | Validates and executes an action card from the active player's hand. Returns peeked cards for `SEE_THE_FUTURE`, or an empty list otherwise. |
| `+ DrawResult drawCard()` | Draws the top card from `deck` and resolves safe draw, Defuse trigger, or elimination. |
| `+ void insertExplodingKitten(int index)` | Inserts `EXPLODING_KITTEN` into `deck` at `index`, clears `awaitingKittenPlacement`, and advances the turn. |
| `+ boolean isAwaitingKittenPlacement()` | Returns `true` if waiting for a Defuse reinsertion index. |
| `+ boolean isGameOver()` | Returns `true` if `isSetUp` is `true` and `players.size() == 1`. |
| `+ Player getWinner()` | Returns the last remaining `Player` when `isGameOver()` is `true`. Throws `IllegalStateException("Game is not over.")` otherwise. |
| `+ List<Player> getRemainingPlayers()` | Returns an unmodifiable list of active players in turn order. |
| `+ List<CardType> getDiscardPile()` | Returns an unmodifiable list of discarded cards. |
| `+ int getDeckSize()` | Returns `deck.size()`. |

Turn methods can throw exceptions if:

- `IllegalStateException("Game has not been set up.")` when called before `setup` completes.
- `IllegalStateException("Game is already over.")` when `playCard`, `drawCard`, or `insertExplodingKitten` is called after `isGameOver()` is `true`.
- `IllegalStateException("Must place Exploding Kitten before taking other actions.")` when `playCard` or `drawCard` is called while `awaitingKittenPlacement` is `true`.
- `IllegalStateException("No Exploding Kitten awaiting placement.")` when `insertExplodingKitten` is called while `awaitingKittenPlacement` is `false`.
- `IllegalArgumentException("Player does not hold that card.")` when `card` is `null` or not in the active player's hand (AC6).
- `IllegalArgumentException("Card cannot be played as an action.")` when `!card.isPlayableActionCard()`.
- `IllegalArgumentException("Invalid insertion index.")` when `index < 0` or `index > deck.size()` in `insertExplodingKitten`.

## 6. Turn Execution Algorithms

### `Game.playCard(CardType card)`

| Step | Action |
|------|--------|
| 1 | Verify `isSetUp` is `true`, `!isGameOver()`, and `!awaitingKittenPlacement`; otherwise throw `IllegalStateException`. |
| 2 | Let `activePlayer = getCurrentPlayer()`. If `card == null` or `!activePlayer.hasCard(card)`, throw `IllegalArgumentException`. |
| 3 | If `!card.isPlayableActionCard()`, throw `IllegalArgumentException`. |
| 4 | `activePlayer.removeFromHand(card)` and `discardPile.add(card)`. |
| 5 | If `card == SKIP`, advance turn (`currentPlayerIndex = (currentPlayerIndex + 1) % players.size()`) and return empty list. |
| 6 | If `card == SHUFFLE`, call `deck.shuffle()` and return empty list. |
| 7 | If `card == SEE_THE_FUTURE`, return `deck.peekTop(3)`. |

### `Game.drawCard()`

| Step | Action |
|------|--------|
| 1 | Verify `isSetUp` is `true`, `!isGameOver()`, and `!awaitingKittenPlacement`; otherwise throw `IllegalStateException`. |
| 2 | Let `activePlayer = getCurrentPlayer()` and `drawn = deck.draw()`. |
| 3 | **If `drawn != EXPLODING_KITTEN`:** `activePlayer.addToHand(drawn)`, advance turn (`currentPlayerIndex = (currentPlayerIndex + 1) % players.size()`), and return `SAFE_CARD_DRAWN`. |
| 4 | **If `drawn == EXPLODING_KITTEN` and `activePlayer.hasCard(DEFUSE)`:** `activePlayer.removeFromHand(DEFUSE)`, `discardPile.add(DEFUSE)`, set `awaitingKittenPlacement = true`, and return `EXPLODING_KITTEN_DEFUSED`. |
| 5 | **If `drawn == EXPLODING_KITTEN` and `!activePlayer.hasCard(DEFUSE)`:** `discardPile.addAll(activePlayer.clearHand())`, `discardPile.add(EXPLODING_KITTEN)`, remove `activePlayer` at `currentPlayerIndex`, update `currentPlayerIndex = currentPlayerIndex % players.size()`, and return `PLAYER_ELIMINATED`. |

### `Game.insertExplodingKitten(int index)`

| Step | Action |
|------|--------|
| 1 | Verify `isSetUp` is `true`, `!isGameOver()`, and `awaitingKittenPlacement` is `true`; otherwise throw `IllegalStateException`. |
| 2 | Call `deck.insertAt(index, EXPLODING_KITTEN)` (throws `IllegalArgumentException` if out of `[0, deck.size()]`). |
| 3 | Set `awaitingKittenPlacement = false`. |
| 4 | Advance turn: `currentPlayerIndex = (currentPlayerIndex + 1) % players.size()`. |

### Additional: UI

1. Loops while `!game.isGameOver()`.
2. Displays the active player's name (`game.getCurrentPlayer().getName()`) and their current hand (`getHand()`).
3. Prompts the active player to either select a card from their hand to play or choose to draw a card to end their turn.
4. If the player chooses to play a card, calls `game.playCard(selectedCard)`:
   - On `IllegalArgumentException`, prints the error message and returns to step 3.
   - If `SEE_THE_FUTURE` was played, displays the returned top cards and returns to step 3.
   - If `SKIP` was played, announces that the turn ended without drawing and proceeds to the next player.
5. If the player chooses to draw a card, calls `game.drawCard()` and handles the `DrawResult`:
   - `SAFE_CARD_DRAWN`: Displays the drawn card and advances to the next player.
   - `EXPLODING_KITTEN_DEFUSED`: Informs the player that their `DEFUSE` was used, prompts for an insertion index between `0` and `game.getDeckSize()`, and calls `game.insertExplodingKitten(index)` (re-prompting on `IllegalArgumentException`).
   - `PLAYER_ELIMINATED`: Announces that the player drew an Exploding Kitten with no Defuse and has been eliminated.
6. When `game.isGameOver()` becomes `true`, announces `game.getWinner().getName()` as the winner and terminates the game loop.