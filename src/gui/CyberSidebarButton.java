package gui;

import java.awt.*;

public class CyberSidebarButton extends CyberButton {
    private boolean active;

    public CyberSidebarButton(String text) {
        super(text, Variant.NAVIGATION);
        setHorizontalAlignment(LEFT);
        setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 18, 10, 12));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
    }

    public void setActive(boolean active) {
        this.active = active;
        setForeground(active ? UITheme.CYAN : UITheme.TEXT);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        if (active) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(UITheme.CYAN);
            g.fillRoundRect(2, 7, 4, Math.max(8, getHeight() - 14), 4, 4);
            g.dispose();
        }
    }
}
