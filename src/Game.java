import java.util.ArrayList;
import java.util.Scanner;

public class Game {
    private static final String RULE = "Make every category have the same number of words.";
    private static final String COMMANDS = "add <word>, remove <word>, quit";

    private Scanner scanner;
    private WordBank wordBank;

    public Game(Scanner scanner, WordBank wordBank) {
        this.scanner = scanner;
        this.wordBank = wordBank;
    }

    // Plays each puzzle in order. Stops early if the player quits or input ends.
    public void run(ArrayList<Puzzle> puzzles) {
        for (Puzzle puzzle : puzzles) {
            boolean keepPlaying = playPuzzle(puzzle);
            if (!keepPlaying) {
                System.out.println("Thank you for playing. Goodbye.");
                return;
            }
        }
        System.out.println("You finished every puzzle. Thank you for playing!");
    }

    //handles user input + formatting
    private String readLine(String prompt) {
        System.out.print(prompt);

        if (!scanner.hasNextLine()) {
            return null;
        }

        String line = scanner.nextLine();
        return line.trim().toLowerCase();
    }

    //returns true for successful 'add'
    private boolean handleAdd(Puzzle puzzle, String word) {
        String category = wordBank.getCategory(word);
        if (category == null) {
            System.out.println("Word not recognized! Try again.");
            return false;
        }

        //Only allow words from categories this puzzle has
        Category puzzleCategory = puzzle.findCategory(category);
        if (puzzleCategory == null) {
            System.out.println("This puzzle has no " + category + " category. Try again.");
            return false;
        }

        if (puzzleCategory.containsWord(word)) {
            System.out.println("\"" + word + "\" is already in the puzzle. Try again.");
            return false;
        }

        puzzleCategory.addWord(word);
        return true;
    }

    private boolean handleRemove(Puzzle puzzle, String word) {
        if (puzzle.removeWord(word) != null) {
            return true;
        }
        System.out.println("\"" + word + "\" is not in puzzle. Try again.");
        return false;
    }

    // Returns true if puzzle is solved, false if player quit/left
    private boolean playPuzzle(Puzzle puzzle) {
        System.out.println();
        System.out.println(RULE);
        System.out.println("Commands: " + COMMANDS);
        System.out.println(puzzle);

        while (!puzzle.isBalanced()) {
            String input = readLine("> ");
            if (input == null) {
                return false;
            }

            String[] parts = input.split("\\s+"); //accounts for user spacing errors
            String command = parts[0];

            if (command.equals("quit") && parts.length == 1) {
                return false;
            } else if (command.equals("add") || command.equals("remove")) {
                if (parts.length != 2) {
                    System.out.println("Use exactly one word, e.g. \"" + command + " kiwi\".");
                } else if (command.equals("add")) {
                    if (handleAdd(puzzle, parts[1])) {
                        System.out.println(puzzle);
                    }
                } else if (command.equals("remove")) {
                    if (handleRemove(puzzle, parts[1])) {
                        System.out.println(puzzle);
                    }
                }
            } else {
                System.out.println("Invalid command. Commands: " + COMMANDS);
            }
        }

        System.out.println("Puzzle " + puzzle.getId() + " complete!");
        return true;
    }
}
