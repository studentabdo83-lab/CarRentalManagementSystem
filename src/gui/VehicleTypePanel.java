package gui;

import model.VehicleType;
import service.VehicleTypeService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class VehicleTypePanel extends JPanel {

    private final VehicleTypeService typeService =
            new VehicleTypeService();

    private JTextField idField;
    private JTextField nameField;
    private JTextField descriptionField;

    private JTable typeTable;
    private DefaultTableModel tableModel;

    public VehicleTypePanel() {
        setLayout(new BorderLayout(10, 10));

        JPanel inputPanel = new JPanel(new GridLayout(2, 3, 5, 5));

        idField = new JTextField();
        nameField = new JTextField();
        descriptionField = new JTextField();

        inputPanel.add(new JLabel("Type ID:"));
        inputPanel.add(new JLabel("Type Name:"));
        inputPanel.add(new JLabel("Description:"));

        inputPanel.add(idField);
        inputPanel.add(nameField);
        inputPanel.add(descriptionField);

        add(inputPanel, BorderLayout.NORTH);

        JPanel buttonPanel = new JPanel();

        JButton addButton = new JButton("Add");
        JButton updateButton = new JButton("Update");
        JButton deleteButton = new JButton("Delete");
        JButton showAllButton = new JButton("Show All");

        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(showAllButton);

        tableModel = new DefaultTableModel(
                new String[]{"ID", "Name", "Description"}, 0
        );

        typeTable = new JTable(tableModel);

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.add(buttonPanel, BorderLayout.NORTH);
        centerPanel.add(new JScrollPane(typeTable), BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);

        addButton.addActionListener(e -> addType());
        updateButton.addActionListener(e -> updateType());
        deleteButton.addActionListener(e -> deleteType());
        showAllButton.addActionListener(e -> loadTypes());

        typeTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()
                    && typeTable.getSelectedRow() != -1) {
                fillFields();
            }
        });

        loadTypes();
    }

    private void addType() {
        try {
            VehicleType type = readType();

            typeService.addVehicleType(type);

            JOptionPane.showMessageDialog(this, "Type added successfully");

            clearFields();
            loadTypes();

        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void updateType() {
        try {
            VehicleType type = readType();

            boolean updated = typeService.updateVehicleType(type);

            if (updated) {
                JOptionPane.showMessageDialog(this, "Type updated");
            } else {
                JOptionPane.showMessageDialog(this, "Type was not updated");
            }

            clearFields();
            loadTypes();

        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void deleteType() {
        try {
            String id = idField.getText().trim();

            if (id.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Enter Type ID");
                return;
            }

            int choice = JOptionPane.showConfirmDialog(
                    this,
                    "Are you sure you want to delete this type?",
                    "Confirm Delete",
                    JOptionPane.YES_NO_OPTION
            );

            if (choice == JOptionPane.YES_OPTION) {
                boolean deleted = typeService.deleteVehicleType(id);if (deleted) {
                    JOptionPane.showMessageDialog(this, "Type deleted");
                } else {
                    JOptionPane.showMessageDialog(
                            this,
                            "Type cannot be deleted or was not found"
                    );
                }

                clearFields();
                loadTypes();
            }

        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void loadTypes() {
        try {
            List<VehicleType> types = typeService.getAllVehicleTypes();

            tableModel.setRowCount(0);

            for (VehicleType type : types) {
                tableModel.addRow(new Object[]{
                    type.getId(),
                    type.getName(),
                    type.getDescription()
                });
            }

        } catch (Exception ex) {
            showError(ex);
        }
    }

    private VehicleType readType() {
        String id = idField.getText().trim();
        String name = nameField.getText().trim();
        String description = descriptionField.getText().trim();

        return new VehicleType(id, name, description);
    }

    private void fillFields() {
        int row = typeTable.getSelectedRow();

        idField.setText(tableModel.getValueAt(row, 0).toString());
        nameField.setText(tableModel.getValueAt(row, 1).toString());
        descriptionField.setText(tableModel.getValueAt(row, 2).toString());

        idField.setEditable(false);
    }

    private void clearFields() {
        idField.setText("");
        nameField.setText("");
        descriptionField.setText("");

        idField.setEditable(true);
        typeTable.clearSelection();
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
