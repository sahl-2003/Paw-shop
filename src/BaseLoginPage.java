import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.util.HashMap;

public abstract class BaseLoginPage {

    protected HashMap<String, String> userAccounts;
    protected HashMap<String, String> roles;
    protected JTextField usernameField;
    protected JPasswordField passwordField;

    public BaseLoginPage() {
        userAccounts = new HashMap<>();
        roles = new HashMap<>();
    }

    // Abstract methods to be implemented in subclasses
    protected abstract void loadUserAccounts();
    protected abstract boolean authenticateUser(String username, String password);
    protected abstract void handleSuccessfulLogin(String username, JFrame frame);

    // Method to log active users (This will be overridden in the subclass to include the actual logging functionality)
    protected void logActiveUser(String username) {
        // Default implementation (no action, will be overridden in LoginPage)
    }

    public void display() {
        JFrame frame = new JFrame("Login Page");
        frame.setSize(500, 400);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Background with gradient effect
        JPanel backgroundPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                Color color1 = new Color(135, 206, 250); // Light sky blue
                Color color2 = new Color(70, 130, 180); // Steel blue
                GradientPaint gradient = new GradientPaint(0, 0, color1, 0, getHeight(), color2);
                g2d.setPaint(gradient);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        backgroundPanel.setLayout(new GridBagLayout()); // Use GridBagLayout for centering

        // Card-style panel for the login form with rounded corners
        JPanel cardPanel = new JPanel();
        cardPanel.setLayout(new BoxLayout(cardPanel, BoxLayout.Y_AXIS));
        cardPanel.setBackground(Color.WHITE);
        cardPanel.setBorder(BorderFactory.createLineBorder(new Color(0, 51, 102), 5)); // Border for card
        cardPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        cardPanel.setPreferredSize(new Dimension(400, 300)); // Set a fixed size for the card panel

        // Welcome label with modern font and color
        JLabel welcomeLabel = new JLabel("Welcome to The Paws Shop");
        welcomeLabel.setFont(new Font("Helvetica", Font.BOLD, 22));
        welcomeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        welcomeLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 20, 0));

        // Input fields panel with better spacing and a modern look
        JPanel inputPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        inputPanel.setOpaque(false); // Transparent background

        JLabel usernameLabel = new JLabel("Username:");
        usernameLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        JLabel passwordLabel = new JLabel("Password:");
        passwordLabel.setFont(new Font("Arial", Font.PLAIN, 14));

        usernameField = new JTextField();
        passwordField = new JPasswordField();

        // Adding components to the input panel
        inputPanel.add(usernameLabel);
        inputPanel.add(usernameField);
        inputPanel.add(passwordLabel);
        inputPanel.add(passwordField);

        // Buttons panel with modern button styling
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonPanel.setOpaque(false); // Transparent background

        JButton loginButton = new JButton("Login");
        JButton exitButton = new JButton("Exit");

        // Button styling
        loginButton.setFont(new Font("Arial", Font.BOLD, 14));
        loginButton.setBackground(new Color(34, 139, 34)); // Green
        loginButton.setForeground(Color.WHITE);
        loginButton.setFocusPainted(false);
        loginButton.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        loginButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        loginButton.setPreferredSize(new Dimension(120, 40));

        exitButton.setFont(new Font("Arial", Font.BOLD, 14));
        exitButton.setBackground(new Color(178, 34, 34)); // Firebrick red
        exitButton.setForeground(Color.WHITE);
        exitButton.setFocusPainted(false);
        exitButton.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        exitButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        exitButton.setPreferredSize(new Dimension(120, 40));

        buttonPanel.add(loginButton);
        buttonPanel.add(exitButton);

        // Add components to the card panel
        cardPanel.add(welcomeLabel);
        cardPanel.add(inputPanel);
        cardPanel.add(Box.createVerticalStrut(15)); // Add spacing
        cardPanel.add(buttonPanel);

        // Add card panel to the background panel
        backgroundPanel.add(cardPanel);

        // Add the background panel to the frame
        frame.add(backgroundPanel);
        frame.setVisible(true);

        // Action listener for login button
        loginButton.addActionListener(e -> {
            String username = usernameField.getText();
            String password = new String(passwordField.getPassword());

            if (authenticateUser(username, password)) {
                // Call the method to log the active user
                logActiveUser(username); // Log the active user in the LoginPage class
                handleSuccessfulLogin(username, frame);
            } else {
                JOptionPane.showMessageDialog(frame, "Invalid username or password.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        // Exit Button Action Listener with confirmation dialog
        exitButton.addActionListener(e -> {
            int confirmExit = JOptionPane.showConfirmDialog(frame, "Are you sure you want to exit?", "Exit", JOptionPane.YES_NO_OPTION);
            if (confirmExit == JOptionPane.YES_OPTION) {
                frame.dispose();
                System.exit(0); // Exit the application
            }
        });
    }
}
