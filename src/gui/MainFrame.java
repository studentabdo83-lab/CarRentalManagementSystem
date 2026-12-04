package gui;

import java.awt.BorderLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import model.User;
import repository.RentalRepository;
import service.AuthService;
import service.RentalService;

public class MainFrame extends JFrame {

    public MainFrame(User user) {
        setTitle("Car Rental Management System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(480, 300);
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

        JButton usersButton = new JButton("Users");
        usersButton.addActionListener(e -> new UserFrame(user).setVisible(true));

        JButton vehiclesButton = new JButton("Vehicles");
        vehiclesButton.addActionListener(e -> new VehicleFrame().setVisible(true));

        RentalService rentalService = new RentalService(new RentalRepository());

        JButton rentalsButton = new JButton("Rentals");
        rentalsButton.addActionListener(e -> new RentalFrame(rentalService).setVisible(true));

        JButton reportsButton = new JButton("Reports");
        reportsButton.addActionListener(e -> new ReportsFrame().setVisible(true));

        JPanel bottom = new JPanel();
        switch (user.getRole()) {
            case ADMIN:
                bottom.add(usersButton);
                bottom.add(vehiclesButton);
                bottom.add(rentalsButton);
                bottom.add(reportsButton);
                break;
            case EMPLOYEE:
                bottom.add(vehiclesButton);
                bottom.add(rentalsButton);
                break;
            default:
                usersButton.setText("My Profile");
                bottom.add(usersButton);
        }
        bottom.add(logout);
        add(label, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
    }
}
