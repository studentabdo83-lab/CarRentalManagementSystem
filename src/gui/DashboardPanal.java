package gui;

import javax.swing.*;
import java.awt.*;
import model.User;
import model.Role;

public class DashboardPanal extends JPanel {
    public DashboardPanal(User user) {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(new Color(240, 240, 240));
        String descText;
        if (user.getRole() == Role.ADMIN) {
            descText = "Admin dashboard (users, vehicles, types, reports)";
        } else if (user.getRole() == Role.EMPLOYEE) {
            descText = "Employee screen (rentals and vehicle search)";
        } else {
            descText = "Customer screen (browse vehicles)";
        }
        JLabel welcome = new JLabel("Welcome " + user.getName());
        JLabel role = new JLabel("Role: " + user.getRole().toString());
        JLabel desc = new JLabel(descText);
        welcome.setFont(new Font("Segoe UI", Font.BOLD, 14));
        role.setFont(new Font("Segoe UI", Font.BOLD, 14));
        desc.setFont(new Font("Segoe UI", Font.BOLD, 14));

        welcome.setAlignmentX(Component.CENTER_ALIGNMENT);
        role.setAlignmentX(Component.CENTER_ALIGNMENT);
        desc.setAlignmentX(Component.CENTER_ALIGNMENT);

        add(Box.createVerticalGlue());
        add(welcome);
        add(Box.createVerticalStrut(5));
        add(role);
        add(Box.createVerticalStrut(20));
        add(desc);
        add(Box.createVerticalGlue());
    }
}
