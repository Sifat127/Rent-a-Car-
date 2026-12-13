package gui;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.JTableHeader;

public final class UITheme {
    public static final Color BACKGROUND = new Color(9, 10, 15);
    public static final Color NAVY = new Color(17, 20, 32);
    public static final Color SURFACE = new Color(22, 27, 43);
    public static final Color FIELD = new Color(13, 17, 28);
    public static final Color CYAN = new Color(0, 240, 255);
    public static final Color VIOLET = new Color(157, 78, 221);
    public static final Color SUCCESS = new Color(57, 255, 20);
    public static final Color DANGER = new Color(255, 0, 85);
    public static final Color WARNING = new Color(252, 232, 3);
    public static final Color TEXT = new Color(226, 232, 240);
    public static final Color MUTED = new Color(100, 116, 139);
    public static final Color BORDER = new Color(30, 41, 59);
    public static final Color ROW_ALT = new Color(20, 25, 38);

    public static final Font FONT_H1 = availableFont("Consolas", Font.BOLD, 28, Font.MONOSPACED);
    public static final Font FONT_H2 = availableFont("Consolas", Font.BOLD, 20, Font.MONOSPACED);
    public static final Font FONT_KPI = availableFont("Consolas", Font.BOLD, 25, Font.MONOSPACED);
    public static final Font FONT_BODY = availableFont("Segoe UI", Font.PLAIN, 14, Font.SANS_SERIF);
    public static final Font FONT_SMALL = availableFont("Segoe UI", Font.PLAIN, 12, Font.SANS_SERIF);
    public static final Font FONT_BUTTON = availableFont("Consolas", Font.BOLD, 13, Font.MONOSPACED);

    private UITheme() {}

    public static void init() {
        Font body = FONT_BODY;
        Font hud = FONT_BUTTON;
        UIManager.put("Panel.background", BACKGROUND);
        UIManager.put("Panel.foreground", TEXT);
        UIManager.put("Viewport.background", NAVY);
        UIManager.put("ScrollPane.background", NAVY);
        UIManager.put("Label.foreground", TEXT);
        UIManager.put("Label.font", body);
        UIManager.put("Button.font", hud);
        UIManager.put("Button.foreground", CYAN);
        UIManager.put("Button.background", SURFACE);
        UIManager.put("TextField.font", body);
        UIManager.put("TextField.foreground", TEXT);
        UIManager.put("TextField.background", FIELD);
        UIManager.put("PasswordField.font", body);
        UIManager.put("PasswordField.foreground", TEXT);
        UIManager.put("PasswordField.background", FIELD);
        UIManager.put("ComboBox.font", body);
        UIManager.put("ComboBox.foreground", TEXT);
        UIManager.put("ComboBox.background", FIELD);
        UIManager.put("ComboBox.selectionBackground", new Color(0, 80, 92));
        UIManager.put("ComboBox.selectionForeground", TEXT);
        UIManager.put("ComboBox.border", BorderFactory.createLineBorder(BORDER));
        UIManager.put("List.background", FIELD);
        UIManager.put("List.foreground", TEXT);
        UIManager.put("List.selectionBackground", new Color(0, 80, 92));
        UIManager.put("List.selectionForeground", TEXT);
        UIManager.put("Table.font", body);
        UIManager.put("Table.foreground", TEXT);
        UIManager.put("Table.background", NAVY);
        UIManager.put("Table.selectionBackground", new Color(0, 70, 82));
        UIManager.put("Table.selectionForeground", TEXT);
        UIManager.put("TableHeader.font", hud);
        UIManager.put("TableHeader.background", NAVY);
        UIManager.put("TableHeader.foreground", CYAN);
        UIManager.put("OptionPane.background", SURFACE);
        UIManager.put("OptionPane.messageForeground", TEXT);
        UIManager.put("OptionPane.foreground", TEXT);
        UIManager.put("OptionPane.buttonFont", hud);
        UIManager.put("OptionPane.messageFont", body);
        UIManager.put("ScrollBar.background", NAVY);
        UIManager.put("ScrollBar.track", NAVY);
        UIManager.put("ScrollBar.thumb", new Color(45, 59, 78));
        UIManager.put("ScrollBar.width", 10);
        UIManager.put("ToolTip.background", SURFACE);
        UIManager.put("ToolTip.foreground", CYAN);
        UIManager.put("ToolTip.font", body);
    }

    public static void setup() {
        init();
    }

    private static Font availableFont(String preferred, int style, int size, String fallback) {
        String[] installed = GraphicsEnvironment.getLocalGraphicsEnvironment()
                .getAvailableFontFamilyNames();
        for (String family : installed) {
            if (family.equalsIgnoreCase(preferred)) {
                return new Font(preferred, style, size);
            }
        }
        return new Font(fallback, style, size);
    }

    public static CyberButton primaryButton(String text) {
        return new CyberButton(text, CyberButton.Variant.PRIMARY);
    }

    public static CyberButton successButton(String text) {
        return new CyberButton(text, CyberButton.Variant.SUCCESS);
    }

    public static CyberButton dangerButton(String text) {
        return new CyberButton(text, CyberButton.Variant.DANGER);
    }

    public static CyberButton secondaryButton(String text) {
        return new CyberButton(text, CyberButton.Variant.NEUTRAL);
    }

    public static CyberCard cardLayout() {
        return new CyberCard();
    }

    public static JPanel statCard(String title, String value, Color accent) {
        CyberCard card = new CyberCard(new BorderLayout(8, 8));
        JLabel titleLabel = new JLabel(title.toUpperCase());
        titleLabel.setFont(FONT_SMALL);
        titleLabel.setForeground(MUTED);
        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(FONT_KPI);
        valueLabel.setForeground(accent);
        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    public static void styleField(JTextField field) {
        field.setFont(FONT_BODY);
        field.setForeground(TEXT);
        field.setBackground(FIELD);
        field.setCaretColor(CYAN);
        field.setSelectionColor(new Color(0, 80, 92));
        field.setSelectedTextColor(TEXT);
        field.setBorder(new EmptyBorder(9, 12, 12, 12));
        field.setOpaque(false);
    }

    public static void stylePanel(JPanel panel) {
        panel.setBackground(BACKGROUND);
        panel.setForeground(TEXT);
    }

    public static void styleScrollPane(JScrollPane scrollPane) {
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER));
        scrollPane.getViewport().setBackground(NAVY);
        scrollPane.getVerticalScrollBar().setUI(new CyberScrollBarUI());
        scrollPane.getHorizontalScrollBar().setUI(new CyberScrollBarUI());
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.getHorizontalScrollBar().setUnitIncrement(16);
    }

    public static void styleComboBox(JComboBox<?> comboBox) {
        comboBox.setBackground(FIELD);
        comboBox.setForeground(TEXT);
        comboBox.setFont(FONT_BODY);
        comboBox.setBorder(BorderFactory.createLineBorder(BORDER));
        comboBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                setBackground(isSelected ? new Color(0, 80, 92) : FIELD);
                setForeground(isSelected ? CYAN : TEXT);
                setBorder(new EmptyBorder(6, 8, 6, 8));
                return this;
            }
        });
    }

    public static void styleTable(JTable table) {
        table.setRowHeight(42);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setGridColor(BORDER);
        table.setSelectionBackground(new Color(0, 70, 82));
        table.setSelectionForeground(TEXT);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setFillsViewportHeight(true);
        table.setBackground(NAVY);
        table.setForeground(TEXT);
        table.setFont(FONT_BODY);
        table.setDefaultRenderer(Object.class, new StatusBadgeRenderer());

        JTableHeader header = table.getTableHeader();
        header.setOpaque(true);
        header.setBackground(NAVY);
        header.setForeground(CYAN);
        header.setFont(new Font(FONT_BUTTON.getName(), Font.BOLD, 13));
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 40));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, CYAN));
    }

    public static JPanel contentPanel(String title, String subtitle) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BACKGROUND);
        panel.setBorder(new EmptyBorder(24, 24, 24, 24));
        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(FONT_H1);
        titleLabel.setForeground(CYAN);
        JLabel subtitleLabel = new JLabel(subtitle);
        subtitleLabel.setFont(FONT_BODY);
        subtitleLabel.setForeground(MUTED);
        heading.add(titleLabel);
        heading.add(Box.createVerticalStrut(4));
        heading.add(subtitleLabel);
        panel.add(heading, BorderLayout.NORTH);
        return panel;
    }

    public static JPanel sectionHeading(String title, String subtitle) {
        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(FONT_H2);
        titleLabel.setForeground(CYAN);
        JLabel subtitleLabel = new JLabel(subtitle);
        subtitleLabel.setFont(FONT_BODY);
        subtitleLabel.setForeground(MUTED);
        heading.add(titleLabel);
        heading.add(Box.createVerticalStrut(3));
        heading.add(subtitleLabel);
        return heading;
    }

    public static JPanel identityPanel(String name, String role) {
        JPanel identity = new JPanel();
        identity.setOpaque(false);
        identity.setLayout(new BoxLayout(identity, BoxLayout.Y_AXIS));
        JLabel nameLabel = new JLabel("<html><div style='width:170px'><b>"
                + escapeHtml(name) + "</b></div></html>");
        nameLabel.setForeground(TEXT);
        nameLabel.setFont(FONT_BODY);
        nameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel roleLabel = new JLabel(escapeHtml(role));
        roleLabel.setForeground(MUTED);
        roleLabel.setFont(FONT_SMALL);
        roleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        identity.add(nameLabel);
        identity.add(Box.createVerticalStrut(3));
        identity.add(roleLabel);
        return identity;
    }

    private static String escapeHtml(String text) {
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }

    public static void message(Component parent, String message, int type) {
        JOptionPane.showMessageDialog(parent, message, "Rent a Car", type);
    }
}
