# F1 Integration Tests: Game Setup Phase

- **Feature:** F1, Game setup (`docs/requirements/features.md`).
- **Matched use case:** Use Case 1: Start New Game (`docs/design/game-setup-phase.md`).
- **Classes integrated:** `Game`, `Deck` (standard deck with real shuffle), `Player`.
- **Test class:** `src/test/java/domain/F1Tests.java`.

## Expected results

The expected values come from the use case's postconditions and the design
doc's setup rules, for a standard 56-card deck:

| Players | Cards per hand | Exploding Kittens in deck | Defuses in hands and deck | Deck size after setup |
|---------|----------------|---------------------------|---------------------------|-----------------------|
| 2 | 8 | 1 | 4 | 35 |
| 3 | 8 | 2 | 5 | 29 |
| 4 | 8 | 3 | 6 | 23 |
| 5 | 8 | 4 | 6 | 16 |

The expected values are written as fixed numbers in the tests.

Additionally, expect the following set of postconditions of Use Case 1:

- each player has 8 cards, the first of which is a Defuse, and no Exploding
  Kitten.
- the deck holds (players − 1) Exploding Kittens and the deck size above.
- hands and deck together hold the number of Defuses above.
- players keep the order in which their names were entered, and player 1 is
  the current player.

## Test cases

All cases are implemented by one parameterized test, `setupMeetsUseCasePostconditions` since they are repetitive.
Each case below is one row of its inputs (players, seed, and the expected values); the checks are the same for every row.

| ID | Source | Setup | Expected | Test | Implemented? |
|----|--------|-------|----------|------|--------------|
| F1-01 | Main flow; postconditions; minimum players | 2 players, seed 0 | See section above | `setupMeetsUseCasePostconditions` | :white_check_mark: |
| F1-02 | Same as F1-01 with a different shuffle | 2 players, seed 7 | See section above | `setupMeetsUseCasePostconditions` | :white_check_mark: |
| F1-03 | Main flow; postconditions | 3 players, seed 0 | See section above | `setupMeetsUseCasePostconditions` | :white_check_mark: |
| F1-04 | Main flow; postconditions | 4 players, seed 0 | See section above | `setupMeetsUseCasePostconditions` | :white_check_mark: |
| F1-05 | Main flow; postconditions; maximum players (only 1 extra Defuse returned) | 5 players, seed 0 | See section above | `setupMeetsUseCasePostconditions` | :white_check_mark: |
| F1-06 | Same as F1-05 with a different shuffle | 5 players, seed 7 | See section above | `setupMeetsUseCasePostconditions` | :white_check_mark: |

## Not covered here

- **Alternative flows 4a and 4b** (blank or duplicate names) only involve
  `GameSetupController`, so they are already covered by its unit tests (START-01 to
  START-05 in `docs/bva/GameSetupController.md`).
- **The UI path from Start to the player list** (controller, then `Game`, then
  the view) is covered by START-06 test case for the controller, which uses the real `Game`, `Deck` and
  `Player` with a mocked view.
