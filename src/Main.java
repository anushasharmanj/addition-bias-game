import java.util.ArrayList;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        WordBank wb = new WordBank("puzzles/wordbank.txt");

        if (!wb.isLoaded()) {
            System.out.println("WARNING - WordBank loading unsuccessful. Check puzzles/wordbank.txt & try again");
            return;
        }
        ArrayList<Puzzle> storedPuzzles = PuzzleLoader.loadPuzzles("puzzles/puzzles.txt");
        if (storedPuzzles.size() > 0) {
            System.out.println(storedPuzzles.size() + " puzzles stored!");
        } else {
            System.out.println("Error loading puzzles. Check puzzles/puzzles.txt & try again");
            return;
        }

        ResultLogger logger = new ResultLogger("data/results.csv");
        Scanner scanner = new Scanner(System.in);
        Game game = new Game(scanner, wb, logger);
        game.run(storedPuzzles);
        logger.printSummary();
        scanner.close();
    }
}
