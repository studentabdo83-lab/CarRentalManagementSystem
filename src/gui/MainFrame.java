package gui;

import java.awt.BorderLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import model.User;
import service.AuthService;

/**
 * STUB. Member 6 owns the real MainFrame (sidebar, dashboard, navigation).
 * This version only proves that login and role routing work, and has a Logout button.
 */
public class MainFrame extends JFrame {

    public MainFrame(User user) {
        setTitle("Car Rental Management System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(480, 260);
        setLocationRelativeTo(null);

        String screen;
        switch (user.getRole()) {
            case ADMIN:
                screen = "Admin dashboard (users, vehicles, types, reports)";
                break;
            case EMPLOYEE:
                screen = "Employee screen (rentals and vehicle search)";
                break;
            default:
                screen = "Customer screen (vehicle search only)";
        }

        JLabel label = new JLabel("<html><center>Welcome " + user.getName()
                + "<br>Role: " + user.getRole() + "<br><br>" + screen + "</center></html>",
                SwingConstants.CENTER);

        JButton logout = new JButton("Logout");
        logout.addActionListener(e -> {
            AuthService.getInstance().logout();
            new LoginFrame().setVisible(true);
            dispose();
        });

        JPanel bottom = new JPanel();
        bottom.add(logout);
        add(label, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
    }
}
