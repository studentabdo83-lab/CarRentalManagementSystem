package gui;

import javax.swing.*;
import java.awt.*;
import model.User;
import model.Role;
import repository.RentalRepository;
import service.AuthService;
import service.RentalService;

public class MainFrame extends JFrame {

    private CardLayout cardLayout;
    private JPanel mainPanel;
    private User currentUser;

    public MainFrame(User user) {
        this.currentUser = user;
        setTitle("Car Rental System - " + user.getName());
        setSize(1000, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        add(createSideMenu(), BorderLayout.WEST);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        RentalRepository rentalRepo = new RentalRepository();
        RentalService rentalService = new RentalService(rentalRepo);

        mainPanel.add(new DashboardPanal(user), "DASHBOARD");
        mainPanel.add(new UserPanal(user), "USERS");
        mainPanel.add(new VehiclePanel(), "VEHICLES");
        mainPanel.add(new RentalPanel(rentalService), "RENTALS");
        mainPanel.add(new ReportPanel(), "REPORTS");
        mainPanel.add(new ProfilePanal(user), "PROFILE");

        add(mainPanel, BorderLayout.CENTER);
        cardLayout.show(mainPanel, "DASHBOARD");
    }

    private JPanel createSideMenu() {
        JPanel side = new JPanel();
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBackground(new Color(230, 230, 230));
        side.setPreferredSize(new Dimension(180, 0));
        side.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));

        addMenuButton(side, "Dashboard", "DASHBOARD");

        if (currentUser.getRole() == Role.ADMIN ) {
            addMenuButton(side, "Users", "USERS");
            addMenuButton(side, "Rentals", "RENTALS");
            addMenuButton(side, "Vehicles", "VEHICLES");
            addMenuButton(side, "Reports", "REPORTS");
        }
        if ( currentUser.getRole() == Role.EMPLOYEE) {
            addMenuButton(side, "Rentals", "RENTALS");
            addMenuButton(side, "Vehicles", "VEHICLES");
        }

        addMenuButton(side, "Profile", "PROFILE");
        side.add(Box.createVerticalGlue());
        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        logoutBtn.setMaximumSize(new Dimension(160, 35));
        logoutBtn.addActionListener(e -> {
            AuthService.getInstance().logout();
            dispose();
            new LoginFrame().setVisible(true);
        });
        side.add(logoutBtn);

        return side;
    }
    private void addMenuButton(JPanel side, String text, String page) {
        JButton btn = new JButton(text);
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setMaximumSize(new Dimension(160, 35));
        btn.addActionListener(e -> cardLayout.show(mainPanel, page));
        side.add(btn);
        side.add(Box.createVerticalStrut(10));
    }
}
