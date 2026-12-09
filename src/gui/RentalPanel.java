package gui;

import model.Rental;
import model.RentalRequest;
import model.RentalStatus;
import model.Role;
import model.User;
import repository.RentalRepository;
import repository.RentalRequestRepository;
import service.AuthService;
import service.RentalRequestService;
import service.RentalService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class RentalPanel extends JPanel {
    private final RentalService rentalService;
    private final RentalRequestService requestService;

    private final JTextField customerIdField = new JTextField(12);
    private final JTextField vehicleIdField = new JTextField(12);
    private final JTextField employeeIdField = new JTextField(12);
    private final JTextField startDateField = new JTextField(12);
    private final JTextField expectedReturnField = new JTextField(12);
    private final JTextField dailyPriceField = new JTextField(12);
    private final JLabel totalCostValueLabel = new JLabel("0.0");

    private final JButton createButton = new JButton("Create Rental");
    private final JButton updateButton = new JButton("Update Rental");
    private final JButton returnButton = new JButton("Return Vehicle");
    private final JButton cancelButton = new JButton("Cancel Rental");
    private final JButton clearButton = new JButton("Clear");

    private final DefaultTableModel tableModel;
    private final JTable rentalTable;
    private final DefaultTableModel requestsModel;
    private final JTable requestsTable;
    private final JButton approveButton = new JButton("Approve");
    private final JButton rejectButton = new JButton("Reject");
    private final JButton refreshRequestsButton = new JButton("Refresh");

    public RentalPanel(RentalService rentalService) {
        if (rentalService == null) {
            throw new IllegalArgumentException("RentalService cannot be null");
        }
        this.rentalService = rentalService;
        this.requestService = new RentalRequestService(new RentalRequestRepository(), rentalService);

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        startDateField.setText(LocalDate.now().toString());
        expectedReturnField.setText(LocalDate.now().plusDays(1).toString());

        add(buildFormPanel(), BorderLayout.NORTH);

        String[] columns = {
                "ID",
                "Customer ID",
                "Vehicle ID",
                "Employee ID",
                "Start Date",
                "Expected Return",
                "Actual Return",
                "Daily Price",
                "Total Cost",
                "Status"
        };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        rentalTable = new JTable(tableModel);
        rentalTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        String[] requestColumns = {
                "Request ID",
                "Customer ID",
                "Vehicle ID",
                "Start Date",
                "Expected Return",
                "Daily Price",
                "Requested"
        };
        requestsModel = new DefaultTableModel(requestColumns, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        requestsTable = new JTable(requestsModel);
        requestsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel center = new JPanel(new BorderLayout(0, 10));
        center.setOpaque(false);
        center.add(new JScrollPane(rentalTable), BorderLayout.CENTER);
        if (canManageRequests()) {
            center.add(buildRequestsPanel(), BorderLayout.SOUTH);
        }
        add(center, BorderLayout.CENTER);

        add(buildActionsPanel(), BorderLayout.SOUTH);

        attachListeners();
        refreshTable();
        recalculatePreviewCost();
        if (canManageRequests()) {
            refreshRequestsTable();
        }
    }

    private JPanel buildFormPanel() {
        JPanel formPanel = new JPanel(new GridLayout(4, 4, 8, 8));
        formPanel.setBorder(BorderFactory.createTitledBorder("Rental Details"));

        formPanel.add(new JLabel("Customer ID:"));
        formPanel.add(customerIdField);

        formPanel.add(new JLabel("Vehicle ID:"));
        formPanel.add(vehicleIdField);

        formPanel.add(new JLabel("Employee ID:"));
        formPanel.add(employeeIdField);

        formPanel.add(new JLabel("Daily Price:"));
        formPanel.add(dailyPriceField);

        formPanel.add(new JLabel("Start Date (YYYY-MM-DD):"));
        formPanel.add(startDateField);

        formPanel.add(new JLabel("Expected Return (YYYY-MM-DD):"));
        formPanel.add(expectedReturnField);

        formPanel.add(new JLabel("Estimated Total Cost:"));
        formPanel.add(totalCostValueLabel);

        formPanel.add(new JLabel(""));
        formPanel.add(new JLabel(""));

        return formPanel;
    }

    private JPanel buildActionsPanel() {
        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        actionsPanel.add(createButton);
        actionsPanel.add(updateButton);
        actionsPanel.add(returnButton);
        actionsPanel.add(cancelButton);
        actionsPanel.add(clearButton);
        return actionsPanel;
    }

    private JPanel buildRequestsPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createTitledBorder("Rental Requests From Customers"));
        panel.setPreferredSize(new Dimension(0, 240));

        JLabel hint = new JLabel("A customer sends a request from the Vehicles page. Approving it creates the rental and marks the car as rented.");
        hint.setFont(Theme.plain(12));
        hint.setForeground(Theme.MUTED);
        panel.add(hint, BorderLayout.NORTH);

        panel.add(new JScrollPane(requestsTable), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        actions.setOpaque(false);
        actions.add(approveButton);
        actions.add(rejectButton);
        actions.add(refreshRequestsButton);
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    private static boolean canManageRequests() {
        User current = AuthService.getInstance().getCurrentUser();
        return current != null && current.getRole() == Role.EMPLOYEE;
    }

    private String currentEmployeeId() {
        User current = AuthService.getInstance().getCurrentUser();
        if (current == null || current.getId() == null || current.getId().trim().isEmpty()) {
            return "EMP-DEFAULT";
        }
        return current.getId().trim();
    }

    private void handleApproveRequest() {
        String requestId = getSelectedRequestId();
        if (requestId == null) {
            showError("Please select a pending request first.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Approve request " + requestId + " and create the rental?",
                "Confirm Approval",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            Rental created = requestService.approveRequest(requestId, currentEmployeeId());
            refreshTable();
            refreshRequestsTable();
            JOptionPane.showMessageDialog(this, "Request approved. Rental created: " + created.getId());
        } catch (Exception ex) {
            refreshRequestsTable();
            showError(ex.getMessage());
        }
    }

    private void handleRejectRequest() {
        String requestId = getSelectedRequestId();
        if (requestId == null) {
            showError("Please select a pending request first.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Reject request " + requestId + "?",
                "Confirm Rejection",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            requestService.rejectRequest(requestId, currentEmployeeId());
            refreshRequestsTable();
            JOptionPane.showMessageDialog(this, "Request rejected: " + requestId);
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private String getSelectedRequestId() {
        int selectedRow = requestsTable.getSelectedRow();
        if (selectedRow < 0) {
            return null;
        }
        Object value = requestsModel.getValueAt(selectedRow, 0);
        return value == null ? null : String.valueOf(value);
    }

    public void refreshRequestsTable() {
        requestsModel.setRowCount(0);
        try {
            for (RentalRequest request : requestService.getPendingRequests()) {
                Object[] row = {
                        request.getId(),
                        request.getCustomerId(),
                        request.getVehicleId(),
                        request.getStartDate(),
                        request.getExpectedReturnDate(),
                        String.format("%.2f", request.getDailyPrice()),
                        request.getCreatedAt() == null ? "-" : request.getCreatedAt().toLocalDate().toString()
                };
                requestsModel.addRow(row);
            }
        } catch (Exception ignored) {
        }
    }

    private void attachListeners() {
        DocumentListener costListener = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                recalculatePreviewCost();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                recalculatePreviewCost();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                recalculatePreviewCost();
            }
        };

        startDateField.getDocument().addDocumentListener(costListener);
        expectedReturnField.getDocument().addDocumentListener(costListener);
        dailyPriceField.getDocument().addDocumentListener(costListener);

        rentalTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                populateFormFromSelectedRow();
            }
        });

        createButton.addActionListener(e -> handleCreateRental());
        updateButton.addActionListener(e -> handleUpdateRental());
        returnButton.addActionListener(e -> handleReturnVehicle());
        cancelButton.addActionListener(e -> handleCancelRental());
        clearButton.addActionListener(e -> clearForm());
        approveButton.addActionListener(e -> handleApproveRequest());
        rejectButton.addActionListener(e -> handleRejectRequest());
        refreshRequestsButton.addActionListener(e -> refreshRequestsTable());
    }

    private void recalculatePreviewCost() {
        try {
            LocalDate start = LocalDate.parse(startDateField.getText().trim());
            LocalDate expected = LocalDate.parse(expectedReturnField.getText().trim());
            double price = Double.parseDouble(dailyPriceField.getText().trim());
            double cost = rentalService.calculateCost(start, expected, price);
            totalCostValueLabel.setText(String.format("%.2f", cost));
        } catch (DateTimeParseException ex) {
            totalCostValueLabel.setText("0.00");
        } catch (NumberFormatException ex) {
            totalCostValueLabel.setText("0.00");
        } catch (IllegalArgumentException ex) {
            totalCostValueLabel.setText("0.00");
        }
    }

    private void populateFormFromSelectedRow() {
        int selectedRow = rentalTable.getSelectedRow();
        if (selectedRow < 0) {
            return;
        }
        customerIdField.setText(String.valueOf(tableModel.getValueAt(selectedRow, 1)));
        vehicleIdField.setText(String.valueOf(tableModel.getValueAt(selectedRow, 2)));
        employeeIdField.setText(String.valueOf(tableModel.getValueAt(selectedRow, 3)));
        startDateField.setText(String.valueOf(tableModel.getValueAt(selectedRow, 4)));
        expectedReturnField.setText(String.valueOf(tableModel.getValueAt(selectedRow, 5)));
        dailyPriceField.setText(String.valueOf(tableModel.getValueAt(selectedRow, 7)));
        totalCostValueLabel.setText(String.valueOf(tableModel.getValueAt(selectedRow, 8)));
    }

    private void handleCreateRental() {
        try {
            String customerId = customerIdField.getText().trim();
            String vehicleId = vehicleIdField.getText().trim();
            String employeeId = employeeIdField.getText().trim();
            LocalDate startDate = LocalDate.parse(startDateField.getText().trim());
            LocalDate expectedReturnDate = LocalDate.parse(expectedReturnField.getText().trim());
            double dailyPrice = Double.parseDouble(dailyPriceField.getText().trim());

            Rental rental = new Rental(
                    null,
                    customerId,
                    vehicleId,
                    employeeId,
                    startDate,
                    expectedReturnDate,
                    null,
                    dailyPrice,
                    0.0,
                    RentalStatus.ACTIVE
            );

            Rental created = rentalService.createRental(rental);

            refreshTable();
            clearForm();
            JOptionPane.showMessageDialog(this, "Rental created: " + created.getId());
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void handleUpdateRental() {
        String selectedId = getSelectedRentalId();
        if (selectedId == null) {
            showError("Please select a rental row first.");
            return;
        }

        try {
            String customerId = customerIdField.getText().trim();
            String vehicleId = vehicleIdField.getText().trim();
            String employeeId = employeeIdField.getText().trim();
            LocalDate newStartDate = LocalDate.parse(startDateField.getText().trim());
            LocalDate newExpectedReturnDate = LocalDate.parse(expectedReturnField.getText().trim());
            double newDailyPrice = Double.parseDouble(dailyPriceField.getText().trim());

            Rental rentalToUpdate = new Rental(
                    selectedId,
                    customerId,
                    vehicleId,
                    employeeId,
                    newStartDate,
                    newExpectedReturnDate,
                    null,
                    newDailyPrice,
                    0.0,
                    RentalStatus.ACTIVE
            );

            rentalService.updateRental(rentalToUpdate);
            refreshTable();
            JOptionPane.showMessageDialog(this, "Rental updated: " + selectedId);
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void handleReturnVehicle() {
        String selectedId = getSelectedRentalId();
        if (selectedId == null) {
            showError("Please select a rental row first.");
            return;
        }

        String dateInput = JOptionPane.showInputDialog(
                this,
                "Enter actual return date (YYYY-MM-DD):",
                LocalDate.now().toString()
        );
        if (dateInput == null) {
            return;
        }

        try {
            LocalDate actualReturnDate = LocalDate.parse(dateInput.trim());
            Rental returned = rentalService.returnVehicle(selectedId, actualReturnDate);
            refreshTable();
            JOptionPane.showMessageDialog(
                    this,
                    "Vehicle returned. Final cost: " + String.format("%.2f", returned.getTotalCost())
            );
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void handleCancelRental() {
        String selectedId = getSelectedRentalId();
        if (selectedId == null) {
            showError("Please select a rental row first.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Cancel rental " + selectedId + "?",
                "Confirm Cancellation",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            rentalService.cancelRental(selectedId);
            refreshTable();
            JOptionPane.showMessageDialog(this, "Rental cancelled: " + selectedId);
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private String getSelectedRentalId() {
        int selectedRow = rentalTable.getSelectedRow();
        if (selectedRow < 0) {
            return null;
        }
        return String.valueOf(tableModel.getValueAt(selectedRow, 0));
    }

    public void refreshTable() {
        tableModel.setRowCount(0);
        List<Rental> rentals = rentalService.getAllRentals();
        for (Rental r : rentals) {
            Object[] row = {
                    r.getId(),
                    r.getCustomerId(),
                    r.getVehicleId(),
                    r.getEmployeeId(),
                    r.getStartDate(),
                    r.getExpectedReturnDate(),
                    r.getActualReturnDate() == null ? "-" : r.getActualReturnDate(),
                    r.getDailyPrice(),
                    String.format("%.2f", r.getTotalCost()),
                    r.getStatus()
            };
            tableModel.addRow(row);
        }
    }

    private void clearForm() {
        customerIdField.setText("");
        vehicleIdField.setText("");
        employeeIdField.setText("");
        startDateField.setText(LocalDate.now().toString());
        expectedReturnField.setText(LocalDate.now().plusDays(1).toString());
        dailyPriceField.setText("");
        totalCostValueLabel.setText("0.00");
        rentalTable.clearSelection();
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(
                this,
                (message == null || message.isEmpty()) ? "Operation failed" : message,
                "Error",
                JOptionPane.ERROR_MESSAGE
        );
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            RentalRepository repository = new RentalRepository("rentals.txt");
            RentalService service = new RentalService(repository);

            JFrame frame = new JFrame("Rental Management");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(950, 550);
            frame.setLocationRelativeTo(null);
            frame.add(new RentalPanel(service));
            frame.setVisible(true);
        });
    }
}
