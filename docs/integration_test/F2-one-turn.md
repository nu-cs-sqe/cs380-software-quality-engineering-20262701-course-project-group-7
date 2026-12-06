# F2 Integration Tests: One Turn Phase

- **Feature:** F2, One turn (`docs/requirements/features.md`).
- **Matched use case:** Use Case 2: Play One Turn (`docs/design/one-turn-design.md`).
- **Classes integrated:** `Game`, `Deck` (standard deck with real shuffle), `Player`, `DiscardPile`, `DrawResult`.
- **Test class:** `src/test/java/domain/F2Tests.java`.

## Setup and arranging the draw

Each test sets up a real game with `Deck.createStandardDeck(new Random(seed))`
and `game.setup()`. Seed 0 is used unless a case says otherwise.

Which flow runs depends on the card drawn, but simulating this by choosing the 
seed is unrealistic. Therefore, the seed is only used for initializing the deck.
Each test arranges the draw through the public methods of domain classes:

- `deck.insertAt(type, 0)` puts a known card on top of the draw pile
- `Deck.draw()` takes the card at position 0
  - `ATTACK` is used as the non-Exploding Kitten card.
  - `EXPLODING_KITTEN` is used for the Exploding Kitten flows.
- For "no Defuse" cases, `removeFromHand(DEFUSE)` is called until the player's
  `countInHand(DEFUSE)` is 0.

## Expected results

The expected values come from the use case's postconditions. They are
relative to the state right before the action ("deck size before the draw"),
not fixed numbers, so they do not depend on the deck's composition or on the
shuffle.

Every case also checks that no card is copied or lost:

- deck size + all hand sizes + discard pile size = the total right after setup
  \+ cards inserted to arrange the draw − Defuses removed to arrange the draw
  − Exploding Kittens removed by an elimination.

## Test cases

F2-01 and F2-02 are implemented by one parameterized test, with the seed as its input.
Every other case is its own test method, since each flow checks different results.

| ID | Source | Setup | Expected | Test | Implemented? |
|----|--------|-------|----------|------|--------------|
| F2-01 | Main flow (steps 5 to 10); postconditions; minimum players | 2 players, `ATTACK` on top | `CARD_ADDED`; P1's hand has one more card, the `ATTACK`; deck size is one less than before the draw; current player is P2; game is not over | `drawingNormalCardAddsItAndPassesTurn` | :white_check_mark: |
| F2-02 | Same as F2-01 with a different shuffle | 2 players, seed 7, `ATTACK` on top | Same as F2-01 | `drawingNormalCardAddsItAndPassesTurn` | :white_check_mark: |
| F2-03 | Main flow for a full round; turn order wraps; maximum players | 5 players, `ATTACK` put on top before each of 5 draws | Every draw returns `CARD_ADDED`; each player's hand has one more card; current player is P1 again | `fullRoundOfNormalDrawsReturnsToFirstPlayer` | :white_check_mark: |
| F2-04 | Alternative flow 7.a; reinsert at the top (position 0) | 2 players, `EXPLODING_KITTEN` on top, P1 has a Defuse | `drawCard()` returns `DEFUSE_NEEDED` and P1 is still the current player. After `reinsertExplodingKitten(0)`: P1 has one Defuse less; the discard pile is `[DEFUSE]`; deck size and Exploding Kitten count in the deck equal those before the draw; current player is P2 | `defusedKittenReinsertedAtTop` | :white_check_mark: |
| F2-05 | Alternative flow 7.a; reinsert at the bottom (position = draw pile size) | Same as F2-04, position `getDrawPileSize()` | Same as F2-04 | `defusedKittenReinsertedAtBottom` | :white_check_mark: |
| F2-06 | Alternative flow 7.b; game continues | 3 players, `EXPLODING_KITTEN` on top, P1 has no Defuse | `PLAYER_ELIMINATED`; P1's hand is empty; P1's whole hand is in the discard pile; the Exploding Kitten is removed from the game; remaining players are `[P2, P3]`; current player is P2; game is not over | `eliminationWithPlayersLeftPassesTurn` | :white_check_mark: |
| F2-07 | Alternative flow 7.b for the last player in the turn order; turn order wraps after an elimination; maximum players | 5 players, P1 to P4 each draw an `ATTACK` first, then `EXPLODING_KITTEN` on top, P5 has no Defuse | `PLAYER_ELIMINATED`; remaining players are `[P1, P2, P3, P4]`; current player is P1 | `eliminatingLastPlayerInOrderWrapsToFirst` | :white_check_mark: |
| F2-08 | Alternative flows 7.b and 10.a; game ends; minimum players | 2 players, `EXPLODING_KITTEN` on top, P1 has no Defuse | `PLAYER_ELIMINATED`; P1's hand is empty; game is over; winner is P2 | `eliminationLeavingOnePlayerEndsGame` | :white_check_mark: |
| F2-09 | Thread across turns: 7.a, then 7.b and 10.a | 2 players, `EXPLODING_KITTEN` on top. P1 has a Defuse and reinserts at position 0. P2 has no Defuse and draws next | P1's draw returns `DEFUSE_NEEDED`; P2's draw is the reinserted Exploding Kitten and returns `PLAYER_ELIMINATED`; game is over; winner is P1 | `kittenReinsertedAtTopEliminatesNextPlayer` | :white_check_mark: |

## Not covered here

These are covered by the `TurnController` tests (`docs/bva/TurnController.md`):

- **Main flow steps 1 to 4** (announcing the player, Show Hand, prompting to
  draw) only involve `TurnController` and `TurnView`, so they are covered by
  CTRL-01, CTRL-02, REVEAL-01 and REVEAL-02.
- **Alternative flow 7.c** (invalid insertion position) is validated by
  `TurnController.isValidPosition`, so it is covered by POS-01 to POS-13, and
  the error and new prompt by REINSERT-03 to REINSERT-05.
- **The UI path from a button press to `Game`** is covered by FLOW-01, which uses
  the real `Game`, `Deck` and `Player` with a mocked view.
