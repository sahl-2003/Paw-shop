import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.util.ArrayList;

public class TransactionHandler {

    public static void processTransaction(ArrayList<String> petSupplies) {
        JFrame transactionFrame = new JFrame("Process Transaction");
        transactionFrame.setSize(600, 500);
        transactionFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        transactionFrame.setLayout(new BorderLayout());

        // Data Structures
        ArrayList<String> cart = loadCartData(); // Load cart data from a file
        ArrayList<String> transactionHistory = loadTransactionHistory(); // Load transaction history

        // Panels
        JPanel topPanel = new JPanel(new GridLayout(1, 2));
        JPanel centerPanel = new JPanel(new BorderLayout());
        JPanel bottomPanel = new JPanel(new GridLayout(1, 3));
        JPanel backPanel = new JPanel();  // Panel for the back button

        // Labels and Fields
        JLabel lblSearch = new JLabel("Search Supply:");
        JTextField txtSearch = new JTextField();
        JButton btnViewCart = new JButton("View Cart");
        JButton btnTransactionHistory = new JButton("Transaction History");
        JButton btnCompleteTransaction = new JButton("Complete Transaction");
        JButton btnBack = new JButton("Back");

        // Table for displaying supplies
        String[] columnNames = {"ID", "Name", "Category", "Price", "Stock"};
        DefaultTableModel model = new DefaultTableModel(columnNames, 0);
        JTable table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);

        // Populate Table with Pet Supplies
        for (String supply : petSupplies) {
            String[] parts = supply.split(" \\| ");
            model.addRow(new Object[]{parts[0], parts[1], parts[2], parts[3], parts[4].replace("Stock: ", "").trim()});
        }

        // Add Components to Panels
        topPanel.add(lblSearch);
        topPanel.add(txtSearch);
        centerPanel.add(scrollPane, BorderLayout.CENTER);
        bottomPanel.add(btnViewCart);
        bottomPanel.add(btnTransactionHistory);
        bottomPanel.add(btnCompleteTransaction);
        backPanel.add(btnBack);  // Adding back button to the back panel

        transactionFrame.add(topPanel, BorderLayout.NORTH);
        transactionFrame.add(centerPanel, BorderLayout.CENTER);
        transactionFrame.add(bottomPanel, BorderLayout.SOUTH);
        transactionFrame.add(backPanel, BorderLayout.WEST); // Positioning back button on the left side

        transactionFrame.setVisible(true);

// Add Live Search Functionality
        txtSearch.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            private void filterTable() {
                String searchTerm = txtSearch.getText().trim().toLowerCase();
                model.setRowCount(0); // Clear existing rows

                for (String supply : petSupplies) {
                    String[] parts = supply.split(" \\| ");
                    String id = parts[0].trim().toLowerCase();
                    String name = parts[1].trim().toLowerCase();

                    // Check if the search term matches the beginning of ID or Name
                    if (id.startsWith(searchTerm) || name.startsWith(searchTerm)) {
                        model.addRow(new Object[]{
                                parts[0].trim(),
                                parts[1].trim(),
                                parts[2].trim(),
                                parts[3].trim(),
                                parts[4].replace("Stock: ", "").trim()
                        });
                    }
                }
            }

            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                filterTable();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                filterTable();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                filterTable();
            }
        });

        btnCompleteTransaction.addActionListener(e -> {
            if (cart.isEmpty()) {
                JOptionPane.showMessageDialog(null, "Cart is empty. Add items before completing the transaction.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            float total = 0;
            for (String item : cart) {
                String[] parts = item.split(" \\| ");
                float price = Float.parseFloat(parts[2].replace("Rs", "").trim());
                int qty = Integer.parseInt(parts[3].replace("Quantity: ", "").trim());
                total += price * qty;

                // Update stock
                for (int i = 0; i < petSupplies.size(); i++) {
                    String[] supplyParts = petSupplies.get(i).split(" \\| ");
                    if (supplyParts[0].equals(parts[0])&&
                            supplyParts[1].equals(parts[1])) {
                        int currentStock = Integer.parseInt(supplyParts[4].replace("Stock: ", "").trim());
                        petSupplies.set(i, supplyParts[0] + " | " + supplyParts[1] + " | " + supplyParts[2] + " | " + supplyParts[3] + " | Stock: " + (currentStock - qty));
                        break;
                    }
                }
            }

            // Add to Transaction History
            String transactionDetails = "Transaction: Total Rs" + total + " | Items: " + cart.size();
            transactionHistory.add(transactionDetails);
            saveTransactionHistory(transactionHistory);  // Save transaction history to a file


            // Clear cart and save updated supplies
            cart.clear();
            savePetSupplies(petSupplies);  // Call save method to persist updated data
            saveCartData(cart);  // Clear cart data from the file
            JOptionPane.showMessageDialog(null, "Transaction complete! Total: Rs" + total, "Success", JOptionPane.INFORMATION_MESSAGE);
        });

        btnViewCart.addActionListener(e -> {
            JFrame cartFrame = new JFrame("Cart");
            cartFrame.setSize(400, 300);
            cartFrame.setLayout(new BorderLayout());

            DefaultTableModel cartModel = new DefaultTableModel(new String[]{"ID", "Name", "Price", "Quantity"}, 0);
            JTable cartTable = new JTable(cartModel);
            JScrollPane cartScrollPane = new JScrollPane(cartTable);

            for (String item : cart) {
                String[] parts = item.split(" \\| ");
                cartModel.addRow(new Object[]{parts[0], parts[1], parts[2], parts[3].replace("Quantity: ", "").trim()});
            }

            // Button to close the cart window
            JButton btnCloseCart = new JButton("Close");
            btnCloseCart.addActionListener(ev -> cartFrame.dispose());

            // Button to delete a selected item from the cart
            JButton btnDeleteItem = new JButton("Delete Item");
            btnDeleteItem.addActionListener(ev -> {
                int selectedRow = cartTable.getSelectedRow();
                if (selectedRow != -1) { // Check if an item is selected
                    int confirmDelete = JOptionPane.showConfirmDialog(cartFrame, "Are you sure you want to delete this item from the cart?",
                            "Confirm Deletion", JOptionPane.YES_NO_OPTION);
                    if (confirmDelete == JOptionPane.YES_OPTION) {
                        // Remove the item from the cart and update the table
                        cartModel.removeRow(selectedRow);

                        // Remove the item from the cart ArrayList as well
                        cart.remove(selectedRow);

                        saveCartData(cart); // Save updated cart data to a file
                        JOptionPane.showMessageDialog(cartFrame, "Item deleted from cart.", "Success", JOptionPane.INFORMATION_MESSAGE);
                    }
                } else {
                    JOptionPane.showMessageDialog(cartFrame, "Please select an item to delete.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            });

            // Renamed bottomPanel to cartBottomPanel to avoid conflict
            JPanel cartBottomPanel = new JPanel(new FlowLayout());
            cartBottomPanel.add(btnDeleteItem);
            cartBottomPanel.add(btnCloseCart);

            cartFrame.add(cartScrollPane, BorderLayout.CENTER);
            cartFrame.add(cartBottomPanel, BorderLayout.SOUTH);

            cartFrame.setVisible(true);
        });



        btnTransactionHistory.addActionListener(e -> {
            JFrame historyFrame = new JFrame("Transaction History");
            historyFrame.setSize(400, 300);
            historyFrame.setLayout(new BorderLayout());

            DefaultListModel<String> historyModel = new DefaultListModel<>();
            JList<String> historyList = new JList<>(historyModel);
            for (String record : transactionHistory) {
                historyModel.addElement(record);
            }

            JButton btnCloseHistory = new JButton("Close");
            btnCloseHistory.addActionListener(ev -> historyFrame.dispose());

            historyFrame.add(new JScrollPane(historyList), BorderLayout.CENTER);
            historyFrame.add(btnCloseHistory, BorderLayout.SOUTH);
            historyFrame.setVisible(true);
        });


        // Adding back button functionality to close the transaction frame and return to the previous screen
        btnBack.addActionListener(e -> {
            transactionFrame.dispose();
            // You can also add logic here to return to the main page or previous screen if needed
        });

        // Mouse Listener for selecting a product in the table and adding it to cart
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int row = table.getSelectedRow();
                if (row != -1) {
                    String id = table.getValueAt(row, 0).toString();
                    String name = table.getValueAt(row, 1).toString();
                    String price = table.getValueAt(row, 3).toString();
                    String stockStr = table.getValueAt(row, 4).toString();

                    int availableStock = Integer.parseInt(stockStr);

                    // Prompt the user to enter the quantity
                    String quantityStr = JOptionPane.showInputDialog(null,
                            "Enter quantity to add for " + name + " (Available Stock: " + availableStock + "):",
                            "Add to Cart", JOptionPane.QUESTION_MESSAGE);

                    if (quantityStr != null && !quantityStr.isEmpty()) {
                        try {
                            int quantity = Integer.parseInt(quantityStr);

                            if (quantity > 0 && quantity <= availableStock) {
                                // Add the item to the cart with the specified quantity
                                cart.add(id + " | " + name + " | " + price + " | Quantity: " + quantity);
                                saveCartData(cart); // Save cart data to file

                                JOptionPane.showMessageDialog(null,
                                        quantity + " unit(s) of " + name + " added to cart.",
                                        "Added to Cart", JOptionPane.INFORMATION_MESSAGE);
                            } else {
                                // Quantity exceeds available stock or is invalid
                                JOptionPane.showMessageDialog(null,
                                        "Invalid quantity. Enter a number between 1 and " + availableStock + ".",
                                        "Error", JOptionPane.ERROR_MESSAGE);
                            }
                        } catch (NumberFormatException ex) {
                            // Input was not a valid number
                            JOptionPane.showMessageDialog(null,
                                    "Please enter a valid numeric quantity.",
                                    "Error", JOptionPane.ERROR_MESSAGE);
                        }
                    }
                }
            }
        });

    }


    // Method to load cart data from a text file
    public static ArrayList<String> loadCartData() {
        ArrayList<String> cart = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader("cart.txt"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                cart.add(line);
            }
        } catch (IOException e) {
            // If file doesn't exist or can't be read, return an empty cart
        }
        return cart;
    }


    public static ArrayList<String> loadPetSupplies() {
        ArrayList<String> petSupplies = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader("pet_supplies.txt"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                petSupplies.add(line.trim());
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Error loading pet supplies. Starting with an empty list.", "Error", JOptionPane.ERROR_MESSAGE);
        }
        return petSupplies;
    }

    // Method to save cart data to a text file
    public static void saveCartData(ArrayList<String> cart) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("cart.txt"))) {
            for (String item : cart) {
                writer.write(item);
                writer.newLine();
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Error saving cart data.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Method to load transaction history from a text file
    public static ArrayList<String> loadTransactionHistory() {
        ArrayList<String> history = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader("transactionHistory.txt"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                history.add(line);
            }
        } catch (IOException e) {
            // If file doesn't exist or can't be read, return an empty history
        }
        return history;
    }


    // Method to save transaction history to a text file
    public static void saveTransactionHistory(ArrayList<String> history) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("transactionHistory.txt"))) {
            for (String record : history) {
                writer.write(record);
                writer.newLine();
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Error saving transaction history.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Method to save updated pet supplies to a text file
    public static void savePetSupplies(ArrayList<String> petSupplies) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("pet_supplies.txt"))) {
            for (String supply : petSupplies) {
                writer.write(supply);
                writer.newLine();
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Error saving pet supplies.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

}