import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class SystemLog {
    private static final String ACTIVE_USERS_FILE = "active_users.txt"; // New file for active users


    // Method to log active users when they log in
    public static void logActiveUser(String username) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(ACTIVE_USERS_FILE, true))) {
            String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
            writer.write("User: " + username + " logged in at " + timestamp);
            writer.newLine();
        } catch (IOException e) {
            System.err.println("Error writing to active users file.");
        }
    }

    // Method to display the system log on a GUI panel (viewing who is logged in)
    public static void displayLog() {
        JFrame logFrame = new JFrame("System Log");
        logFrame.setSize(600, 400);
        logFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // Use a BorderLayout for the panel
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout()); // Use BorderLayout to position the button at the bottom

        // Create a scroll pane to display the log entries
        JScrollPane scrollPane = new JScrollPane();
        JPanel logPanel = new JPanel();
        logPanel.setLayout(new BoxLayout(logPanel, BoxLayout.Y_AXIS));

        // Reading the active users file and displaying the active users in the panel
        try (BufferedReader reader = new BufferedReader(new FileReader(ACTIVE_USERS_FILE))) {
            String line;
            boolean logExists = false;

            while ((line = reader.readLine()) != null) {
                logExists = true;
                JLabel logLabel = new JLabel(line);
                logPanel.add(logLabel);
            }

            // If no users are logged in
            if (!logExists) {
                logPanel.add(new JLabel("No users currently logged in."));
            }

        } catch (FileNotFoundException e) {
            // Handle case where active users file does not exist
            logPanel.add(new JLabel("Active users file not found. No users logged in."));
        } catch (IOException e) {
            // Handle other IOExceptions
            System.err.println("Error reading active users file.");
            logPanel.add(new JLabel("Error reading active users file."));
        }

        // Add the logPanel to a scroll pane
        scrollPane.setViewportView(logPanel);

        // Add the scrollPane to the panel
        panel.add(scrollPane, BorderLayout.CENTER); // Add scrollable log content in the center

        // Create a "Back" button without color and at the bottom
        JButton backButton = new JButton("Back");
        backButton.setFont(new Font("Arial", Font.BOLD, 14));
        backButton.setFocusPainted(false); // Remove the focus painting for the button
        backButton.addActionListener(e -> logFrame.dispose()); // Close the log window when clicked

        // Add the back button to the bottom of the frame using BorderLayout.SOUTH
        panel.add(backButton, BorderLayout.SOUTH);

        logFrame.add(panel); // Add the panel to the frame

        logFrame.setVisible(true); // Make the frame visible
    }
}
