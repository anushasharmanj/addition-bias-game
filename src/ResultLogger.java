import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.io.IOException;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileOutputStream;

public class ResultLogger {
    private final String filePath;

    public ResultLogger(String filePath) {
        this.filePath = filePath;
    }

    //A missing file is the normal first-run case, not an error
    //Create it with the header so logMove can always append.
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
            try (PrintWriter pw = new PrintWriter(new FileOutputStream(filePath))) {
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

    // Reads every logged move and prints add vs. remove totals,
    // first by participant type (human vs. llm), then by puzzle condition.
    // Plain counters instead of a map: there are only a few fixed groups,
    // and this keeps the counting easy to follow.
    public void printSummary() {
        int humanAdds = 0;
        int humanRemoves = 0;
        int llmAdds = 0;
        int llmRemoves = 0;

        int subtractCheaperAdds = 0;
        int subtractCheaperRemoves = 0;
        int addCheaperAdds = 0;
        int addCheaperRemoves = 0;
        int tieAdds = 0;
        int tieRemoves = 0;

        int movesCounted = 0;

        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (!line.isEmpty() && !line.startsWith("participantId")) {
                    String[] data = line.split(",");

                    if (data.length == 6) {
                        String participantType = data[1];
                        String condition = data[3];
                        boolean isAdd = data[4].equals("add");
                        boolean isRemove = data[4].equals("remove");

                        if (isAdd || isRemove) {
                            movesCounted++;

                            if (participantType.equals("human")) {
                                if (isAdd) {
                                    humanAdds++;
                                } else {
                                    humanRemoves++;
                                }
                            } else if (participantType.equals("llm")) {
                                if (isAdd) {
                                    llmAdds++;
                                } else {
                                    llmRemoves++;
                                }
                            }

                            if (condition.equals("subtract-cheaper")) {
                                if (isAdd) {
                                    subtractCheaperAdds++;
                                } else {
                                    subtractCheaperRemoves++;
                                }
                            } else if (condition.equals("add-cheaper")) {
                                if (isAdd) {
                                    addCheaperAdds++;
                                } else {
                                    addCheaperRemoves++;
                                }
                            } else if (condition.equals("tie")) {
                                if (isAdd) {
                                    tieAdds++;
                                } else {
                                    tieRemoves++;
                                }
                            }
                        }
                    }
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("No results yet.");
            return;
        } catch (IOException e) {
            System.out.println("ERROR - unable to read " + filePath);
            return;
        }

        if (movesCounted == 0) {
            System.out.println("No results yet.");
            return;
        }

        System.out.println();
        System.out.println("--- Results so far (all participants) ---");
        System.out.printf("%-18s %6s %8s%n", "", "adds", "removes");
        System.out.printf("%-18s %6d %8d%n", "human", humanAdds, humanRemoves);
        System.out.printf("%-18s %6d %8d%n", "llm", llmAdds, llmRemoves);
        System.out.println();
        System.out.printf("%-18s %6d %8d%n", "subtract-cheaper", subtractCheaperAdds, subtractCheaperRemoves);
        System.out.printf("%-18s %6d %8d%n", "add-cheaper", addCheaperAdds, addCheaperRemoves);
        System.out.printf("%-18s %6d %8d%n", "tie", tieAdds, tieRemoves);
    }
}


