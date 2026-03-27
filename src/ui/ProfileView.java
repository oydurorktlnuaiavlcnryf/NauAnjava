package ui;

import model.User;
import service.AuthService;
import service.UserService;
import util.AppTheme;
import javax.swing.*;
import java.awt.*;

public class ProfileView extends JPanel {
    private final JFrame frame;
    private final Runnable onBack;
    private final UserService userService = new UserService();

    public ProfileView(JFrame frame, Runnable onBack) {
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
        topBar.add(AppTheme.headingLabel("👤 Hồ sơ cá nhân"), BorderLayout.CENTER);
        add(topBar, BorderLayout.NORTH);

        User user = AuthService.getCurrentUser();
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(AppTheme.bg());
        form.setBorder(BorderFactory.createEmptyBorder(30, 60, 30, 60));

        // Avatar
        JLabel avatar = new JLabel("👤", SwingConstants.CENTER);
        avatar.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 64));
        avatar.setAlignmentX(CENTER_ALIGNMENT);
        form.add(avatar);
        form.add(Box.createVerticalStrut(10));

        JLabel roleLabel = new JLabel("Vai trò: " + user.getRole());
        roleLabel.setFont(AppTheme.smallFont());
        roleLabel.setForeground(AppTheme.PRIMARY);
        roleLabel.setAlignmentX(CENTER_ALIGNMENT);
        form.add(roleLabel);
        form.add(Box.createVerticalStrut(5));

        JLabel emailLabel = new JLabel(user.getEmail());
        emailLabel.setFont(AppTheme.smallFont());
        emailLabel.setForeground(AppTheme.textSecondary());
        emailLabel.setAlignmentX(CENTER_ALIGNMENT);
        form.add(emailLabel);
        form.add(Box.createVerticalStrut(25));

        // Name field
        JPanel card = AppTheme.card();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setAlignmentX(LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(500, Integer.MAX_VALUE));

        card.add(makeLabel("Tên hiển thị"));
        card.add(Box.createVerticalStrut(5));
        JTextField nameField = makeField(user.getDisplayName());
        card.add(nameField);
        card.add(Box.createVerticalStrut(12));

        card.add(makeLabel("Giới thiệu"));
        card.add(Box.createVerticalStrut(5));
        JTextArea bioArea = new JTextArea(user.getBio() != null ? user.getBio() : "", 3, 30);
        bioArea.setFont(AppTheme.bodyFont());
        bioArea.setLineWrap(true);
        bioArea.setWrapStyleWord(true);
        bioArea.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.borderColor()),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        bioArea.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        bioArea.setAlignmentX(LEFT_ALIGNMENT);
        card.add(bioArea);
        card.add(Box.createVerticalStrut(15));

        JButton saveBtn = AppTheme.primaryButton("💾 Lưu thay đổi");
        saveBtn.setAlignmentX(LEFT_ALIGNMENT);
        saveBtn.addActionListener(e -> {
            try {
                user.setDisplayName(nameField.getText().trim());
                user.setBio(bioArea.getText().trim());
                userService.updateProfile(user);
                AppTheme.showSuccess(frame, "Cập nhật hồ sơ thành công!");
            } catch (Exception ex) { AppTheme.showError(frame, ex.getMessage()); }
        });
        card.add(saveBtn);

        form.add(card);
        form.add(Box.createVerticalStrut(20));

        // Change password section
        JPanel passCard = AppTheme.card();
        passCard.setLayout(new BoxLayout(passCard, BoxLayout.Y_AXIS));
        passCard.setAlignmentX(LEFT_ALIGNMENT);
        passCard.setMaximumSize(new Dimension(500, Integer.MAX_VALUE));

        JLabel passTitle = AppTheme.headingLabel("🔒 Đổi mật khẩu");
        passTitle.setAlignmentX(LEFT_ALIGNMENT);
        passCard.add(passTitle);
        passCard.add(Box.createVerticalStrut(10));

        passCard.add(makeLabel("Mật khẩu hiện tại"));
        passCard.add(Box.createVerticalStrut(5));
        JPasswordField oldPass = makePassField();
        passCard.add(oldPass);
        passCard.add(Box.createVerticalStrut(10));

        passCard.add(makeLabel("Mật khẩu mới"));
        passCard.add(Box.createVerticalStrut(5));
        JPasswordField newPass = makePassField();
        passCard.add(newPass);
        passCard.add(Box.createVerticalStrut(10));

        passCard.add(makeLabel("Xác nhận mật khẩu mới"));
        passCard.add(Box.createVerticalStrut(5));
        JPasswordField confirmPass = makePassField();
        passCard.add(confirmPass);
        passCard.add(Box.createVerticalStrut(15));

        JButton changePassBtn = AppTheme.styledButton("🔑 Đổi mật khẩu", new Color(52, 152, 219));
        changePassBtn.setAlignmentX(LEFT_ALIGNMENT);
        changePassBtn.addActionListener(e -> {
            String oldP = new String(oldPass.getPassword());
            String newP = new String(newPass.getPassword());
            String confirmP = new String(confirmPass.getPassword());
            if (!newP.equals(confirmP)) { AppTheme.showError(frame, "Mật khẩu mới không khớp!"); return; }
            try {
                new AuthService().changePassword(user.getId(), oldP, newP);
                AppTheme.showSuccess(frame, "Đổi mật khẩu thành công!");
                oldPass.setText(""); newPass.setText(""); confirmPass.setText("");
            } catch (Exception ex) { AppTheme.showError(frame, ex.getMessage()); }
        });
        passCard.add(changePassBtn);

        form.add(passCard);
        form.add(Box.createVerticalStrut(20));

        // Delete account
        JButton deleteBtn = AppTheme.dangerButton("🗑 Xóa tài khoản");
        deleteBtn.setAlignmentX(LEFT_ALIGNMENT);
        deleteBtn.addActionListener(e -> {
            if (AppTheme.confirm(frame, "Bạn có chắc muốn xóa tài khoản? Hành động này không thể hoàn tác!")) {
                try {
                    userService.deleteUser(user.getId());
                    AuthService.logout();
                    frame.getContentPane().removeAll();
                    frame.getContentPane().add(new LoginScreen(frame, () -> { frame.getContentPane().removeAll(); frame.getContentPane().add(new MainDashboard(frame)); frame.revalidate(); frame.repaint(); }));
                    frame.revalidate(); frame.repaint();
                } catch (Exception ex) { AppTheme.showError(frame, ex.getMessage()); }
            }
        });
        form.add(deleteBtn);

        JScrollPane scroll = new JScrollPane(form);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);
    }

    private JLabel makeLabel(String text) {
        JLabel lbl = AppTheme.label(text);
        lbl.setFont(AppTheme.subheadingFont());
        lbl.setAlignmentX(LEFT_ALIGNMENT);
        return lbl;
    }

    private JTextField makeField(String value) {
        JTextField f = new JTextField(value, 25);
        f.setFont(AppTheme.bodyFont());
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.borderColor()),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        f.setAlignmentX(LEFT_ALIGNMENT);
        return f;
    }

    private JPasswordField makePassField() {
        JPasswordField f = new JPasswordField(25);
        f.setFont(AppTheme.bodyFont());
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.borderColor()),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        f.setAlignmentX(LEFT_ALIGNMENT);
        return f;
    }
}
