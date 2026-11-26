import java.util.ArrayList;

public class Main {
    public static void main(String[] args) {

        ArrayList<Puzzle> storedPuzzles = PuzzleLoader.loadPuzzles("puzzles/puzzles.txt");
        if (storedPuzzles.size() > 0) {
            System.out.println(storedPuzzles.size() + " puzzles stored!");
        } else {
            System.out.println("Error loading puzzles. Check file & try again");
            return;
        }

    }
}
