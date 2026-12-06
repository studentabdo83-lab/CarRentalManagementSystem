package gui;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;
import model.Rental;
import model.RentalStatus;
import model.User;
import model.Role;
import model.Vehicle;
import model.VehicleStatus;
import repository.RentalRepository;
import service.RentalService;
import service.UserService;
import service.VehicleService;

public class DashboardPanal extends JPanel {

    public DashboardPanal(User user) {
        setLayout(new BorderLayout(0, 18));
        setOpaque(false);

        String descText;
        if (user.getRole() == Role.ADMIN) {
            descText = "Admin dashboard (users, vehicles, types, reports)";
        } else if (user.getRole() == Role.EMPLOYEE) {
            descText = "Employee screen (rentals and vehicle search)";
        } else {
            descText = "Customer screen (browse vehicles)";
        }

        add(buildHero(user, descText), BorderLayout.NORTH);

        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.add(buildStats(user));
        body.add(Box.createVerticalStrut(18));
        body.add(buildAccess(user));
        body.add(Box.createVerticalGlue());
        add(body, BorderLayout.CENTER);
    }

    private JPanel buildHero(User user, String descText) {
        UiKit.CardPanel hero = new UiKit.CardPanel(new BorderLayout(20, 0));
        hero.setBorder(new EmptyBorder(22, 26, 22, 26));

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));

        JLabel welcome = new JLabel("Welcome " + user.getName());
        welcome.setFont(Theme.bold(24));
        welcome.setForeground(Theme.TEXT);
        welcome.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel desc = new JLabel(descText);
        desc.setFont(Theme.plain(13));
        desc.setForeground(Theme.MUTED);
        desc.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel hint = new JLabel("Signed in as " + user.getUsername() + " - use the menu on the left to move around.");
        hint.setFont(Theme.plain(12));
        hint.setForeground(Theme.MUTED);
        hint.setAlignmentX(Component.LEFT_ALIGNMENT);

        text.add(welcome);
        text.add(Box.createVerticalStrut(6));
        text.add(desc);
        text.add(Box.createVerticalStrut(10));
        text.add(hint);
        hero.add(text, BorderLayout.CENTER);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        right.setOpaque(false);
        Color[] tint = roleColors(user.getRole());
        right.add(UiKit.pill(user.getRole().toString(), tint[0], tint[1]));
        hero.add(right, BorderLayout.EAST);
        return hero;
    }

    private JPanel buildStats(User user) {
        int users = 0;
        int vehicles = 0;
        int available = 0;
        int rentals = 0;
        int active = 0;
        double revenue = 0;
        int mine = 0;
        double spent = 0;

        try {
            users = new UserService().getAllUsers().size();
        } catch (Exception ignored) {
        }
        try {
            List<Vehicle> list = new VehicleService().getAllVehicles();
            vehicles = list.size();
            for (Vehicle v : list) {
                if (v.getStatus() == VehicleStatus.AVAILABLE) {
                    available++;
                }
            }
        } catch (Exception ignored) {
        }
        try {
            List<Rental> list = new RentalService(new RentalRepository()).getAllRentals();
            rentals = list.size();
            for (Rental r : list) {
                if (r.getStatus() == RentalStatus.ACTIVE) {
                    active++;
                }
                if (r.getStatus() != RentalStatus.CANCELLED) {
                    revenue += r.getTotalCost();
                }
                if (r.getCustomerId() != null && r.getCustomerId().equalsIgnoreCase(user.getId())) {
                    mine++;
                    spent += r.getTotalCost();
                }
            }
        } catch (Exception ignored) {
        }

        JPanel row = new JPanel(new GridLayout(1, 4, 18, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
        row.setPreferredSize(new Dimension(0, 100));

        if (user.getRole() == Role.CUSTOMER) {
            row.setLayout(new GridLayout(1, 3, 18, 0));
            row.add(new UiKit.StatCard("car", Theme.PRIMARY, String.valueOf(available), "Vehicles available now"));
            row.add(new UiKit.StatCard("calendar", Theme.VIOLET, String.valueOf(mine), "Your rentals"));
            row.add(new UiKit.StatCard("chart", Theme.TEAL, String.format("%,.0f", spent), "Total spent on rentals"));
            return row;
        }

        row.add(new UiKit.StatCard("users", Theme.VIOLET, String.valueOf(users), "Registered users"));
        row.add(new UiKit.StatCard("car", Theme.PRIMARY, String.valueOf(vehicles), "Vehicles in fleet"));
        row.add(new UiKit.StatCard("calendar", Theme.WARNING, String.valueOf(active), "Active rentals"));
        row.add(new UiKit.StatCard("chart", Theme.SUCCESS, String.format("%,.0f", revenue), "Total revenue"));
        return row;
    }

    private JPanel buildAccess(User user) {
        UiKit.CardPanel card = new UiKit.CardPanel(new BorderLayout());
        card.setBorder(new EmptyBorder(20, 24, 20, 24));

        JLabel title = new JLabel("Your access");
        title.setFont(Theme.bold(15));
        title.setForeground(Theme.TEXT);
        card.add(title, BorderLayout.NORTH);

        JPanel rows = new JPanel();
        rows.setOpaque(false);
        rows.setLayout(new BoxLayout(rows, BoxLayout.Y_AXIS));
        rows.setBorder(new EmptyBorder(14, 0, 0, 0));

        if (user.getRole() == Role.ADMIN) {
            rows.add(accessRow("users", "Users", "Add, update and remove accounts; search the directory"));
            rows.add(accessRow("car", "Vehicles", "Manage the fleet, prices, status and vehicle types"));
            rows.add(accessRow("calendar", "Rentals", "Create rentals, return vehicles and cancel bookings"));
            rows.add(accessRow("chart", "Reports", "Rentals by date, customer or vehicle, plus revenue"));
        } else if (user.getRole() == Role.EMPLOYEE) {
            rows.add(accessRow("car", "Vehicles", "Search the fleet by brand, type or price"));
            rows.add(accessRow("calendar", "Rentals", "Create rentals, return vehicles and cancel bookings"));
            rows.add(accessRow("user", "Profile", "Your account details"));
        } else {
            rows.add(accessRow("car", "Vehicles", "Browse the cars that are available right now"));
            rows.add(accessRow("user", "Profile", "Your account details"));
        }

        card.add(rows, BorderLayout.CENTER);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, card.getPreferredSize().height));
        return card;
    }

    private JPanel accessRow(String icon, String title, String description) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 6));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        JLabel iconLabel = new JLabel(UiKit.icon(icon, Theme.PRIMARY, 18));
        row.add(iconLabel);

        JLabel name = new JLabel(title);
        name.setFont(Theme.bold(13));
        name.setForeground(Theme.TEXT);
        row.add(name);

        JLabel desc = new JLabel(description);
        desc.setFont(Theme.plain(12));
        desc.setForeground(Theme.MUTED);
        row.add(desc);
        return row;
    }

    private Color[] roleColors(Role role) {
        if (role == Role.ADMIN) {
            return new Color[]{new Color(0x6D28D9), new Color(0xEDE9FE)};
        }
        if (role == Role.EMPLOYEE) {
            return new Color[]{new Color(0x1D4ED8), new Color(0xDBEAFE)};
        }
        return new Color[]{new Color(0x0F766E), new Color(0xCCFBF1)};
    }
}
