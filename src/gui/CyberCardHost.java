package gui;

import java.awt.*;
import javax.swing.*;

public class CyberCardHost extends JPanel {
    private final CardLayout cardLayout;
    private final Timer sweepTimer;
    private float sweepAlpha;

    public CyberCardHost() {
        cardLayout = new CardLayout();
        setLayout(cardLayout);
        setOpaque(false);
        sweepTimer = new Timer(16, event -> {
            sweepAlpha = Math.max(0f, sweepAlpha - 0.055f);
            repaint();
            if (sweepAlpha == 0f) ((Timer) event.getSource()).stop();
        });
    }

    public void showCard(String name) {
        cardLayout.show(this, name);
        sweepAlpha = 1f;
        if (!sweepTimer.isRunning()) sweepTimer.start();
    }

    @Override
    protected void paintChildren(Graphics graphics) {
        super.paintChildren(graphics);
        if (sweepAlpha > 0f) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setColor(new Color(UITheme.CYAN.getRed(), UITheme.CYAN.getGreen(),
                    UITheme.CYAN.getBlue(), Math.round(120 * sweepAlpha)));
            g.fillRect(0, 0, getWidth(), 2);
            g.dispose();
        }
    }

    @Override
    public void removeNotify() {
        sweepTimer.stop();
        super.removeNotify();
    }
}
