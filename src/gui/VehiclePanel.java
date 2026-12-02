package gui;

import model.Vehicle;
import model.VehicleStatus;
import service.VehicleService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class VehiclePanel extends JPanel {

    private final VehicleService vehicleService = new VehicleService();
    private final JTextField idField;

    private final JTextField brandField;
    private final JTextField modelField;
    private final JTextField yearField;
    private final JTextField priceField;
    private final JTextField typeIdField;
    private final JTextField searchBrandField;
    private final JTextField searchTypeField;
    private final JTextField maxPriceField;

    private final JComboBox<VehicleStatus> statusBox;
    private JTable vehicleTable;
    private final DefaultTableModel tableModel;

    public VehiclePanel() {
        setLayout(new BorderLayout(10, 10));

        JPanel inputPanel = new JPanel(new GridLayout(4, 4, 5, 5));

        idField = new JTextField();
        brandField = new JTextField();
        modelField = new JTextField();
        yearField = new JTextField();
        priceField = new JTextField();
        typeIdField = new JTextField();

        statusBox = new JComboBox<>(VehicleStatus.values());

        inputPanel.add(new JLabel("Vehicle ID:"));
        inputPanel.add(idField);

        inputPanel.add(new JLabel("Brand:"));
        inputPanel.add(brandField);

        inputPanel.add(new JLabel("Model:"));
        inputPanel.add(modelField);

        inputPanel.add(new JLabel("Year:"));
        inputPanel.add(yearField);

        inputPanel.add(new JLabel("Daily Price:"));
        inputPanel.add(priceField);

        inputPanel.add(new JLabel("Type ID:"));
        inputPanel.add(typeIdField);

        inputPanel.add(new JLabel("Status:"));
        inputPanel.add(statusBox);

        JButton addButton = new JButton("Add");
        JButton updateButton = new JButton("Update");
        JButton deleteButton = new JButton("Delete");
        JButton statusButton = new JButton("Change Status");

        inputPanel.add(addButton);
        inputPanel.add(updateButton);
        inputPanel.add(deleteButton);
        inputPanel.add(statusButton);

        add(inputPanel, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
                new String[]{
                    "ID", "Brand", "Model", "Year",
                    "Daily Price", "Type ID", "Status"
                }, 0
        );

        vehicleTable = new JTable(tableModel);
        add(new JScrollPane(vehicleTable), BorderLayout.CENTER);

        JPanel searchPanel = new JPanel(new FlowLayout());

        searchBrandField = new JTextField(8);
        searchTypeField = new JTextField(8);
        maxPriceField = new JTextField(7);

        JButton searchButton = new JButton("Search");
        JButton showAllButton = new JButton("Show All");

        searchPanel.add(new JLabel("Brand:"));
        searchPanel.add(searchBrandField);

        searchPanel.add(new JLabel("Type ID:"));
        searchPanel.add(searchTypeField);

        searchPanel.add(new JLabel("Max Price:"));
        searchPanel.add(maxPriceField);

        searchPanel.add(searchButton);
        searchPanel.add(showAllButton);

        add(searchPanel, BorderLayout.SOUTH);

        addButton.addActionListener(e -> addVehicle());
        updateButton.addActionListener(e -> updateVehicle());
        deleteButton.addActionListener(e -> deleteVehicle());
        statusButton.addActionListener(e -> changeStatus());
        searchButton.addActionListener(e -> searchVehicles());
        showAllButton.addActionListener(e -> loadVehicles());

        vehicleTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()
                    && vehicleTable.getSelectedRow() != -1) {
                fillFields();
            }
        });

        loadVehicles();
    }

    private void addVehicle() {
        try {
            Vehicle vehicle = readVehicle();

            vehicleService.addVehicle(vehicle);JOptionPane.showMessageDialog(this, "Vehicle added successfully");
            clearFields();
            loadVehicles();

        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void updateVehicle() {
        try {
            Vehicle vehicle = readVehicle();

            vehicleService.updateVehicle(vehicle);

            JOptionPane.showMessageDialog(this, "Vehicle updated successfully");
            clearFields();
            loadVehicles();

        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void deleteVehicle() {
        try {
            String id = idField.getText().trim();

            if (id.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Enter Vehicle ID");
                return;
            }

            int choice = JOptionPane.showConfirmDialog(
                    this,
                    "Are you sure you want to delete this vehicle?",
                    "Confirm Delete",
                    JOptionPane.YES_NO_OPTION
            );

            if (choice == JOptionPane.YES_OPTION) {
                boolean deleted = vehicleService.deleteVehicle(id);

                if (deleted) {
                    JOptionPane.showMessageDialog(this, "Vehicle deleted");
                } else {
                    JOptionPane.showMessageDialog(this, "Vehicle was not deleted");
                }

                clearFields();
                loadVehicles();
            }

        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void changeStatus() {
        try {
            String id = idField.getText().trim();
            VehicleStatus status = (VehicleStatus) statusBox.getSelectedItem();

            if (id.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Select a vehicle first");
                return;
            }

          vehicleService.updateVehicleStatus(id, status);

               JOptionPane.showMessageDialog(this, "Status updated");

            loadVehicles();

        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void searchVehicles() {
        try {
            String brand = searchBrandField.getText().trim();
            String typeId = searchTypeField.getText().trim();

            double maxPrice = 0;

            if (!maxPriceField.getText().trim().isEmpty()) {
                maxPrice = Double.parseDouble(maxPriceField.getText().trim());
            }

            List<Vehicle> vehicles =
                    vehicleService.searchVehicles(brand, typeId, maxPrice);

            displayVehicles(vehicles);

        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void loadVehicles() {
        try {
            List<Vehicle> vehicles = vehicleService.getAllVehicles();
            displayVehicles(vehicles);

        } catch (Exception ex) {
            showError(ex);
        }
    }

    private Vehicle readVehicle() {
        String id = idField.getText().trim();
        String brand = brandField.getText().trim();
        String model = modelField.getText().trim();

        int year = Integer.parseInt(yearField.getText().trim());
        double price = Double.parseDouble(priceField.getText().trim());

        String typeId = typeIdField.getText().trim();
        VehicleStatus status = (VehicleStatus) statusBox.getSelectedItem();

        return new Vehicle(id, brand, model, year, price, typeId, status);
    }

    private void displayVehicles(List<Vehicle> vehicles) {
        tableModel.setRowCount(0);

        for (Vehicle v : vehicles) {
            tableModel.addRow(new Object[]{
                v.getId(),
                v.getBrand(),
                v.getModel(),
                v.getYear(),
                v.getDailyPrice(),
                v.getTypeId(),
                v.getStatus()
            });
        }
    }private void fillFields() {
        int row = vehicleTable.getSelectedRow();

        idField.setText(tableModel.getValueAt(row, 0).toString());
        brandField.setText(tableModel.getValueAt(row, 1).toString());
        modelField.setText(tableModel.getValueAt(row, 2).toString());
        yearField.setText(tableModel.getValueAt(row, 3).toString());
        priceField.setText(tableModel.getValueAt(row, 4).toString());
        typeIdField.setText(tableModel.getValueAt(row, 5).toString());

        statusBox.setSelectedItem(
                VehicleStatus.valueOf(tableModel.getValueAt(row, 6).toString())
        );

        idField.setEditable(false);
    }

    private void clearFields() {
        idField.setText("");
        brandField.setText("");
        modelField.setText("");
        yearField.setText("");
        priceField.setText("");
        typeIdField.setText("");

        statusBox.setSelectedIndex(0);
        idField.setEditable(true);
        vehicleTable.clearSelection();
    }

    private void showError(Exception ex) {
        JOptionPane.showMessageDialog(
                this,
                ex.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
