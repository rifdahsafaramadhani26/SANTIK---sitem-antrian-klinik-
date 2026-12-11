package ui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFormattedTextField;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.JTextPane;
import javax.swing.UIManager;
import javax.swing.border.AbstractBorder;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.table.JTableHeader;

/**
 * SANTIK MODERN UI THEME
 *
 * Tema visual bersama untuk seluruh aplikasi SANTIK.
 *
 * Konsep:
 * - Modern Healthcare Dashboard
 * - Teal & Emerald Gradient Theme
 * - Soft Mint Background
 * - Rounded Components
 * - Soft Shadow Cards
 * - Professional Typography
 *
 * Tidak mengubah:
 * - Controller
 * - Model / DAO
 * - Database
 * - API
 * - Event Listener
 * - Business Logic
 */
public final class SantikUI {

    // =========================================
    // 1. WARNA UTAMA SANTIK
    // =========================================

    public static final Color TEAL =
        new Color(18, 108, 101);

    public static final Color TEAL_DARK =
        new Color(15, 83, 79);

    public static final Color TEAL_LIGHT =
        new Color(35, 148, 132);

    public static final Color EMERALD =
        new Color(43, 173, 146);

    public static final Color MINT =
        new Color(221, 242, 236);

    public static final Color MINT_LIGHT =
        new Color(237, 249, 246);

    public static final Color AQUA =
        new Color(231, 247, 245);

    public static final Color PAGE =
        new Color(241, 247, 246);

    public static final Color SURFACE =
        Color.WHITE;

    public static final Color TEXT =
        new Color(38, 61, 64);

    public static final Color TEXT_SECONDARY =
        new Color(91, 113, 119);

    public static final Color MUTED =
        new Color(132, 151, 155);

    public static final Color BORDER =
        new Color(222, 235, 232);

    // =========================================
    // 2. WARNA STATUS
    // =========================================

    public static final Color SUCCESS =
        new Color(34, 151, 112);

    public static final Color SUCCESS_LIGHT =
        new Color(225, 246, 237);

    public static final Color INFO =
        new Color(49, 116, 210);

    public static final Color INFO_LIGHT =
        new Color(231, 240, 255);

    public static final Color WARNING =
        new Color(210, 145, 43);

    public static final Color WARNING_LIGHT =
        new Color(255, 245, 224);

    public static final Color DANGER =
        new Color(196, 66, 73);

    public static final Color DANGER_LIGHT =
        new Color(255, 233, 234);

    // =========================================
    // 3. PENGATURAN FONT
    // =========================================

    public static final String FONT_NAME =
        "Segoe UI";

    public static final Font FONT_REGULAR =
        new Font(FONT_NAME, Font.PLAIN, 13);

    public static final Font FONT_MEDIUM =
        new Font(FONT_NAME, Font.PLAIN, 14);

    public static final Font FONT_SEMIBOLD =
        new Font(FONT_NAME, Font.BOLD, 13);

    public static final Font FONT_BOLD =
        new Font(FONT_NAME, Font.BOLD, 15);

    public static final Font FONT_TITLE =
        new Font(FONT_NAME, Font.BOLD, 25);

    public static final Font FONT_HEADING =
        new Font(FONT_NAME, Font.BOLD, 19);

    public static final Font FONT_SUBTITLE =
        new Font(FONT_NAME, Font.PLAIN, 13);

    // =========================================
    // 4. KONSTRUKTOR
    // =========================================

    private SantikUI() {
    }

    // =========================================
    // 5. INSTALL TEMA GLOBAL
    // =========================================

    public static void install() {

        // Font global
        UIManager.put("defaultFont", FONT_REGULAR);

        UIManager.put("Label.font", FONT_REGULAR);

        UIManager.put("Button.font", FONT_SEMIBOLD);

        UIManager.put("TextField.font", FONT_REGULAR);

        UIManager.put("PasswordField.font", FONT_REGULAR);

        UIManager.put("TextArea.font", FONT_REGULAR);

        UIManager.put("ComboBox.font", FONT_REGULAR);

        UIManager.put("Table.font", FONT_REGULAR);

        UIManager.put(
            "TableHeader.font",
            new Font(FONT_NAME, Font.BOLD, 14)
        );

        UIManager.put("TabbedPane.font", FONT_SEMIBOLD);

        // Background global
        UIManager.put("Panel.background", PAGE);

        UIManager.put("OptionPane.background", PAGE);

        UIManager.put("TextField.background", SURFACE);

        UIManager.put("PasswordField.background", SURFACE);

        UIManager.put("ComboBox.background", SURFACE);

        UIManager.put("Button.background", MINT);

        UIManager.put("Button.foreground", TEAL_DARK);

        // Tabel
        UIManager.put("Table.background", SURFACE);

        UIManager.put("Table.foreground", TEXT);

        UIManager.put("Table.rowHeight", 42);

        UIManager.put("Table.gridColor", BORDER);

        UIManager.put("Table.showHorizontalLines", true);

        UIManager.put("Table.showVerticalLines", false);

        UIManager.put(
            "Table.selectionBackground",
            MINT
        );

        UIManager.put(
            "Table.selectionForeground",
            TEXT
        );

        UIManager.put(
            "TableHeader.background",
            AQUA
        );

        UIManager.put(
            "TableHeader.foreground",
            TEAL_DARK
        );

        // Tombol
        UIManager.put(
            "Button.margin",
            new Insets(10, 17, 10, 17)
        );

        UIManager.put("Button.focusPainted", false);

        UIManager.put("Button.arc", 14);

        // Input
        UIManager.put(
            "TextField.margin",
            new Insets(9, 12, 9, 12)
        );

        UIManager.put(
            "PasswordField.margin",
            new Insets(9, 12, 9, 12)
        );

        UIManager.put("Component.arc", 14);

        UIManager.put("TextComponent.arc", 12);

        // Tab
        UIManager.put(
            "TabbedPane.selectedBackground",
            SURFACE
        );

        UIManager.put(
            "TabbedPane.selectedForeground",
            TEAL
        );

        UIManager.put(
            "TabbedPane.underlineColor",
            EMERALD
        );

        // Scrollbar
        UIManager.put("ScrollBar.width", 12);

        UIManager.put("ScrollBar.thumbArc", 999);

        UIManager.put("ScrollBar.track", PAGE);

        // Focus
        UIManager.put("Component.focusWidth", 1);

        UIManager.put("Component.innerFocusWidth", 0);
    }

    // =========================================
    // 6. MENERAPKAN TEMA KE SELURUH KOMPONEN
    // =========================================

    public static void apply(Component root) {

        if (root == null) {
            return;
        }

        style(root);

        if (root instanceof Container) {

            Component[] children =
                ((Container) root).getComponents();

            for (Component child : children) {
                apply(child);
            }
        }
    }

    // =========================================
    // 7. PENGATURAN KOMPONEN
    // =========================================

    private static void style(Component component) {

        if (component instanceof JComponent) {

            component.setFont(
                withFamily(component.getFont())
            );
        }

        // -------------------------------------
        // TABLE
        // -------------------------------------

        if (component instanceof JTable) {

            JTable table = (JTable) component;

            table.setRowHeight(42);

            table.setFont(FONT_REGULAR);

            table.setForeground(TEXT);

            table.setBackground(SURFACE);

            table.setSelectionBackground(MINT);

            table.setSelectionForeground(TEXT);

            table.setGridColor(BORDER);

            table.setShowVerticalLines(false);

            table.setShowHorizontalLines(true);

            table.setFillsViewportHeight(true);

            table.setIntercellSpacing(
                new Dimension(0, 1)
            );

            JTableHeader header =
                table.getTableHeader();

            if (header != null) {

                header.setFont(
                    new Font(FONT_NAME, Font.BOLD, 14)
                );

                header.setForeground(TEAL_DARK);

                header.setBackground(AQUA);

                header.setOpaque(true);

                header.setPreferredSize(
                    new Dimension(
                        header.getPreferredSize().width,
                        46
                    )
                );

                header.setReorderingAllowed(false);
            }
        }

        // -------------------------------------
        // BUTTON
        // -------------------------------------

        else if (component instanceof JButton) {

            JButton button = (JButton) component;

            button.setFont(FONT_SEMIBOLD);

            button.setFocusPainted(false);

            button.setContentAreaFilled(true);

            button.setOpaque(true);

            button.setCursor(
                Cursor.getPredefinedCursor(
                    Cursor.HAND_CURSOR
                )
            );

            button.setBorder(
                new CompoundBorder(
                    new RoundedBorder(BORDER, 12),
                    new EmptyBorder(7, 14, 7, 14)
                )
            );

            // Mempertahankan warna tombol yang
            // sudah ditentukan oleh masing-masing View.

            Color bg = button.getBackground();

            if (bg == null || isNeutral(bg)) {

                button.setBackground(MINT);

                button.setForeground(TEAL_DARK);
            }
        }

        // -------------------------------------
        // TEXT FIELD DAN INPUT
        // -------------------------------------

        else if (
            component instanceof JTextField
            || component instanceof JPasswordField
            || component instanceof JFormattedTextField
            || component instanceof JComboBox
        ) {

            JComponent input = (JComponent) component;

            input.setForeground(TEXT);

            input.setBackground(SURFACE);

            input.setBorder(
                new CompoundBorder(
                    new RoundedBorder(BORDER, 11),
                    new EmptyBorder(7, 11, 7, 11)
                )
            );

            input.setFont(FONT_REGULAR);

            input.setPreferredSize(
                new Dimension(
                    input.getPreferredSize().width,
                    Math.max(
                        40,
                        input.getPreferredSize().height
                    )
                )
            );
        }

        // -------------------------------------
        // TEXT AREA
        // -------------------------------------

        else if (
            component instanceof JTextArea
            || component instanceof JTextPane
        ) {

            component.setForeground(TEXT);

            component.setFont(FONT_REGULAR);
        }

        // -------------------------------------
        // SCROLL PANE
        // -------------------------------------

        else if (component instanceof JScrollPane) {

            JScrollPane scroll =
                (JScrollPane) component;

            scroll.setBorder(
                new RoundedBorder(BORDER, 12)
            );

            scroll.getViewport().setBackground(
                SURFACE
            );
        }

        // -------------------------------------
        // TABBED PANE
        // -------------------------------------

        else if (component instanceof JTabbedPane) {

            JTabbedPane tabs =
                (JTabbedPane) component;

            tabs.setFont(FONT_SEMIBOLD);

            tabs.setForeground(TEXT);

            tabs.setBackground(PAGE);
        }

        // -------------------------------------
        // LABEL
        // -------------------------------------

        else if (component instanceof JLabel) {

            JLabel label = (JLabel) component;

            Font f = label.getFont();

            label.setFont(
                new Font(
                    FONT_NAME,
                    f == null ? Font.PLAIN : f.getStyle(),
                    f == null ? 13 : f.getSize()
                )
            );

            if (label.getForeground() == null) {
                label.setForeground(TEXT);
            }
        }

        // -------------------------------------
        // PANEL
        // -------------------------------------

        else if (component instanceof JPanel) {

            JPanel panel = (JPanel) component;

            panel.setFont(FONT_REGULAR);

            // Jangan mengganti warna panel yang
            // sudah ditentukan secara khusus oleh View.

            if (panel.getBackground() == null) {

                panel.setBackground(PAGE);
            }
        }
    }

    // =========================================
    // 8. MEMBUAT CARD MODERN
    // =========================================

    /**
     * Membuat JPanel card dengan warna putih,
     * sudut membulat dan soft shadow.
     */
    public static JPanel createCard() {

        JPanel panel = new JPanel();

        styleCard(panel);

        return panel;
    }

    /**
     * Mengubah JPanel yang sudah ada menjadi card.
     * Layout dan komponen di dalamnya tetap dipertahankan.
     */
    public static void styleCard(JPanel panel) {

        if (panel == null) {
            return;
        }

        panel.setOpaque(true);

        panel.setBackground(SURFACE);

        panel.setBorder(
            new CompoundBorder(
                new SoftShadowBorder(),
                new EmptyBorder(12, 15, 12, 15)
            )
        );
    }

    // =========================================
    // 9. CARD DENGAN WARNA KHUSUS
    // =========================================

    public static void styleCard(
        JPanel panel,
        Color background
    ) {

        if (panel == null) {
            return;
        }

        panel.setOpaque(true);

        panel.setBackground(
            background == null ? SURFACE : background
        );

        panel.setBorder(
            new CompoundBorder(
                new SoftShadowBorder(),
                new EmptyBorder(12, 15, 12, 15)
            )
        );
    }

    // =========================================
    // 10. HELPER FONT
    // =========================================

    private static Font withFamily(Font font) {

        if (font == null) {
            return FONT_REGULAR;
        }

        return new Font(
            FONT_NAME,
            font.getStyle(),
            font.getSize()
        );
    }

    // =========================================
    // 11. HELPER WARNA NETRAL
    // =========================================

    private static boolean isNeutral(Color c) {

        if (c == null) {
            return true;
        }

        return (
            Math.abs(c.getRed() - 255) < 8
            && Math.abs(c.getGreen() - 255) < 8
            && Math.abs(c.getBlue() - 255) < 8
        ) || (
            Math.abs(c.getRed() - 240) < 15
            && Math.abs(c.getGreen() - 240) < 15
            && Math.abs(c.getBlue() - 240) < 15
        );
    }

    // =========================================
    // 12. BORDER ROUNDED
    // =========================================

    private static class RoundedBorder
        extends AbstractBorder {

        private final Color color;

        private final int radius;

        RoundedBorder(Color color, int radius) {

            this.color = color;

            this.radius = radius;
        }

        @Override
        public void paintBorder(
            Component c,
            Graphics g,
            int x,
            int y,
            int width,
            int height
        ) {

            Graphics2D g2 =
                (Graphics2D) g.create();

            g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
            );

            g2.setColor(color);

            g2.draw(
                new RoundRectangle2D.Float(
                    x,
                    y,
                    width - 1,
                    height - 1,
                    radius,
                    radius
                )
            );

            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {

            return new Insets(2, 3, 2, 3);
        }
    }

    // =========================================
    // 13. SOFT SHADOW BORDER
    // =========================================

    private static class SoftShadowBorder
        extends AbstractBorder {

        @Override
        public void paintBorder(
            Component c,
            Graphics g,
            int x,
            int y,
            int width,
            int height
        ) {

            Graphics2D g2 =
                (Graphics2D) g.create();

            g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
            );

            // Bayangan bertingkat
            for (int i = 5; i >= 1; i--) {

                int alpha = 5 + (6 - i) * 2;

                g2.setColor(
                    new Color(38, 78, 75, alpha)
                );

                g2.drawRoundRect(
                    x + i,
                    y + i,
                    width - (i * 2) - 1,
                    height - (i * 2) - 1,
                    18,
                    18
                );
            }

            // Garis tepi card
            g2.setColor(BORDER);

            g2.drawRoundRect(
                x + 5,
                y + 5,
                width - 11,
                height - 11,
                18,
                18
            );

            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {

            return new Insets(8, 9, 8, 9);
        }
    }
}
