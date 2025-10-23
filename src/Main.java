import javax.swing.*;
import java.awt.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            // Create the frame
            JFrame welcomeFrame = new JFrame("Welcome");
            welcomeFrame.setSize(600, 400);
            welcomeFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            welcomeFrame.setResizable(false);

            // Background panel with image
            JPanel backgroundPanel = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    // Load background image
                    ImageIcon icon = new ImageIcon("background.jpg"); // Use an image file (place in project root or set the correct path)
                    Image image = icon.getImage();
                    g.drawImage(image, 0, 0, getWidth(), getHeight(), this);
                }
            };
            backgroundPanel.setLayout(new BorderLayout());

            // Transparent container for welcome content
            JPanel contentPanel = new JPanel();
            contentPanel.setOpaque(false);
            contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));

            // Welcome label
            JLabel welcomeLabel = new JLabel("<html><h1 style='text-align:center;'>Welcome to<br>The Paws Shop System</h1></html>", JLabel.CENTER);
            welcomeLabel.setFont(new Font("Serif", Font.BOLD, 28));
            welcomeLabel.setForeground(Color.WHITE);
            welcomeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

            // Decorative horizontal line
            JSeparator separator = new JSeparator();
            separator.setMaximumSize(new Dimension(400, 2));
            separator.setBackground(Color.WHITE);
            separator.setForeground(Color.WHITE);

            // Proceed button
            JButton proceedButton = new JButton("Proceed to Login");
            proceedButton.setFont(new Font("Arial", Font.BOLD, 16));
            proceedButton.setBackground(new Color(70, 130, 180)); // Steel blue
            proceedButton.setForeground(Color.WHITE);
            proceedButton.setFocusPainted(false);
            proceedButton.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
            proceedButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            proceedButton.setAlignmentX(Component.CENTER_ALIGNMENT);

            // Add action listener to the button
            proceedButton.addActionListener(e -> {
                welcomeFrame.dispose();
                new LoginPage().display();
            });

            // Add components to content panel
            contentPanel.add(Box.createVerticalGlue()); // Add space above content
            contentPanel.add(welcomeLabel);
            contentPanel.add(Box.createVerticalStrut(10)); // Space below label
            contentPanel.add(separator);
            contentPanel.add(Box.createVerticalStrut(20)); // Space above button
            contentPanel.add(proceedButton);
            contentPanel.add(Box.createVerticalGlue()); // Add space below content

            // Add content panel to the center of the background panel
            backgroundPanel.add(contentPanel, BorderLayout.CENTER);

            // Add background panel to the frame
            welcomeFrame.add(backgroundPanel);
            welcomeFrame.setVisible(true);
        });
    }
}
