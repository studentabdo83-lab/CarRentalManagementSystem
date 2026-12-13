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
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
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

    private final Consumer<String> navigate;

    public DashboardPanal(User user) {
        this(user, null);
    }

    public DashboardPanal(User user, Consumer<String> navigate) {
        this.navigate = navigate;
        setLayout(new BorderLayout(0, 20));
        setOpaque(false);

        add(buildHero(user), BorderLayout.NORTH);
        add(buildStats(user), BorderLayout.CENTER);
    }

    private JPanel buildHero(User user) {
        UiKit.CardPanel hero = new UiKit.CardPanel(new BorderLayout(20, 0));
        hero.setBorder(new EmptyBorder(22, 26, 22, 26));

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));

        JLabel welcome = new JLabel("Welcome " + user.getName());
        welcome.setFont(Theme.bold(24));
        welcome.setForeground(Theme.TEXT);
        welcome.setAlignmentX(Component.LEFT_ALIGNMENT);

        text.add(welcome);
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

        JPanel row = new JPanel(new GridBagLayout());
        row.setOpaque(false);

        List<UiKit.StatCard> cards = new ArrayList<>();
        if (user.getRole() == Role.CUSTOMER) {
            cards.add(card("car", Theme.PRIMARY, String.valueOf(available), "Vehicles available now", "VEHICLES", "Browse the cars"));
            cards.add(card("calendar", Theme.VIOLET, String.valueOf(mine), "Your rentals", "VEHICLES", "See your requests"));
            cards.add(card("chart", Theme.TEAL, String.format("%,.0f", spent), "Total spent on rentals", "VEHICLES", "See your requests"));
        } else {
            boolean admin = user.getRole() == Role.ADMIN;
            cards.add(card("users", Theme.VIOLET, String.valueOf(users), "Registered users", admin ? "USERS" : null, "Open users"));
            cards.add(card("car", Theme.PRIMARY, String.valueOf(vehicles), "Vehicles in fleet", "VEHICLES", "Open vehicles"));
            cards.add(card("calendar", Theme.WARNING, String.valueOf(active), "Active rentals", "RENTALS", "Open rentals"));
            cards.add(card("chart", Theme.SUCCESS, String.format("%,.0f", revenue), "Total revenue", admin ? "REPORTS" : null, "Open reports"));
        }

        if (cards.size() == 4) {
            for (int i = 0; i < cards.size(); i++) {
                place(row, cards.get(i), i % 2, i / 2, 1);
            }
        } else {
            for (int i = 0; i < cards.size(); i++) {
                place(row, cards.get(i), 0, i, 1);
            }
        }
        return row;
    }

    private UiKit.StatCard card(String icon, Color tint, String value, String caption, String page, String hint) {
        boolean linked = page != null && navigate != null;
        UiKit.StatCard card = new UiKit.StatCard(icon, tint, value, caption, linked ? hint : null);
        if (linked) {
            card.setAction(() -> navigate.accept(page));
        }
        card.setMinimumSize(new Dimension(220, 120));
        card.setPreferredSize(new Dimension(300, 170));
        return card;
    }

    private void place(JPanel grid, Component card, int column, int row, int width) {
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = column;
        constraints.gridy = row;
        constraints.gridwidth = width;
        constraints.weightx = 1;
        constraints.weighty = 1;
        constraints.fill = GridBagConstraints.BOTH;
        constraints.insets = new Insets(9, 9, 9, 9);
        grid.add(card, constraints);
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
