package ui;

import util.AppTheme;
import javax.swing.*;
import java.awt.*;

public class SettingsView extends JPanel {
    private final JFrame frame;
    private final Runnable onBack;

    public SettingsView(JFrame frame, Runnable onBack) {
        this.frame = frame;
        this.onBack = onBack;
        setLayout(new BorderLayout());
        setBackground(AppTheme.bg());
        buildUI();
    }

    private void buildUI() {
        // Top bar
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(AppTheme.cardBg());
        topBar.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        JButton backBtn = AppTheme.styledButton("← Quay lại", new Color(100, 100, 120));
        backBtn.addActionListener(e -> onBack.run());
        topBar.add(backBtn, BorderLayout.WEST);
        topBar.add(AppTheme.headingLabel("⚙️ Cài đặt"), BorderLayout.CENTER);
        add(topBar, BorderLayout.NORTH);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(AppTheme.bg());
        content.setBorder(BorderFactory.createEmptyBorder(30, 60, 30, 60));

        // Dark mode toggle
        JPanel themeCard = AppTheme.card();
        themeCard.setLayout(new BoxLayout(themeCard, BoxLayout.Y_AXIS));
        themeCard.setAlignmentX(LEFT_ALIGNMENT);
        themeCard.setMaximumSize(new Dimension(500, Integer.MAX_VALUE));

        JLabel themeTitle = AppTheme.headingLabel("🎨 Giao diện");
        themeTitle.setAlignmentX(LEFT_ALIGNMENT);
        themeCard.add(themeTitle);
        themeCard.add(Box.createVerticalStrut(15));

        JPanel modePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        modePanel.setOpaque(false);
        JLabel modeLabel = AppTheme.label("Chế độ hiển thị: ");
        modePanel.add(modeLabel);

        JToggleButton darkToggle = new JToggleButton(AppTheme.isDarkMode() ? "🌙 Tối" : "☀️ Sáng");
        darkToggle.setFont(AppTheme.bodyFont());
        darkToggle.setSelected(AppTheme.isDarkMode());
        darkToggle.addActionListener(e -> {
            AppTheme.setDarkMode(darkToggle.isSelected());
            darkToggle.setText(AppTheme.isDarkMode() ? "🌙 Tối" : "☀️ Sáng");
            // Rebuild the whole UI
            SwingUtilities.invokeLater(() -> {
                frame.getContentPane().removeAll();
                frame.getContentPane().add(new SettingsView(frame, onBack));
                frame.revalidate();
                frame.repaint();
            });
        });
        modePanel.add(darkToggle);
        themeCard.add(modePanel);

        content.add(themeCard);
        content.add(Box.createVerticalStrut(20));

        // Font size
        JPanel fontCard = AppTheme.card();
        fontCard.setLayout(new BoxLayout(fontCard, BoxLayout.Y_AXIS));
        fontCard.setAlignmentX(LEFT_ALIGNMENT);
        fontCard.setMaximumSize(new Dimension(500, Integer.MAX_VALUE));

        JLabel fontTitle = AppTheme.headingLabel("🔤 Kích cỡ chữ");
        fontTitle.setAlignmentX(LEFT_ALIGNMENT);
        fontCard.add(fontTitle);
        fontCard.add(Box.createVerticalStrut(15));

        JPanel sizePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        sizePanel.setOpaque(false);

        JLabel sizeLabel = AppTheme.label("Tỷ lệ: " + Math.round(AppTheme.getFontScale() * 100) + "%");
        sizePanel.add(sizeLabel);

        JSlider sizeSlider = new JSlider(80, 150, Math.round(AppTheme.getFontScale() * 100));
        sizeSlider.setMajorTickSpacing(10);
        sizeSlider.setMinorTickSpacing(5);
        sizeSlider.setPaintTicks(true);
        sizeSlider.setPaintLabels(true);
        sizeSlider.setOpaque(false);
        sizeSlider.addChangeListener(e -> {
            float scale = sizeSlider.getValue() / 100f;
            sizeLabel.setText("Tỷ lệ: " + sizeSlider.getValue() + "%");
            AppTheme.setFontScale(scale);
        });
        sizePanel.add(sizeSlider);
        fontCard.add(sizePanel);

        JButton applyBtn = AppTheme.primaryButton("Áp dụng");
        applyBtn.setAlignmentX(LEFT_ALIGNMENT);
        applyBtn.addActionListener(e -> {
            frame.getContentPane().removeAll();
            frame.getContentPane().add(new SettingsView(frame, onBack));
            frame.revalidate();
            frame.repaint();
        });
        fontCard.add(Box.createVerticalStrut(10));
        fontCard.add(applyBtn);

        content.add(fontCard);
        content.add(Box.createVerticalStrut(20));

        // About
        JPanel aboutCard = AppTheme.card();
        aboutCard.setLayout(new BoxLayout(aboutCard, BoxLayout.Y_AXIS));
        aboutCard.setAlignmentX(LEFT_ALIGNMENT);
        aboutCard.setMaximumSize(new Dimension(500, Integer.MAX_VALUE));

        aboutCard.add(AppTheme.headingLabel("ℹ️ Về ứng dụng"));
        aboutCard.add(Box.createVerticalStrut(10));
        aboutCard.add(AppTheme.label("NấuĂn - Ứng dụng chia sẻ công thức nấu ăn"));
        aboutCard.add(AppTheme.label("Phiên bản: 1.0.0"));
        aboutCard.add(AppTheme.label("Java: " + System.getProperty("java.version")));
        aboutCard.add(AppTheme.label("Đồ án môn học - 2026"));

        content.add(aboutCard);

        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(null);
        add(scroll, BorderLayout.CENTER);
    }
}
