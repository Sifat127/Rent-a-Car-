package gui;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class CyberButton extends JButton {
    public enum Variant { PRIMARY, SUCCESS, DANGER, NEUTRAL, NAVIGATION }

    private final Variant variant;
    private final Timer animationTimer;
    private float glow;

    public CyberButton(String text, Variant variant) {
        super(text);
        this.variant = variant;
        setFont(UITheme.FONT_BUTTON);
        setForeground(accent());
        setBorder(new EmptyBorder(10, 18, 10, 18));
        setContentAreaFilled(false);
        setOpaque(false);
        setFocusPainted(false);
        setRolloverEnabled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        animationTimer = new Timer(16, event -> animate());
        getModel().addChangeListener(event -> requestAnimation());
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent event) {
                requestAnimation();
            }

            @Override
            public void mouseExited(MouseEvent event) {
                requestAnimation();
            }
        });
    }

    private Color accent() {
        switch (variant) {
            case SUCCESS: return UITheme.SUCCESS;
            case DANGER: return UITheme.DANGER;
            case NEUTRAL: return UITheme.MUTED;
            case NAVIGATION: return UITheme.TEXT;
            default: return UITheme.CYAN;
        }
    }

    private void requestAnimation() {
        if (isDisplayable() && !animationTimer.isRunning()) {
            animationTimer.start();
        }
    }

    private void animate() {
        float target = getModel().isPressed() ? 1f
                : getModel().isRollover() && isEnabled() ? 0.75f : 0f;
        glow += (target - glow) * 0.24f;
        if (Math.abs(target - glow) < 0.015f) {
            glow = target;
            animationTimer.stop();
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int cut = Math.min(9, Math.max(5, getHeight() / 5));
        Path2D shape = new Path2D.Float();
        shape.moveTo(cut, 1);
        shape.lineTo(getWidth() - cut, 1);
        shape.lineTo(getWidth() - 1, cut);
        shape.lineTo(getWidth() - 1, getHeight() - cut);
        shape.lineTo(getWidth() - cut, getHeight() - 1);
        shape.lineTo(cut, getHeight() - 1);
        shape.lineTo(1, getHeight() - cut);
        shape.lineTo(1, cut);
        shape.closePath();

        Color fill = isEnabled() ? UITheme.SURFACE : UITheme.NAVY;
        g.setColor(fill);
        g.fill(shape);
        g.setStroke(new BasicStroke(1.2f + glow));
        g.setColor(new Color(accent().getRed(), accent().getGreen(),
                accent().getBlue(), Math.min(255, 120 + Math.round(glow * 135))));
        g.draw(shape);
        if (glow > 0.02f) {
            g.setStroke(new BasicStroke(4f + glow * 5f));
            g.setColor(new Color(accent().getRed(), accent().getGreen(),
                    accent().getBlue(), Math.round(glow * 24)));
            g.draw(shape);
        }
        if (isFocusOwner()) {
            g.setStroke(new BasicStroke(1.5f));
            g.setColor(UITheme.TEXT);
            g.draw(shape);
        }
        g.dispose();
        super.paintComponent(graphics);
    }

    @Override
    public void removeNotify() {
        animationTimer.stop();
        super.removeNotify();
    }
}
