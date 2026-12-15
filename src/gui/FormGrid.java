package gui;

import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;

public final class FormGrid {

    private FormGrid() {
    }

    public static JPanel panel(int columns) {
        JPanel grid = new JPanel(new GridLayout(0, columns, 20, 14));
        grid.setOpaque(false);
        return grid;
    }

    public static JPanel row() {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 14));
        row.setOpaque(false);
        return row;
    }

    public static JPanel cell(String labelText, Component field) {
        return cell(new JLabel(labelText), field, 240);
    }

    public static JPanel cell(JLabel label, Component field) {
        return cell(label, field, 240);
    }

    public static JPanel cell(String labelText, Component field, int width) {
        return cell(new JLabel(labelText), field, width);
    }

    public static JPanel cell(JLabel label, Component field, int width) {
        JPanel cell = new JPanel(new BorderLayout(0, 6));
        cell.setOpaque(false);
        cell.setPreferredSize(new Dimension(width, 56));

        label.setFont(Theme.plain(12));
        label.setForeground(Theme.MUTED);

        cell.add(label, BorderLayout.NORTH);
        cell.add(field, BorderLayout.CENTER);
        return cell;
    }

    public static void add(JPanel grid, String labelText, Component field) {
        grid.add(cell(labelText, field));
    }

    public static JPanel buttonRow(Component... buttons) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        row.setOpaque(false);
        for (Component button : buttons) {
            row.add(button);
        }
        return row;
    }
}
