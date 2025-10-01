import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import javax.swing.border.EmptyBorder;

public class LoginApp extends JFrame {
    // Constants
    private static final int MAX_ATTEMPTS = 3;
    
    // Database manager
    private final DatabaseManager dbManager;

    // GUI Components
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JLabel messageLabel;
    private JButton loginButton;
    private int attemptCount = 0;

    public LoginApp() {
        // Initialize database manager
        dbManager = new DatabaseManager();
        
        // Set up the frame
        setTitle("Login System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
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

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        loginButton = new JButton("Login");
        JButton registerButton = new JButton("Register");
        buttonPanel.add(loginButton);
        buttonPanel.add(registerButton);

        // Add button panel
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;
        formPanel.add(buttonPanel, gbc);

        // Add register button action
        registerButton.addActionListener(e -> {
            RegisterForm registerForm = new RegisterForm(dbManager);
            registerForm.setVisible(true);
        });

        // Message label
        messageLabel = new JLabel(" ", SwingConstants.CENTER);
        messageLabel.setForeground(Color.RED);

        // Add components to main panel
        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(messageLabel, BorderLayout.SOUTH);

        // Add main panel to frame
        add(mainPanel);

        // Add action listeners
        loginButton.addActionListener(e -> attemptLogin());
        
        // Allow login on Enter key
        Action loginAction = new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                attemptLogin();
            }
        };
        
        passwordField.addActionListener(loginAction);
        usernameField.addActionListener(loginAction);

        // Set up window
        pack();
        setLocationRelativeTo(null); // Center on screen
    }

    private void attemptLogin() {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());
        
        if (attemptCount >= MAX_ATTEMPTS) {
            messageLabel.setText("Maximum attempts reached. System locked.");
            loginButton.setEnabled(false);
            return;
        }

        if (dbManager.validateLogin(username, password)) {
            messageLabel.setForeground(Color.GREEN);
            messageLabel.setText("Login successful! Welcome, " + username);
            loginButton.setEnabled(false);
            // You could add code here to open your main application window
        } else {
            attemptCount++;
            messageLabel.setForeground(Color.RED);
            messageLabel.setText("Invalid credentials. Attempts remaining: " + (MAX_ATTEMPTS - attemptCount));
            passwordField.setText("");
            
            if (attemptCount >= MAX_ATTEMPTS) {
                loginButton.setEnabled(false);
                messageLabel.setText("Maximum attempts reached. System locked.");
            }
        }
    }

    public static void main(String[] args) {
        // Ensure GUI is created on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            try {
                // Set system look and feel
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            
            LoginApp app = new LoginApp();
            app.setVisible(true);
        });
    }
}