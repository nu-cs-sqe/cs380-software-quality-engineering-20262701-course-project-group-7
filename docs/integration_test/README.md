# Integration Tests

This folder documents the integration test cases, one file per feature/phase.

## Approach
- **Thread testing:** each test follows one path through a use case across several classes.
- Tests use the real `Game`, `Deck` and `Player`.
- **Randomness**: controlled with a seeded `Random`, so results are repeatable and deterministic without stubbing all results of a shuffle.
  - **Several seeds:** where the shuffle could matter, the same case runs with
    more than one seed, to show the result is not dependent on one shuffle.

## Test Suite Design
1. The respective use case's main flow and alternative flows.
2. The respective use case's postconditions, used as the expected results.
3. System-level boundaries, such as the minimum and maximum number of players.

Flows that only involve one class (for example, input validation in a
controller) are covered by that class's unit tests and BVA, not repeated here.

## Format

Each feature file lists its cases in this table:

| ID | Source | Setup | Expected | Test | Implemented? |
|----|--------|-------|----------|------|--------------|

Features are indexed in `docs/requirements/features.md` (F1, F2, ...). Each
feature has one case file here, `F<n>-<feature>.md`, and one test class,
`F<n>Tests.java`, in `src/test/java/domain/`. Case IDs are `F<n>-<number>`,
and each test method has a comment with the IDs it covers.

Following the TDD procedure for integration tests, the case file with test design is written and committed before the JUnit tests.

## Features Covered

| Feature | File | Test class | Matching use case |
|---------|------|------------|-------------------|
| F1: Game setup | `F1-game-setup.md` | `F1Tests.java` | Use Case 1: Start New Game |
| F2: One turn | `F2-one-turn.md` | `F2Tests.java` | Use Case 2: Play One Turn |
