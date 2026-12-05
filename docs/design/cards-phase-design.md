# Cards Phase - Design

This section follows the user story and use case for the Cards phase. It
lists the classes and methods this phase adds so that a player can play cards
before drawing, and the cards they are designed for.

The cards in this phase are the 12 Original Edition card types other than Nope
and the 5 invented card types. Exploding Kitten and Defuse were implemented in
the One Turn phase; this phase adds the other 10 Original Edition cards, the 3
invented cards and the invented win condition (Section 9).

## 1. Deck for this game

The game uses the Original Edition deck with **Nope removed**. The 5 Nope cards
are replaced by 5 invented cards, so the deck keeps 56 cards and the setup
phase is unchanged. `CardType`, `Deck.createStandardDeck` and rule 1 of
`game-setup-phase.md` are updated to this deck by issue #59, before this phase.

| Card | `CardType` | Count | Phase |
|------|------------|-------|-------|
| Exploding Kitten | `EXPLODING_KITTEN` | 4 | One Turn |
| Defuse | `DEFUSE` | 6 | One Turn |
| See the Future | `SEE_THE_FUTURE` | 5 | Cards |
| Attack | `ATTACK` | 4 | Cards |
| Skip | `SKIP` | 4 | Cards |
| Favor | `FAVOR` | 4 | Cards |
| Shuffle | `SHUFFLE` | 4 | Cards |
| Tacocat | `TACOCAT` | 4 | Cards |
| Cattermelon | `CATTERMELON` | 4 | Cards |
| Hairy Potato Cat | `HAIRY_POTATO_CAT` | 4 | Cards |
| Beard Cat | `BEARD_CAT` | 4 | Cards |
| Rainbow-Ralphing Cat | `RAINBOW_RALPHING_CAT` | 4 | Cards |
| Conceal (invented) | `CONCEAL` | 1 | Cards |
| Flip (invented) | `FLIP` | 1 | Cards |
| Dumpster Dive (invented) | `DUMPSTER_DIVE` | 1 | Cards |
| Dr. Yiji (invented, win condition) | `DR_YIJI` | 1 | Cards |
| Uncle Bob (invented, win condition) | `UNCLE_BOB` | 1 | Cards |
| **Total** | | **56** | |

The 5 cat cards (`TACOCAT`, `CATTERMELON`, `HAIRY_POTATO_CAT`, `BEARD_CAT`,
`RAINBOW_RALPHING_CAT`) are called "cat cards" below.

## 2. Card rules

The Original Edition cards follow the rules linked in
`docs/requirements/game-rules.md`, except that the Special Combos of those
rules (two of any matching cards, three of a kind, five different cards) are
not part of this game: the only pairs are two cat cards of the same type, and
Dr. Yiji with Uncle Bob. The invented cards are described in Section 9.

| Card | Effect when played |
|------|--------------------|
| Attack | Ends the turn without drawing. The next player takes 2 turns in a row. If the player who plays it was attacked, the next player takes the attacked player's remaining turns, including the current one, plus 2: on the first of 2 attacked turns the next player takes 4, on the second they take 3. This follows the official rules' own example. |
| Skip | Ends one turn without drawing. If the player had 2 turns left, they still take the second one. |
| Favor | The player chooses another remaining player who has at least one card. That player chooses one card from their own hand and gives it to the player. |
| Shuffle | Shuffles the draw pile. |
| See the Future | The player privately views the top 3 cards of the draw pile (fewer if the pile has fewer). The order does not change. |
| Cat cards (5 types) | A single cat card does nothing. The player selects two cat cards of the same type, one at a time, and plays them together: the player chooses another remaining player who has at least one card and takes one card from that player's hand, chosen face down. Since the cards are face down and their order is unknown, the card taken is a random card of the target's hand. |
| Conceal | Moves the top card of the draw pile to the bottom without looking at it. The other cards keep their order. Has no effect if the draw pile has fewer than 2 cards. |
| Flip | Swaps the top two cards of the draw pile without looking at them. Has no effect if the draw pile has fewer than 2 cards. |
| Dumpster Dive | Takes one Defuse from the discard pile into the player's hand. Has no effect if the discard pile has no Defuse. |
| Dr. Yiji and Uncle Bob | A single one does nothing. The player selects both, one at a time, and plays them together: the player wins the game immediately. |

Exploding Kitten and Defuse cannot be played with Play. A Defuse is only used
when the player draws an Exploding Kitten, as in the One Turn phase: the
System discards it and asks where to reinsert the Exploding Kitten. The
reinsert prompt tells the player that they drew an Exploding Kitten and that
a Defuse was used (Section 7.1).
Favor and cat pairs cannot be played when every other remaining player has an
empty hand: the player is told there is no target, and the cards stay in the
hand.

A player may make any number of plays during their turn before drawing, one
play at a time: either one card, a pair of cat cards of the same type, or Dr.
Yiji and Uncle Bob together.
Attack and Skip end the turn instead of drawing.

The played cards always go to the discard pile before their effect is
applied.

## 3. Capabilities and the cards that need them

Following the One Turn design, every new method exists because a card needs it.

| Capability | Method | Class | Needed by |
|------------|--------|-------|-----------|
| Take more than one turn | `getTurnsRemaining()`, `endTurn()` *(changed)*, `eliminate(Player)` *(changed)*, `attackNextPlayer()` | `Game` | Attack |
| End a turn without drawing | `endTurn()` (exists) | `Game` | Skip |
| Look at the top cards | `peekTop(int)` | `Deck` | See the Future |
| | `peekDrawPile(int)` | `Game` | See the Future |
| Shuffle the draw pile | `shuffle()` (exists) | `Deck` | Shuffle |
| | `shuffleDrawPile()` | `Game` | Shuffle |
| Take a chosen card from a hand | `takeCardFrom(Player, CardType)` | `Game` | Favor |
| Take a random card from a hand | `removeCardAt(int)` | `Player` | cat pairs |
| | `Game(Deck, List<String>, Random)` *(changed)*, `takeRandomCard(Player)` | `Game` | cat pairs |
| Move the top card to the bottom | `moveTopToBottom()` | `Deck` | Conceal |
| | `moveTopDrawCardToBottom()` | `Game` | Conceal |
| Swap the top two cards | `swapTopTwo()` | `Deck` | Flip |
| | `swapTopTwoDrawCards()` | `Game` | Flip |
| Take a card back from the discard pile | `remove(CardType)` | `DiscardPile` | Dumpster Dive |
| | `isInDiscardPile(CardType)`, `takeFromDiscardPile(CardType)` | `Game` | Dumpster Dive |
| Win before the other players are eliminated | `winGame()` | `Game` | Dr. Yiji and Uncle Bob |
| Discard a played card | `discardFromHand(CardType)` (exists, made public) | `Game` | every played card |
| Play each card | `play(...)` | one class per card (Section 5.5) | one card each |

Each card's effect is its own class in package `domain`, so each class has one
responsibility and each team member owns their card's class, test class and
BVA file. `Game` keeps the game state (players, turns, draw pile, discard pile)
and offers the small public operations above; the card classes change the
state only through them. `Game` does not hand out its `Deck` or `DiscardPile`,
and the card classes do not call methods on objects they get from `Game`
(Law of Demeter, *Clean Code* Ch. 6). A card class only calls methods on the
`Game` it holds and reads the players it receives as parameters.

## 4. Work order and ownership

The card PRs are developed in parallel, so everything two or more PRs need is
merged first, and each card PR only adds its own methods and classes.

| Order | Work | Contents |
|-------|------|----------|
| 1 | One Turn phase UI | `TurnView`, `TurnController` and `ScreenRouter` from `one-turn-design.md`, Section 5 and 6. This phase changes them, so they must be merged first. |
| 2 | Issue #59 | `CardType` and `Deck.createStandardDeck` with the deck in Section 1, and rule 1 of `game-setup-phase.md`. |
| 3 | Shared `Game` PR | `discardFromHand` made public, so every card class can discard the played card. |
| 4 | Shared UI PR | The Play button and card selection (`setOnPlayCard`, `getSelectedCards`), `isPlayable`, `availableTargets`, and the checks in `handlePlayCard` that show an error for a selection that cannot be played or has no target; the `showReinsertPrompt` change (Section 7.1). |
| 5 | One PR per card | The card's class, test class and BVA file; the `Deck`, `Player`, `DiscardPile` and `Game` methods only that card needs (Section 3); the card's branch in `handlePlayCard`, its private methods in `TurnController` and the `TurnView` methods only that card needs. |

The shared PRs follow the same BVA and TDD rules as the card PRs. The team
names one owner for each shared PR before it starts.

Each field and method is added by the first PR whose tests need it, never
earlier. A field nothing reads yet, or an empty method waiting for a later PR,
cannot be driven by a failing test (code style standards, Section 3) and is
unused code (Section 4).

The cat pairs PR changes the `Game` constructor to take a `Random` and updates
every `new Game(...)` call: `GameSetupController` passes the `Random` it
already has, and the tests pass a mocked `Random`. The other PRs rebase on it
once it is merged.

The methods each card PR adds:

| Card PR | Methods |
|---------|---------|
| Attack | The fields `turnsRemaining` and `isUnderAttack`, `Game.attackNextPlayer`, `Game.getTurnsRemaining`, the `endTurn` and `eliminate` changes; `TurnController.startTurn` and the `handleDraw` and `handleReinsert` changes; `TurnView.showTurnsRemaining` |
| Skip | No new `Game` methods: `SkipCard` calls the existing `endTurn()`, which also handles attacked turns once the Attack PR is merged |
| See the Future | `Deck.peekTop`, `Game.peekDrawPile`, `TurnView.showFuture` |
| Shuffle | `Game.shuffleDrawPile` |
| Favor | `Game.takeCardFrom`, the pass and give prompts of `TurnView` and their handlers |
| Cat pairs | `Player.removeCardAt`, the `Random` in the `Game` constructor, `Game.takeRandomCard`, the steal prompt of `TurnView` and its handler |
| Conceal | `Deck.moveTopToBottom`, `Game.moveTopDrawCardToBottom` |
| Flip | `Deck.swapTopTwo`, `Game.swapTopTwoDrawCards` |
| Dumpster Dive | `DiscardPile.remove`, `Game.isInDiscardPile`, `Game.takeFromDiscardPile` |
| Dr. Yiji and Uncle Bob | `Game.winGame` |

Some methods are needed by more than one card PR. `showReceivedCard` is used
by Favor, cat pairs and Dumpster Dive. The target prompt (`showTargetPrompt`,
`setOnTargetChosen`, `getChosenTarget`, `handleTargetChosen` and
`chosenTarget`) is used by Favor and cat pairs. Each is added by the first of
these PRs to be merged, and the others rebase on it.

## 5. Classes

`CardType` and `Deck.createStandardDeck` are updated to the deck in Section 1
by issue #59. This phase does not change them.

### 5.1 `Deck` (additions)

| Member | Description |
|--------|-------------|
| `+ List<CardType> peekTop(int count)` | Returns the top `count` cards, top first, without removing them; fewer if the deck has fewer cards. Unmodifiable copy. |
| `+ void moveTopToBottom()` | Moves the top card to the bottom; the other cards keep their order. Does nothing if the deck has fewer than 2 cards. |
| `+ void swapTopTwo()` | Swaps the top two cards. Does nothing if the deck has fewer than 2 cards. |

### 5.2 `Player` (additions)

| Member | Description |
|--------|-------------|
| `+ CardType removeCardAt(int index)` | Removes and returns the card at `index` in the hand. `Game` only passes an index from 0 to `getHandSize() - 1`. |

### 5.3 `DiscardPile` (additions)

| Member | Description |
|--------|-------------|
| `+ void remove(CardType card)` | Removes one copy of `card`. The caller only calls it when the pile holds `card`. |

### 5.4 `Game` (additions and changes)

| Member | Description |
|--------|-------------|
| `- final Random random` | Injected for picking the card a cat pair takes, so tests can pass an EasyMock mock of `Random`. |
| `+ Game(Deck deck, List<String> playerNames, Random random)` *(changed)* | As before, and stores `random`. Storing a parameter adds no logic, so the change adds no BVA or tests. |
| `- int turnsRemaining` | Turns the current player still has to take, including the current one; 1 after setup. |
| `- static final int ATTACK_TURNS = 2` | Turns an Attack gives the next player. |
| `- boolean isUnderAttack` | True while the current player is taking turns given by an Attack, including the last of them; false after setup. Needed because `turnsRemaining` is 1 both on a normal turn and on the last attacked turn. Read only by `attackNextPlayer()`. |
| `+ int getTurnsRemaining()` | Returns `turnsRemaining`. |
| `+ void endTurn()` *(changed)* | If `turnsRemaining` is more than 1, decrements it and the same player continues; otherwise passes the turn to the next remaining player with 1 turn and `isUnderAttack` false. |
| `+ void attackNextPlayer()` | Passes the turn to the next remaining player, who takes `ATTACK_TURNS` turns, plus the current player's `turnsRemaining` if `isUnderAttack` is true. The next player has `isUnderAttack` true. |
| `+ void eliminate(Player player)` *(changed)* | As before; the next player starts with 1 turn and `isUnderAttack` false. |
| `+ void discardFromHand(CardType card)` *(changed)* | As before (removes `card` from the current player's hand and adds it to the discard pile), now public: the card classes are in `domain`, but `TurnControllerTest` (package `ui.controller`) must expect the calls they make on a mocked `Game`. |
| `+ void shuffleDrawPile()` | Shuffles the draw pile with `Deck.shuffle()`. |
| `+ List<CardType> peekDrawPile(int count)` | Returns `deck.peekTop(count)`. |
| `+ void takeCardFrom(Player target, CardType card)` | Removes one `card` from `target`'s hand and adds it to the current player's hand. |
| `+ CardType takeRandomCard(Player target)` | Removes the card at `random.nextInt(target.getHandSize())` from `target`'s hand with `removeCardAt`, adds it to the current player's hand and returns it. |
| `+ void moveTopDrawCardToBottom()` | Calls `deck.moveTopToBottom()`. |
| `+ void swapTopTwoDrawCards()` | Calls `deck.swapTopTwo()`. |
| `+ boolean isInDiscardPile(CardType card)` | True if the discard pile holds at least one `card`. |
| `+ void takeFromDiscardPile(CardType card)` | Removes one `card` from the discard pile and adds it to the current player's hand. Only called when `isInDiscardPile(card)` is true. |
| `+ void winGame()` | Removes every other player from the remaining players, so the current player is the only one left. `isGameOver()` and `getWinner()` do not change: they already report the end of the game and the winner when one player remains. |

The BVA of `Game.endTurn` includes the case where `turnsRemaining` is 1 and
`isUnderAttack` is true: the turn passes to the next player, who has 1 turn and
`isUnderAttack` false.

The BVA of `Game.attackNextPlayer` includes at least these cases for the
number of turns the next player takes:

| Current player | `isUnderAttack` | `turnsRemaining` | Next player's turns |
|----------------|-----------------|------------------|---------------------|
| Normal turn | false | 1 | 2 |
| First of 2 attacked turns | true | 2 | 4 |
| Second of 2 attacked turns | true | 1 | 3 |
| First of 4 attacked turns | true | 4 | 6 |

The draw pile always holds at least one Exploding Kitten while two or more
players remain (one fewer than the remaining players), so it is never empty
while the game is not over.

### 5.5 Card classes (package `domain`)

Each class takes the `Game` in a simple constructor (no BVA or tests, per the
code style standards) and has one `play` method with the inputs its card needs.
There is no shared interface, because the cards need different inputs and
return different results.

Every `play` first discards the played card or cards with
`game.discardFromHand(...)`, then applies the effect. The order matters:
`discardFromHand` acts on the current player, and Attack and Skip change the
current player.

| Class | Members | Effect of `play` |
|-------|---------|------------------|
| `AttackCard` | `+ AttackCard(Game game)`; `+ void play()` | Discards an `ATTACK` and calls `game.attackNextPlayer()`. |
| `SkipCard` | `+ SkipCard(Game game)`; `+ void play()` | Discards a `SKIP` and calls `game.endTurn()`. |
| `FavorCard` | `+ FavorCard(Game game)`; `+ void play(Player target, CardType card)` | Discards a `FAVOR` and calls `game.takeCardFrom(target, card)`. `card` is the card `target` chose in the UI. |
| `ShuffleCard` | `+ ShuffleCard(Game game)`; `+ void play()` | Discards a `SHUFFLE` and calls `game.shuffleDrawPile()`. |
| `SeeTheFutureCard` | `- static final int SEE_THE_FUTURE_COUNT = 3`; `+ SeeTheFutureCard(Game game)`; `+ List<CardType> play()` | Discards a `SEE_THE_FUTURE` and returns `game.peekDrawPile(SEE_THE_FUTURE_COUNT)`. |
| `CatPairCard` | `+ CatPairCard(Game game)`; `+ CardType play(CardType cat, Player target)` | Discards two cards of `cat` and returns `game.takeRandomCard(target)`, so the UI can show what was taken. One class serves all 5 cat types. |
| `ConcealCard` | `+ ConcealCard(Game game)`; `+ void play()` | Discards a `CONCEAL` and calls `game.moveTopDrawCardToBottom()`. |
| `FlipCard` | `+ FlipCard(Game game)`; `+ void play()` | Discards a `FLIP` and calls `game.swapTopTwoDrawCards()`. |
| `DumpsterDiveCard` | `+ DumpsterDiveCard(Game game)`; `+ boolean play()` | Discards a `DUMPSTER_DIVE`. If `game.isInDiscardPile(DEFUSE)`, calls `game.takeFromDiscardPile(DEFUSE)` and returns true; otherwise returns false, so the UI only shows a received card when there is one. |
| `WinPairCard` | `+ WinPairCard(Game game)`; `+ void play()` | Discards a `DR_YIJI` and an `UNCLE_BOB` and calls `game.winGame()`. |

As in the One Turn phase, the card classes trust their only caller,
`TurnController`, to call `play` only when it is valid: the current player
holds the card (two of the same cat for `CatPairCard`, Dr. Yiji and Uncle Bob
for `WinPairCard`), `target` is another remaining player with at least one
card, and `card` is in `target`'s hand.

## 6. Playing a card

| Step | Action |
|------|--------|
| 1 | After Show hand, the player selects cards in the hand one at a time (one card, two cat cards of the same type, or Dr. Yiji and Uncle Bob) and presses Play. |
| 2 | `TurnController` checks the selection with `isPlayable`. Favor or a cat pair also needs at least one player in `availableTargets()`. If either check fails, it shows an error and the cards stay in the hand. |
| 3 | Cards with no extra input are played right away, for example `new AttackCard(game).play()`: Attack, Skip, Shuffle, See the Future, Conceal, Flip, Dumpster Dive, and Dr. Yiji with Uncle Bob. |
| 4 | Favor and cat pairs first ask for a target among `availableTargets()`. A cat pair then shows the target's cards face down, and when the player picks one, calls `CatPairCard.play`, which takes a random card. Favor needs the target to act, so the device is passed (Step 4a). |
| 4a | Favor: the screen hides every hand and asks the player to pass the device to the target. When the target confirms, it shows the target's hand and the target chooses a card to give. The controller calls `FavorCard.play`, hides the target's hand and asks the target to pass the device back. When the player confirms, it shows the card the player received. |
| 5 | After Attack or Skip, the controller starts the next turn with `startTurn()`. After Dr. Yiji and Uncle Bob, it shows the winner with `view.showWinner(...)` and play ends. After any other card, it shows the updated hand, and the player can play again or draw. |

Once Play is pressed for a selection that can be played, the play is completed;
there is no cancel while choosing a target or a card.

While a prompt is shown (reinsert position, target, pass, give, steal), Play
and Draw are hidden. They come back only when the controller calls
`view.showHand(...)` again, so a new play or a draw cannot start in the middle
of another one.

A draw that returns `DEFUSE_NEEDED` is handled as in the One Turn phase: the
controller shows the reinsert prompt, and `game.reinsertExplodingKitten`
discards the Defuse once the position is entered. The prompt tells the player
that they drew an Exploding Kitten and that a Defuse was used.

## 7. UI (MVC with JavaFX)

### 7.1 `TurnView` (additions)

| Member | Description |
|--------|-------------|
| `+ void showTurn(String playerName)` *(changed)* | As in the One Turn phase, and also hides the See the Future cards, the received card and any prompt, so nothing private is left on screen for the next player. |
| `+ void showHand(List<CardType> hand)` *(changed)* | As in the One Turn phase, and also shows the Play button next to Draw. |
| `+ void showReinsertPrompt(int maxPosition)` *(changed)* | As in the One Turn phase, and also says that an Exploding Kitten was drawn and a Defuse was used, and hides Play and Draw, so only the position can be entered. |
| `+ void showWinner(String playerName)` *(changed)* | As in the One Turn phase, and also hides Play and Draw. |
| `+ void setOnPlayCard(Runnable handler)` | Called when Play is pressed. |
| `+ List<CardType> getSelectedCards()` | The cards selected in the hand. Each card in the hand can be selected at most once. |
| `+ void showTurnsRemaining(int turns)` | Shows how many turns the current player has left. The controller only calls it when there is more than 1. |
| `+ void showFuture(List<CardType> topCards)` | Shows the cards from See the Future, top first. |
| `+ void showTargetPrompt(List<String> playerNames)` | Asks the current player to choose a target among `playerNames`. Hides Play and Draw. |
| `+ void setOnTargetChosen(Runnable handler)`, `+ String getChosenTarget()` | The chosen target's name. |
| `+ void showPassToTargetPrompt(String targetName)` | Hides every hand and asks for the device to be passed to `targetName`, with a Continue button. Hides Play and Draw. |
| `+ void setOnPassedToTarget(Runnable handler)` | Called when Continue is pressed on the pass-to-target prompt. |
| `+ void showPassBackPrompt(String playerName)` | Hides every hand and asks for the device to be passed back to `playerName`, with a Continue button. Hides Play and Draw. |
| `+ void setOnPassedBack(Runnable handler)` | Called when Continue is pressed on the pass-back prompt. |
| `+ void showGivePrompt(String targetName, List<CardType> targetHand)` | Shows the target's hand (Favor) so they can choose a card to give. Only shown after the device was passed to the target. Hides Play and Draw. |
| `+ void setOnCardGiven(Runnable handler)`, `+ CardType getGivenCard()` | The card the target chose. |
| `+ void showStealPrompt(String targetName, int handSize)` | Shows `handSize` face-down cards so the current player can pick one. Hides Play and Draw. The face-down cards are only a display: the card taken is chosen by `Game` with its `Random`. |
| `+ void setOnStealChosen(Runnable handler)` | Called when the player picks a face-down card. |
| `+ void showReceivedCard(CardType card)` | Shows the card the current player received from Favor, a cat pair or Dumpster Dive (only when Dumpster Dive took a Defuse). |

The view keeps the selected cards, the chosen target and the given card until
the next `showHand` or `showTurn`, so the controller reads them from the view
at each step of a play instead of storing them.

Each card type is shown with its own color and image, loaded from
`src/main/resources/`. The view maps each `CardType` to its image; the 5 cat
cards each have their own.

### 7.2 `TurnController` (additions)

| Member | Description |
|--------|-------------|
| `- void handleDraw()` *(changed)* | As in the One Turn phase, and starts each new turn with `startTurn()`. |
| `- void handleReinsert()` *(changed)* | As in the One Turn phase, and starts the next turn with `startTurn()`. |
| `- void handlePlayCard()` | Shows an error if `isPlayable(view.getSelectedCards())` is false. For Favor or a cat pair, shows an error if `availableTargets()` is empty, and otherwise shows the target prompt with the names in `availableTargets()`. Any other playable selection is played right away (Section 6, step 3 and 5). |
| `- void handleTargetChosen()` | For Favor (read from `view.getSelectedCards()`), calls `view.showPassToTargetPrompt(target name)`. For a cat pair, shows the steal prompt. |
| `- void handlePassedToTarget()` | Shows the give prompt with `chosenTarget()`'s hand. |
| `- void handleCardGiven()` | Calls `new FavorCard(game).play(chosenTarget(), view.getGivenCard())` and `view.showPassBackPrompt(player name)`. |
| `- void handlePassedBack()` | Shows `view.getGivenCard()` with `view.showReceivedCard` and the player's updated hand. |
| `- void handleStealChosen()` | Calls `new CatPairCard(game).play(cat type, chosenTarget())`, with the cat type read from `view.getSelectedCards()`, and shows the received card and the updated hand. |
| `- Player chosenTarget()` | The remaining player named `view.getChosenTarget()`. Names are unique (checked at setup), so there is exactly one. It searches all remaining players, not only `availableTargets()`, so it still finds a target whose hand became empty during the play. |
| `+ static boolean isPlayable(List<CardType> selected)` | True if `selected` is exactly one of: one `ATTACK`, `SKIP`, `FAVOR`, `SHUFFLE`, `SEE_THE_FUTURE`, `CONCEAL`, `FLIP` or `DUMPSTER_DIVE`; two cat cards of the same type; or one `DR_YIJI` and one `UNCLE_BOB`, in either order. Everything else is false, including a single `DEFUSE`, a single cat card, a single `DR_YIJI` or `UNCLE_BOB`, and three or more cards. The view only lets each card in the hand be selected once, so the selected cards are always in the hand. `EXPLODING_KITTEN` is never in a hand, so it is not checked. |
| `- void startTurn()` | Starts a turn with `view.showTurn(...)`, and calls `view.showTurnsRemaining(...)` when `game.getTurnsRemaining()` is more than 1. Used wherever a new turn starts, including when the same player takes their next attacked turn. |
| `- List<Player> availableTargets()` | The other remaining players who have at least one card. When it is empty, Favor and cat pairs cannot be played. |

All controller methods will have BVA and will be tested with a mocked view and a mocked `Game`.
The card classes are tested on their own, each with its own test class and BVA file.
The controller creates the card classes itself (for example `new AttackCard(game).play()`), so a
controller test that plays a card expects the `Game` calls that card makes (for Attack:
`discardFromHand(ATTACK)` and `attackNextPlayer()`). Injecting the card classes
instead would give the controller more than 3 constructor parameters. The cost is that a change to
the `Game` calls of a card class also changes the controller tests for that card.

## 8. i18n

All new prompts, buttons and messages (Play, choose a target, pass the device,
give a card, choose a face-down card, turns remaining, cannot play this card, no player to target, an
Exploding Kitten was drawn and a Defuse was used) and the names of the
invented cards are looked up from the resource
bundles, in both `message.properties` and `message_zh.properties`.

## 9. Invented cards and win condition

Three team members each invented one card, and the fourth invented the win
condition. The deck has 1 copy of each invented card type (Section 1). Their
rules are in Section 2.

| Card | `CardType` | Owner | Effect |
|------|------------|-------|--------|
| Conceal | `CONCEAL` | Aiden | Moves the top card to the bottom, without looking |
| Flip | `FLIP` | Casey | Swaps the top two cards, without looking |
| Dumpster Dive | `DUMPSTER_DIVE` | Graciela | Takes a Defuse back from the discard pile |
| Dr. Yiji and Uncle Bob | `DR_YIJI`, `UNCLE_BOB` | Fiona | Played together, the player wins (the invented win condition) |

## 10. Changes to the One Turn design

This phase changes these parts of `one-turn-design.md`, which must be updated
to match by its author:

| Part | Change |
|------|--------|
| Section 3.5, `endTurn()` | Takes `turnsRemaining` and `isUnderAttack` into account (Section 5.4). |
| Section 3.5, `eliminate(Player)` | The next player starts with 1 turn and `isUnderAttack` false. |
| Section 3.5, `discardFromHand` | Public instead of private. |
| Section 5.1, `showTurn`, `showHand`, `showReinsertPrompt`, `showWinner` | Changed as in Section 7.1. |
| Section 5.2, `handleDraw`, `handleReinsert` | Changed as in Section 7.2. |

# User Story
As a player of Exploding Kittens,
I want to play cards from my hand before I draw,
so that I can use their effects to avoid Exploding Kittens and get ahead of the other players.

## Acceptance Criteria
1. After revealing their hand, the active player can make any number of plays before drawing, one play at a time (one card, a pair of cat cards of the same type, or Dr. Yiji and Uncle Bob together).
2. Exploding Kitten and Defuse cannot be played. A Defuse is only used when the player draws an Exploding Kitten (Use Case 2). A single cat card cannot be played; cat cards are played by selecting two of the same type. A single Dr. Yiji or Uncle Bob cannot be played.
3. Every played card goes to the discard pile.
4. Attack ends the turn without drawing, and the next player takes 2 turns in a row. If the attacker was attacked, the next player also takes the attacker's remaining turns, including the current one (4 turns on the first of 2 attacked turns, 3 on the second).
5. Skip ends one turn without drawing.
6. Favor lets the player choose another player who has a card, who then chooses a card from their own hand to give to the player. It cannot be played if no other player has a card.
7. Shuffle shuffles the draw pile.
8. See the Future shows the active player the top 3 cards of the draw pile without changing their order.
9. Two cat cards of the same type let the player choose another player who has a card and take one of that player's cards, chosen face down. They cannot be played if no other player has a card.
10. Conceal moves the top card of the draw pile to the bottom without showing it.
11. Flip swaps the top two cards of the draw pile without showing them.
12. Dumpster Dive moves one Defuse from the discard pile to the player's hand, and has no effect if the discard pile has no Defuse.
13. Playing Dr. Yiji and Uncle Bob together makes the player win the game.

# Use Case 3: Play a Card

## Actor
Player

## Preconditions
- A game has been set up and has not ended.
- It is the active player's turn, and the player has revealed their hand (Use Case 2, step 3).

## Main Flow:
1. Player selects one card in their hand, or two cat cards of the same type or Dr. Yiji and Uncle Bob one at a time, and chooses to play them.
2. System checks that the selection can be played.
3. System moves the played card or cards to the discard pile.
4. System applies the card's effect (Section 2). For Shuffle, the System shuffles the draw pile.
5. System displays the player's updated hand.
6. Player either makes another play (resume at step 1) or draws a card to end the turn (Use Case 2, step 5).

## Alternative Flow:
**2.a The selection cannot be played here (Exploding Kitten, Defuse, a single cat card, a single Dr. Yiji or Uncle Bob, two cards that are neither the same cat type nor Dr. Yiji and Uncle Bob, or three or more cards; or Favor or a cat pair when every other remaining player has an empty hand):**

    1. System indicates that the selection cannot be played.
    2. Resume at step 1.
**4.a The card is See the Future:**

    1. System privately shows the player the top 3 cards of the draw pile (fewer if the pile has fewer), without changing their order.
    2. Resume at step 5.
**4.b The card is Attack:**

    1. System ends the player's turn without a draw.
    2. System gives the next player 2 turns.
    3. Use case ends; the next player starts Use Case 2.
**4.b.2.a The player was attacked (stacked Attack):**

    1. System ends all of the player's remaining turns.
    2. System gives the next player the player's remaining turns, including the current one, plus 2 (a player on the first of 2 attacked turns passes 4 turns on; on the second, 3).
    3. Resume at 4.b, step 3.
**4.c The card is Skip:**

    1. System ends one of the player's turns without a draw.
    2. If the player has no turns left, the use case ends and the next player starts Use Case 2; otherwise the player starts their next turn (Use Case 2, step 1).
**4.d The card is Favor:**

    1. System asks the player to choose another remaining player who has at least one card.
    2. Player chooses a target.
    3. System hides the player's hand and asks the player to pass the device to the target.
    4. Target confirms they have the device.
    5. System shows the target's hand and asks them to choose a card to give.
    6. Target chooses a card.
    7. System moves the card from the target's hand to the player's hand.
    8. System hides the target's hand and asks the target to pass the device back to the player.
    9. Player confirms they have the device.
    10. System shows the player the card they received.
    11. Resume at step 5.
**4.e The player selected two cat cards of the same type:**

    1. System asks the player to choose another remaining player who has at least one card.
    2. Player chooses a target.
    3. System shows the target's cards face down.
    4. Player picks one face-down card.
    5. System moves a random card from the target's hand to the player's hand and shows it to the player. The cards are face down in an unknown order, so this is the same as taking the picked card.
    6. Resume at step 5.
**4.f The card is Conceal:**

    1. System moves the top card of the draw pile to the bottom without showing it (no change if the pile has fewer than 2 cards).
    2. Resume at step 5.
**4.g The card is Flip:**

    1. System swaps the top two cards of the draw pile without showing them (no change if the pile has fewer than 2 cards).
    2. Resume at step 5.
**4.h The card is Dumpster Dive:**

    1. System moves one Defuse from the discard pile to the player's hand and shows it to the player.
    2. Resume at step 5.
**4.h.1.a The discard pile has no Defuse:**

    1. Nothing is moved.
    2. Resume at step 5.
**4.i The player selected Dr. Yiji and Uncle Bob:**

    1. System declares the player the winner.
    2. Use case ends; the game is over.

## Postconditions:
- Every card the player played is in the discard pile, and its effect has been applied.
- The player either continues their turn (and must still draw to end it), their turn has ended through Attack or Skip, or they have won with Dr. Yiji and Uncle Bob.
- After an Attack, the next player has 2 turns, plus the attacker's remaining turns, including the current one, if the attacker was attacked.
