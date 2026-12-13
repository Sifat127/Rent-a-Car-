package gui;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.ContainerAdapter;
import java.awt.event.ContainerEvent;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class CyberCard extends JPanel {
    private final Timer pulseTimer;
    private final MouseAdapter hoverListener;
    private final ContainerAdapter childListener;
    private float pulse;
    private boolean hovered;

    public CyberCard() {
        this(new BorderLayout());
    }

    public CyberCard(LayoutManager layout) {
        super(layout);
        setOpaque(false);
        setBackground(UITheme.SURFACE);
        setBorder(new EmptyBorder(18, 18, 18, 18));
        pulseTimer = new Timer(16, event -> animatePulse());
        hoverListener = new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent event) {
                hovered = true;
                startPulse();
            }

            @Override
            public void mouseExited(MouseEvent event) {
                Point point = SwingUtilities.convertPoint(event.getComponent(),
                        event.getPoint(), CyberCard.this);
                hovered = contains(point);
                startPulse();
            }
        };
        childListener = new ContainerAdapter() {
            @Override
            public void componentAdded(ContainerEvent event) {
                installHoverListeners(event.getChild());
            }

            @Override
            public void componentRemoved(ContainerEvent event) {
                uninstallHoverListeners(event.getChild());
            }
        };
        installHoverListeners(this);
    }

    private void startPulse() {
        if (isDisplayable() && !pulseTimer.isRunning()) {
            pulseTimer.start();
        }
    }

    private void installHoverListeners(Component component) {
        component.removeMouseListener(hoverListener);
        component.addMouseListener(hoverListener);
        if (component instanceof Container) {
            Container container = (Container) component;
            container.removeContainerListener(childListener);
            container.addContainerListener(childListener);
            for (Component child : container.getComponents()) {
                installHoverListeners(child);
            }
        }
    }

    private void uninstallHoverListeners(Component component) {
        component.removeMouseListener(hoverListener);
        if (component instanceof Container) {
            Container container = (Container) component;
            container.removeContainerListener(childListener);
            for (Component child : container.getComponents()) {
                uninstallHoverListeners(child);
            }
        }
    }

    private void animatePulse() {
        float target = hovered ? 1f : 0f;
        pulse += (target - pulse) * 0.16f;
        if (Math.abs(target - pulse) < 0.015f) {
            pulse = target;
            pulseTimer.stop();
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        g.setColor(UITheme.SURFACE);
        g.fillRect(0, 0, w, h);
        g.setColor(UITheme.BORDER);
        g.drawRect(0, 0, Math.max(0, w - 1), Math.max(0, h - 1));
        int alpha = Math.min(190, 65 + Math.round(pulse * 125));
        g.setColor(new Color(UITheme.CYAN.getRed(), UITheme.CYAN.getGreen(),
                UITheme.CYAN.getBlue(), alpha));
        g.setStroke(new BasicStroke(1.5f + pulse));
        int len = Math.min(18, Math.min(w, h) / 4);
        g.drawLine(1, 1, len, 1);
        g.drawLine(1, 1, 1, len);
        g.drawLine(w - len - 1, 1, w - 2, 1);
        g.drawLine(w - 2, 1, w - 2, len);
        g.drawLine(1, h - len - 1, 1, h - 2);
        g.drawLine(1, h - 2, len, h - 2);
        g.drawLine(w - len - 1, h - 2, w - 2, h - 2);
        g.drawLine(w - 2, h - len - 1, w - 2, h - 2);
        g.dispose();
    }

    @Override
    public void removeNotify() {
        pulseTimer.stop();
        uninstallHoverListeners(this);
        super.removeNotify();
    }

    @Override
    public void addNotify() {
        super.addNotify();
        installHoverListeners(this);
    }
}
