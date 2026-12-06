# Cards Phase - Design

This section follows the user story and use case for the Cards phase. It
lists the classes and methods this phase adds so that a player can play cards
before drawing, and the cards they are designed for.

The cards in this phase are the 12 Original Edition card types other than Nope
and the 5 invented card types. Exploding Kitten and Defuse were implemented in
the One Turn phase; this phase adds the other 10 Original Edition cards, the 3
invented cards and the invented win condition (Section 8).

## 1. Deck for this game

The game uses the Original Edition deck with **Nope removed**. The 5 Nope cards
are replaced by 5 invented cards, so the deck keeps 56 cards and the setup
phase is unchanged. `CardType`, `Deck.createStandardDeck` and rule 1 of
`game-setup-phase.md` were updated to this deck by #62, before this phase.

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
Dr. Yiji with Uncle Bob. The invented cards are described in Section 8.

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
reinsert prompt already tells the player that they drew an Exploding Kitten
and that a Defuse was used (One Turn phase).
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

`Game` keeps the game state (players, turns, draw pile, discard pile) and
offers a small set of general operations on it. They are named by what they do
to the state, not by the card that uses them, so `Game` has no method per card.
Each card's rule (how many cards See the Future shows, which positions Conceal
and Flip move, how many turns Attack gives, which card Dumpster Dive takes) is
in that card's own class, which combines these operations.

| Capability | Method | Class | Used by |
|------------|--------|-------|---------|
| Discard a played card | `discardFromHand(CardType)` (exists, made public) | `Game` | every played card |
| End one turn without drawing | `endTurn()` *(changed)* | `Game` | Skip |
| Give the next player several turns | `getTurnsOwed()`, `giveTurnsToNextPlayer(int)`, `endTurn()` *(changed)*, `eliminate(Player)` *(changed)* | `Game` | Attack |
| Look at the top cards of the draw pile | `peekTop(int)` | `Deck` | See the Future |
| | `peekDrawPile(int)` | `Game` | See the Future |
| Shuffle the draw pile | `shuffle()` (exists) | `Deck` | Shuffle |
| | `shuffleDrawPile()` | `Game` | Shuffle |
| Move a card within the draw pile | `moveCard(int, int)` | `Deck` | Conceal, Flip |
| | `moveDrawPileCard(int, int)`, `getDrawPileSize()` (exists) | `Game` | Conceal, Flip |
| Take a chosen card from another player | `takeCardFrom(Player, CardType)` | `Game` | Favor |
| Take a random card from another player | `Game(Deck, List<String>, Random)` *(changed)*, `takeRandomCardFrom(Player)` | `Game` | cat pairs |
| Take a card from the discard pile | `remove(CardType)` | `DiscardPile` | Dumpster Dive |
| | `takeFromDiscardPile(CardType)` | `Game` | Dumpster Dive |
| End the game with the current player as winner | `winGame()` | `Game` | Dr. Yiji and Uncle Bob |
| Play each card | `play(...)` | one class per card (Section 4.4) | one card each |

Each card's effect is its own class in package `domain`, so each class has one
responsibility and each team member owns their card's class, test class and
BVA file. The card classes change the game state only through the operations
above. `Game` does not hand out its `Deck` or `DiscardPile`, and the card
classes do not call methods on objects they get from `Game` (Law of Demeter,
*Clean Code* Ch. 6). A card class only calls methods on the `Game` it holds and
reads the players it receives as parameters.

## 4. Classes

`CardType` and `Deck.createStandardDeck` were updated to the deck in Section 1
by #62. This phase does not change them, and `Player` needs no new methods:
`removeFromHand`, `addToHand`, `getHand` and `getHandSize` already exist.

### 4.1 `Deck` (additions)

| Member | Description |
|--------|-------------|
| `+ List<CardType> peekTop(int count)` | Returns the top `count` cards, top first, without removing them; fewer if the deck has fewer cards. Unmodifiable copy. |
| `+ void moveCard(int from, int to)` | Removes the card at position `from` (0 is the top) and inserts it at position `to` of the remaining cards; the other cards keep their order. Callers only pass positions from 0 to `size() - 1`. |

### 4.2 `DiscardPile` (additions)

| Member | Description |
|--------|-------------|
| `+ boolean remove(CardType card)` | Removes one copy of `card` and returns true, or returns false if the pile has no `card`. |

### 4.3 `Game` (additions and changes)

| Member | Description |
|--------|-------------|
| `- final Random random` | Injected for picking the card a cat pair takes, so tests can pass an EasyMock mock of `Random`. |
| `+ Game(Deck deck, List<String> playerNames, Random random)` *(changed)* | As before, and stores `random`. Storing a parameter adds no logic, so the change adds no BVA or tests. Every `new Game(...)` call is updated: `GameSetupController` passes the `Random` it already has, and the tests pass a mocked `Random`. |
| `- int turnsOwed` | Turns the current player was given by another player and has not finished, including the current one; 0 on a normal turn and after setup. |
| `+ int getTurnsOwed()` | Returns `turnsOwed`. |
| `+ void endTurn()` *(changed)* | If `turnsOwed` is more than 1, decrements it and the same player continues; otherwise passes the turn to the next remaining player with `turnsOwed` 0. |
| `+ void giveTurnsToNextPlayer(int turns)` | Ends all of the current player's turns and passes the turn to the next remaining player with `turnsOwed` set to `turns`. |
| `+ void eliminate(Player player)` *(changed)* | As before; the next player starts with `turnsOwed` 0. |
| `+ void discardFromHand(CardType card)` *(changed)* | As before (removes `card` from the current player's hand and adds it to the discard pile), now public: the card classes are in `domain`, but `TurnControllerTest` (package `ui.controller`) must expect the calls they make on a mocked `Game`. |
| `+ void shuffleDrawPile()` | Calls `deck.shuffle()`. |
| `+ List<CardType> peekDrawPile(int count)` | Returns `deck.peekTop(count)`. |
| `+ void moveDrawPileCard(int from, int to)` | Calls `deck.moveCard(from, to)`. |
| `+ void takeCardFrom(Player target, CardType card)` | Removes one `card` from `target`'s hand and adds it to the current player's hand. |
| `+ CardType takeRandomCardFrom(Player target)` | Picks the card at `random.nextInt(target.getHandSize())` in `target`'s hand, moves it with `takeCardFrom` and returns it. |
| `+ boolean takeFromDiscardPile(CardType card)` | If the discard pile has a `card`, removes one and adds it to the current player's hand and returns true; otherwise returns false and nothing changes. |
| `+ void winGame()` | Removes every other player from the remaining players, so the current player is the only one left. `isGameOver()` and `getWinner()` do not change: they already report the end of the game and the winner when one player remains. |

`turnsOwed` is 0 on a normal turn instead of 1 so that the last turn given by
an Attack (1 owed) can be told apart from a normal turn (0 owed), as the
Attack rule needs (Section 2). The BVA of `Game.endTurn` includes `turnsOwed`
0, 1 and 2.

The draw pile always holds at least one Exploding Kitten while two or more
players remain (one fewer than the remaining players), so it is never empty
while the game is not over.

### 4.4 Card classes (package `domain`)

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
| `AttackCard` | `- static final int ATTACK_TURNS = 2`; `+ AttackCard(Game game)`; `+ void play()` | Discards an `ATTACK` and calls `game.giveTurnsToNextPlayer(game.getTurnsOwed() + ATTACK_TURNS)`. |
| `SkipCard` | `+ SkipCard(Game game)`; `+ void play()` | Discards a `SKIP` and calls `game.endTurn()`. |
| `FavorCard` | `+ FavorCard(Game game)`; `+ void play(Player target, CardType card)` | Discards a `FAVOR` and calls `game.takeCardFrom(target, card)`. `card` is the card `target` chose in the UI. |
| `ShuffleCard` | `+ ShuffleCard(Game game)`; `+ void play()` | Discards a `SHUFFLE` and calls `game.shuffleDrawPile()`. |
| `SeeTheFutureCard` | `- static final int SEE_THE_FUTURE_COUNT = 3`; `+ SeeTheFutureCard(Game game)`; `+ List<CardType> play()` | Discards a `SEE_THE_FUTURE` and returns `game.peekDrawPile(SEE_THE_FUTURE_COUNT)`. |
| `CatPairCard` | `+ CatPairCard(Game game)`; `+ CardType play(CardType cat, Player target)` | Discards two cards of `cat` and returns `game.takeRandomCardFrom(target)`, so the UI can show what was taken. One class serves all 5 cat types. |
| `ConcealCard` | `+ ConcealCard(Game game)`; `+ void play()` | Discards a `CONCEAL`. If the draw pile has at least 2 cards, calls `game.moveDrawPileCard(0, game.getDrawPileSize() - 1)`, which moves the top card to the bottom; otherwise does nothing more. |
| `FlipCard` | `+ FlipCard(Game game)`; `+ void play()` | Discards a `FLIP`. If the draw pile has at least 2 cards, calls `game.moveDrawPileCard(0, 1)`, which swaps the top two cards; otherwise does nothing more. |
| `DumpsterDiveCard` | `+ DumpsterDiveCard(Game game)`; `+ boolean play()` | Discards a `DUMPSTER_DIVE` and returns `game.takeFromDiscardPile(DEFUSE)`, so the UI only shows a received card when a Defuse was taken. |
| `WinPairCard` | `+ WinPairCard(Game game)`; `+ void play()` | Discards a `DR_YIJI` and an `UNCLE_BOB` and calls `game.winGame()`. |

The BVA of `AttackCard.play` includes at least these cases for the number of
turns the next player is given:

| Current player | `getTurnsOwed()` | Next player's turns |
|----------------|------------------|---------------------|
| Normal turn | 0 | 2 |
| First of 2 attacked turns | 2 | 4 |
| Second of 2 attacked turns | 1 | 3 |
| First of 4 attacked turns | 4 | 6 |

The BVA of `ConcealCard.play` and `FlipCard.play` includes draw piles of 0, 1,
2 and more than 2 cards.

As in the One Turn phase, the card classes trust their only caller,
`TurnController`, to call `play` only when it is valid: the current player
holds the card (two of the same cat for `CatPairCard`, Dr. Yiji and Uncle Bob
for `WinPairCard`), `target` is another remaining player with at least one
card, and `card` is in `target`'s hand.

## 5. Playing a card

| Step | Action |
|------|--------|
| 1 | After Show hand, the player selects cards in the hand one at a time (one card, two cat cards of the same type, or Dr. Yiji and Uncle Bob) and presses Play. |
| 2 | `TurnController` checks the selection with `isPlayable`. Favor or a cat pair also needs at least one player in `availableTargets()`. If either check fails, it shows an error and the cards stay in the hand. |
| 3 | Cards with no extra input are played right away, for example `new AttackCard(game).play()`: Attack, Skip, Shuffle, See the Future, Conceal, Flip, Dumpster Dive, and Dr. Yiji with Uncle Bob. |
| 4 | Favor and cat pairs first ask for a target among `availableTargets()`. A cat pair then shows the target's cards face down, and when the player picks one, calls `CatPairCard.play`, which takes a random card. Favor needs the target to act, so the device is passed (Step 4a). |
| 4a | Favor: the screen hides every hand and asks the player to pass the device to the target. When the target confirms, it shows the target's hand and the target chooses a card to give. The controller calls `FavorCard.play`, hides the target's hand and asks the target to pass the device back. When the player confirms, it shows the card the player received. |
| 5 | After Attack or Skip, the controller starts the next turn with `showCurrentPlayersTurn()`. After Dr. Yiji and Uncle Bob, it shows the winner with `view.showWinner(...)` and play ends. After any other card, it shows the updated hand, and the player can play again or draw. |

Once Play is pressed for a selection that can be played, the play is completed;
there is no cancel while choosing a target or a card.

While a prompt is shown (reinsert position, target, pass, give, steal), Play
and Draw are hidden. They come back only when the controller calls
`view.showHand(...)` again, so a new play or a draw cannot start in the middle
of another one.

A draw that returns `DEFUSE_NEEDED` is handled as in the One Turn phase: the
controller shows the reinsert prompt, and `game.reinsertExplodingKitten`
discards the Defuse once the position is entered.

## 6. UI (MVC with JavaFX)

The One Turn phase added `TurnView` and `TurnController` (#64). This phase
adds to them; the members not listed here stay as they are.

### 6.1 `TurnView` (additions)

| Member | Description |
|--------|-------------|
| `+ void showTurn(String playerName)` *(changed)* | As in the One Turn phase, and also hides the See the Future cards, the received card and any prompt, so nothing private is left on screen for the next player. |
| `+ void showHand(List<CardType> hand)` *(changed)* | As in the One Turn phase, and also shows the Play button next to Draw. Each card in the hand can now be selected and unselected by clicking it; the One Turn phase only shows them as labels. |
| `+ void showReinsertPrompt(int maxPosition)` *(changed)* | As in the One Turn phase (which already hides Draw and says that an Exploding Kitten was drawn and a Defuse was used), and also hides Play, so only the position can be entered. |
| `+ void showWinner(String playerName)` *(changed)* | As in the One Turn phase (which already hides Draw), and also hides Play. |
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

Cards are shown as in the One Turn phase: a bordered label with the card's
name from the bundle. The `card.<CardType>` keys already exist for all 17
card types in both bundles, so `showFuture`, `showGivePrompt` and
`showReceivedCard` use the same names.

### 6.2 `TurnController` (additions)

| Member | Description |
|--------|-------------|
| `+ TurnController(TurnView view, Game game, ResourceBundle bundle)` *(changed)* | As in the One Turn phase, and also registers the handlers below and reads the cannot-play and no-target messages from the bundle, like `invalidPositionMessage`. |
| `- void showCurrentPlayersTurn()` *(changed)* | As in the One Turn phase (`view.showTurn(...)`), and also calls `view.showTurnsRemaining(...)` with `game.getTurnsOwed()` when it is more than 1. Every new turn already starts through it (constructor, `handleDraw`, `handleReinsert`), so those do not change; Attack and Skip use it too, including when the same player takes their next attacked turn. |
| `- void handlePlayCard()` | Shows an error if `isPlayable(view.getSelectedCards())` is false. For Favor or a cat pair, shows an error if `availableTargets()` is empty, and otherwise shows the target prompt with the names in `availableTargets()`. Any other playable selection is played right away (Section 5, step 3 and 5). |
| `- void handleTargetChosen()` | For Favor (read from `view.getSelectedCards()`), calls `view.showPassToTargetPrompt(target name)`. For a cat pair, shows the steal prompt. |
| `- void handlePassedToTarget()` | Shows the give prompt with `chosenTarget()`'s hand. |
| `- void handleCardGiven()` | Calls `new FavorCard(game).play(chosenTarget(), view.getGivenCard())` and `view.showPassBackPrompt(player name)`. |
| `- void handlePassedBack()` | Shows `view.getGivenCard()` with `view.showReceivedCard` and the player's updated hand. |
| `- void handleStealChosen()` | Calls `new CatPairCard(game).play(cat type, chosenTarget())`, with the cat type read from `view.getSelectedCards()`, and shows the received card and the updated hand. |
| `- Player chosenTarget()` | The remaining player named `view.getChosenTarget()`. Names are unique (checked at setup), so there is exactly one. It searches all remaining players, not only `availableTargets()`, so it still finds a target whose hand became empty during the play. |
| `+ static boolean isPlayable(List<CardType> selected)` | True if `selected` is exactly one of: one `ATTACK`, `SKIP`, `FAVOR`, `SHUFFLE`, `SEE_THE_FUTURE`, `CONCEAL`, `FLIP` or `DUMPSTER_DIVE`; two cat cards of the same type; or one `DR_YIJI` and one `UNCLE_BOB`, in either order. Everything else is false, including a single `DEFUSE`, a single cat card, a single `DR_YIJI` or `UNCLE_BOB`, and three or more cards. The view only lets each card in the hand be selected once, so the selected cards are always in the hand. `EXPLODING_KITTEN` is never in a hand, so it is not checked. |
| `- List<Player> availableTargets()` | The other remaining players who have at least one card. When it is empty, Favor and cat pairs cannot be played. |

All new and changed controller methods will have BVA (added to `docs/bva/TurnController.md`) and will be tested with a mocked view and a mocked `Game`, like the One Turn cases.
The card classes are tested on their own, each with its own test class and BVA file.
The controller creates the card classes itself (for example `new AttackCard(game).play()`), so a
controller test that plays a card expects the `Game` calls that card makes (for Attack:
`discardFromHand(ATTACK)`, `getTurnsOwed()` and `giveTurnsToNextPlayer(...)`). Injecting the card classes
instead would give the controller more than 3 constructor parameters. The cost is that a change to
the `Game` calls of a card class also changes the controller tests for that card.

## 7. i18n

All new prompts, buttons and messages (Play, choose a target, pass the device,
give a card, choose a face-down card, turns remaining, cannot play this card,
no player to target) are looked up from the resource
bundles, in both `message.properties` and `message_zh.properties`. The card
names, including the invented cards, were added in the One Turn phase.

## 8. Invented cards and win condition

Three team members each invented one card, and the fourth invented the win
condition. The deck has 1 copy of each invented card type (Section 1). Their
rules are in Section 2.

| Card | `CardType` | Owner | Effect |
|------|------------|-------|--------|
| Conceal | `CONCEAL` | Aiden | Moves the top card to the bottom, without looking |
| Flip | `FLIP` | Casey | Swaps the top two cards, without looking |
| Dumpster Dive | `DUMPSTER_DIVE` | Graciela | Takes a Defuse back from the discard pile |
| Dr. Yiji and Uncle Bob | `DR_YIJI`, `UNCLE_BOB` | Fiona | Played together, the player wins (the invented win condition) |

## 9. Changes to the One Turn design

This phase changes these parts of `one-turn-design.md` and the `Game`
constructor in `game-setup-phase.md`, which must be updated to match by their
authors:

| Part | Change |
|------|--------|
| `game-setup-phase.md` Section 4, constructor | Takes a `Random` (Section 4.3). |
| Section 3.5, `endTurn()` | Takes `turnsOwed` into account (Section 4.3). |
| Section 3.5, `eliminate(Player)` | The next player starts with `turnsOwed` 0. |
| Section 3.5, `discardFromHand` | Public instead of package-private. |
| Section 5.1, `showTurn`, `showHand`, `showReinsertPrompt`, `showWinner` | Changed as in Section 6.1. |
| Section 5.2, constructor | Changed as in Section 6.2. |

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
