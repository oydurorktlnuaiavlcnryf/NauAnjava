package util;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/**
 * Utility class for shared UI operations - theming, colors, fonts, helpers
 */
public class AppTheme {
    // ============= Theme State =============
    private static boolean darkMode = false;
    private static float fontScale = 1.0f;

    // ============= Color Palette =============
    // Light mode
    public static final Color LIGHT_BG = new Color(245, 245, 250);
    public static final Color LIGHT_CARD = Color.WHITE;
    public static final Color LIGHT_TEXT = new Color(30, 30, 50);
    public static final Color LIGHT_TEXT_SECONDARY = new Color(120, 120, 140);
    public static final Color LIGHT_BORDER = new Color(220, 220, 230);

    // Dark mode
    public static final Color DARK_BG = new Color(25, 25, 35);
    public static final Color DARK_CARD = new Color(40, 40, 55);
    public static final Color DARK_TEXT = new Color(230, 230, 245);
    public static final Color DARK_TEXT_SECONDARY = new Color(160, 160, 175);
    public static final Color DARK_BORDER = new Color(60, 60, 75);

    // Accent
    public static final Color PRIMARY = new Color(255, 107, 53);     // Orange
    public static final Color PRIMARY_DARK = new Color(220, 80, 30);
    public static final Color SUCCESS = new Color(46, 204, 113);
    public static final Color DANGER = new Color(231, 76, 60);
    public static final Color WARNING = new Color(241, 196, 15);
    public static final Color INFO = new Color(52, 152, 219);
    public static final Color STAR_COLOR = new Color(255, 193, 7);

    // ============= Getters =============
    public static Color bg() { return darkMode ? DARK_BG : LIGHT_BG; }
    public static Color cardBg() { return darkMode ? DARK_CARD : LIGHT_CARD; }
    public static Color textColor() { return darkMode ? DARK_TEXT : LIGHT_TEXT; }
    public static Color textSecondary() { return darkMode ? DARK_TEXT_SECONDARY : LIGHT_TEXT_SECONDARY; }
    public static Color borderColor() { return darkMode ? DARK_BORDER : LIGHT_BORDER; }

    public static boolean isDarkMode() { return darkMode; }
    public static void setDarkMode(boolean dark) { darkMode = dark; }
    public static float getFontScale() { return fontScale; }
    public static void setFontScale(float scale) { fontScale = Math.max(0.8f, Math.min(1.5f, scale)); }

    // ============= Font Factory =============
    public static Font font(int style, float size) {
        return new Font("Segoe UI", style, Math.round(size * fontScale));
    }

    public static Font titleFont() { return font(Font.BOLD, 24); }
    public static Font headingFont() { return font(Font.BOLD, 18); }
    public static Font subheadingFont() { return font(Font.BOLD, 14); }
    public static Font bodyFont() { return font(Font.PLAIN, 14); }
    public static Font smallFont() { return font(Font.PLAIN, 12); }

    // ============= Styled Components =============
    public static JButton styledButton(String text, Color bgColor) {
        JButton btn = new JButton(text);
        btn.setFont(bodyFont());
        btn.setBackground(bgColor);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setOpaque(true);
        btn.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        // Hover effect
        Color hoverColor = bgColor.darker();
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setBackground(hoverColor); }
            public void mouseExited(MouseEvent e) { btn.setBackground(bgColor); }
        });
        return btn;
    }

    public static JButton primaryButton(String text) { return styledButton(text, PRIMARY); }
    public static JButton dangerButton(String text) { return styledButton(text, DANGER); }
    public static JButton successButton(String text) { return styledButton(text, SUCCESS); }
    public static JButton infoButton(String text) { return styledButton(text, INFO); }

    public static JTextField styledTextField(String placeholder) {
        JTextField field = new JTextField(20);
        field.setFont(bodyFont());
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderColor()),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        field.setBackground(cardBg());
        field.setForeground(textColor());
        field.setCaretColor(textColor());

        // Placeholder
        field.setText(placeholder);
        field.setForeground(textSecondary());
        field.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                if (field.getText().equals(placeholder)) {
                    field.setText("");
                    field.setForeground(textColor());
                }
            }
            public void focusLost(FocusEvent e) {
                if (field.getText().isEmpty()) {
                    field.setText(placeholder);
                    field.setForeground(textSecondary());
                }
            }
        });
        return field;
    }

    public static JPasswordField styledPasswordField(String placeholder) {
        JPasswordField field = new JPasswordField(20);
        field.setFont(bodyFont());
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderColor()),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        field.setBackground(cardBg());
        field.setForeground(textColor());
        field.setCaretColor(textColor());
        return field;
    }

    public static JPanel card() {
        JPanel panel = new JPanel();
        panel.setBackground(cardBg());
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderColor()),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)
        ));
        return panel;
    }

    public static JLabel label(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(bodyFont());
        lbl.setForeground(textColor());
        return lbl;
    }

    public static JLabel headingLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(headingFont());
        lbl.setForeground(textColor());
        return lbl;
    }

    public static String starString(double rating) {
        StringBuilder sb = new StringBuilder();
        for (int i = 1; i <= 5; i++) {
            sb.append(i <= rating ? "★" : "☆");
        }
        return sb.toString();
    }

    public static void showSuccess(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Thành công", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void showError(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Lỗi", JOptionPane.ERROR_MESSAGE);
    }

    public static boolean confirm(Component parent, String message) {
        return JOptionPane.showConfirmDialog(parent, message, "Xác nhận", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }
}
