package gui;

import java.awt.*;
import javax.swing.*;

public class CyberGridPanel extends JPanel {
    private final Timer scanTimer;
    private int scanOffset;
    private int frame;

    public CyberGridPanel() {
        this(new BorderLayout());
    }

    public CyberGridPanel(LayoutManager layout) {
        super(layout);
        setOpaque(true);
        setBackground(UITheme.BACKGROUND);
        scanTimer = new Timer(16, event -> {
            if (++frame % 3 == 0) scanOffset = (scanOffset + 1) % 8;
            repaint();
        });
    }

    @Override
    public void addNotify() {
        super.addNotify();
        if (!scanTimer.isRunning()) scanTimer.start();
    }

    @Override
    public void removeNotify() {
        scanTimer.stop();
        super.removeNotify();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(new Color(UITheme.CYAN.getRed(), UITheme.CYAN.getGreen(),
                UITheme.CYAN.getBlue(), 12));
        for (int y = scanOffset; y < getHeight(); y += 8) {
            g.drawLine(0, y, getWidth(), y);
        }
        g.setColor(new Color(UITheme.VIOLET.getRed(), UITheme.VIOLET.getGreen(),
                UITheme.VIOLET.getBlue(), 10));
        for (int x = getWidth() / 2; x < getWidth(); x += 72) {
            g.drawLine(x, 0, x, getHeight());
        }
        g.dispose();
    }
}
