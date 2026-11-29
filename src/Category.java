import java.util.ArrayList;

public class Category {
    private final String name;
    private final ArrayList<String> words = new ArrayList<>();

    public Category(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public int getSize() {
        return words.size();
    }

    public void addWord(String word) {
        words.add(word);
    }

    public boolean removeWord(String word) {
        return words.remove(word);
    }

    public boolean containsWord(String word) {
        return words.contains(word);
    }

    @Override
    public String toString() {
        return name + ": " + words;
    }
}
