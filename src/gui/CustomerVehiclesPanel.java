package gui;

import model.RentalRequest;
import model.RentalRequestStatus;
import model.User;
import model.Vehicle;
import model.VehicleStatus;
import model.VehicleType;
import repository.RentalRepository;
import repository.RentalRequestRepository;
import service.RentalRequestService;
import service.RentalService;
import service.VehicleService;
import service.VehicleTypeService;

import javax.imageio.ImageIO;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import javax.swing.Scrollable;
import javax.swing.SwingUtilities;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Customer screen: browse the cars as cards with their picture, open one, and
 * rent it for a date range. The daily price always comes from the vehicle
 * record, and the signed-in customer is the one written into the rental.
 */
public class CustomerVehiclesPanel extends JPanel {

    private final User customer;
    private final VehicleService vehicleService = new VehicleService();
    private final RentalService rentalService = new RentalService(new RentalRepository());
    private final RentalRequestService requestService =
            new RentalRequestService(new RentalRequestRepository(), rentalService);

    private final DefaultTableModel requestsModel = new DefaultTableModel(
            new Object[]{"Car", "From", "To", "Price/day", "Status"}, 0) {
        private static final long serialVersionUID = 1L;

        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable requestsTable = new JTable(requestsModel);

    private final JTextField searchBrandField = new JTextField(12);
    private final JTextField maxPriceField = new JTextField(8);
    private final JCheckBox availableOnlyBox = new JCheckBox("Available only", true);

    private final JPanel cardsPanel = new CardGrid(new WrapLayout(FlowLayout.LEFT, 14, 14));

    private final JLabel detailsImage = new JLabel();
    private final JLabel brandValue = valueLabel();
    private final JLabel modelValue = valueLabel();
    private final JLabel yearValue = valueLabel();
    private final JLabel typeValue = valueLabel();
    private final JLabel priceValue = valueLabel();
    private final JLabel statusValue = valueLabel();
    private final JTextField startDateField = new JTextField(10);
    private final JTextField returnDateField = new JTextField(10);
    private final JLabel totalValue = valueLabel();
    private final JButton rentButton = new JButton("Rent");

    private List<Vehicle> vehicles = new ArrayList<>();
    private Map<String, String> typeNames = new HashMap<>();
    private String selectedVehicleId;
    private JScrollPane detailsColumn;

    public CustomerVehiclesPanel(User customer) {
        this.customer = customer;

        setLayout(new BorderLayout(0, 16));
        setOpaque(false);

        add(buildToolbar(), BorderLayout.NORTH);

        UiKit.CardPanel listCard = new UiKit.CardPanel(new BorderLayout(0, 14));
        listCard.setBorder(new EmptyBorder(18, 20, 18, 20));
        listCard.add(heading("Cars", "Click a car to see its details and send a rental request."), BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(cardsPanel);
        scroll.setBorder(new LineBorder(Theme.BORDER, 1, true));
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        listCard.add(scroll, BorderLayout.CENTER);
        listCard.add(buildRequestsCard(), BorderLayout.SOUTH);

        JPanel body = new JPanel(new BorderLayout(16, 0));
        body.setOpaque(false);
        body.add(listCard, BorderLayout.CENTER);
        body.add(buildDetailsCard(), BorderLayout.EAST);
        add(body, BorderLayout.CENTER);

        startDateField.setText(LocalDate.now().toString());
        returnDateField.setText(LocalDate.now().plusDays(1).toString());

        DocumentListener costListener = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                updateEstimate();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                updateEstimate();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                updateEstimate();
            }
        };
        startDateField.getDocument().addDocumentListener(costListener);
        returnDateField.getDocument().addDocumentListener(costListener);

        rentButton.addActionListener(e -> rentSelectedVehicle());

        loadVehicles();
    }

    @Override
    public void addNotify() {
        super.addNotify();
        if (detailsColumn != null) {
            detailsColumn.setBorder(null);
        }
    }

    private JPanel buildToolbar() {
        UiKit.CardPanel card = new UiKit.CardPanel(new BorderLayout(0, 12));
        card.setBorder(new EmptyBorder(18, 20, 18, 20));

        card.add(heading("Find a car", "Search by brand or model, and by the most you want to pay per day."),
                BorderLayout.NORTH);

        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        row.setOpaque(false);

        JButton searchButton = new JButton("Search");
        JButton showAllButton = new JButton("Show All");

        availableOnlyBox.setOpaque(false);
        availableOnlyBox.setFont(Theme.plain(12));
        availableOnlyBox.setForeground(Theme.TEXT);
        availableOnlyBox.setFocusPainted(false);
        availableOnlyBox.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        row.add(new JLabel("Brand or model:"));
        row.add(searchBrandField);
        row.add(new JLabel("Max price per day:"));
        row.add(maxPriceField);
        row.add(availableOnlyBox);
        row.add(searchButton);
        row.add(showAllButton);

        searchButton.addActionListener(e -> loadVehicles());
        showAllButton.addActionListener(e -> {
            searchBrandField.setText("");
            maxPriceField.setText("");
            loadVehicles();
        });
        availableOnlyBox.addActionListener(e -> loadVehicles());

        card.add(row, BorderLayout.CENTER);
        return card;
    }

    private static final int DETAIL_IMAGE_WIDTH = 336;
    private static final int DETAIL_IMAGE_HEIGHT = 189;

    private JPanel buildDetailsCard() {
        UiKit.CardPanel card = new UiKit.CardPanel(new BorderLayout(0, 12));
        card.setBorder(new EmptyBorder(16, 18, 16, 18));
        card.setPreferredSize(new Dimension(380, 0));

        card.add(heading("Car details", "Pick a car from the list."), BorderLayout.NORTH);

        JPanel details = new Column();
        details.setLayout(new BoxLayout(details, BoxLayout.Y_AXIS));

        JPanel picture = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        picture.setOpaque(false);
        picture.setAlignmentX(Component.LEFT_ALIGNMENT);
        picture.setMaximumSize(new Dimension(Integer.MAX_VALUE, DETAIL_IMAGE_HEIGHT));
        detailsImage.setIcon(placeholder(DETAIL_IMAGE_WIDTH, DETAIL_IMAGE_HEIGHT));
        picture.add(detailsImage);
        details.add(picture);
        details.add(Box.createVerticalStrut(10));

        details.add(detailRow("Brand", brandValue));
        details.add(detailRow("Model", modelValue));
        details.add(detailRow("Year", yearValue));
        details.add(detailRow("Type", typeValue));
        details.add(detailRow("Price per day", priceValue));
        details.add(detailRow("Status", statusValue));
        details.add(Box.createVerticalStrut(12));

        JPanel dates = new JPanel(new java.awt.GridLayout(1, 2, 10, 0));
        dates.setOpaque(false);
        dates.setAlignmentX(Component.LEFT_ALIGNMENT);
        dates.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));
        dates.add(dateField("Start date (YYYY-MM-DD)", startDateField));
        dates.add(dateField("Return date (YYYY-MM-DD)", returnDateField));
        details.add(dates);
        details.add(Box.createVerticalGlue());

        JScrollPane detailsScroll = new JScrollPane(details);
        detailsScroll.setBorder(null);
        detailsScroll.setOpaque(false);
        detailsScroll.getViewport().setOpaque(false);
        detailsScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        detailsScroll.getVerticalScrollBar().setUnitIncrement(18);
        detailsColumn = detailsScroll;
        card.add(detailsScroll, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout(12, 0));
        footer.setOpaque(false);

        JPanel total = new JPanel();
        total.setOpaque(false);
        total.setLayout(new BoxLayout(total, BoxLayout.Y_AXIS));
        total.add(fieldLabel("Estimated total"));
        total.add(Box.createVerticalStrut(2));
        totalValue.setFont(Theme.bold(16));
        totalValue.setAlignmentX(Component.LEFT_ALIGNMENT);
        total.add(totalValue);
        footer.add(total, BorderLayout.WEST);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        actions.setOpaque(false);
        actions.add(rentButton);
        footer.add(actions, BorderLayout.EAST);

        card.add(footer, BorderLayout.SOUTH);

        return card;
    }

    private JPanel dateField(String caption, JTextField field) {
        JPanel column = new JPanel();
        column.setOpaque(false);
        column.setLayout(new BoxLayout(column, BoxLayout.Y_AXIS));
        column.add(fieldLabel(caption));
        column.add(Box.createVerticalStrut(4));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        column.add(field);
        return column;
    }

    private JPanel heading(String title, String hint) {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(Theme.bold(16));
        titleLabel.setForeground(Theme.TEXT);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel hintLabel = new JLabel(hint);
        hintLabel.setFont(Theme.plain(12));
        hintLabel.setForeground(Theme.MUTED);
        hintLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(titleLabel);
        panel.add(Box.createVerticalStrut(4));
        panel.add(hintLabel);
        return panel;
    }

    private JLabel fieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(Theme.bold(11));
        label.setForeground(Theme.MUTED);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private JPanel detailRow(String caption, JLabel value) {
        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
        value.setBorder(new EmptyBorder(0, 0, 0, 2));

        JLabel captionLabel = new JLabel(caption);
        captionLabel.setFont(Theme.plain(12));
        captionLabel.setForeground(Theme.MUTED);

        row.add(captionLabel, BorderLayout.WEST);
        row.add(value, BorderLayout.EAST);
        return row;
    }

    private static JLabel valueLabel() {
        JLabel label = new JLabel("-");
        label.setFont(Theme.bold(12));
        label.setForeground(Theme.TEXT);
        return label;
    }

    private void loadVehicles() {
        try {
            String brand = searchBrandField.getText().trim().toLowerCase();
            double maxPrice = 0;
            String maxPriceText = maxPriceField.getText().trim();
            if (!maxPriceText.isEmpty()) {
                try {
                    maxPrice = Double.parseDouble(maxPriceText);
                } catch (NumberFormatException ex) {
                    showMessage("The max price must be a number.");
                    return;
                }
            }

            loadTypeNames();

            List<Vehicle> found = vehicleService.searchVehicles("", "", maxPrice);
            vehicles = new ArrayList<>();
            for (Vehicle vehicle : found) {
                if (!matchesQuery(vehicle, brand)) {
                    continue;
                }
                if (availableOnlyBox.isSelected() && vehicle.getStatus() != VehicleStatus.AVAILABLE) {
                    continue;
                }
                vehicles.add(vehicle);
            }
            displayVehicles();
            refreshRequests();
        } catch (Exception ex) {
            showMessage(ex.getMessage());
        }
    }

    private static boolean matchesQuery(Vehicle vehicle, String query) {
        if (query == null || query.isEmpty()) {
            return true;
        }
        String brand = vehicle.getBrand() == null ? "" : vehicle.getBrand().toLowerCase();
        String model = vehicle.getModel() == null ? "" : vehicle.getModel().toLowerCase();
        return brand.contains(query) || model.contains(query);
    }

    private void loadTypeNames() {
        typeNames = new HashMap<>();
        try {
            for (VehicleType type : new VehicleTypeService().getAllVehicleTypes()) {
                typeNames.put(type.getId(), type.getName());
            }
        } catch (Exception ignored) {
            typeNames = new HashMap<>();
        }
    }

    private void displayVehicles() {
        cardsPanel.removeAll();
        selectedVehicleId = null;

        if (vehicles.isEmpty()) {
            JLabel empty = new JLabel("No cars match your search.");
            empty.setFont(Theme.plain(13));
            empty.setForeground(Theme.MUTED);
            empty.setBorder(new EmptyBorder(20, 6, 20, 6));
            cardsPanel.add(empty);
        } else {
            for (Vehicle vehicle : vehicles) {
                cardsPanel.add(buildVehicleCard(vehicle));
            }
        }

        cardsPanel.revalidate();
        cardsPanel.repaint();
        showSelectedVehicle();
    }

    private JPanel buildVehicleCard(Vehicle vehicle) {
        UiKit.CardPanel card = new UiKit.CardPanel(new BorderLayout(0, 10));
        card.setBorder(cardBorder());
        card.setPreferredSize(new Dimension(200, 232));
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel image = new JLabel(imageFor(vehicle, 180, 101));
        image.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(image, BorderLayout.NORTH);

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));

        JLabel name = new JLabel(vehicle.getBrand() + " " + vehicle.getModel());
        name.setFont(Theme.bold(14));
        name.setForeground(Theme.TEXT);
        name.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel meta = new JLabel(vehicle.getYear() + " - " + typeLabel(vehicle));
        meta.setFont(Theme.plain(11));
        meta.setForeground(Theme.MUTED);
        meta.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel price = new JLabel(String.format("%.2f", vehicle.getDailyPrice()) + " per day");
        price.setFont(Theme.bold(12));
        price.setForeground(Theme.PRIMARY);
        price.setAlignmentX(Component.LEFT_ALIGNMENT);

        text.add(name);
        text.add(Box.createVerticalStrut(3));
        text.add(meta);
        text.add(Box.createVerticalStrut(6));
        text.add(price);
        card.add(text, BorderLayout.CENTER);

        JPanel foot = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        foot.setOpaque(false);
        foot.add(statusPill(vehicle.getStatus()));
        card.add(foot, BorderLayout.SOUTH);

        MouseAdapter click = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                selectedVehicleId = vehicle.getId();
                markSelection();
                showSelectedVehicle();
            }
        };
        card.addMouseListener(click);
        addClickListener(card, click);

        if (vehicle.getId().equals(selectedVehicleId)) {
            card.setBorder(selectedCardBorder());
        }
        return card;
    }

    private static Border cardBorder() {
        return new EmptyBorder(10, 10, 12, 10);
    }

    private static Border selectedCardBorder() {
        return new CompoundBorder(new LineBorder(Theme.PRIMARY, 2, true), new EmptyBorder(8, 8, 10, 8));
    }

    private void addClickListener(Container container, MouseAdapter click) {
        for (Component child : container.getComponents()) {
            child.addMouseListener(click);
            if (child instanceof Container) {
                addClickListener((Container) child, click);
            }
        }
    }

    private void markSelection() {
        for (Component card : cardsPanel.getComponents()) {
            if (card instanceof JPanel) {
                ((JPanel) card).setBorder(cardBorder());
            }
            card.repaint();
        }
        int index = indexOfSelected();
        if (index >= 0) {
            Component card = cardsPanel.getComponent(index);
            if (card instanceof JPanel) {
                ((JPanel) card).setBorder(selectedCardBorder());
            }
            card.repaint();
        }
    }

    private int indexOfSelected() {
        if (selectedVehicleId == null) {
            return -1;
        }
        for (int i = 0; i < vehicles.size(); i++) {
            if (selectedVehicleId.equals(vehicles.get(i).getId())) {
                return i;
            }
        }
        return -1;
    }

    private JLabel statusPill(VehicleStatus status) {
        Color[] colors;
        switch (status) {
            case AVAILABLE:
                colors = new Color[]{new Color(0x15803D), new Color(0xDCFCE7)};
                break;
            case RENTED:
                colors = new Color[]{new Color(0x1D4ED8), new Color(0xDBEAFE)};
                break;
            default:
                colors = new Color[]{new Color(0x92400E), new Color(0xFEF3C7)};
                break;
        }
        return UiKit.pill(status.toString(), colors[0], colors[1]);
    }

    private String typeLabel(Vehicle vehicle) {
        String name = typeNames.get(vehicle.getTypeId());
        return (name == null || name.trim().isEmpty()) ? vehicle.getTypeId() : name;
    }

    private void showSelectedVehicle() {
        Vehicle vehicle = selectedVehicle();
        if (vehicle == null) {
            detailsImage.setIcon(placeholder(DETAIL_IMAGE_WIDTH, DETAIL_IMAGE_HEIGHT));
            brandValue.setText("-");
            modelValue.setText("-");
            yearValue.setText("-");
            typeValue.setText("-");
            priceValue.setText("-");
            statusValue.setText("-");
            totalValue.setText("0.00");
            rentButton.setEnabled(false);
            return;
        }

        detailsImage.setIcon(imageFor(vehicle, DETAIL_IMAGE_WIDTH, DETAIL_IMAGE_HEIGHT));
        brandValue.setText(vehicle.getBrand());
        modelValue.setText(vehicle.getModel());
        yearValue.setText(String.valueOf(vehicle.getYear()));
        typeValue.setText(typeLabel(vehicle));
        priceValue.setText(String.format("%.2f", vehicle.getDailyPrice()));
        statusValue.setText(vehicle.getStatus().toString());
        rentButton.setEnabled(vehicle.getStatus() == VehicleStatus.AVAILABLE);
        updateEstimate();
    }

    private void updateEstimate() {
        Vehicle vehicle = selectedVehicle();
        if (vehicle == null) {
            totalValue.setText("0.00");
            return;
        }
        try {
            LocalDate start = LocalDate.parse(startDateField.getText().trim());
            LocalDate end = LocalDate.parse(returnDateField.getText().trim());
            double cost = rentalService.calculateCost(start, end, vehicle.getDailyPrice());
            totalValue.setText(String.format("%.2f", cost));
        } catch (DateTimeParseException ex) {
            totalValue.setText("0.00");
        } catch (IllegalArgumentException ex) {
            totalValue.setText("0.00");
        }
    }

    private Vehicle selectedVehicle() {
        int index = indexOfSelected();
        return index < 0 ? null : vehicles.get(index);
    }

    private void rentSelectedVehicle() {
        Vehicle vehicle = selectedVehicle();
        if (vehicle == null) {
            showMessage("Click a car first.");
            return;
        }
        if (vehicle.getStatus() != VehicleStatus.AVAILABLE) {
            showMessage("This car is not available right now.");
            return;
        }

        LocalDate start;
        LocalDate end;
        try {
            start = LocalDate.parse(startDateField.getText().trim());
            end = LocalDate.parse(returnDateField.getText().trim());
        } catch (DateTimeParseException ex) {
            showMessage("Use the format YYYY-MM-DD for both dates.");
            return;
        }
        if (end.isBefore(start)) {
            showMessage("The return date cannot be before the start date.");
            return;
        }

        try {
            if (!vehicleService.isAvailable(vehicle.getId(), start, end)) {
                showMessage("This car is already rented for those dates. Pick another period or another car.");
                return;
            }

            double estimate = rentalService.calculateCost(start, end, vehicle.getDailyPrice());
            int choice = JOptionPane.showConfirmDialog(
                    this,
                    vehicle.getBrand() + " " + vehicle.getModel() + " (" + vehicle.getId() + ")\n"
                            + "From " + start + " to " + end + "\n"
                            + "Price per day: " + String.format("%.2f", vehicle.getDailyPrice()) + "\n"
                            + "Estimated total: " + String.format("%.2f", estimate) + "\n\n"
                            + "Send this request to the employee?",
                    "Send rental request",
                    JOptionPane.YES_NO_OPTION
            );
            if (choice != JOptionPane.YES_OPTION) {
                return;
            }

            RentalRequest request = new RentalRequest(
                    null,
                    customer.getId(),
                    vehicle.getId(),
                    start,
                    end,
                    vehicle.getDailyPrice(),
                    RentalRequestStatus.PENDING,
                    null,
                    null
            );

            RentalRequest created = requestService.createRequest(request);

            refreshRequests();
            JOptionPane.showMessageDialog(
                    this,
                    "Request sent: " + created.getId() + "\n"
                            + "Estimated total: " + String.format("%.2f", estimate) + "\n"
                            + "An employee will approve or reject it."
            );
        } catch (Exception ex) {
            showMessage(ex.getMessage());
        }
    }

    private JPanel buildRequestsCard() {
        JPanel card = new JPanel(new BorderLayout(0, 8));
        card.setOpaque(false);
        card.setPreferredSize(new Dimension(0, 190));

        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setOpaque(false);
        header.add(heading("My requests", "Requests you sent to the employee, and where they stand."), BorderLayout.WEST);

        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> refreshRequests());
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        right.setOpaque(false);
        right.add(refreshButton);
        header.add(right, BorderLayout.EAST);
        card.add(header, BorderLayout.NORTH);

        requestsTable.setFillsViewportHeight(true);
        requestsTable.getColumnModel().getColumn(0).setPreferredWidth(150);
        requestsTable.getColumnModel().getColumn(1).setPreferredWidth(90);
        requestsTable.getColumnModel().getColumn(2).setPreferredWidth(90);
        requestsTable.getColumnModel().getColumn(3).setPreferredWidth(85);
        requestsTable.getColumnModel().getColumn(4).setPreferredWidth(95);
        JScrollPane scroll = new JScrollPane(requestsTable);
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    private void refreshRequests() {
        requestsModel.setRowCount(0);
        if (customer == null) {
            return;
        }
        Map<String, String> carNames = carNames();
        try {
            List<RentalRequest> requests = requestService.getRequestsByCustomer(customer.getId());
            for (int i = requests.size() - 1; i >= 0; i--) {
                RentalRequest request = requests.get(i);
                String car = carNames.get(request.getVehicleId());
                requestsModel.addRow(new Object[]{
                        (car == null ? request.getVehicleId() : car),
                        request.getStartDate(),
                        request.getExpectedReturnDate(),
                        String.format("%.2f", request.getDailyPrice()),
                        request.getStatus() == null ? "" : request.getStatus().name()
                });
            }
        } catch (Exception ignored) {
        }
    }

    private Map<String, String> carNames() {
        Map<String, String> names = new HashMap<>();
        try {
            for (Vehicle vehicle : vehicleService.getAllVehicles()) {
                names.put(vehicle.getId(), vehicle.getBrand() + " " + vehicle.getModel());
            }
        } catch (Exception ignored) {
        }
        return names;
    }

    private ImageIcon imageFor(Vehicle vehicle, int width, int height) {
        ImageIcon icon = loadImage(vehicle.getImage(), width, height);
        return icon == null ? new ImageIcon(drawVehicleArt(vehicle, width, height, typeLabel(vehicle))) : icon;
    }

    private static final Color[] ART_COLORS = {
            new Color(0xD64545), new Color(0x2F6FED), new Color(0x14A08C), new Color(0xF0A63A),
            new Color(0x6B5CA5), new Color(0x4E8A5A), new Color(0xC24E7E), new Color(0x3B6E8F),
            new Color(0xB0662E), new Color(0x5F6B7A), new Color(0x7A8B2F), new Color(0x7E3F4F),
            new Color(0x2D9BC4), new Color(0xA8443C), new Color(0x3E8E5C), new Color(0xD98A3E),
            new Color(0x5A6FD6)
    };

    /** Body colour of the drawn illustration: fixed palette, picked from the vehicle id only. */
    static Color artColor(Vehicle vehicle) {
        String key = vehicle.getId() == null ? "" : vehicle.getId().trim().toUpperCase();
        if (key.isEmpty()) {
            key = (vehicle.getBrand() == null ? "" : vehicle.getBrand())
                    + (vehicle.getModel() == null ? "" : vehicle.getModel());
        }
        return ART_COLORS[Math.floorMod(key.hashCode(), ART_COLORS.length)];
    }

    /**
     * Draws the picture of one car: a flat side view whose colour comes from the
     * vehicle id and whose shape follows the vehicle type. Used whenever the
     * vehicle has no image file, and to make the bundled pictures.
     */
    public static BufferedImage drawVehicleArt(Vehicle vehicle, int width, int height, String typeName) {
        int w = Math.max(width, 32);
        int h = Math.max(height, 18);
        BufferedImage image = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.scale(w / 640.0, h / 360.0);

        Color body = artColor(vehicle);

        g.setPaint(new GradientPaint(0, 0, mix(Color.WHITE, body, 0.10), 0, 360, mix(Color.WHITE, body, 0.03)));
        g.fillRect(0, 0, 640, 360);

        g.setColor(mix(Color.WHITE, body, 0.20));
        g.fillRect(0, 292, 640, 68);

        ArtShape s = shapeFor(typeName);
        double groundY = 292;
        double wheelY = groundY - s.wheelR;

        g.setColor(new Color(0, 0, 0, 36));
        g.fill(new Ellipse2D.Double(s.rearBumperX - 14, groundY - 10, (s.frontBumperX - s.rearBumperX) + 28, 26));

        Area shell = new Area(bodyPath(s));
        double archR = s.wheelR + 6;
        shell.subtract(new Area(new Ellipse2D.Double(s.rearWheelX - archR, wheelY - archR, archR * 2, archR * 2)));
        shell.subtract(new Area(new Ellipse2D.Double(s.frontWheelX - archR, wheelY - archR, archR * 2, archR * 2)));

        g.setColor(body);
        g.fill(shell);

        Shape clip = g.getClip();
        g.clip(shell);
        g.setColor(mix(body, Color.BLACK, 0.16));
        g.fillRect(0, (int) s.bodyBottom - 18, 640, 42);
        g.setColor(new Color(255, 255, 255, 64));
        g.fillRect(0, (int) s.beltY + 1, 640, 8);
        g.setClip(clip);

        double glassRearX = s.cabinRearX + 18;
        double glassFrontX = s.cabinFrontX - 20;
        double glassTopRearX = s.roofRearX + 12;
        double glassTopFrontX = s.roofFrontX - 14;
        Path2D glass = new Path2D.Double();
        glass.moveTo(glassRearX, s.beltY - 6);
        glass.lineTo(glassTopRearX, s.roofY + 12);
        glass.lineTo(glassTopFrontX, s.roofY + 12);
        glass.lineTo(glassFrontX, s.beltY - 6);
        glass.closePath();
        g.setPaint(new GradientPaint(0, (float) s.roofY, new Color(0xEAF2F9), 0, (float) s.beltY, new Color(0xB7CFE3)));
        g.fill(glass);

        double pillarX = glassTopRearX + (glassTopFrontX - glassTopRearX) * 0.45;
        g.setColor(mix(body, Color.BLACK, 0.05));
        g.fill(new RoundRectangle2D.Double(pillarX - 5, s.roofY + 11, 10, s.beltY - s.roofY - 17, 4, 4));

        g.setColor(mix(body, Color.BLACK, 0.20));
        g.setStroke(new BasicStroke(2f));
        double doorX = pillarX + (glassFrontX - pillarX) * 0.55;
        g.draw(new Line2D.Double(doorX, s.beltY + 6, doorX, s.bodyBottom - 10));
        g.setStroke(new BasicStroke(1f));

        g.setColor(mix(body, Color.BLACK, 0.30));
        g.fill(new RoundRectangle2D.Double(pillarX + 10, s.beltY + 16, 26, 7, 6, 6));
        g.fill(new RoundRectangle2D.Double(pillarX + 56, s.beltY + 16, 26, 7, 6, 6));

        g.setColor(new Color(0xFDF6DA));
        g.fill(new RoundRectangle2D.Double(s.frontBumperX - 32, s.hoodY + 12, 25, 13, 8, 8));
        g.setColor(new Color(0xE2574C));
        g.fill(new RoundRectangle2D.Double(s.rearBumperX + 4, s.beltY + 10, 16, 15, 7, 7));

        g.setColor(mix(body, Color.BLACK, 0.10));
        g.fill(new RoundRectangle2D.Double(glassFrontX - 8, s.beltY - 26, 19, 11, 6, 6));

        if (isSuv(typeName)) {
            g.setColor(mix(body, Color.BLACK, 0.24));
            g.fill(new RoundRectangle2D.Double(s.roofRearX + 24, s.roofY - 8,
                    s.roofFrontX - s.roofRearX - 48, 8, 6, 6));
        }

        drawWheel(g, s.rearWheelX, wheelY, s.wheelR);
        drawWheel(g, s.frontWheelX, wheelY, s.wheelR);

        g.dispose();
        return image;
    }

    private static void drawWheel(Graphics2D g, double cx, double cy, double r) {
        g.setColor(new Color(0x2B3038));
        g.fill(new Ellipse2D.Double(cx - r, cy - r, r * 2, r * 2));
        g.setColor(new Color(0xD7DDE4));
        g.fill(new Ellipse2D.Double(cx - r * 0.62, cy - r * 0.62, r * 1.24, r * 1.24));
        g.setColor(new Color(0x8C97A3));
        g.fill(new Ellipse2D.Double(cx - r * 0.3, cy - r * 0.3, r * 0.6, r * 0.6));
    }

    private static boolean isSuv(String typeName) {
        return typeName != null && typeName.toLowerCase().contains("suv");
    }

    private static ArtShape shapeFor(String typeName) {
        String name = typeName == null ? "" : typeName.toLowerCase();
        ArtShape s = new ArtShape();
        if (name.contains("suv")) {
            s.wheelR = 40;
            s.rearWheelX = 172;
            s.frontWheelX = 480;
            s.bodyBottom = 253;
            s.beltY = 186;
            s.hoodY = 196;
            s.roofY = 106;
            s.rearBumperX = 56;
            s.frontBumperX = 586;
            s.cabinRearX = 236;
            s.cabinFrontX = 486;
            s.roofRearX = 300;
            s.roofFrontX = 408;
        } else if (name.contains("economy") || name.contains("hatch") || name.contains("compact")) {
            s.wheelR = 31;
            s.rearWheelX = 190;
            s.frontWheelX = 459;
            s.bodyBottom = 272;
            s.beltY = 204;
            s.hoodY = 212;
            s.roofY = 128;
            s.rearBumperX = 118;
            s.frontBumperX = 521;
            s.cabinRearX = 226;
            s.cabinFrontX = 466;
            s.roofRearX = 276;
            s.roofFrontX = 406;
        } else {
            s.wheelR = 36;
            s.rearWheelX = 174;
            s.frontWheelX = 478;
            s.bodyBottom = 268;
            s.beltY = 200;
            s.hoodY = 208;
            s.roofY = 134;
            s.rearBumperX = 62;
            s.frontBumperX = 578;
            s.cabinRearX = 250;
            s.cabinFrontX = 470;
            s.roofRearX = 300;
            s.roofFrontX = 400;
        }
        return s;
    }

    private static Path2D bodyPath(ArtShape s) {
        double r = 10;
        Path2D.Double p = new Path2D.Double();
        p.moveTo(s.rearBumperX + r, s.bodyBottom);
        p.lineTo(s.frontBumperX - r, s.bodyBottom);
        p.quadTo(s.frontBumperX, s.bodyBottom, s.frontBumperX, s.bodyBottom - r);
        p.lineTo(s.frontBumperX, s.hoodY + 16);
        p.quadTo(s.frontBumperX, s.hoodY, s.frontBumperX - 18, s.hoodY - 2);
        p.lineTo(s.cabinFrontX, s.beltY);
        p.lineTo(s.roofFrontX, s.roofY + 8);
        p.quadTo(s.roofFrontX - 6, s.roofY, s.roofFrontX - 24, s.roofY);
        p.lineTo(s.roofRearX + 18, s.roofY);
        p.quadTo(s.roofRearX + 2, s.roofY, s.roofRearX - 4, s.roofY + 9);
        p.lineTo(s.cabinRearX, s.beltY);
        p.lineTo(s.rearBumperX + 16, s.beltY + 6);
        p.quadTo(s.rearBumperX, s.beltY + 9, s.rearBumperX, s.beltY + 22);
        p.lineTo(s.rearBumperX, s.bodyBottom - r);
        p.quadTo(s.rearBumperX, s.bodyBottom, s.rearBumperX + r, s.bodyBottom);
        p.closePath();
        return p;
    }

    private static Color mix(Color base, Color other, double amount) {
        double keep = 1.0 - amount;
        return new Color(
                (int) Math.round(base.getRed() * keep + other.getRed() * amount),
                (int) Math.round(base.getGreen() * keep + other.getGreen() * amount),
                (int) Math.round(base.getBlue() * keep + other.getBlue() * amount));
    }

    private static final class ArtShape {
        double wheelR;
        double rearWheelX;
        double frontWheelX;
        double bodyBottom;
        double beltY;
        double hoodY;
        double roofY;
        double rearBumperX;
        double frontBumperX;
        double cabinRearX;
        double cabinFrontX;
        double roofRearX;
        double roofFrontX;
    }

    private static ImageIcon loadImage(String path, int width, int height) {
        if (path == null || path.trim().isEmpty()) {
            return null;
        }
        try {
            File file = new File(path.trim());
            if (!file.exists() || file.isDirectory()) {
                return null;
            }
            BufferedImage raw = ImageIO.read(file);
            if (raw == null) {
                return null;
            }
            return new ImageIcon(raw.getScaledInstance(width, height, java.awt.Image.SCALE_SMOOTH));
        } catch (Exception ex) {
            return null;
        }
    }

    private static ImageIcon placeholder(int width, int height) {
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(new Color(0xF1F5F9));
        g.fillRoundRect(0, 0, width, height, 14, 14);
        g.setColor(Theme.BORDER);
        g.drawRoundRect(0, 0, width - 1, height - 1, 14, 14);
        int size = 46;
        UiKit.icon("car", Theme.MUTED, size).paintIcon(null, g, (width - size) / 2, (height - size) / 2);
        g.dispose();
        return new ImageIcon(image);
    }

    private void showMessage(String message) {
        JOptionPane.showMessageDialog(
                this,
                (message == null || message.isEmpty()) ? "Something went wrong." : message,
                "Rent a car",
                JOptionPane.WARNING_MESSAGE
        );
    }

    /** Column that fills the width of the details scroll pane and keeps its own height. */
    private static final class Column extends JPanel implements Scrollable {

        private static final long serialVersionUID = 1L;

        Column() {
            super();
            setOpaque(false);
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 18;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 120;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }

    /** Card holder that takes the width of its scroll pane, so the cards wrap. */
    private static final class CardGrid extends JPanel implements Scrollable {

        CardGrid(LayoutManager layout) {
            super(layout);
            setOpaque(false);
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 18;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 180;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }

    /** Flow layout that wraps its children onto new rows inside a scroll pane. */
    private static final class WrapLayout extends FlowLayout {

        WrapLayout(int align, int hgap, int vgap) {
            super(align, hgap, vgap);
        }

        @Override
        public Dimension preferredLayoutSize(Container target) {
            return layoutSize(target, true);
        }

        @Override
        public Dimension minimumLayoutSize(Container target) {
            Dimension minimum = layoutSize(target, false);
            minimum.width -= (getHgap() + 1);
            return minimum;
        }

        private Dimension layoutSize(Container target, boolean preferred) {
            synchronized (target.getTreeLock()) {
                int targetWidth = target.getSize().width;
                if (targetWidth <= 0 && target.getParent() != null) {
                    targetWidth = target.getParent().getSize().width;
                }
                if (targetWidth <= 0) {
                    targetWidth = Integer.MAX_VALUE;
                }
                int hgap = getHgap();
                int vgap = getVgap();
                Insets insets = target.getInsets();
                int horizontalInsetsAndGap = insets.left + insets.right + (hgap * 2);
                int maxWidth = targetWidth - horizontalInsetsAndGap;

                Dimension dim = new Dimension(0, 0);
                int rowWidth = 0;
                int rowHeight = 0;

                int members = target.getComponentCount();
                for (int i = 0; i < members; i++) {
                    Component member = target.getComponent(i);
                    if (!member.isVisible()) {
                        continue;
                    }
                    Dimension size = preferred ? member.getPreferredSize() : member.getMinimumSize();
                    if (rowWidth + size.width > maxWidth) {
                        addRow(dim, rowWidth, rowHeight);
                        rowWidth = 0;
                        rowHeight = 0;
                    }
                    if (rowWidth != 0) {
                        rowWidth += hgap;
                    }
                    rowWidth += size.width;
                    rowHeight = Math.max(rowHeight, size.height);
                }
                addRow(dim, rowWidth, rowHeight);

                dim.width += horizontalInsetsAndGap;
                dim.height += insets.top + insets.bottom + vgap * 2;

                Container scrollPane = SwingUtilities.getAncestorOfClass(JScrollPane.class, target);
                if (scrollPane != null && target.isValid()) {
                    dim.width -= (hgap + 1);
                }
                return dim;
            }
        }

        private void addRow(Dimension dim, int rowWidth, int rowHeight) {
            dim.width = Math.max(dim.width, rowWidth);
            if (dim.height > 0) {
                dim.height += getVgap();
            }
            dim.height += rowHeight;
        }
    }
}
