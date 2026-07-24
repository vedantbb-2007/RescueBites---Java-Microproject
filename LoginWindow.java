import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class LoginWindow extends JFrame {

    private JTextField userField, regNameField, regAddressField, regUserField;
    private JPasswordField passField, regPassField;
    private JComboBox<String> loginTypeBox, regTypeBox;
    private final Color PRIMARY_COLOR = new Color(46, 125, 50);

    public LoginWindow() {
        setTitle("RescueBites — Portal");
        setSize(450, 520);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 13));

        // Panels
        tabbedPane.addTab("Login", createLoginPanel());
        tabbedPane.addTab("Register", createRegisterPanel());

        add(tabbedPane);
    }

    private JPanel createLoginPanel() {
        JPanel panel = new JPanel(new GridLayout(4, 2, 10, 15));
        panel.setBorder(new EmptyBorder(30, 30, 30, 30));

        panel.add(new JLabel("Login As:"));
        loginTypeBox = new JComboBox<>(new String[]{"Restaurant", "NGO"});
        panel.add(loginTypeBox);

        panel.add(new JLabel("Username:"));
        userField = new JTextField();
        panel.add(userField);

        panel.add(new JLabel("Password:"));
        passField = new JPasswordField();
        panel.add(passField);

        JButton loginBtn = new JButton("Login");
        loginBtn.setBackground(PRIMARY_COLOR);
        loginBtn.setForeground(Color.WHITE);
        loginBtn.addActionListener(e -> handleLogin());

        panel.add(new JLabel(""));
        panel.add(loginBtn);

        return panel;
    }

    private JPanel createRegisterPanel() {
        JPanel panel = new JPanel(new GridLayout(6, 2, 10, 15));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        panel.add(new JLabel("Register As:"));
        regTypeBox = new JComboBox<>(new String[]{"Restaurant", "NGO"});
        panel.add(regTypeBox);

        panel.add(new JLabel("Name (Restaurant/NGO):"));
        regNameField = new JTextField();
        panel.add(regNameField);

        panel.add(new JLabel("Address:"));
        regAddressField = new JTextField();
        panel.add(regAddressField);

        panel.add(new JLabel("Username:"));
        regUserField = new JTextField();
        panel.add(regUserField);

        panel.add(new JLabel("Password:"));
        regPassField = new JPasswordField();
        panel.add(regPassField);

        JButton regBtn = new JButton("Register");
        regBtn.setBackground(PRIMARY_COLOR);
        regBtn.setForeground(Color.WHITE);
        regBtn.addActionListener(e -> handleRegister());

        panel.add(new JLabel(""));
        panel.add(regBtn);

        return panel;
    }

    private void handleLogin() {
        String username = userField.getText().trim();
        String password = new String(passField.getPassword()).trim();
        String userType = (String) loginTypeBox.getSelectedItem();

        int userId = -1;
        if ("Restaurant".equals(userType)) {
            userId = DatabaseHelper.loginRestaurant(username, password);
        } else {
            userId = DatabaseHelper.loginNGO(username, password);
        }

        if (userId != -1) {
            JOptionPane.showMessageDialog(this, "Login Successful!");
            dispose(); // Close login window
            
            // Open main dashboard with user ID and user type
            int finalUserId = userId;
            SwingUtilities.invokeLater(() -> new RescueBites(finalUserId, userType).setVisible(true));
        } else {
            JOptionPane.showMessageDialog(this, "Invalid credentials!", "Login Failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleRegister() {
        String name = regNameField.getText().trim();
        String address = regAddressField.getText().trim();
        String username = regUserField.getText().trim();
        String password = new String(regPassField.getPassword()).trim();
        String userType = (String) regTypeBox.getSelectedItem();

        if (name.isEmpty() || address.isEmpty() || username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields!", "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        boolean success = false;
        if ("Restaurant".equals(userType)) {
            success = DatabaseHelper.registerRestaurant(name, address, username, password);
        } else {
            success = DatabaseHelper.registerNGO(name, address, username, password);
        }

        if (success) {
            JOptionPane.showMessageDialog(this, "Registration Successful! Please log in.");
            regNameField.setText("");
            regAddressField.setText("");
            regUserField.setText("");
            regPassField.setText("");
        } else {
            JOptionPane.showMessageDialog(this, "Username already exists or database error.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginWindow().setVisible(true));
    }
}