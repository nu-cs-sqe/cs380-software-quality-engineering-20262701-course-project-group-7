# BVA Analysis for Player Class

## Method 1: ```public String getName()```

### Step 1-3 Results

| Step | Input | Output |
|------|-------|--------|
| Step 1 | none (instance query) | Name passed to the constructor |
| Step 2 | n/a | `String` |
| Step 3 | name `"Alice"`, name `"A"` (shortest valid name) | same `String` returned |

### Step 4:
##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|------------------|-----------------|--------------|
| TC1 | `new Player("Alice").getName()` | `"Alice"` | y |
| TC2 | `new Player("A").getName()` | `"A"` | y |

---

## Method 2: ```public void addToHand(CardType card)```

### Step 1-3 Results

| Step | Input | Output |
|------|-------|--------|
| Step 1 | Card type to add | Hand grows by one |
| Step 2 | Enum reference `CardType`; hand `List<CardType>` | changed hand  |
| Step 3 | valid `CardType` added to an empty hand, to a hand of size 1, a duplicate of a card already in hand | size 0→1 / size 1→2, added at the end / duplicate kept, size +1  |

### Step 4:
##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|------------------|-----------------|--------------|
| TC1 | `addToHand(DEFUSE)` on empty hand | `getHandSize()==1`, `getHand().get(0)==DEFUSE` | y |
| TC2 | `addToHand(ATTACK)` on hand `[DEFUSE]` | `getHandSize()==2`, `getHand()` equals `[DEFUSE, ATTACK]` (appended at the end) | y |
| TC3 | `addToHand(DEFUSE)` on hand `[DEFUSE]` | `getHandSize()==2`, `countInHand(DEFUSE)==2` (duplicates allowed) | y |
---

## Method 3: ```public int getHandSize()```

### Step 1-3 Results

| Step | Input | Output |
|------|-------|--------|
| Step 1 | none (instance query) | Number of cards in hand |
| Step 2 | n/a | `int` (Catalog: Counts) |
| Step 3 | empty hand, hand of size 1, hand of size >1 | `0`, `1`, `2` |

### Step 4:
##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|------------------|-----------------|--------------|
| TC1 | new player | `0` | y |
| TC2 | after one `addToHand` | `1` | y |
| TC3 | after two `addToHand` | `2` | y |

---

## Method 4: ```public int countInHand(CardType type)```

### Step 1-3 Results

| Step | Input | Output |
|------|-------|--------|
| Step 1 | Card type to count | Number of cards of that type in hand |
| Step 2 | Enum reference `CardType` (Catalog: Cases, Pointers); hand `List<CardType>` (Catalog: Collections: size, duplicates, first/last element) | `int` (Catalog: Counts) |
| Step 3 | empty hand; type absent; type appears once as the first element; type appears once as the last element; type appears more than once; whole hand is that type; | `0` / `0` / `1` / `1` / `>1` / `getHandSize()`  |

### Step 4:
##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|------------------|-----------------|--------------|
| TC1 | empty hand, `countInHand(DEFUSE)` | `0` | y |
| TC2 | hand `[DEFUSE]`, `countInHand(ATTACK)` | `0` | y |
| TC3 | hand `[DEFUSE, ATTACK]`, `countInHand(DEFUSE)` (first element) | `1` | y |
| TC4 | hand `[DEFUSE, ATTACK]`, `countInHand(ATTACK)` (last element) | `1` | y |
| TC5 | hand `[DEFUSE, ATTACK, DEFUSE]`, `countInHand(DEFUSE)` (duplicates, not adjacent) | `2` | y |
| TC6 | hand `[ATTACK, ATTACK]`, `countInHand(ATTACK)` (whole hand) | `2` | y |
---

## Method 5: ```public List<CardType> getHand()```

### Step 1-3 Results

| Step | Input | Output |
|------|-------|--------|
| Step 1 | none (instance query) | The cards in the hand, in the order they were added |
| Step 2 | n/a | `List<CardType>` (a copy, not the internal list) |
| Step 3 | empty hand, hand of size 1, hand of size >1 (order), changing the returned list | empty list / list of size 1 / insertion order kept / player's hand unchanged |

### Step 4:
##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|------------------|-----------------|--------------|
| TC1 | `getHand()` on new player | empty list (`size()==0`) | y |
| TC2 | `getHand()` after `addToHand(DEFUSE)` | list `[DEFUSE]` | y |
| TC3 | `getHand()` after `addToHand(ATTACK)`, `addToHand(DEFUSE)` | list `[ATTACK, DEFUSE]` (insertion order) | y |
| TC4 | call `add(ATTACK)` on the list returned by `getHand()`, then call `getHandSize()` | player's hand size is unchanged (the list is a copy) | y |

---

## Method 6: ```public void removeFromHand(CardType card)```

### Step 1-3 Results

| Step | Input | Output |
|------|-------|--------|
| Step 1 | Card type to remove, hand | Hand without one copy of `card`; other cards keep their order |
| Step 2 | hand `List<CardType>` (Catalog: Collections: size, duplicates; Searching; Deleting elements) | changed hand |
| Step 3 | hand of size 1; hand of size >1 with the card as the first element, as the last element, and appearing more than once | size −1; remaining cards in order / one copy left |

The caller only removes a card the player holds, so an empty hand and a card not in the hand are CAN'T SET. `removeFromHand` does not treat card types differently, so `CardType` is not a Cases input; the tests use `DEFUSE`, the card `Game` removes when a Defuse is used.

### Step 4:
##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|------------------|-----------------|--------------|
| TC1 | hand `[DEFUSE]`, `removeFromHand(DEFUSE)` | `getHandSize()==0` | y |
| TC2 | hand `[DEFUSE, ATTACK, SKIP]`, `removeFromHand(DEFUSE)` (first element) | `getHand()` equals `[ATTACK, SKIP]` | y |
| TC3 | hand `[ATTACK, SKIP, DEFUSE]`, `removeFromHand(DEFUSE)` (last element) | `getHand()` equals `[ATTACK, SKIP]` | y |
| TC4 | hand `[DEFUSE, ATTACK, DEFUSE]`, `removeFromHand(DEFUSE)` (more than one match) | `getHandSize()==2`, `countInHand(DEFUSE)==1` | y |

---

## Method 7: ```public List<CardType> discardHand()```

### Step 1-3 Results

| Step | Input | Output |
|------|-------|--------|
| Step 1 | hand | The removed cards, in hand order; the hand is empty afterwards |
| Step 2 | hand `List<CardType>` (Catalog: Collections: size, duplicates) | `List<CardType>` (Catalog: Collections); empty hand |
| Step 3 | empty hand; hand of size 1; hand of size >1 with duplicates | empty list / list of size 1 / all cards in hand order; `getHandSize()==0` in every case |

`Player` has no maximum hand size, so there is no maximum-size case.

### Step 4:
##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|------------------|-----------------|--------------|
| TC1 | empty hand, `discardHand()` | returns empty list; `getHandSize()==0` | n |
| TC2 | hand `[DEFUSE]`, `discardHand()` | returns `[DEFUSE]`; `getHandSize()==0` | n |
| TC3 | hand `[ATTACK, SKIP, ATTACK]`, `discardHand()` (more than one card, duplicates) | returns `[ATTACK, SKIP, ATTACK]`; `getHandSize()==0` | n |

---
