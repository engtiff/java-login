import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import javax.swing.border.EmptyBorder;

public class RegisterForm extends JFrame {
    private final DatabaseManager dbManager;
    private final JTextField usernameField;
    private final JPasswordField passwordField;
    private final JPasswordField confirmPasswordField;
    private final JLabel messageLabel;

    public RegisterForm(DatabaseManager dbManager) {
        this.dbManager = dbManager;

        // Set up the frame
        setTitle("Register New User");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(false);

        // Create main panel with padding
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout());
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        // Create form panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        // Username components
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("Username:"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 0;
        usernameField = new JTextField(15);
        formPanel.add(usernameField, gbc);

        // Password components
        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(new JLabel("Password:"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 1;
        passwordField = new JPasswordField(15);
        formPanel.add(passwordField, gbc);

        // Confirm Password components
        gbc.gridx = 0;
        gbc.gridy = 2;
        formPanel.add(new JLabel("Confirm Password:"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 2;
        confirmPasswordField = new JPasswordField(15);
        formPanel.add(confirmPasswordField, gbc);

        // Register button
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;
        JButton registerButton = new JButton("Register");
        formPanel.add(registerButton, gbc);

        // Message label
        messageLabel = new JLabel(" ", SwingConstants.CENTER);
        messageLabel.setForeground(Color.RED);

        // Add components to main panel
        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(messageLabel, BorderLayout.SOUTH);

        // Add main panel to frame
        add(mainPanel);

        // Add action listener for register button
        registerButton.addActionListener(e -> attemptRegistration());

        // Set up window
        pack();
        setLocationRelativeTo(null); // Center on screen
    }

    private void attemptRegistration() {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());

        // Validate input
        if (username.trim().isEmpty()) {
            messageLabel.setText("Username cannot be empty");
            return;
        }

        if (password.length() < 6) {
            messageLabel.setText("Password must be at least 6 characters long");
            return;
        }

        if (!password.equals(confirmPassword)) {
            messageLabel.setText("Passwords do not match");
            return;
        }

        // Check if username already exists
        if (dbManager.userExists(username)) {
            messageLabel.setText("Username already exists");
            return;
        }

        // Attempt to create user
        if (dbManager.createUser(username, password)) {
            messageLabel.setForeground(Color.GREEN);
            messageLabel.setText("Registration successful! You can now login.");
            
            // Disable the registration form
            usernameField.setEnabled(false);
            passwordField.setEnabled(false);
            confirmPasswordField.setEnabled(false);
            
            // Close the registration form after 2 seconds
            Timer timer = new Timer(2000, e -> dispose());
            timer.setRepeats(false);
            timer.start();
        } else {
            messageLabel.setText("Registration failed. Please try again.");
        }
    }
}