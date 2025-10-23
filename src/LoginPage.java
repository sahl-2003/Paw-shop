import javax.swing.*;
import java.io.*;
import java.util.HashMap;

public class LoginPage extends BaseLoginPage {
    private static final String USER_ACCOUNTS_FILE = "user_accounts.txt";
    private static final String ACTIVE_USERS_FILE = "active_users.txt"; // File to log active users
    private final HashMap<String, String> userAccounts = new HashMap<>(); // Usernames and passwords
    private HashMap<String, String> roles = new HashMap<>(); // User roles (Manager, Cashier)

    public LoginPage() {
        super();
        loadUserAccounts(); // Load user accounts when the login page is initialized
    }

    @Override
    protected void loadUserAccounts() {
        try (BufferedReader reader = new BufferedReader(new FileReader(USER_ACCOUNTS_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                userAccounts.put(parts[0], parts[1]); // Username and password
                roles.put(parts[0], parts[2]); // Username and role (Manager, Cashier)
            }
            System.out.println("Roles loaded: " + roles); // Debugging
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Error loading user accounts from file.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    @Override
    protected boolean authenticateUser(String username, String password) {
        return userAccounts.containsKey(username) && userAccounts.get(username).equals(password);
    }

    @Override
    protected void handleSuccessfulLogin(String username, JFrame frame) {
        // Log the active user when they log in
        logActiveUser(username); // Call the logActiveUser method to log the username and login time

        String role = roles.get(username);
        if (role != null) {
            // Show success message with role-specific greeting
            JOptionPane.showMessageDialog(frame,
                    "Login Successful! Welcome, " + role + "!",
                    "Login Success",
                    JOptionPane.INFORMATION_MESSAGE);

            // Navigate to the appropriate dashboard
            if ("Manager".equals(role)) {
                new ManagerSystem().display(); // Open Manager Page
            } else if ("Cashier".equals(role)) {
                new CashierSystem().display(); // Open Cashier Page
            }
        } else {
            JOptionPane.showMessageDialog(frame, "Invalid role.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        frame.dispose(); // Close login page
    }
    // Method to log the active user to the active_users.txt file
    public void logActiveUser(String username) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(ACTIVE_USERS_FILE, true))) {
            String timestamp = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new java.util.Date());
            writer.write("User: " + username + " logged in at " + timestamp);
            writer.newLine();
        } catch (IOException e) {
            System.err.println("Error writing to active users file.");
        }
    }
}
