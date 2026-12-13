package gui;

import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

/** Small visual building blocks used by the redesigned screens. */
public final class UiKit {

    private UiKit() {
    }

    public static Icon icon(String name, Color color, int size) {
        return new VectorIcon(name, color, size);
    }

    public static JLabel title(String text) {
        JLabel label = new JLabel(text);
        label.setFont(Theme.bold(22));
        label.setForeground(Theme.TEXT);
        return label;
    }

    public static JLabel muted(String text, int size) {
        JLabel label = new JLabel(text);
        label.setFont(Theme.plain(size));
        label.setForeground(Theme.MUTED);
        return label;
    }

    public static JLabel pill(String text, Color foreground, Color background) {
        return new PillLabel(text, foreground, background);
    }

    /** White rounded surface used for every card. */
    public static class CardPanel extends JPanel {
        private final int arc;

        public CardPanel() {
            this(new BorderLayout(), 16);
        }

        public CardPanel(LayoutManager layout) {
            this(layout, 16);
        }

        public CardPanel(LayoutManager layout, int arc) {
            super(layout);
            this.arc = arc;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(Theme.CARD);
            g.fill(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1f, getHeight() - 1f, arc, arc));
            g.setColor(Theme.BORDER);
            g.setStroke(new BasicStroke(1f));
            g.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1f, getHeight() - 1f, arc, arc));
            g.dispose();
            super.paintComponent(graphics);
        }
    }

    /** KPI card: tinted icon, big number, caption, and an optional click action. */
    public static class StatCard extends CardPanel {
        private final Color tint;
        private final boolean clickable;
        private boolean hover;
        private Runnable action;

        public StatCard(String iconName, Color tint, String value, String caption) {
            this(iconName, tint, value, caption, null);
        }

        public StatCard(String iconName, Color tint, String value, String caption, String hint) {
            super(new BorderLayout(22, 0), 18);
            this.tint = tint;
            this.clickable = hint != null;
            setBorder(new EmptyBorder(22, 26, 22, 26));

            JPanel badgeHolder = new JPanel(new java.awt.GridBagLayout());
            badgeHolder.setOpaque(false);
            badgeHolder.add(badge(iconName));
            add(badgeHolder, BorderLayout.WEST);

            JPanel text = new JPanel();
            text.setOpaque(false);
            text.setLayout(new javax.swing.BoxLayout(text, javax.swing.BoxLayout.Y_AXIS));

            JLabel valueLabel = new JLabel(value);
            valueLabel.setFont(Theme.bold(40));
            valueLabel.setForeground(Theme.TEXT);
            valueLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

            JLabel captionLabel = new JLabel(caption);
            captionLabel.setFont(Theme.plain(13));
            captionLabel.setForeground(Theme.MUTED);
            captionLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

            text.add(javax.swing.Box.createVerticalGlue());
            text.add(valueLabel);
            text.add(javax.swing.Box.createVerticalStrut(4));
            text.add(captionLabel);
            if (clickable) {
                JLabel hintLabel = new JLabel(hint);
                hintLabel.setFont(Theme.bold(11));
                hintLabel.setForeground(tint);
                hintLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
                text.add(javax.swing.Box.createVerticalStrut(12));
                text.add(hintLabel);
            }
            text.add(javax.swing.Box.createVerticalGlue());
            add(text, BorderLayout.CENTER);

            if (clickable) {
                JLabel arrow = new JLabel(icon("arrow", tint, 24));
                arrow.setVerticalAlignment(JLabel.CENTER);
                add(arrow, BorderLayout.EAST);
                listen(this);
            }
        }

        public void setAction(Runnable action) {
            this.action = action;
        }

        public boolean isClickable() {
            return clickable;
        }

        private JComponent badge(String iconName) {
            JComponent badge = new JComponent() {
                @Override
                protected void paintComponent(Graphics graphics) {
                    Graphics2D g = (Graphics2D) graphics.create();
                    g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g.setColor(new Color(tint.getRed(), tint.getGreen(), tint.getBlue(), 28));
                    g.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                    g.dispose();
                    icon(iconName, tint, 30).paintIcon(this, graphics, (getWidth() - 30) / 2, (getHeight() - 30) / 2);
                }
            };
            badge.setPreferredSize(new Dimension(64, 64));
            badge.setMinimumSize(new Dimension(64, 64));
            badge.setMaximumSize(new Dimension(64, 64));
            return badge;
        }

        private void listen(Component component) {
            component.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            component.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    setHover(true);
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    setHover(getMousePosition(true) != null);
                }

                @Override
                public void mouseClicked(MouseEvent e) {
                    if (action != null) {
                        action.run();
                    }
                }
            });
            if (component instanceof Container) {
                for (Component child : ((Container) component).getComponents()) {
                    listen(child);
                }
            }
        }

        private void setHover(boolean value) {
            if (hover != value) {
                hover = value;
                repaint();
            }
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            if (!hover) {
                return;
            }
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(new Color(tint.getRed(), tint.getGreen(), tint.getBlue(), 16));
            g.fill(new RoundRectangle2D.Float(1f, 1f, getWidth() - 2f, getHeight() - 2f, 18, 18));
            g.setColor(tint);
            g.setStroke(new BasicStroke(2f));
            g.draw(new RoundRectangle2D.Float(1f, 1f, getWidth() - 2f, getHeight() - 2f, 18, 18));
            g.dispose();
        }
    }

    /** Square icon-only button used in the header bar. */
    public static class IconButton extends JButton {
        private final String iconName;
        private final int iconSize;
        private boolean hover;

        public IconButton(String iconName, int iconSize) {
            this.iconName = iconName;
            this.iconSize = iconSize;
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(iconSize + 18, iconSize + 18));
            setMaximumSize(new Dimension(iconSize + 18, iconSize + 18));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hover = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hover = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (hover) {
                g.setColor(Theme.BG);
                g.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            }
            g.dispose();
            icon(iconName, Theme.TEXT, iconSize).paintIcon(this, graphics,
                    (getWidth() - iconSize) / 2, (getHeight() - iconSize) / 2);
        }
    }

    /** Round avatar with initials. */
    public static class Avatar extends JComponent {
        private final String initials;
        private final Color color;
        private final int size;

        public Avatar(String name, Color color, int size) {
            this.initials = initials(name);
            this.color = color;
            this.size = size;
            setPreferredSize(new Dimension(size, size));
            setMinimumSize(new Dimension(size, size));
            setMaximumSize(new Dimension(size, size));
        }

        private static String initials(String name) {
            if (name == null || name.trim().isEmpty()) {
                return "?";
            }
            String[] parts = name.trim().split("\\s+");
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < parts.length && i < 2; i++) {
                if (!parts[i].isEmpty()) {
                    sb.append(Character.toUpperCase(parts[i].charAt(0)));
                }
            }
            return sb.length() == 0 ? "?" : sb.toString();
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 46));
            g.fillOval(0, 0, size - 1, size - 1);
            g.setColor(color);
            g.setFont(Theme.bold(Math.max(11, size / 3)));
            FontMetrics fm = g.getFontMetrics();
            int x = (size - fm.stringWidth(initials)) / 2;
            int y = (size - fm.getHeight()) / 2 + fm.getAscent();
            g.drawString(initials, x, y);
            g.dispose();
        }
    }

    /** Sidebar entry with icon, hover and active states. */
    public static class SidebarButton extends JButton {
        private final String iconName;
        private boolean active;
        private boolean hover;

        public SidebarButton(String text, String iconName) {
            super(text);
            this.iconName = iconName;
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setFont(Theme.plain(13));
            setForeground(Theme.SIDEBAR_TEXT);
            setHorizontalAlignment(LEFT);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(0, 16, 0, 12));
            setPreferredSize(new Dimension(208, 44));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
            setAlignmentX(Component.LEFT_ALIGNMENT);
            addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseEntered(java.awt.event.MouseEvent e) {
                    hover = true;
                    repaint();
                }

                @Override
                public void mouseExited(java.awt.event.MouseEvent e) {
                    hover = false;
                    repaint();
                }
            });
        }

        public void setActive(boolean active) {
            this.active = active;
            setFont(active ? Theme.bold(13) : Theme.plain(13));
            setForeground(active ? Color.WHITE : Theme.SIDEBAR_TEXT);
            repaint();
        }

        public boolean isActive() {
            return active;
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (active) {
                g.setColor(Theme.PRIMARY);
                g.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            } else if (hover) {
                g.setColor(Theme.SIDEBAR_ITEM);
                g.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            }
            Color iconColor = active ? Color.WHITE : Theme.SIDEBAR_TEXT;
            icon(iconName, iconColor, 18).paintIcon(this, g, 16, (getHeight() - 18) / 2);
            g.setColor(getForeground());
            g.setFont(getFont());
            FontMetrics fm = g.getFontMetrics();
            int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
            g.drawString(getText(), 46, y);
            g.dispose();
        }
    }

    private static final class PillLabel extends JLabel {
        private final Color background;

        PillLabel(String text, Color foreground, Color background) {
            super(text);
            this.background = background;
            setFont(Theme.bold(11));
            setForeground(foreground);
            setOpaque(false);
            setBorder(new EmptyBorder(4, 10, 4, 10));
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(background);
            g.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
            g.dispose();
            super.paintComponent(graphics);
        }
    }

    private static final class VectorIcon implements Icon {
        private final String name;
        private final Color color;
        private final int size;

        VectorIcon(String name, Color color, int size) {
            this.name = name;
            this.color = color;
            this.size = size;
        }

        @Override
        public void paintIcon(Component c, Graphics graphics, int x, int y) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            g.translate(x, y);
            double scale = size / 24.0;
            g.scale(scale, scale);
            g.setColor(color);
            g.setStroke(new BasicStroke(1.9f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            draw(g);
            g.dispose();
        }

        private void draw(Graphics2D g) {
            switch (name) {
                case "dashboard":
                    g.draw(new RoundRectangle2D.Float(3, 3, 7.5f, 7.5f, 2, 2));
                    g.draw(new RoundRectangle2D.Float(13.5f, 3, 7.5f, 7.5f, 2, 2));
                    g.draw(new RoundRectangle2D.Float(3, 13.5f, 7.5f, 7.5f, 2, 2));
                    g.draw(new RoundRectangle2D.Float(13.5f, 13.5f, 7.5f, 7.5f, 2, 2));
                    break;
                case "users":
                    g.drawOval(3, 4, 8, 8);
                    g.drawArc(1, 14, 12, 12, 0, 180);
                    g.drawOval(13, 4, 8, 8);
                    g.drawArc(11, 14, 12, 12, 0, 180);
                    break;
                case "car":
                    g.draw(new RoundRectangle2D.Float(2, 10, 20, 6.5f, 3, 3));
                    Path2D roof = new Path2D.Float();
                    roof.moveTo(7, 10);
                    roof.lineTo(9, 5.5);
                    roof.lineTo(15.5, 5.5);
                    roof.lineTo(17.5, 10);
                    g.draw(roof);
                    g.fillOval(6, 16, 4, 4);
                    g.fillOval(15, 16, 4, 4);
                    break;
                case "calendar":
                    g.draw(new RoundRectangle2D.Float(3, 5, 18, 16, 3, 3));
                    g.draw(new java.awt.geom.Line2D.Float(3, 10, 21, 10));
                    g.draw(new java.awt.geom.Line2D.Float(8, 2.5f, 8, 6.5f));
                    g.draw(new java.awt.geom.Line2D.Float(16, 2.5f, 16, 6.5f));
                    break;
                case "chart":
                    g.draw(new java.awt.geom.Line2D.Float(4, 20.5f, 20, 20.5f));
                    g.draw(new RoundRectangle2D.Float(6, 12, 3.2f, 7, 1.6f, 1.6f));
                    g.draw(new RoundRectangle2D.Float(11, 7.5f, 3.2f, 11.5f, 1.6f, 1.6f));
                    g.draw(new RoundRectangle2D.Float(16, 3.5f, 3.2f, 15.5f, 1.6f, 1.6f));
                    break;
                case "user":
                    g.drawOval(8, 3, 8, 8);
                    g.drawArc(4, 13, 16, 15, 0, 180);
                    break;
                case "logout":
                    g.draw(new RoundRectangle2D.Float(3, 3, 9, 18, 2.5f, 2.5f));
                    g.draw(new java.awt.geom.Line2D.Float(12, 12, 21, 12));
                    Path2D arrow = new Path2D.Float();
                    arrow.moveTo(17, 8);
                    arrow.lineTo(21, 12);
                    arrow.lineTo(17, 16);
                    g.draw(arrow);
                    break;
                case "spark":
                    Path2D spark = new Path2D.Float();
                    spark.moveTo(12, 2.5);
                    spark.lineTo(14.2, 9.4);
                    spark.lineTo(21, 12);
                    spark.lineTo(14.2, 14.6);
                    spark.lineTo(12, 21.5);
                    spark.lineTo(9.8, 14.6);
                    spark.lineTo(3, 12);
                    spark.lineTo(9.8, 9.4);
                    spark.closePath();
                    g.draw(spark);
                    break;
                case "key":
                    g.draw(new java.awt.geom.Ellipse2D.Float(3.5f, 3.5f, 9, 9));
                    g.draw(new java.awt.geom.Line2D.Float(11.5f, 11.5f, 21, 21));
                    g.draw(new java.awt.geom.Line2D.Float(17.5f, 17.5f, 20, 15));
                    break;
                case "arrow":
                    g.draw(new java.awt.geom.Line2D.Float(4, 12, 19, 12));
                    Path2D arrowHead = new Path2D.Float();
                    arrowHead.moveTo(13.5f, 6.5f);
                    arrowHead.lineTo(19, 12);
                    arrowHead.lineTo(13.5f, 17.5f);
                    g.draw(arrowHead);
                    break;
                case "menu":
                    g.draw(new java.awt.geom.Line2D.Float(4, 7, 20, 7));
                    g.draw(new java.awt.geom.Line2D.Float(4, 12, 20, 12));
                    g.draw(new java.awt.geom.Line2D.Float(4, 17, 20, 17));
                    break;
                default:
                    g.drawOval(4, 4, 16, 16);
                    break;
            }
        }

        @Override
        public int getIconWidth() {
            return size;
        }

        @Override
        public int getIconHeight() {
            return size;
        }
    }
}
