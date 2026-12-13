package gui;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GraphicsConfiguration;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.awt.IllegalComponentStateException;
import java.awt.Rectangle;
import java.awt.Toolkit;
import java.awt.Window;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public final class ToastNotification {

    private static final int ANIMATION_MILLIS = 240;
    private static final int HOLD_MILLIS = 2500;
    private static final int FADE_OUT_MILLIS = 260;
    private static final int TIMER_DELAY_MILLIS = 16;
    private static final int TOAST_WIDTH = 360;
    private static final int EDGE_PADDING = 18;

    public enum ToastType {
        SUCCESS, WARNING, ERROR
    }

    private ToastNotification() {
    }

    public static void show(Component parent, String message, ToastType type) {
        if (GraphicsEnvironment.isHeadless()) {
            return;
        }

        Window owner = resolveOwner(parent);
        ToastType toastType = type == null ? ToastType.WARNING : type;
        String toastMessage = message == null ? "" : message;
        SwingUtilities.invokeLater(() ->
                new ToastWindow(owner, toastMessage, toastType).showToast());
    }

    private static Window resolveOwner(Component parent) {
        if (parent instanceof Window) {
            return (Window) parent;
        }
        if (parent != null) {
            Window ancestor = SwingUtilities.getWindowAncestor(parent);
            if (ancestor != null) {
                return ancestor;
            }
        }
        return java.awt.KeyboardFocusManager
                .getCurrentKeyboardFocusManager().getActiveWindow();
    }

    private static final class ToastWindow extends javax.swing.JWindow {

        private final Window owner;
        private final WindowAdapter ownerListener;
        private final Timer timer;
        private final long startTimeNanos;
        private final int targetX;
        private final int targetY;
        private boolean opacitySupported;
        private boolean dismissed;

        private ToastWindow(Window owner, String message, ToastType type) {
            super(owner);
            this.owner = owner;
            setFocusableWindowState(false);
            setType(Window.Type.POPUP);

            Color accent = accentFor(type);
            JPanel card = createCard(message, type, accent);
            setContentPane(card);
            pack();
            setSize(TOAST_WIDTH, getPreferredSize().height);

            Rectangle screenBounds = screenBounds(owner);
            Rectangle anchorBounds = owner != null && owner.isShowing()
                    ? owner.getBounds() : screenBounds;
            targetX = clamp(anchorBounds.x + anchorBounds.width - getWidth()
                    - EDGE_PADDING, screenBounds.x,
                    screenBounds.x + screenBounds.width - getWidth());
            targetY = clamp(anchorBounds.y + anchorBounds.height - getHeight()
                    - EDGE_PADDING, screenBounds.y,
                    screenBounds.y + screenBounds.height - getHeight());
            setLocation(targetX + 28, targetY);

            opacitySupported = supportsOpacity(owner);
            ownerListener = new WindowAdapter() {
                @Override
                public void windowClosing(WindowEvent event) {
                    dismiss();
                }

                @Override
                public void windowClosed(WindowEvent event) {
                    dismiss();
                }
            };
            if (owner != null) {
                owner.addWindowListener(ownerListener);
            }

            startTimeNanos = System.nanoTime();
            timer = new Timer(TIMER_DELAY_MILLIS, event -> updateAnimation());
            timer.setCoalesce(true);
        }

        private void showToast() {
            if (owner != null && !owner.isDisplayable()) {
                dismiss();
                return;
            }

            setVisible(true);
            updateOpacity(0.02f);
            timer.start();
        }

        private void updateAnimation() {
            if (dismissed) {
                return;
            }

            long elapsedMillis = (System.nanoTime() - startTimeNanos) / 1_000_000L;
            float opacity;
            float slideProgress;

            if (elapsedMillis < ANIMATION_MILLIS) {
                float progress = elapsedMillis / (float) ANIMATION_MILLIS;
                slideProgress = easeOut(progress);
                opacity = slideProgress;
            } else if (elapsedMillis < ANIMATION_MILLIS + HOLD_MILLIS) {
                slideProgress = 1f;
                opacity = 1f;
            } else {
                long fadeElapsed = elapsedMillis - ANIMATION_MILLIS - HOLD_MILLIS;
                float progress = Math.min(1f,
                        fadeElapsed / (float) FADE_OUT_MILLIS);
                slideProgress = 1f;
                opacity = 1f - progress;
                if (progress >= 1f) {
                    dismiss();
                    return;
                }
            }

            int x = targetX + Math.round(28 * (1f - slideProgress));
            setLocation(x, targetY);
            updateOpacity(Math.max(0.02f, Math.min(1f, opacity)));
        }

        private void dismiss() {
            if (dismissed) {
                return;
            }
            dismissed = true;
            if (timer != null) {
                timer.stop();
            }
            if (owner != null && ownerListener != null) {
                owner.removeWindowListener(ownerListener);
            }
            dispose();
        }

        private void updateOpacity(float opacity) {
            if (!opacitySupported) {
                return;
            }
            try {
                setOpacity(opacity);
            } catch (UnsupportedOperationException
                     | IllegalComponentStateException
                     | SecurityException exception) {
                opacitySupported = false;
                try {
                    setOpacity(1f);
                } catch (UnsupportedOperationException
                         | IllegalComponentStateException
                         | SecurityException ignored) {
                    // The slide animation still works without translucency.
                }
            }
        }

        private static JPanel createCard(String message, ToastType type,
                                         Color accent) {
            JPanel card = new JPanel(new BorderLayout(12, 4));
            card.setBackground(UITheme.SURFACE);
            card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 4, 0, 0, accent),
                    BorderFactory.createEmptyBorder(12, 14, 12, 16)));
            card.setPreferredSize(new Dimension(TOAST_WIDTH, 82));

            JLabel prefix = new JLabel(prefixFor(type));
            prefix.setFont(UITheme.FONT_BUTTON);
            prefix.setForeground(accent);

            JTextArea content = new JTextArea(message);
            content.setEditable(false);
            content.setFocusable(false);
            content.setLineWrap(true);
            content.setWrapStyleWord(true);
            content.setOpaque(false);
            content.setForeground(UITheme.TEXT);
            content.setFont(UITheme.FONT_BODY);
            content.setRows(2);
            content.setColumns(28);

            card.add(prefix, BorderLayout.WEST);
            card.add(content, BorderLayout.CENTER);
            return card;
        }

        private static String prefixFor(ToastType type) {
            switch (type) {
                case SUCCESS:
                    return "[OK]";
                case ERROR:
                    return "[ERROR]";
                case WARNING:
                default:
                    return "[WARN]";
            }
        }

        private static Color accentFor(ToastType type) {
            switch (type) {
                case SUCCESS:
                    return UITheme.SUCCESS;
                case ERROR:
                    return UITheme.DANGER;
                case WARNING:
                default:
                    return UITheme.WARNING;
            }
        }

        private static Rectangle screenBounds(Window owner) {
            GraphicsConfiguration configuration = owner == null
                    ? null : owner.getGraphicsConfiguration();
            if (configuration == null) {
                GraphicsEnvironment environment =
                        GraphicsEnvironment.getLocalGraphicsEnvironment();
                GraphicsDevice device = environment.getDefaultScreenDevice();
                configuration = device.getDefaultConfiguration();
            }
            Rectangle bounds = new Rectangle(configuration.getBounds());
            java.awt.Insets insets = Toolkit.getDefaultToolkit()
                    .getScreenInsets(configuration);
            bounds.x += insets.left;
            bounds.y += insets.top;
            bounds.width -= insets.left + insets.right;
            bounds.height -= insets.top + insets.bottom;
            return bounds;
        }

        private static boolean supportsOpacity(Window owner) {
            GraphicsConfiguration configuration = owner == null
                    ? GraphicsEnvironment.getLocalGraphicsEnvironment()
                            .getDefaultScreenDevice().getDefaultConfiguration()
                    : owner.getGraphicsConfiguration();
            return configuration != null
                    && configuration.getDevice().isWindowTranslucencySupported(
                            GraphicsDevice.WindowTranslucency.TRANSLUCENT);
        }

        private static int clamp(int value, int minimum, int maximum) {
            return Math.max(minimum, Math.min(value, maximum));
        }

        private static float easeOut(float progress) {
            float bounded = Math.max(0f, Math.min(1f, progress));
            return 1f - (float) Math.pow(1f - bounded, 3);
        }
    }
}
