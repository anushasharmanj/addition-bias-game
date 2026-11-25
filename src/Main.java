import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;

public class Main {
    public static void main(String[] args) {
        String[] words;
        try (BufferedReader br = new BufferedReader(new FileReader("puzzles/puzzles.txt"))) {
            String line;
            while ((line = (br.readLine())) != null) {
                if (line.startsWith("PUZZLE ")) {
                    System.out.println(line);
                } else if (line.startsWith("WORDS ")) {
                    words = line.split(" ");
                    //TODO parse into Puzzle obj
                } else if (line.startsWith("END")) {
                    System.out.println("-----------");
                }
            }

        } catch (FileNotFoundException e) {
            System.out.println("\"puzzles.txt\" file does not exist.");
        } catch (IOException e) {
            System.out.println("Error reading file.");
        }
    }
}
