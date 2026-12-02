package gui;
import model.User;
import service.UserService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import model.Role;

public class UserFrame extends JFrame {
    private UserService userService = new UserService();
    private User currentUser;

    private JTable userTable;
    private  DefaultTableModel tableModel;
    private JTextField txtId, txtName, txtUsername, txtPhone, txtEmail, txtSearch;
    private JPasswordField txtPassword;
    private JComboBox<Role> cmbRole;
    private JButton btnAdd, btnUpdate, btnDelete, btnClear, btnSearch, btnShowAll;

    public UserFrame(User currentUser) {
        this.currentUser = currentUser;

        setTitle("User Management");
        setSize(800, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout(10, 10));
        ((JPanel) getContentPane()).setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        String [] columns={"ID" , "Name" , "username" ,"phone" ,"Email" ,"Role"};
        tableModel = new DefaultTableModel(columns, 0);
        userTable = new JTable(tableModel);
        add(new JScrollPane(userTable), BorderLayout.CENTER);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        txtSearch = new JTextField(15);
        btnSearch = new JButton("Search");
        btnShowAll = new JButton("Show All");
        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(txtSearch);
        searchPanel.add(btnSearch);
        searchPanel.add(btnShowAll);

        JPanel formPanel = new JPanel(new GridLayout(4, 4, 15, 8));
        txtId = new JTextField();
        txtName = new JTextField();
        txtUsername = new JTextField();
        txtPassword = new JPasswordField();
        txtPhone = new JTextField();
        txtEmail = new JTextField();
        cmbRole = new JComboBox<>(Role.values());

        formPanel.add(new JLabel("ID:")); formPanel.add(txtId);
        formPanel.add(new JLabel("Name:")); formPanel.add(txtName);
        formPanel.add(new JLabel("Username:")); formPanel.add(txtUsername);
        formPanel.add(new JLabel("Password:")); formPanel.add(txtPassword);
        formPanel.add(new JLabel("Phone:")); formPanel.add(txtPhone);
        formPanel.add(new JLabel("Email:")); formPanel.add(txtEmail);
        formPanel.add(new JLabel("Role:")); formPanel.add(cmbRole);

        JPanel btnPanel = new JPanel(new FlowLayout());
        btnAdd = new JButton("Add");
        btnUpdate = new JButton("Update");
        btnDelete = new JButton("Delete");
        btnClear = new JButton("Clear");
        btnPanel.add(btnAdd);
        btnPanel.add(btnUpdate);
        btnPanel.add(btnDelete);
        btnPanel.add(btnClear);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(searchPanel, BorderLayout.NORTH);
        topPanel.add(formPanel, BorderLayout.CENTER);
        topPanel.add(btnPanel, BorderLayout.SOUTH);
        add(topPanel, BorderLayout.NORTH);

        applyPermissions();
        if (currentUser.getRole() == Role.ADMIN) {
            loadTable(userService.getAllUsers());
        } else {
            loadTable(List.of(currentUser));
        }
        userTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = userTable.getSelectedRow();
                if (row != -1) {
                    String id = tableModel.getValueAt(row, 0).toString();
                    User selected = userService.findUserById(id);
                    if (selected != null) {
                        fillForm(selected);
                    }
                }
            }
        });

        btnAdd.addActionListener(e -> {
            try {
                User newUser = getUserFromForm();
                userService.addUser(newUser);
                loadTable(userService.getAllUsers());
                clearForm();
                JOptionPane.showMessageDialog(this, "User added successfully!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnUpdate.addActionListener(e -> {
            try {
                User user = getUserFromForm();
                if (currentUser.getRole() == Role.ADMIN) {
                    userService.updateUser(user);
                    loadTable(userService.getAllUsers());
                } else {
                    userService.updateProfile(user);
                    loadTable(List.of(user));
                }
                JOptionPane.showMessageDialog(this, "Updated successfully!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnDelete.addActionListener(e -> {
            String id = txtId.getText().trim();
            if (id.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Select a user from the table first!");
                return;
            }
            int confirm = JOptionPane.showConfirmDialog(this, "Delete user " + id + "?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                try {
                    userService.deleteUser(id);
                    loadTable(userService.getAllUsers());
                    clearForm();
                    JOptionPane.showMessageDialog(this, "User deleted!");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        btnClear.addActionListener(e -> {
            if (currentUser.getRole() == Role.ADMIN) {
                clearForm();
            } else {
                fillForm(userService.findUserById(currentUser.getId()));
            }
        });

        btnSearch.addActionListener(e -> loadTable(userService.searchUsers(txtSearch.getText())));
        btnShowAll.addActionListener(e -> {
            txtSearch.setText("");
            loadTable(userService.getAllUsers());
        });
    }

    private void loadTable(List<User> list) {
        tableModel.setRowCount(0);
        for (User u : list) {
            tableModel.addRow(new Object[]{
                    u.getId(), u.getName(), u.getUsername(), u.getPhone(), u.getEmail(), u.getRole()
            });
        }
    }

    private User getUserFromForm() {
        return new User(
                txtId.getText().trim(),
                txtName.getText().trim(),
                txtUsername.getText().trim(),
                new String(txtPassword.getPassword()).trim(),
                txtPhone.getText().trim(),
                txtEmail.getText().trim(),
                (Role) cmbRole.getSelectedItem()
        );
    }

    private void fillForm(User u) {
        txtId.setText(u.getId());
        txtId.setEditable(false);
        txtName.setText(u.getName());
        txtUsername.setText(u.getUsername());
        txtPassword.setText(u.getPassword());
        txtPhone.setText(u.getPhone());
        txtEmail.setText(u.getEmail());
        cmbRole.setSelectedItem(u.getRole());
    }

    private void clearForm() {
        txtId.setText("");
        txtId.setEditable(true);
        txtName.setText("");
        txtUsername.setText("");
        txtPassword.setText("");
        txtPhone.setText("");
        txtEmail.setText("");
        cmbRole.setSelectedIndex(0);
        userTable.clearSelection();
    }

    private void applyPermissions() {
        if (currentUser.getRole() != Role.ADMIN) {
            btnAdd.setVisible(false);
            btnDelete.setVisible(false);
            txtSearch.setEnabled(false);
            btnSearch.setEnabled(false);
            btnShowAll.setEnabled(false);
            cmbRole.setEnabled(false);
            btnUpdate.setText("Update My Profile");
            fillForm(currentUser);
        }

    }

}
