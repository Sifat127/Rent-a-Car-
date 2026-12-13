package gui;

import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import javax.swing.*;

public class CyberPasswordField extends JPasswordField {
    private final Timer focusTimer;
    private float underline;
    private boolean focused;

    public CyberPasswordField() {
        this(0);
    }

    public CyberPasswordField(int columns) {
        super(columns);
        UITheme.styleField(this);
        focusTimer = new Timer(16, event -> animateFocus());
        addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent event) {
                focused = true;
                startFocusAnimation();
            }

            @Override
            public void focusLost(FocusEvent event) {
                focused = false;
                startFocusAnimation();
            }
        });
    }

    private void startFocusAnimation() {
        if (isDisplayable() && !focusTimer.isRunning()) {
            focusTimer.start();
        }
    }

    private void animateFocus() {
        float target = focused ? 1f : 0f;
        underline += (target - underline) * 0.22f;
        if (Math.abs(target - underline) < 0.015f) {
            underline = target;
            focusTimer.stop();
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(UITheme.FIELD);
        g.fillRoundRect(0, 0, getWidth(), getHeight(), 6, 6);
        g.dispose();
        super.paintComponent(graphics);
        Graphics2D baseline = (Graphics2D) graphics.create();
        baseline.setColor(UITheme.BORDER);
        baseline.drawLine(1, getHeight() - 2, getWidth() - 2, getHeight() - 2);
        baseline.dispose();
        if (underline > 0.01f) {
            Graphics2D line = (Graphics2D) graphics.create();
            int width = Math.round((getWidth() - 2) * underline);
            int x = (getWidth() - width) / 2;
            line.setColor(UITheme.CYAN);
            line.setStroke(new BasicStroke(2f));
            line.drawLine(x, getHeight() - 2, x + width, getHeight() - 2);
            line.dispose();
        }
    }

    @Override
    public void removeNotify() {
        focusTimer.stop();
        super.removeNotify();
    }
}
