package ui;

import service.AuthService;
import model.User;
import util.AppTheme;
import javax.swing.*;
import java.awt.*;

public class LoginScreen extends JPanel {
    private final JFrame frame;
    private final Runnable onLoginSuccess;

    public LoginScreen(JFrame frame, Runnable onLoginSuccess) {
        this.frame = frame;
        this.onLoginSuccess = onLoginSuccess;
        setBackground(AppTheme.bg());
        setLayout(new GridBagLayout());
        buildUI();
    }

    private void buildUI() {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(AppTheme.cardBg());
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.borderColor()),
                BorderFactory.createEmptyBorder(40, 50, 40, 50)
        ));
        card.setPreferredSize(new Dimension(420, 520));

        // Logo/Title
        JLabel logo = new JLabel("\uD83C\uDF73");  // cooking emoji
        logo.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 48));
        logo.setAlignmentX(CENTER_ALIGNMENT);
        card.add(logo);
        card.add(Box.createVerticalStrut(10));

        JLabel title = new JLabel("NấuĂn");
        title.setFont(AppTheme.titleFont());
        title.setForeground(AppTheme.PRIMARY);
        title.setAlignmentX(CENTER_ALIGNMENT);
        card.add(title);

        JLabel subtitle = new JLabel("Chia sẻ công thức nấu ăn");
        subtitle.setFont(AppTheme.smallFont());
        subtitle.setForeground(AppTheme.textSecondary());
        subtitle.setAlignmentX(CENTER_ALIGNMENT);
        card.add(subtitle);
        card.add(Box.createVerticalStrut(30));

        // Email field
        JLabel emailLabel = AppTheme.label("Email");
        emailLabel.setAlignmentX(LEFT_ALIGNMENT);
        card.add(emailLabel);
        card.add(Box.createVerticalStrut(5));

        JTextField emailField = new JTextField(20);
        emailField.setFont(AppTheme.bodyFont());
        emailField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        emailField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.borderColor()),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        emailField.setAlignmentX(LEFT_ALIGNMENT);
        card.add(emailField);
        card.add(Box.createVerticalStrut(15));

        // Password field
        JLabel passLabel = AppTheme.label("Mật khẩu");
        passLabel.setAlignmentX(LEFT_ALIGNMENT);
        card.add(passLabel);
        card.add(Box.createVerticalStrut(5));

        JPasswordField passField = new JPasswordField(20);
        passField.setFont(AppTheme.bodyFont());
        passField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        passField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.borderColor()),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        passField.setAlignmentX(LEFT_ALIGNMENT);
        card.add(passField);
        card.add(Box.createVerticalStrut(5));

        // Forgot password link
        JButton forgotBtn = new JButton("Quên mật khẩu?");
        forgotBtn.setFont(AppTheme.smallFont());
        forgotBtn.setForeground(AppTheme.INFO);
        forgotBtn.setBorderPainted(false);
        forgotBtn.setContentAreaFilled(false);
        forgotBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        forgotBtn.setAlignmentX(LEFT_ALIGNMENT);
        forgotBtn.addActionListener(e -> handleForgot());
        card.add(forgotBtn);
        card.add(Box.createVerticalStrut(20));

        // Login button
        JButton loginBtn = AppTheme.primaryButton("Đăng nhập");
        loginBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        loginBtn.setAlignmentX(LEFT_ALIGNMENT);
        loginBtn.addActionListener(e -> handleLogin(emailField.getText(), new String(passField.getPassword())));
        card.add(loginBtn);
        card.add(Box.createVerticalStrut(12));

        // Register link
        JPanel regPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        regPanel.setOpaque(false);
        regPanel.setAlignmentX(LEFT_ALIGNMENT);
        JLabel regLabel = AppTheme.label("Chưa có tài khoản? ");
        regLabel.setFont(AppTheme.smallFont());
        regPanel.add(regLabel);

        JButton regBtn = new JButton("Đăng ký ngay");
        regBtn.setFont(AppTheme.smallFont());
        regBtn.setForeground(AppTheme.PRIMARY);
        regBtn.setBorderPainted(false);
        regBtn.setContentAreaFilled(false);
        regBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        regBtn.addActionListener(e -> showRegister());
        regPanel.add(regBtn);
        card.add(regPanel);

        // Enter key to login
        passField.addActionListener(e -> handleLogin(emailField.getText(), new String(passField.getPassword())));

        add(card);
    }

    private void handleLogin(String email, String password) {
        try {
            AuthService authService = new AuthService();
            authService.login(email, password);
            onLoginSuccess.run();
        } catch (Exception ex) {
            AppTheme.showError(frame, ex.getMessage());
        }
    }

    private void handleForgot() {
        String email = JOptionPane.showInputDialog(frame, "Nhập email để reset mật khẩu:", "Quên mật khẩu", JOptionPane.QUESTION_MESSAGE);
        if (email != null && !email.isBlank()) {
            try {
                new AuthService().resetPassword(email);
                AppTheme.showSuccess(frame, "Mật khẩu đã được reset thành: 123456\nVui lòng đổi mật khẩu sau khi đăng nhập.");
            } catch (Exception ex) {
                AppTheme.showError(frame, ex.getMessage());
            }
        }
    }

    private void showRegister() {
        frame.getContentPane().removeAll();
        frame.getContentPane().add(new RegisterScreen(frame, onLoginSuccess));
        frame.revalidate();
        frame.repaint();
    }
}
