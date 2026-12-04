package gui;

import model.Rental;
import model.Vehicle;
import model.VehicleStatus;

import service.ReportService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class ReportPanel extends JPanel {

    private ReportService reportService;

    private JComboBox<String> reportTypeCombo;
    private JTextField startDateField;
    private JTextField endDateField;
    private JTextField idField;
    private JComboBox<VehicleStatus> statusCombo;

    private JLabel startDateLabel;
    private JLabel endDateLabel;
    private JLabel idLabel;
    private JLabel statusLabel;

    private JButton generateButton;
    private JButton clearButton;

    private JTable reportTable;
    private DefaultTableModel tableModel;

    public ReportPanel() {

        reportService = new ReportService();

        setLayout(new BorderLayout(10, 10));

        JPanel selectionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        reportTypeCombo = new JComboBox<>(new String[]{"Rentals by Date", "Rentals by Customer", "Rentals by Vehicle", "Vehicles by Status", "Revenue Report"});

        selectionPanel.add(new JLabel("Report Type:"));
        selectionPanel.add(reportTypeCombo);

        JPanel filtersPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        startDateLabel = new JLabel("Start Date:");
        startDateField = new JTextField(10);

        endDateLabel = new JLabel("End Date:");
        endDateField = new JTextField(10);

        idLabel = new JLabel("ID:");
        idField = new JTextField(12);

        statusLabel = new JLabel("Vehicle Status:");
        statusCombo = new JComboBox<>(VehicleStatus.values());

        filtersPanel.add(startDateLabel);
        filtersPanel.add(startDateField);

        filtersPanel.add(endDateLabel);
        filtersPanel.add(endDateField);

        filtersPanel.add(idLabel);
        filtersPanel.add(idField);

        filtersPanel.add(statusLabel);
        filtersPanel.add(statusCombo);

        generateButton = new JButton("Generate Report");
        clearButton = new JButton("Clear");

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));

        buttonPanel.add(generateButton);
        buttonPanel.add(clearButton);


        JPanel topPanel = new JPanel();

        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));

        topPanel.add(selectionPanel);
        topPanel.add(filtersPanel);
        topPanel.add(buttonPanel);

        add(topPanel, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new String[]{"ID", "Customer ID", "Vehicle ID", "Vehicle", "Date / Year", "Status", "Total Cost / Daily Price"}, 0)
        {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        reportTable = new JTable(tableModel);

        JScrollPane scrollPane = new JScrollPane(reportTable);

        add(scrollPane, BorderLayout.CENTER);

        reportTypeCombo.addActionListener(e -> updateFields());

        generateButton.addActionListener(e -> generateReport());

        clearButton.addActionListener(e -> clearFields());

        updateFields();
    }

    private void updateFields() {

        String selectedReport = (String) reportTypeCombo.getSelectedItem();

        boolean showDates = selectedReport.equals("Rentals by Date") || selectedReport.equals("Revenue Report");

        boolean showId = selectedReport.equals("Rentals by Customer") || selectedReport.equals("Rentals by Vehicle");

        boolean showStatus = selectedReport.equals("Vehicles by Status");

        startDateLabel.setVisible(showDates);
        startDateField.setVisible(showDates);

        endDateLabel.setVisible(showDates);
        endDateField.setVisible(showDates);

        idLabel.setVisible(showId);
        idField.setVisible(showId);

        statusLabel.setVisible(showStatus);
        statusCombo.setVisible(showStatus);

        revalidate();
        repaint();
    }

    private void generateReport() {

        tableModel.setRowCount(0);

        String selectedReport = (String) reportTypeCombo.getSelectedItem();

        try {

            switch (selectedReport) {

                case "Rentals by Date": {

                    LocalDate start = readStartDate();
                    LocalDate end = readEndDate();

                    validateDates(start, end);

                    List<Rental> rentals = reportService.getRentalsByDate(start, end);

                    displayRentals(rentals);

                    break;
                }

                case "Rentals by Customer": {

                    String customerId = idField.getText().trim();

                    requireText(customerId, "Customer ID");

                    List<Rental> rentals = reportService.getRentalsByCustomer(customerId);

                    displayRentals(rentals);

                    break;
                }

                case "Rentals by Vehicle": {

                    String vehicleId = idField.getText().trim();

                    requireText(vehicleId, "Vehicle ID");

                    List<Rental> rentals = reportService.getRentalsByVehicle(vehicleId);

                    displayRentals(rentals);

                    break;
                }

                case "Vehicles by Status": {

                    VehicleStatus status = (VehicleStatus) statusCombo.getSelectedItem();

                    List<Vehicle> vehicles = reportService.getVehiclesByStatus(status);

                    displayVehicles(vehicles);

                    break;
                }

                case "Revenue Report": {

                    LocalDate start = readStartDate();
                    LocalDate end = readEndDate();

                    validateDates(start, end);

                    double revenue = reportService.getRevenueReport(start, end);
                    tableModel.addRow(new Object[]{
                            "Total Revenue",
                            "",
                            "",
                            "",
                            start + " to " + end,
                            "",
                            String.format("%.2f", revenue)
                    });
                    break;
                }
            }

            if (tableModel.getRowCount() == 0) {
                JOptionPane.showMessageDialog(this, "No results found.", "Report",JOptionPane.INFORMATION_MESSAGE);
            }

        }
        catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this,e.getMessage(),"Invalid input",JOptionPane.WARNING_MESSAGE);
        }
        catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error reading data files.","Report error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void displayRentals(List<Rental> rentals) {

        for (Rental rental : rentals) {
            tableModel.addRow(new Object[]{
                    rental.getId(),rental.getCustomerId(), rental.getVehicleId(), "",
                    rental.getStartDate(), rental.getStatus(), rental.getTotalCost()
            });
        }
    }

    private void displayVehicles(List<Vehicle> vehicles) {

        for (Vehicle vehicle : vehicles) {
            tableModel.addRow(new Object[]{
                    vehicle.getId(),"","", vehicle.getBrand() + " " + vehicle.getModel(),
                    vehicle.getYear(), vehicle.getStatus(),vehicle.getDailyPrice()
            });
        }
    }

    private LocalDate readStartDate() {
        return parseDate(startDateField.getText(),"Start Date");
    }

    private LocalDate readEndDate() {
        return parseDate(endDateField.getText(),"End Date");
    }

    private LocalDate parseDate(String text, String fieldName) {

        requireText(text, fieldName);

        try {
            return LocalDate.parse(text.trim());
        }
        catch (DateTimeParseException e) {
            throw new IllegalArgumentException(fieldName +" must use YYYY-MM-DD format.");
        }
    }

    private void validateDates(LocalDate start, LocalDate end) {
        if (start.isAfter(end)) {
            throw new IllegalArgumentException("Start Date cannot be after End Date.");
        }
    }


    private void requireText(String text, String fieldName) {
        if (text == null || text.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " is required.");
        }
    }

    private void clearFields() {

        startDateField.setText("");
        endDateField.setText("");
        idField.setText("");

        tableModel.setRowCount(0);

        reportTypeCombo.setSelectedIndex(0);

        statusCombo.setSelectedIndex(0);
    }
}
