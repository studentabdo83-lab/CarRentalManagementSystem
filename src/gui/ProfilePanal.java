package gui;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import model.User;

public class ProfilePanal extends JPanel {

    public ProfilePanal(User user) {
        setLayout(new BorderLayout(0, 18));
        setOpaque(false);

        JLabel title = new JLabel("My Profile");
        title.setFont(Theme.bold(24));
        title.setForeground(Theme.TEXT);
        add(title, BorderLayout.NORTH);

        UiKit.CardPanel card = new UiKit.CardPanel(new BorderLayout(24, 0));
        card.setBorder(new EmptyBorder(28, 30, 28, 30));

        JPanel identity = new JPanel();
        identity.setOpaque(false);
        identity.setLayout(new BoxLayout(identity, BoxLayout.Y_AXIS));
        identity.add(new UiKit.Avatar(user.getName(), Theme.PRIMARY, 84));
        identity.add(Box.createVerticalStrut(14));
        JLabel name = new JLabel(user.getName());
        name.setFont(Theme.bold(18));
        name.setForeground(Theme.TEXT);
        name.setAlignmentX(Component.LEFT_ALIGNMENT);
        identity.add(name);
        identity.add(Box.createVerticalStrut(6));
        JLabel handle = new JLabel("@" + user.getUsername());
        handle.setFont(Theme.plain(12));
        handle.setForeground(Theme.MUTED);
        handle.setAlignmentX(Component.LEFT_ALIGNMENT);
        identity.add(handle);
        identity.add(Box.createVerticalStrut(12));
        JPanel pillRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        pillRow.setOpaque(false);
        pillRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        pillRow.add(UiKit.pill(user.getRole().toString(), Theme.PRIMARY_DARK, Theme.PRIMARY_SOFT));
        identity.add(pillRow);
        identity.setPreferredSize(new Dimension(220, 0));
        card.add(identity, BorderLayout.WEST);

        JPanel details = new JPanel();
        details.setOpaque(false);
        details.setLayout(new BoxLayout(details, BoxLayout.Y_AXIS));
        JLabel sectionTitle = new JLabel("Account details");
        sectionTitle.setFont(Theme.bold(15));
        sectionTitle.setForeground(Theme.TEXT);
        sectionTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        details.add(sectionTitle);
        details.add(Box.createVerticalStrut(16));
        details.add(row("Name", user.getName()));
        details.add(row("Username", user.getUsername()));
        details.add(row("Role", user.getRole().toString()));
        details.add(row("Phone", user.getPhone()));
        details.add(row("Email", user.getEmail()));
        details.add(row("Password", user.getPassword()));
        details.add(Box.createVerticalGlue());
        card.add(details, BorderLayout.CENTER);

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.add(card, BorderLayout.NORTH);
        add(wrap, BorderLayout.CENTER);
    }

    private JPanel row(String label, String value) {
        JPanel row = new JPanel(new BorderLayout(16, 0));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        row.setBorder(new EmptyBorder(6, 0, 6, 0));

        JLabel name = new JLabel(label);
        name.setFont(Theme.plain(12));
        name.setForeground(Theme.MUTED);
        name.setPreferredSize(new Dimension(110, 24));

        JLabel text = new JLabel(value == null ? "-" : value);
        text.setFont(Theme.bold(13));
        text.setForeground(Theme.TEXT);

        row.add(name, BorderLayout.WEST);
        row.add(text, BorderLayout.CENTER);
        return row;
    }
}
