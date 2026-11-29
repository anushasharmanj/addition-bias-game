import java.util.ArrayList;

public class Puzzle {
    private final int id;
    private String condition;
    private final ArrayList<Category> categories = new ArrayList<>();

    public Puzzle(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public String getCondition() {
        return condition;
    }

    public void setCondition(String condition) {
        this.condition = condition;
    }

    public Category findCategory(String categoryName) {
        for (Category c : categories) {
            if (c.getName().equals(categoryName)) {
                return c;
            }
        }
        return null;
    }

    //removes word if it is in puzzle. returns associated category (for csv data logging purposes)
    public String removeWord(String word) {
        for (Category c : categories) {
            if (c.containsWord((word))) {
                c.removeWord(word);
                return c.getName();
            }
        }
        return null;
    }

    //adds word to existing Category, or creates new Category (initial puzzle loading purposes)
    public void addWord(String word, String categoryName) {
        Category c = findCategory(categoryName);
        if (c != null) {
            c.addWord(word);
        } else {
            Category newCategory = new Category(categoryName);
            newCategory.addWord(word);
            categories.add(newCategory);
        }
    }

    //Returns true if category is added and returns false for duplicates. Used primarily for testing.
    public boolean addCategory(Category category) {
        if (findCategory(category.getName()) == null) {
            categories.add(category);
            return true;
        }
        return false;
    }


    //Returns true if category sizes are equal and not empty.
    public boolean isBalanced() {
        if (categories.isEmpty()) {
            return false;
        }
        Category first = categories.get(0);
        if (first.getSize() == 0) {
            return false;
        }
        for (Category c : categories) {
            if (first.getSize() != c.getSize()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public String toString() {
        String allCategories = "";
        for (Category c : categories) {
            allCategories = allCategories + "\n" + c;
        }
        return "Puzzle " + id + allCategories;
    }
}
