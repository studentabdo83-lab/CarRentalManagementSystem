package gui;

import model.Rental;
import model.RentalStatus;
import model.User;
import model.Vehicle;
import model.VehicleStatus;
import model.VehicleType;
import repository.RentalRepository;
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
import javax.swing.JTextField;
import javax.swing.Scrollable;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.awt.Rectangle;
import java.awt.RenderingHints;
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

    public CustomerVehiclesPanel(User customer) {
        this.customer = customer;

        setLayout(new BorderLayout(0, 16));
        setOpaque(false);

        add(buildToolbar(), BorderLayout.NORTH);

        UiKit.CardPanel listCard = new UiKit.CardPanel(new BorderLayout(0, 14));
        listCard.setBorder(new EmptyBorder(18, 20, 18, 20));
        listCard.add(heading("Cars", "Click a car to see its details and rent it."), BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(cardsPanel);
        scroll.setBorder(new LineBorder(Theme.BORDER, 1, true));
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        listCard.add(scroll, BorderLayout.CENTER);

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

    private JPanel buildToolbar() {
        UiKit.CardPanel card = new UiKit.CardPanel(new BorderLayout(0, 12));
        card.setBorder(new EmptyBorder(18, 20, 18, 20));

        card.add(heading("Find a car", "Search by brand or by the most you want to pay per day."),
                BorderLayout.NORTH);

        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        row.setOpaque(false);

        JButton searchButton = new JButton("Search");
        JButton showAllButton = new JButton("Show All");

        row.add(new JLabel("Brand:"));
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

    private JPanel buildDetailsCard() {
        UiKit.CardPanel card = new UiKit.CardPanel(new BorderLayout(0, 14));
        card.setBorder(new EmptyBorder(18, 20, 18, 20));
        card.setPreferredSize(new Dimension(380, 0));

        card.add(heading("Car details", "Pick a car from the list."), BorderLayout.NORTH);

        JPanel details = new JPanel();
        details.setOpaque(false);
        details.setLayout(new BoxLayout(details, BoxLayout.Y_AXIS));

        detailsImage.setAlignmentX(Component.LEFT_ALIGNMENT);
        detailsImage.setIcon(placeholder(300, 169));
        details.add(detailsImage);
        details.add(Box.createVerticalStrut(14));

        details.add(detailRow("Brand", brandValue));
        details.add(detailRow("Model", modelValue));
        details.add(detailRow("Year", yearValue));
        details.add(detailRow("Type", typeValue));
        details.add(detailRow("Price per day", priceValue));
        details.add(detailRow("Status", statusValue));

        JScrollPane detailsScroll = new JScrollPane(details);
        detailsScroll.setBorder(null);
        detailsScroll.setOpaque(false);
        detailsScroll.getViewport().setOpaque(false);
        detailsScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        detailsScroll.getVerticalScrollBar().setUnitIncrement(18);
        card.add(detailsScroll, BorderLayout.CENTER);

        JPanel booking = new JPanel();
        booking.setOpaque(false);
        booking.setLayout(new BoxLayout(booking, BoxLayout.Y_AXIS));

        booking.add(fieldLabel("Start date (YYYY-MM-DD)"));
        booking.add(Box.createVerticalStrut(4));
        startDateField.setAlignmentX(Component.LEFT_ALIGNMENT);
        startDateField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        booking.add(startDateField);
        booking.add(Box.createVerticalStrut(10));

        booking.add(fieldLabel("Return date (YYYY-MM-DD)"));
        booking.add(Box.createVerticalStrut(4));
        returnDateField.setAlignmentX(Component.LEFT_ALIGNMENT);
        returnDateField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        booking.add(returnDateField);
        booking.add(Box.createVerticalStrut(12));

        booking.add(detailRow("Estimated total", totalValue));
        booking.add(Box.createVerticalStrut(12));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        actions.setOpaque(false);
        actions.add(rentButton);
        booking.add(actions);

        card.add(booking, BorderLayout.SOUTH);

        return card;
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
            String brand = searchBrandField.getText().trim();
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

            List<Vehicle> found = vehicleService.searchVehicles(brand, "", maxPrice);
            vehicles = new ArrayList<>();
            for (Vehicle vehicle : found) {
                if (availableOnlyBox.isSelected() && vehicle.getStatus() != VehicleStatus.AVAILABLE) {
                    continue;
                }
                vehicles.add(vehicle);
            }
            displayVehicles();
        } catch (Exception ex) {
            showMessage(ex.getMessage());
        }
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
        card.setBorder(new EmptyBorder(10, 10, 12, 10));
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
            card.setBorder(new LineBorder(Theme.PRIMARY, 2, true));
        }
        return card;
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
                ((JPanel) card).setBorder(new EmptyBorder(10, 10, 12, 10));
            }
            card.repaint();
        }
        int index = indexOfSelected();
        if (index >= 0) {
            Component card = cardsPanel.getComponent(index);
            if (card instanceof JPanel) {
                ((JPanel) card).setBorder(new LineBorder(Theme.PRIMARY, 2, true));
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
            detailsImage.setIcon(placeholder(300, 169));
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

        detailsImage.setIcon(imageFor(vehicle, 300, 169));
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
                            + "Confirm this rental?",
                    "Confirm rental",
                    JOptionPane.YES_NO_OPTION
            );
            if (choice != JOptionPane.YES_OPTION) {
                return;
            }

            Rental rental = new Rental(
                    null,
                    customer.getId(),
                    vehicle.getId(),
                    "SELF-SERVICE",
                    start,
                    end,
                    null,
                    vehicle.getDailyPrice(),
                    0.0,
                    RentalStatus.ACTIVE
            );

            Rental created = rentalService.createRental(rental);

            loadVehicles();
            JOptionPane.showMessageDialog(
                    this,
                    "Rental confirmed: " + created.getId() + "\n"
                            + "Total cost: " + String.format("%.2f", created.getTotalCost())
            );
        } catch (Exception ex) {
            showMessage(ex.getMessage());
        }
    }

    private ImageIcon imageFor(Vehicle vehicle, int width, int height) {
        ImageIcon icon = loadImage(vehicle.getImage(), width, height);
        return icon == null ? placeholder(width, height) : icon;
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
