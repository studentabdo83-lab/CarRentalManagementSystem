package gui;

import model.User;
import service.UserService;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;

public class MyProfilePanel extends JPanel {

    private final User user;
    private final UserService userService = new UserService();
    private final Runnable onSaved;

    private final JTextField txtName = new JTextField();
    private final JTextField txtUsername = new JTextField();
    private final JTextField txtPhone = new JTextField();
    private final JTextField txtEmail = new JTextField();
    private final JPasswordField txtPassword = new JPasswordField();
    private final JLabel statusLabel = new JLabel(" ");
    private final JLabel identityName = new JLabel();
    private final JLabel identityHandle = new JLabel();
    private final JPanel avatarHolder = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));

    public MyProfilePanel(User user) {
        this(user, null);
    }

    public MyProfilePanel(User user, Runnable onSaved) {
        this.user = user;
        this.onSaved = onSaved;

        setLayout(new BorderLayout(0, 18));
        setOpaque(false);

        JLabel title = new JLabel("My Profile");
        title.setFont(Theme.bold(24));
        title.setForeground(Theme.TEXT);
        add(title, BorderLayout.NORTH);

        UiKit.CardPanel card = new UiKit.CardPanel(new BorderLayout(30, 0));
        card.setBorder(new EmptyBorder(28, 30, 28, 30));
        card.add(buildIdentity(), BorderLayout.WEST);
        card.add(buildForm(), BorderLayout.CENTER);

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.add(card, BorderLayout.NORTH);
        add(wrap, BorderLayout.CENTER);

        fillFields();
    }

    private JPanel buildIdentity() {
        JPanel identity = new JPanel(new BorderLayout());
        identity.setOpaque(false);
        identity.setPreferredSize(new Dimension(230, 0));

        JPanel stack = new JPanel();
        stack.setOpaque(false);
        stack.setLayout(new BoxLayout(stack, BoxLayout.Y_AXIS));

        avatarHolder.setOpaque(false);
        avatarHolder.setAlignmentX(Component.LEFT_ALIGNMENT);
        stack.add(avatarHolder);
        stack.add(Box.createVerticalStrut(14));

        identityName.setFont(Theme.bold(18));
        identityName.setForeground(Theme.TEXT);
        identityName.setAlignmentX(Component.LEFT_ALIGNMENT);
        stack.add(identityName);
        stack.add(Box.createVerticalStrut(6));

        identityHandle.setFont(Theme.plain(12));
        identityHandle.setForeground(Theme.MUTED);
        identityHandle.setAlignmentX(Component.LEFT_ALIGNMENT);
        stack.add(identityHandle);
        stack.add(Box.createVerticalStrut(12));

        JPanel pillRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        pillRow.setOpaque(false);
        pillRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        pillRow.add(UiKit.pill(user.getRole().toString(), Theme.PRIMARY_DARK, Theme.PRIMARY_SOFT));
        stack.add(pillRow);

        stack.add(Box.createVerticalStrut(18));
        JLabel note = new JLabel("<html>Your own account details.<br>Changes are saved to the users file.</html>");
        note.setFont(Theme.plain(11));
        note.setForeground(Theme.MUTED);
        note.setAlignmentX(Component.LEFT_ALIGNMENT);
        stack.add(note);

        identity.add(stack, BorderLayout.NORTH);
        return identity;
    }

    private JPanel buildForm() {
        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));

        JLabel sectionTitle = new JLabel("Account details");
        sectionTitle.setFont(Theme.bold(15));
        sectionTitle.setForeground(Theme.TEXT);
        sectionTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(sectionTitle);
        form.add(Box.createVerticalStrut(4));

        JLabel hint = new JLabel("Edit any field and press Save Changes to update your account.");
        hint.setFont(Theme.plain(12));
        hint.setForeground(Theme.MUTED);
        hint.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(hint);
        form.add(Box.createVerticalStrut(18));

        form.add(fieldRow("Name", txtName));
        form.add(fieldRow("Username", txtUsername));
        form.add(fieldRow("Phone", txtPhone));
        form.add(fieldRow("Email", txtEmail));
        form.add(fieldRow("Password", txtPassword));
        form.add(fieldRow("Role", roleValue()));

        JLabel rules = new JLabel("Phone: 11 digits. A new password needs 8+ characters with an uppercase letter, a lowercase letter and a digit.");
        rules.setFont(Theme.plain(11));
        rules.setForeground(Theme.MUTED);
        rules.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(Box.createVerticalStrut(4));
        form.add(rules);

        statusLabel.setFont(Theme.bold(12));
        statusLabel.setForeground(Theme.MUTED);
        statusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(Box.createVerticalStrut(14));
        form.add(statusLabel);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actions.setOpaque(false);
        actions.setAlignmentX(Component.LEFT_ALIGNMENT);
        JButton save = new JButton("Save Changes");
        save.addActionListener(e -> saveChanges());
        JButton reset = new JButton("Reset");
        reset.addActionListener(e -> {
            fillFields();
            showStatus("Changes discarded.", Theme.MUTED);
        });
        actions.add(save);
        actions.add(reset);
        form.add(Box.createVerticalStrut(10));
        form.add(actions);
        form.add(Box.createVerticalGlue());
        return form;
    }

    private JPanel roleValue() {
        JPanel value = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        value.setOpaque(false);
        JLabel role = new JLabel(user.getRole().toString());
        role.setFont(Theme.bold(13));
        role.setForeground(Theme.TEXT);
        value.add(role);
        JLabel fixed = new JLabel("cannot be changed");
        fixed.setFont(Theme.plain(11));
        fixed.setForeground(Theme.MUTED);
        value.add(fixed);
        return value;
    }

    private JPanel fieldRow(String label, JComponent field) {
        JPanel row = new JPanel(new BorderLayout(16, 0));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
        row.setBorder(new EmptyBorder(6, 0, 6, 0));

        JLabel name = new JLabel(label);
        name.setFont(Theme.plain(12));
        name.setForeground(Theme.MUTED);
        name.setPreferredSize(new Dimension(110, 24));

        row.add(name, BorderLayout.WEST);
        row.add(field, BorderLayout.CENTER);
        return row;
    }

    private void fillFields() {
        txtName.setText(text(user.getName()));
        txtUsername.setText(text(user.getUsername()));
        txtPhone.setText(text(user.getPhone()));
        txtEmail.setText(text(user.getEmail()));
        txtPassword.setText(text(user.getPassword()));
        identityName.setText(text(user.getName()));
        identityHandle.setText("@" + text(user.getUsername()));
        refreshAvatar();
    }

    private void refreshAvatar() {
        avatarHolder.removeAll();
        avatarHolder.add(new UiKit.Avatar(user.getName(), Theme.PRIMARY, 84));
        avatarHolder.revalidate();
        avatarHolder.repaint();
    }

    private void saveChanges() {
        String password = new String(txtPassword.getPassword()).trim();
        boolean passwordChanged = !password.equals(text(user.getPassword()));
        User updated = new User(
                user.getId(),
                txtName.getText().trim(),
                txtUsername.getText().trim(),
                password,
                txtPhone.getText().trim(),
                txtEmail.getText().trim(),
                user.getRole());
        try {
            userService.updateProfile(updated, passwordChanged);
        } catch (IllegalArgumentException ex) {
            showStatus(ex.getMessage(), Theme.DANGER);
            return;
        }

        user.setName(updated.getName());
        user.setUsername(updated.getUsername());
        user.setPassword(updated.getPassword());
        user.setPhone(updated.getPhone());
        user.setEmail(updated.getEmail());

        fillFields();
        showStatus("Profile saved. Your account details are up to date.", Theme.SUCCESS);
        if (onSaved != null) {
            onSaved.run();
        }
    }

    private void showStatus(String message, Color color) {
        statusLabel.setText(message == null || message.trim().isEmpty() ? " " : message);
        statusLabel.setForeground(color);
    }

    private String text(String value) {
        return value == null ? "" : value;
    }
}
