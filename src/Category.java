import java.io.*;
import java.util.ArrayList;

public class Category {
    private static ArrayList<String> categories;
    private static final String CATEGORY_FILE = "categories.txt";

    // Constructor

    public Category() {
        categories = new ArrayList<>();
        loadCategories();
    }

    // Add a new category
    public boolean addCategory(String categoryName) {
        if (categoryName == null || categoryName.trim().isEmpty()) {
            return false;
        }
        categoryName = categoryName.trim();
        if (categories.contains(categoryName)) {
            return false; // Duplicate category
        }
        categories.add(categoryName);
        saveCategories();
        return true;
    }

    // Get all categories
    public ArrayList<String> getCategories() {
        return new ArrayList<>(categories);
    }

    // Static method to load categories
    public static void loadCategories() {
        try (BufferedReader reader = new BufferedReader(new FileReader(CATEGORY_FILE))) {
            categories.clear(); // Clear existing data to avoid duplicates
            String line;
            while ((line = reader.readLine()) != null) {
                categories.add(line.trim());
            }
        } catch (IOException e) {
            System.err.println("Error loading categories. Starting with an empty list.");
        }
    }


    private void saveCategories() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(CATEGORY_FILE))) {
            for (String category : categories) {
                writer.write(category);
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error saving categories.");
        }
    }
}
