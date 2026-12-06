package gui;

import javax.swing.*;
import java.awt.*;
import model.User;
public class ProfilePanal extends JPanel {

    public ProfilePanal(User user) {
        setLayout(new BorderLayout());
        setBackground(new Color(245, 247, 250));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("My Profile");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        add(title, BorderLayout.NORTH);

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JLabel nameLabel = new JLabel("Name: " + user.getUsername());
        JLabel passLabel = new JLabel("Password: " + user.getPassword());

        nameLabel.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        passLabel.setFont(new Font("Segoe UI", Font.PLAIN, 18));

        card.add(nameLabel);
        card.add(Box.createVerticalStrut(15));
        card.add(passLabel);

        JPanel center = new JPanel(new FlowLayout(FlowLayout.LEFT));
        center.setBackground(new Color(245, 247, 250));
        center.add(card);

        add(center, BorderLayout.CENTER);
    }
}
