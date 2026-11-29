import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;

public class PuzzleLoader {

    //skips bad lines and incomplete puzzles with a message instead of
    //crashing, so one bad entry doesn't stop the whole game from working
    public static ArrayList<Puzzle> loadPuzzles(String filePath) {
        String[] words;
        Puzzle current = null;
        ArrayList<Puzzle> filePuzzles = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            int id = 0;
            while ((line = (br.readLine())) != null) {
                if (line.startsWith("PUZZLE ")) {
                    try {
                        id = Integer.parseInt(line.substring(7));
                        current = new Puzzle(id);
                    } catch (NumberFormatException e) {
                        System.out.println("WARNING - Puzzle Skipped - Invalid Puzzle ID");
                        current = null;
                    }
                } else if (current != null && line.startsWith("CONDITION")) {
                    if (line.length() > 10) {
                        current.setCondition(line.substring(10));
                    } else {
                        System.out.println("WARNING - Puzzle Skipped - Invalid Condition");
                        current = null;
                    }
                } else if (current != null && line.startsWith("WORDS ")) {
                    words = line.split(" ");
                    for (int i = 1; i < words.length; i++) {
                        String[] categoryAndWord = words[i].split(":");
                        if (categoryAndWord.length == 2) {
                            current.addWord(categoryAndWord[0], categoryAndWord[1]);
                        } else {
                            System.out.println("WARNING - Puzzle " + id + " word skipped - " + words[i]);
                        }
                    }
                } else if (current != null && line.startsWith("END")) {
                    filePuzzles.add(current);
                    current = null;
                } else if (current != null) {
                    System.out.println("WARNING - Puzzle " + id + " loading incomplete");
                    current = null;
                }
            }
            if (current != null) {
                System.out.println("WARNING - Puzzle " + id + " loading incomplete");
                current = null;
            }

        } catch (FileNotFoundException e) {
            System.out.println(filePath + " does not exist.");
            return filePuzzles;
        } catch (IOException e) {
            System.out.println("Error reading file.");
            return filePuzzles;
        }
        return filePuzzles;
    }
}

