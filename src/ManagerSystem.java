import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.util.ArrayList;
import java.util.HashMap;

public class ManagerSystem extends CashierSystem {
    private HashMap<String, String> userAccounts = new HashMap<>();
    private HashMap<String, String> roles = new HashMap<>();
    private static final String USER_ACCOUNTS_FILE = "user_accounts.txt";

    public ManagerSystem() {
        super(); // Load pet supplies
        loadUserAccounts();
    }

    @Override
    public void display() {
        JFrame frame = new JFrame("Manager Dashboard");
        frame.setSize(600, 600); // Adjusted size for better layout
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Main panel with gradient background
        JPanel mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                Color color1 = new Color(34, 139, 34); // Forest Green
                Color color2 = new Color(173, 255, 47); // Green Yellow
                GradientPaint gradient = new GradientPaint(0, 0, color1, 0, getHeight(), color2);
                g2d.setPaint(gradient);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        mainPanel.setLayout(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Welcome message at the top
        JLabel welcomeLabel = new JLabel("Welcome, Manager!", SwingConstants.CENTER);
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 30));
        welcomeLabel.setForeground(Color.WHITE);
        welcomeLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 20, 10));
        mainPanel.add(welcomeLabel, BorderLayout.NORTH);

        // Buttons panel at the center
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new GridLayout(10, 1, 15, 15)); // 9 rows, 1 column with spacing
        buttonPanel.setOpaque(false); // Transparent panel background

        // Create buttons with consistent styling
        JButton btnViewSupplies = createStyledButton("View Pet Supplies");
        JButton btnAddSupply = createStyledButton("Add Pet Supply");
        JButton btnSearchSupply = createStyledButton("Search Pet Supply");
        JButton btnUpdateSupply = createStyledButton("Update Pet Supply");
        JButton btnRemoveSupply = createStyledButton("Remove Pet Supply");
        JButton btnCreateUser = createStyledButton("Create New User");
        JButton btnManageCategories = createStyledButton("Manage Categories");
        JButton btnProcessTransaction = createStyledButton("Process Transaction");
        JButton btnSystemLog = createStyledButton("View System Log");
        JButton btnLogout = createStyledButton("Back to Login");

        // Add buttons to the panel
        buttonPanel.add(btnViewSupplies);
        buttonPanel.add(btnAddSupply);
        buttonPanel.add(btnSearchSupply);
        buttonPanel.add(btnUpdateSupply);
        buttonPanel.add(btnRemoveSupply);
        buttonPanel.add(btnCreateUser);
        buttonPanel.add(btnManageCategories);
        buttonPanel.add(btnProcessTransaction);
        buttonPanel.add(btnSystemLog);
        buttonPanel.add(btnLogout);

        mainPanel.add(buttonPanel, BorderLayout.CENTER);

        // Add the main panel to the frame
        frame.add(mainPanel);
        frame.setVisible(true);

        // Add action listeners for the buttons
        btnViewSupplies.addActionListener(e -> viewPetSupplies());
        btnAddSupply.addActionListener(e -> addPetSupply());
        btnSearchSupply.addActionListener(e -> searchPetSupply());
        btnUpdateSupply.addActionListener(e -> updatePetSupply());
        btnRemoveSupply.addActionListener(e -> removePetSupply());
        btnCreateUser.addActionListener(e -> createUserAccount());
        btnManageCategories.addActionListener(e -> manageCategories());
        btnProcessTransaction.addActionListener(e -> TransactionHandler.processTransaction(petSupplies));
        btnSystemLog.addActionListener(e -> SystemLog.displayLog());
        btnLogout.addActionListener(e -> {
            frame.dispose();
            new LoginPage().display();
        });
    }

    // Helper method to create buttons with a consistent style
    private JButton createStyledButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 18));
        button.setForeground(Color.BLACK);
        button.setBackground(new Color(240, 230, 140)); // Khaki
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(107, 142, 35), 2), // Olive Drab border
                BorderFactory.createEmptyBorder(10, 20, 10, 20) // Padding
        ));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }


    public void updatePetSupply() {
        if (petSupplies.isEmpty()) {
            JOptionPane.showMessageDialog(null, "No pet supplies available to update.", "Update Pet Supply", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        // Prompt for the ID or Name of the pet supply to update
        String supplyId = JOptionPane.showInputDialog(null, "Enter the ID of the pet supply to update (or leave blank to search by Name):", "Update Pet Supply", JOptionPane.QUESTION_MESSAGE);
        String supplyName = JOptionPane.showInputDialog(null, "Enter the Name of the pet supply to update :", "Update Pet Supply", JOptionPane.QUESTION_MESSAGE);

        if ((supplyId == null || supplyId.isEmpty()) && (supplyName == null || supplyName.isEmpty())) {
            JOptionPane.showMessageDialog(null, "You must enter either an ID or a Name to search for a pet supply.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        ArrayList<String> matchingSupplies = new ArrayList<>();

        // Search for supplies based on entered ID or Name
        for (String supply : petSupplies) {
            String[] supplyDetails = supply.split(" \\| ");
            if ((supplyId != null && !supplyId.isEmpty() && supplyDetails[0].equals(supplyId)) ||
                    (supplyName != null && !supplyName.isEmpty() && supplyDetails[1].equalsIgnoreCase(supplyName))) {
                matchingSupplies.add(supply);
            }
        }

        if (matchingSupplies.isEmpty()) {
            JOptionPane.showMessageDialog(null, "No pet supplies found with the given ID or Name.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // If multiple matching supplies are found, show them in a list for selection
        if (matchingSupplies.size() > 1) {
            String[] options = new String[matchingSupplies.size()];
            for (int i = 0; i < matchingSupplies.size(); i++) {
                options[i] = matchingSupplies.get(i);
            }

            String selectedSupply = (String) JOptionPane.showInputDialog(null, "Select the supply to update:", "Update Pet Supply", JOptionPane.QUESTION_MESSAGE, null, options, options[0]);

            if (selectedSupply == null) return; // Exit if no selection is made

            // Proceed with the update process for the selected supply
            updateSelectedPetSupply(selectedSupply);
        } else {
            // If only one matching supply is found, proceed directly with the update process
            updateSelectedPetSupply(matchingSupplies.get(0));
        }
    }

    private void updateSelectedPetSupply(String selectedSupply) {
        String[] supplyDetails = selectedSupply.split(" \\| ");
        String supplyId = supplyDetails[0];
        String supplyName = supplyDetails[1];
        String supplyCategory = supplyDetails[2];
        String supplyPrice = supplyDetails[3].replace("Rs", "").trim();
        String supplyStock = supplyDetails[4].replace("Stock: ", "").trim();

        // Create a panel for input
        JPanel inputPanel = new JPanel();
        inputPanel.setLayout(new GridLayout(0, 2, 10, 10)); // Two columns with spacing

        // Pre-fill fields with current values
        JTextField idField = new JTextField(supplyId);
        JTextField nameField = new JTextField(supplyName);
        JTextField categoryField = new JTextField(supplyCategory);
        JTextField priceField = new JTextField(supplyPrice);
        JTextField stockField = new JTextField(supplyStock);

        // Add fields to the panel
        inputPanel.add(new JLabel("ID:"));
        inputPanel.add(idField);
        inputPanel.add(new JLabel("Name:"));
        inputPanel.add(nameField);
        inputPanel.add(new JLabel("Category:"));
        inputPanel.add(categoryField);
        inputPanel.add(new JLabel("Price:"));
        inputPanel.add(priceField);
        inputPanel.add(new JLabel("Stock:"));
        inputPanel.add(stockField);

        // Show the input dialog
        int result = JOptionPane.showConfirmDialog(null, inputPanel, "Update Pet Supply", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            String newId = idField.getText().trim();
            String newName = nameField.getText().trim();
            String newCategory = categoryField.getText().trim();
            String newPrice = priceField.getText().trim();
            String newStock = stockField.getText().trim();

            // Validate that no fields are empty
            if (newId.isEmpty() || newName.isEmpty() || newCategory.isEmpty() || newPrice.isEmpty() || newStock.isEmpty()) {
                JOptionPane.showMessageDialog(null, "Update failed. All fields must be filled.", "Error", JOptionPane.ERROR_MESSAGE);
                return; // Exit without updating
            }

            // Validate numeric values for price and stock
            try {
                float priceValue = Float.parseFloat(newPrice);
                int stockValue = Integer.parseInt(newStock);

                // Update the pet supply
                petSupplies.set(petSupplies.indexOf(selectedSupply), newId + " | " + newName + " | " + newCategory + " | Rs" + priceValue + " | Stock: " + stockValue);
                savePetSupplies(); // Save updated list to the file
                JOptionPane.showMessageDialog(null, "Pet supply updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(null, "Update failed. Price must be a number, and stock must be an integer.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public void removePetSupply() {
        if (petSupplies.isEmpty()) {
            JOptionPane.showMessageDialog(null, "No pet supplies available to remove.", "Remove Pet Supply", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        // Prompt for the ID or Name of the pet supply to remove
        String supplyId = JOptionPane.showInputDialog(null, "Enter the ID of the pet supply to remove (or leave blank to search by Name):", "Remove Pet Supply", JOptionPane.QUESTION_MESSAGE);
        String supplyName = JOptionPane.showInputDialog(null, "Enter the Name of the pet supply to remove :", "Remove Pet Supply", JOptionPane.QUESTION_MESSAGE);

        if ((supplyId == null || supplyId.isEmpty()) && (supplyName == null || supplyName.isEmpty())) {
            JOptionPane.showMessageDialog(null, "You must enter either an ID or a Name to search for a pet supply.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        ArrayList<String> matchingSupplies = new ArrayList<>();

        // Search for supplies based on entered ID or Name
        for (String supply : petSupplies) {
            String[] supplyDetails = supply.split(" \\| ");
            if ((supplyId != null && !supplyId.isEmpty() && supplyDetails[0].equals(supplyId)) ||
                    (supplyName != null && !supplyName.isEmpty() && supplyDetails[1].equalsIgnoreCase(supplyName))) {
                matchingSupplies.add(supply);
            }
        }

        if (matchingSupplies.isEmpty()) {
            JOptionPane.showMessageDialog(null, "No pet supplies found with the given ID or Name.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // If multiple matching supplies are found, show them in a list for selection
        if (matchingSupplies.size() > 1) {
            String[] options = new String[matchingSupplies.size()];
            for (int i = 0; i < matchingSupplies.size(); i++) {
                options[i] = matchingSupplies.get(i);
            }

            String selectedSupply = (String) JOptionPane.showInputDialog(null, "Select the supply to remove:", "Remove Pet Supply", JOptionPane.QUESTION_MESSAGE, null, options, options[0]);

            if (selectedSupply == null) return; // Exit if no selection is made

            // Proceed with the removal of the selected supply
            removeSelectedPetSupply(selectedSupply);
        } else {
            // If only one matching supply is found, proceed directly with the removal process
            removeSelectedPetSupply(matchingSupplies.get(0));
        }
    }

    private void removeSelectedPetSupply(String selectedSupply) {
        // Confirm removal
        int confirmation = JOptionPane.showConfirmDialog(null, "Are you sure you want to remove the selected pet supply?", "Confirm Removal", JOptionPane.YES_NO_OPTION);
        if (confirmation == JOptionPane.YES_OPTION) {
            // Remove the selected supply from the list
            petSupplies.remove(selectedSupply);
            savePetSupplies(); // Save updated list to the file
            JOptionPane.showMessageDialog(null, "Pet supply removed successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    public void createUserAccount() {
        JTextField usernameField = new JTextField();
        JPasswordField passwordField = new JPasswordField();
        JComboBox<String> roleField = new JComboBox<>(new String[]{"Cashier", "Manager"});

        Object[] message = {
                "Username:", usernameField,
                "Password:", passwordField,
                "Role:", roleField
        };

        int option = JOptionPane.showConfirmDialog(null, message, "Create New User", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            String username = usernameField.getText();
            String password = new String(passwordField.getPassword());
            String role = (String) roleField.getSelectedItem();

            // Check if any field is empty
            if (username.isEmpty() || password.isEmpty() || role == null || role.isEmpty()) {
                JOptionPane.showMessageDialog(null, "Please fill in all fields!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Check if username already exists
            if (userAccounts.containsKey(username)) {
                JOptionPane.showMessageDialog(null, "Username already exists!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Create user account
            userAccounts.put(username, password);
            roles.put(username, role);
            saveUserAccounts();

            // Show success message
            JOptionPane.showMessageDialog(null, "New user account created successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void saveUserAccounts() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(USER_ACCOUNTS_FILE))) {
            for (String username : userAccounts.keySet()) {
                writer.write(username + "," + userAccounts.get(username) + "," + roles.get(username));
                writer.newLine();
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Error saving user accounts to file.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadUserAccounts() {
        try (BufferedReader reader = new BufferedReader(new FileReader(USER_ACCOUNTS_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                userAccounts.put(parts[0], parts[1]);
                roles.put(parts[0], parts[2]);
            }
        } catch (FileNotFoundException e) {
            // File not found: this is okay if it's the first time running the program.
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Error loading user accounts from file.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
