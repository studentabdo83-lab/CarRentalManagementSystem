package gui;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.HashMap;
import java.util.Map;
import model.User;
import model.Role;
import repository.RentalRepository;
import service.AuthService;
import service.RentalService;

public class MainFrame extends JFrame {

    private CardLayout cardLayout;
    private JPanel mainPanel;
    private User currentUser;
    private JLabel pageTitle;
    private JLabel pageSubtitle;
    private final Map<String, UiKit.SidebarButton> menuButtons = new HashMap<>();
    private final Map<String, String> pageSubtitles = new HashMap<>();
    private JLabel headerName;
    private JLabel headerRole;
    private JLabel sideName;
    private JLabel sideRole;
    private JPanel sideMenu;
    private JButton sidebarToggle;
    private boolean sidebarVisible = true;

    public MainFrame(User user) {
        this.currentUser = user;
        Theme.install();

        pageSubtitles.put("DASHBOARD", "A quick overview of your rental activity");
        pageSubtitles.put("USERS", "Manage the people who use the system");
        pageSubtitles.put("VEHICLES", "Fleet inventory, pricing and availability");
        pageSubtitles.put("VEHICLE_TYPES", "Vehicle categories used when adding a vehicle");
        pageSubtitles.put("RENTALS", "Create, update and close rentals");
        pageSubtitles.put("REPORTS", "Filtered reports and revenue totals");
        pageSubtitles.put("PROFILE", "Your account details");

        setTitle("Car Rental System - " + user.getName());
        setSize(1280, 800);
        setMinimumSize(new Dimension(1100, 680));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(Theme.BG);

        sideMenu = createSideMenu();
        add(sideMenu, BorderLayout.WEST);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        mainPanel.setBackground(Theme.BG);

        RentalRepository rentalRepo = new RentalRepository();
        RentalService rentalService = new RentalService(rentalRepo);

        mainPanel.add(Theme.page(new DashboardPanal(user, this::navigate)), "DASHBOARD");
        mainPanel.add(Theme.page(new UserPanal(user)), "USERS");
        if (currentUser.getRole() == Role.CUSTOMER) {
            mainPanel.add(Theme.page(new CustomerVehiclesPanel(user)), "VEHICLES");
        } else {
            mainPanel.add(Theme.page(new VehiclePanel()), "VEHICLES");
        }
        if (currentUser.getRole() == Role.ADMIN) {
            mainPanel.add(Theme.page(vehicleTypesPage()), "VEHICLE_TYPES");
        }
        mainPanel.add(Theme.page(new RentalPanel(rentalService)), "RENTALS");
        mainPanel.add(Theme.page(new ReportPanel()), "REPORTS");
        if (currentUser.getRole() == Role.CUSTOMER) {
            mainPanel.add(Theme.page(new MyProfilePanel(user, this::refreshAccount)), "PROFILE");
        } else {
            mainPanel.add(Theme.page(new ProfilePanal(user)), "PROFILE");
        }

        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(Theme.BG);
        content.add(createHeader(), BorderLayout.NORTH);
        content.add(mainPanel, BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);

        Theme.applyDeep(mainPanel);
        cardLayout.show(mainPanel, "DASHBOARD");
        setActivePage("DASHBOARD");
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.CARD);
        header.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(0, 0, 1, 0, Theme.BORDER),
                new EmptyBorder(14, 26, 14, 26)));

        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        pageTitle = new JLabel("Dashboard");
        pageTitle.setFont(Theme.bold(21));
        pageTitle.setForeground(Theme.TEXT);
        pageTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        pageSubtitle = new JLabel("A quick overview of your rental activity");
        pageSubtitle.setFont(Theme.plain(12));
        pageSubtitle.setForeground(Theme.MUTED);
        pageSubtitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        titles.add(pageTitle);
        titles.add(Box.createVerticalStrut(3));
        titles.add(pageSubtitle);

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        left.setOpaque(false);
        left.add(createSidebarToggle());
        left.add(Box.createHorizontalStrut(14));
        left.add(titles);
        header.add(left, BorderLayout.WEST);

        JPanel account = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        account.setOpaque(false);
        JPanel names = new JPanel();
        names.setOpaque(false);
        names.setLayout(new BoxLayout(names, BoxLayout.Y_AXIS));
        headerName = new JLabel(currentUser.getName());
        headerName.setFont(Theme.bold(13));
        headerName.setForeground(Theme.TEXT);
        headerName.setAlignmentX(Component.RIGHT_ALIGNMENT);
        headerRole = new JLabel(currentUser.getRole().toString());
        headerRole.setFont(Theme.plain(11));
        headerRole.setForeground(Theme.MUTED);
        headerRole.setAlignmentX(Component.RIGHT_ALIGNMENT);
        names.add(headerName);
        names.add(headerRole);
        account.add(names);
        account.add(new UiKit.Avatar(currentUser.getName(), Theme.PRIMARY, 38));
        header.add(account, BorderLayout.EAST);

        return header;
    }

    private JButton createSidebarToggle() {
        sidebarToggle = new UiKit.IconButton("menu", 20);
        sidebarToggle.setToolTipText("Hide sidebar");
        sidebarToggle.getAccessibleContext().setAccessibleName("Toggle sidebar");
        sidebarToggle.addActionListener(e -> toggleSidebar());
        return sidebarToggle;
    }

    private void toggleSidebar() {
        sidebarVisible = !sidebarVisible;
        sideMenu.setVisible(sidebarVisible);
        if (sidebarToggle != null) {
            sidebarToggle.setToolTipText(sidebarVisible ? "Hide sidebar" : "Show sidebar");
        }
        revalidate();
        repaint();
    }

    private JPanel createSideMenu() {
        JPanel side = new JPanel();
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBackground(Theme.SIDEBAR_BG);
        side.setPreferredSize(new Dimension(240, 0));
        side.setBorder(new EmptyBorder(24, 16, 20, 16));

        side.add(createBrand());
        side.add(Box.createVerticalStrut(26));

        JLabel section = new JLabel("MENU");
        section.setFont(Theme.bold(10));
        section.setForeground(Theme.SIDEBAR_MUTED);
        section.setAlignmentX(Component.LEFT_ALIGNMENT);
        section.setBorder(new EmptyBorder(0, 10, 8, 0));
        side.add(section);

        addMenuButton(side, "Dashboard", "DASHBOARD");

        if (currentUser.getRole() == Role.ADMIN ) {
            addMenuButton(side, "Users", "USERS");
            addMenuButton(side, "Rentals", "RENTALS");
            addMenuButton(side, "Vehicles", "VEHICLES");
            addMenuButton(side, "Vehicle Types", "VEHICLE_TYPES");
            addMenuButton(side, "Reports", "REPORTS");
        }
        if ( currentUser.getRole() == Role.EMPLOYEE) {
            addMenuButton(side, "Rentals", "RENTALS");
            addMenuButton(side, "Vehicles", "VEHICLES");
        }
        if (currentUser.getRole() == Role.CUSTOMER) {
            addMenuButton(side, "Vehicles", "VEHICLES");
        }

        addMenuButton(side, "Profile", "PROFILE");
        side.add(Box.createVerticalGlue());

        JPanel divider = new JPanel();
        divider.setBackground(Theme.SIDEBAR_ITEM);
        divider.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        divider.setPreferredSize(new Dimension(208, 1));
        divider.setAlignmentX(Component.LEFT_ALIGNMENT);
        side.add(divider);
        side.add(Box.createVerticalStrut(14));

        JPanel account = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        account.setOpaque(false);
        account.setAlignmentX(Component.LEFT_ALIGNMENT);
        account.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        account.add(new UiKit.Avatar(currentUser.getName(), Color.WHITE, 36));
        JPanel names = new JPanel();
        names.setOpaque(false);
        names.setLayout(new BoxLayout(names, BoxLayout.Y_AXIS));
        sideName = new JLabel(currentUser.getName());
        sideName.setFont(Theme.bold(12));
        sideName.setForeground(Color.WHITE);
        sideName.setAlignmentX(Component.LEFT_ALIGNMENT);
        sideRole = new JLabel(currentUser.getRole().toString());
        sideRole.setFont(Theme.plain(11));
        sideRole.setForeground(Theme.SIDEBAR_MUTED);
        sideRole.setAlignmentX(Component.LEFT_ALIGNMENT);
        names.add(sideName);
        names.add(sideRole);
        account.add(names);
        side.add(account);
        side.add(Box.createVerticalStrut(12));

        JButton logoutBtn = new UiKit.SidebarButton("Logout", "logout");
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

    private JPanel createBrand() {
        JPanel brand = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        brand.setOpaque(false);
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);
        brand.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));

        JPanel logo = new JPanel() {
            @Override
            protected void paintComponent(java.awt.Graphics graphics) {
                java.awt.Graphics2D g = (java.awt.Graphics2D) graphics.create();
                g.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,
                        java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
                g.setColor(Theme.PRIMARY);
                g.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g.dispose();
                UiKit.icon("car", Color.WHITE, 22).paintIcon(this, graphics, 8, 8);
            }
        };
        logo.setOpaque(false);
        logo.setPreferredSize(new Dimension(38, 38));
        brand.add(logo);

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("CarRental");
        title.setFont(Theme.bold(17));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel sub = new JLabel("Management System");
        sub.setFont(Theme.plain(10));
        sub.setForeground(Theme.SIDEBAR_MUTED);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        text.add(title);
        text.add(sub);
        brand.add(text);
        return brand;
    }

    private JPanel vehicleTypesPage() {
        UiKit.CardPanel card = new UiKit.CardPanel(new BorderLayout(0, 16));
        card.setBorder(new EmptyBorder(20, 24, 22, 24));

        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Vehicle types");
        title.setFont(Theme.bold(16));
        title.setForeground(Theme.TEXT);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel hint = new JLabel("A vehicle can only be added when its type already exists in this list.");
        hint.setFont(Theme.plain(12));
        hint.setForeground(Theme.MUTED);
        hint.setAlignmentX(Component.LEFT_ALIGNMENT);

        heading.add(title);
        heading.add(Box.createVerticalStrut(4));
        heading.add(hint);
        card.add(heading, BorderLayout.NORTH);

        VehicleTypePanel typePanel = new VehicleTypePanel();
        typePanel.setOpaque(false);
        clearBackgrounds(typePanel);
        card.add(typePanel, BorderLayout.CENTER);
        return card;
    }

    private void clearBackgrounds(Component component) {
        if (component instanceof JPanel) {
            ((JPanel) component).setOpaque(false);
        }
        if (component instanceof java.awt.Container) {
            for (Component child : ((java.awt.Container) component).getComponents()) {
                clearBackgrounds(child);
            }
        }
    }

    private void addMenuButton(JPanel side, String text, String page) {
        UiKit.SidebarButton btn = new UiKit.SidebarButton(text, iconFor(page));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.addActionListener(e -> navigate(page));
        menuButtons.put(page, btn);
        side.add(btn);
        side.add(Box.createVerticalStrut(6));
    }

    private String iconFor(String page) {
        switch (page) {
            case "USERS":
                return "users";
            case "VEHICLES":
                return "car";
            case "VEHICLE_TYPES":
                return "key";
            case "RENTALS":
                return "calendar";
            case "REPORTS":
                return "chart";
            case "PROFILE":
                return "user";
            default:
                return "dashboard";
        }
    }

    private void refreshAccount() {
        setTitle("Car Rental System - " + currentUser.getName());
        if (headerName != null) {
            headerName.setText(currentUser.getName());
        }
        if (headerRole != null) {
            headerRole.setText(currentUser.getRole().toString());
        }
        if (sideName != null) {
            sideName.setText(currentUser.getName());
        }
        if (sideRole != null) {
            sideRole.setText(currentUser.getRole().toString());
        }
    }

    private void navigate(String page) {
        cardLayout.show(mainPanel, page);
        setActivePage(page);
    }

    private void setActivePage(String page) {
        for (Map.Entry<String, UiKit.SidebarButton> entry : menuButtons.entrySet()) {
            entry.getValue().setActive(entry.getKey().equals(page));
        }
        UiKit.SidebarButton button = menuButtons.get(page);
        if (button != null && pageTitle != null) {
            pageTitle.setText(button.getText());
            pageSubtitle.setText(pageSubtitles.getOrDefault(page, ""));
        }
    }
}
