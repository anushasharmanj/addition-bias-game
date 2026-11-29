import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;

public class WordBank {
    private final ArrayList<Category> wordBankCategories = new ArrayList<>();
    private boolean success;

    public WordBank(String fileName){
        try (BufferedReader br = new BufferedReader(new FileReader(fileName))) {
            String line = "";
            while ((line = br.readLine()) != null) {
                if (line.startsWith("CATEGORIES ")) {
                    String categories = line.substring("CATEGORIES ".length());
                    String[] categoryArr = categories.split("-");
                    for (String c : categoryArr) {
                        wordBankCategories.add(new Category(c));
                    }
                } else if (wordBankCategories.size() > 0) {
                    String[] currentWord = line.split(":");
                    if (currentWord.length == 2) {
                        for (int i = 0; i < wordBankCategories.size(); i++) {
                            if(currentWord[1].equals(wordBankCategories.get(i).getName())){
                                wordBankCategories.get(i).addWord(currentWord[0]);
                            }
                        }
                    } else {
                        System.out.println("WARNING - " + fileName + " is incorrectly formatted - " + line);
                    }
                    success = true;
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println(fileName + " does not exist");
            success = false;
        } catch (IOException e) {
            System.out.println("Error reading file.");
            success = false;
        }
    }

    public String getCategory(String word) {
        for (int i = 0; i < wordBankCategories.size(); i++){
            if (wordBankCategories.get(i).containsWord(word.toLowerCase())){
                return wordBankCategories.get(i).getName();
            }
        }
        return null;
    }

    public boolean isLoaded(){
        return success;
    }
}
