package gui;

import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.RenderingHints;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class Theme {

    public static final Color PRIMARY        = new Color(0x2563EB);
    public static final Color PRIMARY_DARK   = new Color(0x1D4ED8);
    public static final Color PRIMARY_SOFT   = new Color(0xEFF4FF);
    public static final Color SIDEBAR_BG     = new Color(0x0F172A);
    public static final Color SIDEBAR_ITEM   = new Color(0x1E293B);
    public static final Color SIDEBAR_TEXT   = new Color(0xCBD5E1);
    public static final Color SIDEBAR_MUTED  = new Color(0x64748B);
    public static final Color BG             = new Color(0xF4F6FB);
    public static final Color CARD           = Color.WHITE;
    public static final Color ZEBRA          = new Color(0xFAFBFD);
    public static final Color TEXT           = new Color(0x0F172A);
    public static final Color MUTED          = new Color(0x64748B);
    public static final Color BORDER         = new Color(0xE2E8F0);
    public static final Color SELECTION      = new Color(0xE8F0FE);
    public static final Color SUCCESS        = new Color(0x16A34A);
    public static final Color WARNING        = new Color(0xD97706);
    public static final Color DANGER         = new Color(0xDC2626);
    public static final Color INFO           = new Color(0x2563EB);
    public static final Color VIOLET         = new Color(0x7C3AED);
    public static final Color TEAL           = new Color(0x0D9488);

    private static final Map<String, Color[]> BADGES = new HashMap<>();
    private static final Set<String> PRIMARY_BUTTONS = new HashSet<>(Arrays.asList(
            "Login", "Add", "Create Rental", "Generate Report", "Update My Profile", "Search", "Save Changes", "Approve",
            "Create account"));
    private static final Set<String> DANGER_BUTTONS = new HashSet<>(Arrays.asList(
            "Delete", "Cancel Rental", "Reject"));

    private static boolean installed = false;
    private static String family = null;

    static {
        BADGES.put("ACTIVE",      new Color[]{new Color(0x15803D), new Color(0xDCFCE7)});
        BADGES.put("AVAILABLE",   new Color[]{new Color(0x15803D), new Color(0xDCFCE7)});
        BADGES.put("COMPLETED",   new Color[]{new Color(0x475569), new Color(0xE2E8F0)});
        BADGES.put("CANCELLED",   new Color[]{new Color(0xB91C1C), new Color(0xFEE2E2)});
        BADGES.put("RENTED",      new Color[]{new Color(0x1D4ED8), new Color(0xDBEAFE)});
        BADGES.put("MAINTENANCE", new Color[]{new Color(0x92400E), new Color(0xFEF3C7)});
        BADGES.put("ADMIN",       new Color[]{new Color(0x6D28D9), new Color(0xEDE9FE)});
        BADGES.put("EMPLOYEE",    new Color[]{new Color(0x1D4ED8), new Color(0xDBEAFE)});
        BADGES.put("CUSTOMER",    new Color[]{new Color(0x0F766E), new Color(0xCCFBF1)});
        BADGES.put("PENDING",     new Color[]{new Color(0xB45309), new Color(0xFEF3C7)});
        BADGES.put("APPROVED",    new Color[]{new Color(0x15803D), new Color(0xDCFCE7)});
        BADGES.put("REJECTED",    new Color[]{new Color(0xB91C1C), new Color(0xFEE2E2)});
    }

    private Theme() {
    }

    public static synchronized void install() {
        if (installed) {
            return;
        }
        installed = true;

        try {
            Class<?> flat = Class.forName("com.formdev.flatlaf.FlatLightLaf");
            flat.getMethod("setup").invoke(null);
        } catch (Throwable ignored) {
            // No extra library on the classpath: fall back to the JDK's Nimbus look,
            // which already draws rounded buttons and fields, then recolour it below.
            try {
                for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                    if ("Nimbus".equals(info.getName())) {
                        UIManager.setLookAndFeel(info.getClassName());
                        break;
                    }
                }
            } catch (Exception second) {
                // keep whatever look and feel the JVM started with
            }
        }

        UIManager.put("nimbusBase", new Color(0x94A3B8));
        UIManager.put("nimbusBlueGrey", new Color(0xD7DEEA));
        UIManager.put("nimbusLightBackground", CARD);
        UIManager.put("nimbusSelectionBackground", SELECTION);
        UIManager.put("nimbusSelectedText", TEXT);
        UIManager.put("nimbusFocus", PRIMARY);
        UIManager.put("control", BG);
        UIManager.put("info", CARD);
        UIManager.put("text", TEXT);

        Font base = plain(13);
        UIManager.put("defaultFont", base);
        UIManager.put("Component.accentColor", PRIMARY);
        UIManager.put("Component.arc", 12);
        UIManager.put("Component.focusWidth", 1);
        UIManager.put("Button.arc", 12);
        UIManager.put("Button.margin", new java.awt.Insets(6, 16, 6, 16));
        UIManager.put("Button.default.background", PRIMARY);
        UIManager.put("Button.default.foreground", CARD);
        UIManager.put("Button.default.borderColor", PRIMARY);
        UIManager.put("Button.default.hoverBackground", PRIMARY_DARK);
        UIManager.put("Button.default.focusedBackground", PRIMARY_DARK);
        UIManager.put("TextComponent.arc", 10);
        UIManager.put("ProgressBar.arc", 10);
        UIManager.put("ScrollBar.thumbArc", 999);
        UIManager.put("ScrollBar.width", 12);
        UIManager.put("ScrollBar.trackArc", 999);
        UIManager.put("Panel.background", BG);
        UIManager.put("OptionPane.background", CARD);
        UIManager.put("OptionPane.messageForeground", TEXT);
        UIManager.put("Label.foreground", TEXT);
        UIManager.put("Label.font", base);
        UIManager.put("Button.font", plain(13));
        UIManager.put("Table.font", plain(13));
        UIManager.put("TableHeader.font", bold(11));
        UIManager.put("Table.background", CARD);
        UIManager.put("Table.foreground", TEXT);
        UIManager.put("Table.rowHeight", 38);
        UIManager.put("Table.showHorizontalLines", false);
        UIManager.put("Table.showVerticalLines", false);
        UIManager.put("Table.gridColor", BORDER);
        UIManager.put("Table.selectionBackground", SELECTION);
        UIManager.put("Table.selectionForeground", TEXT);
        UIManager.put("TableHeader.background", CARD);
        UIManager.put("TableHeader.foreground", MUTED);
        UIManager.put("TableHeader.separatorColor", BORDER);
        UIManager.put("TableHeader.bottomSeparatorColor", BORDER);
        UIManager.put("TextField.font", plain(13));
        UIManager.put("PasswordField.font", plain(13));
        UIManager.put("ComboBox.font", plain(13));
        UIManager.put("TitledBorder.font", bold(12));
        UIManager.put("TitledBorder.titleColor", MUTED);
        UIManager.put("ScrollPane.background", CARD);
    }

    public static String family() {
        if (family == null) {
            List<String> preferred = Arrays.asList(
                    "Segoe UI", "Inter", "Noto Sans", "Carlito", "Roboto", "DejaVu Sans", "Dialog");
            Set<String> available = new HashSet<>(Arrays.asList(
                    GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
            family = "Dialog";
            for (String name : preferred) {
                if (available.contains(name)) {
                    family = name;
                    break;
                }
            }
        }
        return family;
    }

    public static Font font(int style, int size) {
        return new Font(family(), style, size);
    }

    public static Font plain(int size) {
        return font(Font.PLAIN, size);
    }

    public static Font bold(int size) {
        return font(Font.BOLD, size);
    }

    public static JPanel page(Component content) {
        JPanel page = new JPanel(new java.awt.BorderLayout());
        page.setBackground(BG);
        page.setBorder(new EmptyBorder(20, 24, 24, 24));
        page.add(content, java.awt.BorderLayout.CENTER);
        return page;
    }

    public static void applyDeep(Component component) {
        if (component instanceof JTable) {
            styleTable((JTable) component);
        } else if (component instanceof JScrollPane) {
            styleScrollPane((JScrollPane) component);
        } else if (component instanceof JButton) {
            styleButton((JButton) component);
        } else if (component instanceof javax.swing.JTextField) {
            javax.swing.JTextField field = (javax.swing.JTextField) component;
            field.setOpaque(false);
            field.setBorder(new RoundedBorder(BORDER, 10, new java.awt.Insets(7, 10, 7, 10)));
            field.setFont(plain(13));
        }
        if (component instanceof Container) {
            for (Component child : ((Container) component).getComponents()) {
                applyDeep(child);
            }
        }
    }

    public static void styleTable(JTable table) {
        table.setRowHeight(38);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setBackground(CARD);
        table.setForeground(TEXT);
        table.setFont(plain(13));
        table.setSelectionBackground(SELECTION);
        table.setSelectionForeground(TEXT);
        table.setFillsViewportHeight(true);
        table.setBorder(BorderFactory.createEmptyBorder());

        TableCellRenderer renderer = new CellRenderer();
        for (int i = 0; i < table.getColumnModel().getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(renderer);
        }

        JTableHeader header = table.getTableHeader();
        if (header != null) {
            header.setReorderingAllowed(false);
            header.setPreferredSize(new Dimension(0, 40));
            header.setDefaultRenderer(new HeaderRenderer());
            header.setBackground(CARD);
            header.setForeground(MUTED);
        }
    }

    public static void styleScrollPane(JScrollPane scrollPane) {
        scrollPane.setBorder(new LineBorder(BORDER, 1, true));
        scrollPane.getViewport().setBackground(CARD);
        scrollPane.setBackground(CARD);
        scrollPane.setOpaque(true);
    }

    public static void styleButton(JButton button) {
        String text = button.getText() == null ? "" : button.getText().trim();
        button.setFont(plain(13));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setFocusPainted(false);
        button.setOpaque(false);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setBorder(new EmptyBorder(8, 18, 8, 18));
        if (PRIMARY_BUTTONS.contains(text)) {
            button.setForeground(CARD);
            button.setUI(new RoundedButtonUI(PRIMARY, PRIMARY_DARK, CARD));
        } else if (DANGER_BUTTONS.contains(text)) {
            button.setForeground(DANGER);
            button.setUI(new RoundedButtonUI(CARD, new Color(0xFEF2F2), DANGER));
        } else {
            button.setForeground(TEXT);
            button.setUI(new RoundedButtonUI(CARD, BG, BORDER));
        }
    }

    /** Rounded, flat button painting that works on any installed look and feel. */
    private static final class RoundedButtonUI extends javax.swing.plaf.basic.BasicButtonUI {
        private final Color fill;
        private final Color hover;
        private final Color outline;

        RoundedButtonUI(Color fill, Color hover, Color outline) {
            this.fill = fill;
            this.hover = hover;
            this.outline = outline;
        }

        @Override
        public void paint(Graphics graphics, javax.swing.JComponent component) {
            AbstractButton button = (AbstractButton) component;
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color background = fill;
            if (!button.isEnabled()) {
                background = new Color(0xE5E7EB);
            } else if (button.getModel().isPressed()) {
                background = hover.darker();
            } else if (button.getModel().isRollover()) {
                background = hover;
            }
            g.setColor(background);
            g.fillRoundRect(0, 0, component.getWidth(), component.getHeight(), 12, 12);
            g.setColor(background.equals(CARD) ? outline : background);
            g.drawRoundRect(0, 0, component.getWidth() - 1, component.getHeight() - 1, 12, 12);
            g.dispose();
            super.paint(graphics, component);
        }
    }

    /** Rounded outline used by text fields, with a white fill and a focus ring. */
    private static final class RoundedBorder extends javax.swing.border.AbstractBorder {
        private final Color color;
        private final int radius;
        private final java.awt.Insets insets;

        RoundedBorder(Color color, int radius, java.awt.Insets insets) {
            this.color = color;
            this.radius = radius;
            this.insets = insets;
        }

        @Override
        public void paintBorder(Component c, Graphics graphics, int x, int y, int width, int height) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(c.isFocusOwner() ? PRIMARY : color);
            g.drawRoundRect(x, y, width - 1, height - 1, radius, radius);
            g.dispose();
        }

        @Override
        public java.awt.Insets getBorderInsets(Component c) {
            return insets;
        }

        @Override
        public java.awt.Insets getBorderInsets(Component c, java.awt.Insets into) {
            into.set(insets.top, insets.left, insets.bottom, insets.right);
            return into;
        }
    }

    public static String hex(Color color) {
        return String.format("#%02x%02x%02x", color.getRed(), color.getGreen(), color.getBlue());
    }

    public static Border cardBorder() {
        return new LineBorder(BORDER, 1, true);
    }

    static Color[] badge(String value) {
        if (value == null) {
            return null;
        }
        return BADGES.get(value.trim().toUpperCase());
    }

    private static final class HeaderRenderer extends DefaultTableCellRenderer {
        HeaderRenderer() {
            setOpaque(true);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                boolean focused, int row, int column) {
            JLabel label = (JLabel) super.getTableCellRendererComponent(
                    table, value, selected, focused, row, column);
            label.setOpaque(true);
            label.setBackground(CARD);
            label.setForeground(MUTED);
            label.setFont(bold(11));
            label.setBorder(new EmptyBorder(0, 12, 0, 12));
            label.setText(value == null ? "" : value.toString().toUpperCase());
            return label;
        }
    }

    private static final class CellRenderer extends DefaultTableCellRenderer {
        private Color badgeBackground;
        private Color badgeForeground;

        CellRenderer() {
            setOpaque(false);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                boolean focused, int row, int column) {
            super.getTableCellRendererComponent(table, value, selected, focused, row, column);
            setOpaque(false);
            setBackground(selected ? SELECTION : (row % 2 == 0 ? CARD : ZEBRA));
            setFont(plain(13));
            setBorder(new EmptyBorder(0, 12, 0, 12));

            String text = value == null ? "" : value.toString();
            Color[] pill = badge(text);
            badgeBackground = pill == null ? null : pill[1];
            badgeForeground = pill == null ? null : pill[0];

            setText(text);
            if (value instanceof Number) {
                setHorizontalAlignment(RIGHT);
            } else {
                setHorizontalAlignment(LEFT);
            }
            setForeground(pill == null ? TEXT : pill[0]);
            if (pill != null) {
                setBorder(new EmptyBorder(0, 16, 0, 10));
                setFont(plain(12));
            }
            setToolTipText(text.isEmpty() ? null : text);
            return this;
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color background = isBackgroundSet() ? getBackground() : CARD;
            g.setColor(background);
            g.fillRect(0, 0, getWidth(), getHeight());
            g.setColor(BORDER);
            g.fillRect(0, getHeight() - 1, getWidth(), 1);

            if (badgeBackground != null) {
                int textWidth = getFontMetrics(getFont()).stringWidth(getText());
                int width = textWidth + 14;
                int height = 24;
                int x = getInsets().left - 6;
                int y = (getHeight() - height) / 2;
                g.setColor(badgeBackground);
                g.fillRoundRect(x, y, width, height, height, height);
            }
            g.dispose();

            Color foreground = getForeground();
            if (badgeForeground != null) {
                setForeground(badgeForeground);
            }
            super.paintComponent(graphics);
            setForeground(foreground);
        }
    }
}
