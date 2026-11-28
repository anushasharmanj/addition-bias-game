import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.io.IOException;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileOutputStream;

public class ResultLogger {
    private String filePath;

    public ResultLogger(String filePath) {
        this.filePath = filePath;
    }

    public int getNextParticipantId() {
        String[] lastLine = null;
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (!line.isEmpty()) {
                    lastLine = line.split(",");
                }
            }
        } catch (FileNotFoundException e) {
            try (PrintWriter pw = new PrintWriter(new FileOutputStream(filePath));) {
                System.out.println("Creating new file: " + filePath);
                pw.println("participantId,participantType,puzzleId,condition,moveType,word");
            } catch (IOException f) {
                System.out.println("ERROR - unable to create " + filePath);
            }
        } catch (IOException e) {
            System.out.println("ERROR - unable to read " + filePath);
        }

        int lastID = 1;

        try {
            if (lastLine == null || lastLine[0].equals("participantId")) {
                return lastID;

            } else {
                lastID = Integer.parseInt(lastLine[0]);
                return lastID + 1;
            }

        } catch (NumberFormatException e) {
            System.out.println("Error in " + filePath + " format. ID could not be parsed.");
        }

        return lastID;

    }

    public void logMove(int participantId, String participantType, int puzzleId,
                        String condition, String moveType, String word) {
        try (PrintWriter pw = new PrintWriter(new FileOutputStream(filePath, true))) {
            pw.println(String.format("%s,%s,%s,%s,%s,%s", participantId, participantType,
                    puzzleId, condition, moveType, word));
        } catch (FileNotFoundException e) {
            System.out.println("ERROR - " + filePath + " does not exist.");
        }
    }
}


