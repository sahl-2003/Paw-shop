import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.util.ArrayList;

public class CashierSystem {
    protected ArrayList<String> petSupplies = new ArrayList<>();
    protected ArrayList<String> transactionHistory = new ArrayList<>();
    protected static final String PET_SUPPLIES_FILE = "pet_supplies.txt";
    private Category categoryManager;

    public CashierSystem() {
        petSupplies = TransactionHandler.loadPetSupplies(); // Load data from file when the system starts
        transactionHistory = TransactionHandler.loadTransactionHistory(); // Assign loaded data to transactionHistory
        categoryManager = new Category(); // Initialize category manager
        categoryManager.loadCategories(); // Load categories from file
    }


    public void display() {
        JFrame frame = new JFrame("Cashier Dashboard");
        frame.setSize(500, 500); // Adjusted frame size for a larger view
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Main panel with a gradient background
        JPanel mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                Color color1 = new Color(135, 206, 250); // Light Sky Blue
                Color color2 = new Color(70, 130, 180);  // Steel Blue
                GradientPaint gradient = new GradientPaint(0, 0, color1, 0, getHeight(), color2);
                g2d.setPaint(gradient);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        mainPanel.setLayout(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20)); // Padding around the edges

        // Welcome label at the top
        JLabel welcomeLabel = new JLabel("Welcome, Cashier!", SwingConstants.CENTER);
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 30));
        welcomeLabel.setForeground(Color.WHITE); // White text color
        welcomeLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 20, 10));
        mainPanel.add(welcomeLabel, BorderLayout.NORTH);

        // Buttons panel at the center with a card-style background
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new GridLayout(7, 1, 15, 15)); // 6 rows, 1 column with spacing between rows
        buttonPanel.setOpaque(false); // Transparent background

        // Create buttons with modern styling
        JButton btnViewSupplies = createStyledButton("View Pet Supplies");
        JButton btnAddSupply = createStyledButton("Add Pet Supply");
        JButton btnSearchSupply = createStyledButton("Search Pet Supply");
        JButton btnManageCategories = createStyledButton("Manage Categories");
        JButton btnProcessTransaction = createStyledButton("Process Transaction");
        JButton btnLogout = createStyledButton("Back to Login");

        // Add buttons to the panel
        buttonPanel.add(btnViewSupplies);
        buttonPanel.add(btnAddSupply);
        buttonPanel.add(btnSearchSupply);
        buttonPanel.add(btnManageCategories);
        buttonPanel.add(btnProcessTransaction);
        buttonPanel.add(btnLogout);

        mainPanel.add(buttonPanel, BorderLayout.CENTER);

        // Add the main panel to the frame
        frame.add(mainPanel);
        frame.setVisible(true);

        // Add action listeners for the buttons
        btnViewSupplies.addActionListener(e -> viewPetSupplies());
        btnAddSupply.addActionListener(e -> addPetSupply());
        btnSearchSupply.addActionListener(e -> searchPetSupply());
        btnManageCategories.addActionListener(e -> manageCategories());
        btnProcessTransaction.addActionListener(e -> TransactionHandler.processTransaction(petSupplies));
        btnLogout.addActionListener(e -> {
            frame.dispose();
            new LoginPage().display();
        });
    }

    // Helper method to create buttons with consistent styling
    private JButton createStyledButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 16));
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(34, 139, 34)); // Green color for buttons
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(200, 40)); // Adjust button size
        return button;
    }


    public void viewPetSupplies() {
        if (petSupplies.isEmpty()) {
            JOptionPane.showMessageDialog(null, "No pet supplies available.", "View Pet Supplies", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        JFrame frame = new JFrame("Pet Supplies");
        frame.setSize(700, 600);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setLocationRelativeTo(null);

        // Column headers for the table
        String[] columnNames = {"ID", "Name", "Category", "Price", "Stock"};

        // Populate the data for the table
        String[][] data = petSupplies.stream()
                .map(supply -> supply.split(" \\| "))
                .filter(details -> details.length == 5)
                .toArray(String[][]::new);

        // Create the table
        JTable table = new JTable(data, columnNames);
        table.setFont(new Font("Arial", Font.PLAIN, 14));
        table.setRowHeight(50);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
        table.getTableHeader().setBackground(new Color(220, 220, 220));
        table.setGridColor(Color.LIGHT_GRAY);

        // Add the table to a scroll pane
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Add the scroll pane to the frame
        frame.add(scrollPane, BorderLayout.CENTER);

        // Add a Back button at the bottom, centered
        JButton backButton = new JButton("Back");
        backButton.addActionListener(e -> frame.dispose());
        JPanel bottomPanel = new JPanel(new GridBagLayout());
        bottomPanel.add(backButton);
        frame.add(bottomPanel, BorderLayout.SOUTH);

        frame.setVisible(true);
    }

    public void addPetSupply() {
        // Create a panel to collect input
        JPanel inputPanel = new JPanel();
        inputPanel.setLayout(new GridLayout(0, 2, 10, 10)); // Two columns with spacing

        // Input fields
        JTextField idField = new JTextField();
        JTextField nameField = new JTextField();
        JComboBox<String> categoryDropdown = new JComboBox<>();
        JTextField priceField = new JTextField();
        JTextField stockField = new JTextField();

        // Populate the category dropdown
        Category categoryManager = new Category(); // Assuming Category class is already implemented
        ArrayList<String> categories = categoryManager.getCategories();
        categoryDropdown.addItem("Select Category");
        for (String category : categories) {
            categoryDropdown.addItem(category);
        }
        categoryDropdown.addItem("Add New Category"); // Option to add a new category

        // Add fields to the panel
        inputPanel.add(new JLabel("ID:"));
        inputPanel.add(idField);
        inputPanel.add(new JLabel("Name:"));
        inputPanel.add(nameField);
        inputPanel.add(new JLabel("Category:"));
        inputPanel.add(categoryDropdown);
        inputPanel.add(new JLabel("Price:"));
        inputPanel.add(priceField);
        inputPanel.add(new JLabel("Stock:"));
        inputPanel.add(stockField);

        // Show the input dialog
        int result = JOptionPane.showConfirmDialog(null, inputPanel, "Add Pet Supply", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        // If user clicks OK
        if (result == JOptionPane.OK_OPTION) {
            String id = idField.getText().trim();
            String name = nameField.getText().trim();
            String selectedCategory = (String) categoryDropdown.getSelectedItem();
            String price = priceField.getText().trim();
            String stock = stockField.getText().trim();

            // Handle adding a new category
            if ("Add New Category".equals(selectedCategory)) {
                String newCategory = JOptionPane.showInputDialog(null, "Enter new category name:", "Add Category", JOptionPane.PLAIN_MESSAGE);
                if (newCategory != null && !newCategory.trim().isEmpty()) {
                    if (categoryManager.addCategory(newCategory.trim())) {
                        selectedCategory = newCategory.trim(); // Use the new category
                        JOptionPane.showMessageDialog(null, "Category added successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        JOptionPane.showMessageDialog(null, "Failed to add category. It may already exist.", "Error", JOptionPane.ERROR_MESSAGE);
                        return; // Exit without adding
                    }
                } else {
                    JOptionPane.showMessageDialog(null, "Category name cannot be empty.", "Error", JOptionPane.ERROR_MESSAGE);
                    return; // Exit without adding
                }
            }

            // Validate that no fields are empty
            if (id.isEmpty() || name.isEmpty() || "Select Category".equals(selectedCategory) || price.isEmpty() || stock.isEmpty()) {
                JOptionPane.showMessageDialog(null, "Adding failed. All fields must be filled.", "Error", JOptionPane.ERROR_MESSAGE);
                return; // Exit without adding
            }

            boolean productExists = false;

            for (String supply : petSupplies) {
                String[] supplyDetails = supply.split(" \\| ");

                // Check if id, name, and category match
                if (supplyDetails[0].equals(id) && supplyDetails[1].equalsIgnoreCase(name) && supplyDetails[2].equalsIgnoreCase(selectedCategory)) {
                    productExists = true;

                    // Increase the stock
                    String oldStock = supplyDetails[4].replace("Stock: ", "").trim();
                    try {
                        int currentStock = Integer.parseInt(oldStock);
                        int addedStock = Integer.parseInt(stock);
                        int newStock = currentStock + addedStock;

                        // Update the stock in the petSupplies list
                        petSupplies.remove(supply);  // Remove old entry
                        petSupplies.add(supplyDetails[0] + " | " + supplyDetails[1] + " | " + supplyDetails[2] + " | " + supplyDetails[3] + " | Stock: " + newStock);

                        savePetSupplies(); // Save updated list to the file
                        JOptionPane.showMessageDialog(null, "Product with the same ID, Name, and Category already exists. Stock will be increased.", "Success", JOptionPane.INFORMATION_MESSAGE);
                    } catch (NumberFormatException e) {
                        JOptionPane.showMessageDialog(null, "Stock must be a valid integer.", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                    break;
                }
            }

            if (!productExists) {
                try {
                    float priceValue = Float.parseFloat(price);
                    int stockValue = Integer.parseInt(stock);

                    // Add a new pet supply if it doesn't exist
                    petSupplies.add(id + " | " + name + " | " + selectedCategory + " | Rs" + priceValue + " | Stock: " + stockValue);
                    savePetSupplies(); // Save updated list to the file
                    JOptionPane.showMessageDialog(null, "Pet supply added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                } catch (NumberFormatException e) {
                    JOptionPane.showMessageDialog(null, "Adding failed. Price must be a number, and stock must be an integer.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } else {
                JOptionPane.showMessageDialog(null, "Stock increased successfully.", "Product Found", JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }


    public void searchPetSupply() {
        // Create input dialog for the user to enter search criteria
        String searchCriteria = JOptionPane.showInputDialog(null,
                "Enter ID or Name of the pet supply to search:",
                "Search Pet Supply",
                JOptionPane.QUESTION_MESSAGE);

        // If user cancels or doesn't provide input
        if (searchCriteria == null || searchCriteria.trim().isEmpty()) {
            JOptionPane.showMessageDialog(null,
                    "Search canceled or no input provided.",
                    "Search Pet Supply",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        searchCriteria = searchCriteria.trim().toLowerCase(); // Normalize input for search
        ArrayList<String> searchResults = new ArrayList<>();

        // Iterate over petSupplies to find matches
        for (String supply : petSupplies) {
            String[] details = supply.split(" \\| ");
            if (details.length == 5 && (details[0].equalsIgnoreCase(searchCriteria) || details[1].toLowerCase().contains(searchCriteria))) {
                searchResults.add(supply);
            }
        }

        // Display results
        if (!searchResults.isEmpty()) {
            JFrame resultFrame = new JFrame("Search Results");
            resultFrame.setSize(700, 400);
            resultFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            resultFrame.setLocationRelativeTo(null);

            String[] columnNames = {"ID", "Name", "Category", "Price", "Stock"};
            String[][] resultData = searchResults.stream()
                    .map(result -> result.split(" \\| "))
                    .toArray(String[][]::new);

            JTable resultsTable = new JTable(resultData, columnNames);
            resultsTable.setFont(new Font("Arial", Font.PLAIN, 14));
            resultsTable.setRowHeight(30);
            resultsTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
            resultsTable.getTableHeader().setBackground(new Color(220, 220, 220));

            JScrollPane scrollPane = new JScrollPane(resultsTable);
            resultFrame.add(scrollPane, BorderLayout.CENTER);

            JButton closeButton = new JButton("Close");
            closeButton.addActionListener(e -> resultFrame.dispose());
            JPanel bottomPanel = new JPanel(new FlowLayout());
            bottomPanel.add(closeButton);
            resultFrame.add(bottomPanel, BorderLayout.SOUTH);

            resultFrame.setVisible(true);
        } else {
            JOptionPane.showMessageDialog(null,
                    "No matching pet supplies found.",
                    "Search Results",
                    JOptionPane.ERROR_MESSAGE);
        }
    }


    // Manage Categories
    public void manageCategories() {
        String[] options = {"Add Category", "View Categories", "Cancel"};
        int choice = JOptionPane.showOptionDialog(null, "Choose an action:", "Manage Categories",
                JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, options, options[0]);

        switch (choice) {
            case 0: // Add Category
                String newCategory = JOptionPane.showInputDialog("Enter the name of the new category:");
                if (newCategory != null && !newCategory.trim().isEmpty()) {
                    if (categoryManager.addCategory(newCategory.trim())) {
                        JOptionPane.showMessageDialog(null, "Category added successfully!");
                    } else {
                        JOptionPane.showMessageDialog(null, "Invalid or duplicate category.");
                    }
                }
                break;

            case 1: // View Categories
                ArrayList<String> categories = categoryManager.getCategories();
                if (categories.isEmpty()) {
                    JOptionPane.showMessageDialog(null, "No categories available.");
                } else {
                    JOptionPane.showMessageDialog(null, String.join("\n", categories));
                }
                break;

            default: // Cancel
                break;
        }
    }


    protected void savePetSupplies() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(PET_SUPPLIES_FILE))) {
            for (String supply : petSupplies) {
                writer.write(supply);
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving pet supplies: " + e.getMessage());
        }
    }
}