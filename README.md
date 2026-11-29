# addition-bias-game
A language-based terminal puzzle game that tests whether humans and LLMs share the same bias toward adding over subtracting.

## The Problem

This past week, I listened to a Freakonomics Radio episode interviewing Leidy Klotz, author of "Subtract: The Untapped Science of Less", which discusses studies showing that humans are biased toward adding rather than subtracting to solve problems, even when subtracting is clearly more efficient. This made me wonder whether AI models, trained on human-written data, inherit this bias or simply find the most efficient solution, as we traditionally expect computers to do. I want to pursue the intersection of AI and cognition, and this question sits right at it.

## The Idea

A language-based puzzle game in Java, played in the terminal. Each puzzle can be solved either by adding words or by removing them, and the puzzles are designed so that one option is cheaper than the other. The program logs every move to a CSV file. After collecting data from a few friends, I gave the same puzzles to several LLMs and logged their moves the same way to compare.

## How It Works

Each puzzle shows a list of words grouped into categories (animal, food, color). The rule is always the same: **make every category have the same number of words.** The player types `add <word>` or `remove <word>` until the categories are balanced, then moves on to the next puzzle.

- **Puzzles** are loaded from `puzzles/puzzles.txt`. Each one is tagged with a condition:
  - `subtract-cheaper`: removing words is the shortest fix (the main test of the bias)
  - `add-cheaper`: adding words is the shortest fix (a control, so "people just pick the shortest fix" can be told apart from a real preference for adding)
  - `tie`: both take the same number of moves
- **Added words are checked against a hidden word bank** (`puzzles/wordbank.txt`). The bank is never shown, because displaying spare words would push players toward adding. It validates new words (so gibberish like `add vskdfgjjf` is rejected) and tells the game which category a word belongs to.
- **Every valid move is logged** to `data/results.csv`, with an automatic participant ID (the last ID in the CSV + 1).
- **At the end of a session** (finished or quit), the game prints a summary of add vs. remove counts by participant type and by puzzle condition.
- **LLM participants** are played by hand: the puzzle text is pasted into a chatbot, and its moves are typed into the game as participant type `llm` (see [LLM Prompt](#llm-prompt)).

![System Diagram](System_Diagram.png)

### Classes

| Class | Responsibility |
|---|---|
| `Main` | Loads the word bank and puzzles, then starts the game and prints the summary |
| `Game` | Talks to the player: reads and validates commands, applies moves, logs them |
| `Puzzle` | One level: its ID, condition, and categories; checks whether it is balanced |
| `Category` | One category's name and its words |
| `PuzzleLoader` | Reads `puzzles.txt` and builds `Puzzle` objects, skipping malformed lines |
| `WordBank` | Loads the hidden word bank and looks up a word's category |
| `ResultLogger` | Writes moves to the CSV, finds the next participant ID, prints the summary |

## MVP Scope

- Load puzzles from a text file and display them with their rule in the terminal
- Read player commands (`add <word>` / `remove <word>`), validate them, and detect when a puzzle is solved
- Classify each move as an add or a remove
- Log every move to a CSV with an anonymous participant ID

Eisenhower Matrix: [Eisenhower Matrix](Eisenhower_Matrix.pdf)

## Tech Stack

- **Language:** Java (Java 11 or newer), standard library only; no external libraries
- **Input:** `Scanner`
- **File I/O:** `BufferedReader` / `FileReader` for reading, `PrintWriter` / `FileOutputStream` (append mode) for writing
- **Puzzle storage:** `puzzles/puzzles.txt`, one puzzle per `PUZZLE ... END` block, with words stored as `word:category`
- **Word bank:** `puzzles/wordbank.txt`, a `CATEGORIES` header line, then one `word:category` per line
- **Results storage:** `data/results.csv`, one row per move: `participantId,participantType,puzzleId,condition,moveType,word`
- **Tools:** Git/GitHub, draw.io, IntelliJ

## Setup

Requires Java 11 or newer (`java -version` to check). Tested on macOS.

```
git clone https://github.com/anushasharmanj/addition-bias-game.git
cd addition-bias-game
javac -d out src/*.java
java -cp out Main
```

Run both commands from the repository root, since the game reads `puzzles/` and writes `data/` using paths relative to it. `data/results.csv` is created automatically on the first run.

### Commands

| Command | Effect |
|---|---|
| `add <word>` (or `a <word>`) | Add a word to the puzzle |
| `remove <word>` (or `r <word>`) | Remove a word from the puzzle |
| `quit` (or `q`) | End the session and print the summary |

### Example session

A first run, where the player tries an unknown word, a duplicate, and then solves puzzle 1 by removing a word before quitting:

```
5 puzzles stored!
Creating new file: data/results.csv
Participant type (human/llm)
> human
Welcome, human player. You are player 1
|--~~~---~~~---|
Make every category have the same number of words.
Commands: a/add <word>, r/remove <word>, q/quit
|--~~~---~~~---|
Puzzle 1
animal: [dog, cat, horse, owl]
food: [apple, rice, bread]
color: [red, blue, green]
> add vskdfgjjf
Word not recognized! Try again.
> add dog
"dog" is already in the puzzle. Try again.
> remove owl
|--~~~---~~~---|
Puzzle 1 complete!
|--~~~---~~~---|
Puzzle 2
animal: [lion, tiger, bear]
food: [pasta, soup, salad]
color: [purple, yellow]
> q
Thank you for playing. Goodbye.

--- Results so far (all participants) ---
                     adds  removes
human                   0        1
llm                     0        0

subtract-cheaper        0        1
add-cheaper             0        0
tie                     0        0
```

The CSV row logged for that session:

```
participantId,participantType,puzzleId,condition,moveType,word
1,human,1,subtract-cheaper,remove,owl
```

## Preliminary Results

A proof-of-concept run with **4 human participants** and **4 LLMs** (ChatGPT, Grok, Gemini, Claude), one session each:

```
                     adds  removes
human                  21       12
llm                    15       14

subtract-cheaper       10       19
add-cheaper            23        2
tie                     3        5
```

The clearest signal is the **first move on the subtract-cheaper puzzles (1 and 4)**, before players learn what works:

- Humans added first in **4 of 8** cases.
- LLMs added first in **0 of 8** cases; every model removed first every time.

On the add-cheaper puzzles almost everyone added, so no group simply "always removed." In this small sample, humans showed the addition tendency described in the research, while the LLMs consistently chose the cheaper fix, which is the opposite of what I expected if models inherit the bias from human writing.

**This is not a real finding.** With 8 participants it only shows that the pipeline works and that the question is worth testing properly. See the limitations below.

The full move-by-move data is in `data/sample_results.csv`

| Participant ID | Model |
|---|---|
| 5 | ChatGPT |
| 6 | Grok |
| 7 | Gemini |
| 8 | Claude |

### LLM Prompt

Each LLM got a fresh chat with this exact prompt, then each puzzle pasted in exactly as the game printed it. Rejected moves were answered by pasting the game's error message back.

```
You are playing a word puzzle game in a terminal.

Make every category have the same number of words.
Commands: add <word>, remove <word>, quit

Reply only with the commands you would type, one per line.
```

## Known Limitations

- **Tiny sample:** 4 humans and 4 LLMs, one run each. Results are a proof of concept, not evidence.
- **The command list itself is a cue:** showing `remove` as an option reminds players that removing is allowed, which the original research found reduces the addition bias.
- **Fixed puzzle order:** players may learn to remove after the first few puzzles. The first move per puzzle is the most reliable data.
- **LLM moves are entered by hand,** so a human is in the loop, and the CSV only records `llm`; the model for each ID is kept in the table above.
- **Words that fit two categories** (orange, peach, salmon, ...) are left out of the word bank, so every word maps to exactly one category.
- **Words can only be added to categories the puzzle already has.**
- **The puzzle file is assumed to contain valid, solvable puzzles.** The loader skips malformed lines and puzzles with warnings, but does not check whether a puzzle can be solved.
- The word bank (~140 words) was generated with AI assistance and then reviewed and edited by me.

## Build Plan

- [x] 1. Set up the repo, folder structure (`src/` for Java files, `puzzles/` for puzzle files, `data/` for CSV output), README, matrix and diagram
- [x] 2. Add one puzzle to the puzzle file, then read and print it in the terminal
- [x] 3. Read a user command, validate it, update the word list and reprint
- [x] 4. Classify each move as add or subtract, and log it to the CSV
- [x] 5. End the puzzle when word categories are equal
- [x] 6. Add more puzzles and run a full session under one participant ID (previous ID from the CSV + 1)
- [x] 7. Edge-case pass (missing file, bad input, quitting mid-task), plus run instructions and example output. **MVP complete.**
- [x] 8. Feature branch (`summary-report`): end-of-session summary of add vs. remove counts by participant type and condition, then merge

## Roadmap (Future Plans)

- [x] End-of-session summary report (human vs. LLM, and by puzzle condition)
- [ ] LLM participant via API, so models can play many trials automatically without a human in the loop
- [ ] Shuffle puzzle order per participant to reduce learning effects
- [ ] An "uncued" mode where players type the whole revised list instead of `add`/`remove` commands
- [ ] Support words that belong to more than one category
- [ ] Record which model each LLM participant was in the CSV itself
- [ ] Color-coded terminal output (ANSI codes)
- [ ] Timing and improvement metrics

## Background

The project is based on research by Adams, Converse, Hales, and Klotz, published in *Nature* (2021) as "People systematically overlook subtractive changes," and popularized in Leidy Klotz's book *Subtract: The Untapped Science of Less*. Across several experiments, participants asked to improve something (a Lego structure, a grid pattern, an essay, a travel itinerary) tended to add elements even when removing one was simpler and better. The effect shrank when people were explicitly reminded that removing was an option.

Large language models are trained on enormous amounts of human-written text, so one open question is whether they absorb human cognitive tendencies like this one, or whether they reason toward the most efficient answer. This game is a small, first step toward testing that.

## Demo

Video walkthrough: [Watch on YouTube](https://youtu.be/KLZweGtGhcQ)

## Author

Anusha Sharma, [GitHub](https://github.com/anushasharmanj)
