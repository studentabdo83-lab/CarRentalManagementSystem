package gui;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import model.Role;
import model.User;
import service.UserService;

public class RegisterDialog extends JDialog {

    private final UserService userService = new UserService();

    private final JTextField nameField = new JTextField(18);
    private final JTextField usernameField = new JTextField(18);
    private final JTextField phoneField = new JTextField(18);
    private final JTextField emailField = new JTextField(18);
    private final JPasswordField passwordField = new JPasswordField(18);
    private final JPasswordField confirmField = new JPasswordField(18);
    private final JButton createButton = new JButton("Create account");
    private final JButton cancelButton = new JButton("Cancel");

    private String createdUsername;

    public RegisterDialog(JFrame owner) {
        super(owner, "Create your account", true);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        buildForm();
        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
        getRootPane().setDefaultButton(createButton);
    }

    public String getCreatedUsername() {
        return createdUsername;
    }

    private void buildForm() {
        JPanel root = new JPanel(new BorderLayout(0, 18));
        root.setBackground(Theme.CARD);
        root.setBorder(new EmptyBorder(26, 30, 22, 30));

        JPanel header = new JPanel(new BorderLayout(0, 6));
        header.setBackground(Theme.CARD);
        JLabel title = new JLabel("Create your account");
        title.setFont(Theme.bold(22));
        title.setForeground(Theme.TEXT);
        header.add(title, BorderLayout.NORTH);
        JLabel sub = new JLabel("Sign up as a customer and start renting right away.");
        sub.setFont(Theme.plain(13));
        sub.setForeground(Theme.MUTED);
        header.add(sub, BorderLayout.SOUTH);
        root.add(header, BorderLayout.NORTH);

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setBackground(Theme.CARD);
        GridBagConstraints labelConstraints = new GridBagConstraints();
        labelConstraints.gridx = 0;
        labelConstraints.anchor = GridBagConstraints.WEST;
        labelConstraints.insets = new Insets(0, 0, 12, 16);
        GridBagConstraints fieldConstraints = new GridBagConstraints();
        fieldConstraints.gridx = 1;
        fieldConstraints.weightx = 1;
        fieldConstraints.fill = GridBagConstraints.HORIZONTAL;
        fieldConstraints.insets = new Insets(0, 0, 12, 0);

        addRow(fields, labelConstraints, fieldConstraints, 0, "Full name", nameField);
        addRow(fields, labelConstraints, fieldConstraints, 1, "Username", usernameField);
        addRow(fields, labelConstraints, fieldConstraints, 2, "Phone", phoneField);
        addRow(fields, labelConstraints, fieldConstraints, 3, "Email", emailField);
        addRow(fields, labelConstraints, fieldConstraints, 4, "Password", passwordField);
        addRow(fields, labelConstraints, fieldConstraints, 5, "Confirm password", confirmField);

        JLabel hint = new JLabel("<html>Password: 8+ characters with an uppercase letter, a lowercase letter and a number. "
                + "Phone: 11 digits.</html>");
        hint.setFont(Theme.plain(11));
        hint.setForeground(Theme.MUTED);
        GridBagConstraints hintConstraints = new GridBagConstraints();
        hintConstraints.gridx = 0;
        hintConstraints.gridy = 6;
        hintConstraints.gridwidth = 2;
        hintConstraints.weightx = 1;
        hintConstraints.fill = GridBagConstraints.HORIZONTAL;
        hintConstraints.insets = new Insets(0, 0, 4, 0);
        fields.add(hint, hintConstraints);

        root.add(fields, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.setBackground(Theme.CARD);
        cancelButton.setFont(Theme.plain(13));
        cancelButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        cancelButton.setFocusPainted(false);
        Theme.styleButton(cancelButton);
        createButton.setFont(Theme.bold(13));
        createButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        createButton.setFocusPainted(false);
        Theme.styleButton(createButton);
        cancelButton.addActionListener(e -> dispose());
        createButton.addActionListener(e -> createAccount());
        buttons.add(cancelButton);
        buttons.add(createButton);
        root.add(buttons, BorderLayout.SOUTH);

        add(root);
        getRootPane().setBorder(BorderFactory.createEmptyBorder());
    }

    private void addRow(JPanel fields, GridBagConstraints labelConstraints, GridBagConstraints fieldConstraints,
            int row, String label, Component field) {
        labelConstraints.gridy = row;
        fieldConstraints.gridy = row;
        JLabel caption = new JLabel(label);
        caption.setFont(Theme.bold(12));
        caption.setForeground(Theme.TEXT);
        fields.add(caption, labelConstraints);
        if (field instanceof JTextField) {
            JTextField text = (JTextField) field;
            text.setFont(Theme.plain(13));
            text.setPreferredSize(new Dimension(240, 34));
        }
        fields.add(field, fieldConstraints);
    }

    private void createAccount() {
        String name = nameField.getText().trim();
        String username = usernameField.getText().trim();
        String phone = phoneField.getText().trim();
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());
        String confirm = new String(confirmField.getPassword());

        if (name.isEmpty() || username.isEmpty() || phone.isEmpty() || email.isEmpty()
                || password.isEmpty() || confirm.isEmpty()) {
            error("Please fill in every field.");
            return;
        }
        if (!password.equals(confirm)) {
            error("The two passwords do not match.");
            confirmField.setText("");
            confirmField.requestFocusInWindow();
            return;
        }

        User user = new User(nextUserId(), name, username, password, phone, email, Role.CUSTOMER);
        try {
            userService.addUser(user);
        } catch (IllegalArgumentException exception) {
            error(exception.getMessage());
            return;
        }

        createdUsername = user.getUsername();
        JOptionPane.showMessageDialog(this,
                "Your customer account is ready. Sign in with your new username.",
                "Account created", JOptionPane.INFORMATION_MESSAGE);
        dispose();
    }

    private String nextUserId() {
        int highest = 0;
        for (User existing : userService.getAllUsers()) {
            String id = existing.getId() == null ? "" : existing.getId().trim();
            if (id.startsWith("U")) {
                try {
                    highest = Math.max(highest, Integer.parseInt(id.substring(1)));
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return String.format("U%03d", highest + 1);
    }

    private void error(String message) {
        JOptionPane.showMessageDialog(this, message, "Cannot create account", JOptionPane.ERROR_MESSAGE);
    }
}
