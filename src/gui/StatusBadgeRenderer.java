package gui;

import java.awt.*;
import javax.swing.*;
import javax.swing.table.TableCellRenderer;

public class StatusBadgeRenderer extends JLabel implements TableCellRenderer {
    private String badgeText;
    private Color badgeColor;
    private boolean selected;
    private boolean alternate;

    public StatusBadgeRenderer() {
        setFont(UITheme.FONT_BODY);
        setOpaque(true);
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value,
            boolean isSelected, boolean hasFocus, int row, int column) {
        String text = value == null ? "" : value.toString();
        badgeColor = colorFor(text);
        badgeText = badgeColor == null ? null : text;
        selected = isSelected;
        alternate = row % 2 != 0;
        setText(badgeText == null ? text : "");
        setForeground(UITheme.TEXT);
        setBackground(isSelected ? new Color(0, 70, 82)
                : alternate ? UITheme.ROW_ALT : UITheme.NAVY);
        setHorizontalAlignment(badgeText == null ? SwingConstants.LEFT : SwingConstants.CENTER);
        setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
        return this;
    }

    private Color colorFor(String text) {
        if ("AVAILABLE".equalsIgnoreCase(text)) return UITheme.SUCCESS;
        if ("RENTED".equalsIgnoreCase(text) || "ACTIVE".equalsIgnoreCase(text)) return UITheme.DANGER;
        if ("COMPLETED".equalsIgnoreCase(text)) return UITheme.CYAN;
        return null;
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        if (badgeText == null) {
            super.paintComponent(graphics);
            return;
        }
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(selected ? new Color(0, 70, 82)
                : alternate ? UITheme.ROW_ALT : UITheme.NAVY);
        g.fillRect(0, 0, getWidth(), getHeight());
        FontMetrics metrics = g.getFontMetrics(UITheme.FONT_BUTTON);
        int width = Math.max(0, Math.min(getWidth() - 12,
                metrics.stringWidth(badgeText) + 20));
        int height = 24;
        int x = (getWidth() - width) / 2;
        int y = (getHeight() - height) / 2;
        g.setColor(new Color(badgeColor.getRed(), badgeColor.getGreen(),
                badgeColor.getBlue(), 32));
        g.fillRoundRect(x, y, width, height, 12, 12);
        g.setColor(new Color(badgeColor.getRed(), badgeColor.getGreen(),
                badgeColor.getBlue(), 150));
        g.drawRoundRect(x, y, width, height, 12, 12);
        g.setFont(UITheme.FONT_BUTTON);
        g.setColor(badgeColor);
        g.drawString(badgeText, x + (width - metrics.stringWidth(badgeText)) / 2,
                y + (height - metrics.getHeight()) / 2 + metrics.getAscent());
        g.dispose();
    }
}
