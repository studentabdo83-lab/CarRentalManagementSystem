package gui;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import model.User;
import service.AuthService;

/** Login screen. Owner: Member 1. */
public class LoginFrame extends JFrame {

    private final JTextField usernameField = new JTextField(15);
    private final JPasswordField passwordField = new JPasswordField(15);
    private final JButton loginButton = new JButton("Login");

    public LoginFrame() {
        setTitle("Car Rental Management System - Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        buildForm();
        pack();
        setLocationRelativeTo(null); // center of the screen
        getRootPane().setDefaultButton(loginButton); // Enter key = Login
    }

    private void buildForm() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 8, 8, 8);

        c.gridx = 0; c.gridy = 0;
        panel.add(new JLabel("Username:"), c);
        c.gridx = 1;
        panel.add(usernameField, c);

        c.gridx = 0; c.gridy = 1;
        panel.add(new JLabel("Password:"), c);
        c.gridx = 1;
        panel.add(passwordField, c);

        c.gridx = 0; c.gridy = 2; c.gridwidth = 2;
        panel.add(loginButton, c);

        loginButton.addActionListener(e -> doLogin());
        add(panel);
    }

    private void doLogin() {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());

        User user = AuthService.getInstance().login(username, password);
        if (user == null) {
            JOptionPane.showMessageDialog(this, "Wrong username or password",
                    "Login failed", JOptionPane.ERROR_MESSAGE);
            passwordField.setText("");
            return;
        }
        routeByRole(user);
    }

    /**
     * Opens the screen that matches the user's role.
     * ADMIN    -> admin dashboard (users, vehicles, types, reports)
     * EMPLOYEE -> rentals and vehicle search
     * CUSTOMER -> vehicle search only
     * For now all roles open the MainFrame stub. Member 6 builds the real MainFrame
     * and shows the pages allowed for this role.
     */
    private void routeByRole(User user) {
        MainFrame main = new MainFrame(user);
        main.setVisible(true);
        dispose(); // close the login window
    }
}
