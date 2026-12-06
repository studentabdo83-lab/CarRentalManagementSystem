package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.RenderingHints;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import model.User;
import service.AuthService;

public class LoginFrame extends JFrame {

    static {
        Theme.install();
    }

    private final JTextField usernameField = new JTextField(15);
    private final JPasswordField passwordField = new JPasswordField(15);
    private final JButton loginButton = new JButton("Login");

    public LoginFrame() {
        Theme.install();
        setTitle("Car Rental Management System - Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        buildForm();
        pack();
        setLocationRelativeTo(null);
        getRootPane().setDefaultButton(loginButton);
    }

    private void buildForm() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.CARD);
        root.setPreferredSize(new Dimension(880, 520));

        root.add(buildBrandPanel(), BorderLayout.WEST);
        root.add(buildFormPanel(), BorderLayout.CENTER);
        add(root);
    }

    private JPanel buildBrandPanel() {
        JPanel brand = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics graphics) {
                Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setPaint(new GradientPaint(0, 0, Theme.PRIMARY, getWidth(), getHeight(),
                        new Color(0x1E1B4B)));
                g.fillRect(0, 0, getWidth(), getHeight());
                g.setColor(new Color(255, 255, 255, 26));
                g.fillOval(-90, getHeight() - 190, 300, 300);
                g.setColor(new Color(255, 255, 255, 18));
                g.fillOval(getWidth() - 130, -80, 240, 240);
                g.dispose();
            }
        };
        brand.setOpaque(false);
        brand.setPreferredSize(new Dimension(340, 0));
        brand.setBorder(new EmptyBorder(40, 36, 34, 36));

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));

        JPanel logo = new JPanel() {
            @Override
            protected void paintComponent(Graphics graphics) {
                Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setColor(new Color(255, 255, 255, 40));
                g.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g.dispose();
                UiKit.icon("car", Color.WHITE, 30).paintIcon(this, graphics, 13, 13);
            }
        };
        logo.setOpaque(false);
        logo.setPreferredSize(new Dimension(56, 56));
        logo.setMaximumSize(new Dimension(56, 56));
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);
        top.add(logo);

        top.add(Box.createVerticalStrut(28));
        JLabel name = new JLabel("CarRental");
        name.setFont(Theme.bold(30));
        name.setForeground(Color.WHITE);
        name.setAlignmentX(Component.LEFT_ALIGNMENT);
        top.add(name);

        JLabel sub = new JLabel("Management System");
        sub.setFont(Theme.plain(14));
        sub.setForeground(new Color(0xC7D2FE));
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        top.add(sub);

        top.add(Box.createVerticalStrut(26));
        JLabel tagline = new JLabel("<html>Users, vehicles, rentals and reports<br>in one clean dashboard.</html>");
        tagline.setFont(Theme.plain(13));
        tagline.setForeground(new Color(0xDDE4FF));
        tagline.setAlignmentX(Component.LEFT_ALIGNMENT);
        top.add(tagline);

        brand.add(top, BorderLayout.NORTH);

        JLabel footer = new JLabel("PL2 team project - Java Swing");
        footer.setFont(Theme.plain(11));
        footer.setForeground(new Color(0x94A3B8));
        brand.add(footer, BorderLayout.SOUTH);
        return brand;
    }

    private JPanel buildFormPanel() {
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(Theme.CARD);

        JPanel form = new JPanel();
        form.setBackground(Theme.CARD);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setPreferredSize(new Dimension(340, 340));

        JLabel heading = new JLabel("Welcome back");
        heading.setFont(Theme.bold(26));
        heading.setForeground(Theme.TEXT);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(heading);
        form.add(Box.createVerticalStrut(6));

        JLabel hint = new JLabel("Sign in to open your dashboard");
        hint.setFont(Theme.plain(13));
        hint.setForeground(Theme.MUTED);
        hint.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(hint);
        form.add(Box.createVerticalStrut(26));

        form.add(fieldLabel("Username"));
        form.add(Box.createVerticalStrut(6));
        usernameField.putClientProperty("JTextField.placeholderText", "Enter your username");
        usernameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        usernameField.setPreferredSize(new Dimension(340, 40));
        usernameField.setFont(Theme.plain(14));
        usernameField.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(usernameField);
        form.add(Box.createVerticalStrut(16));

        form.add(fieldLabel("Password"));
        form.add(Box.createVerticalStrut(6));
        passwordField.putClientProperty("JTextField.placeholderText", "Enter your password");
        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        passwordField.setPreferredSize(new Dimension(340, 40));
        passwordField.setFont(Theme.plain(14));
        passwordField.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(passwordField);
        form.add(Box.createVerticalStrut(26));

        loginButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        loginButton.setPreferredSize(new Dimension(340, 44));
        loginButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        loginButton.setFont(Theme.bold(14));
        Theme.styleButton(loginButton);
        form.add(loginButton);

        loginButton.addActionListener(e -> doLogin());
        wrapper.add(form);
        return wrapper;
    }

    private JLabel fieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(Theme.bold(12));
        label.setForeground(Theme.TEXT);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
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

    private void routeByRole(User user) {
        MainFrame main = new MainFrame(user);
        main.setVisible(true);
        dispose();
    }
}
