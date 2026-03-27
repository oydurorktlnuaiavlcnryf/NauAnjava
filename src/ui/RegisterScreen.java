package ui;

import service.AuthService;
import util.AppTheme;
import javax.swing.*;
import java.awt.*;

public class RegisterScreen extends JPanel {
    private final JFrame frame;
    private final Runnable onLoginSuccess;

    public RegisterScreen(JFrame frame, Runnable onLoginSuccess) {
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
        card.setPreferredSize(new Dimension(420, 580));

        JLabel title = new JLabel("Đăng Ký Tài Khoản");
        title.setFont(AppTheme.titleFont());
        title.setForeground(AppTheme.PRIMARY);
        title.setAlignmentX(CENTER_ALIGNMENT);
        card.add(title);
        card.add(Box.createVerticalStrut(30));

        // Name
        card.add(makeLabel("Tên hiển thị"));
        card.add(Box.createVerticalStrut(5));
        JTextField nameField = makeTextField();
        card.add(nameField);
        card.add(Box.createVerticalStrut(15));

        // Email
        card.add(makeLabel("Email"));
        card.add(Box.createVerticalStrut(5));
        JTextField emailField = makeTextField();
        card.add(emailField);
        card.add(Box.createVerticalStrut(15));

        // Password
        card.add(makeLabel("Mật khẩu (tối thiểu 6 ký tự)"));
        card.add(Box.createVerticalStrut(5));
        JPasswordField passField = makePasswordField();
        card.add(passField);
        card.add(Box.createVerticalStrut(15));

        // Confirm password
        card.add(makeLabel("Xác nhận mật khẩu"));
        card.add(Box.createVerticalStrut(5));
        JPasswordField confirmField = makePasswordField();
        card.add(confirmField);
        card.add(Box.createVerticalStrut(25));

        // Register button
        JButton regBtn = AppTheme.successButton("Đăng Ký");
        regBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        regBtn.setAlignmentX(LEFT_ALIGNMENT);
        regBtn.addActionListener(e -> handleRegister(
                nameField.getText(),
                emailField.getText(),
                new String(passField.getPassword()),
                new String(confirmField.getPassword())
        ));
        card.add(regBtn);
        card.add(Box.createVerticalStrut(12));

        // Back to login
        JPanel backPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        backPanel.setOpaque(false);
        backPanel.setAlignmentX(LEFT_ALIGNMENT);
        JLabel backLabel = AppTheme.label("Đã có tài khoản? ");
        backLabel.setFont(AppTheme.smallFont());
        backPanel.add(backLabel);

        JButton backBtn = new JButton("Đăng nhập");
        backBtn.setFont(AppTheme.smallFont());
        backBtn.setForeground(AppTheme.PRIMARY);
        backBtn.setBorderPainted(false);
        backBtn.setContentAreaFilled(false);
        backBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        backBtn.addActionListener(e -> showLogin());
        backPanel.add(backBtn);
        card.add(backPanel);

        add(card);
    }

    private JLabel makeLabel(String text) {
        JLabel lbl = AppTheme.label(text);
        lbl.setAlignmentX(LEFT_ALIGNMENT);
        return lbl;
    }

    private JTextField makeTextField() {
        JTextField field = new JTextField(20);
        field.setFont(AppTheme.bodyFont());
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.borderColor()),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        field.setAlignmentX(LEFT_ALIGNMENT);
        return field;
    }

    private JPasswordField makePasswordField() {
        JPasswordField field = new JPasswordField(20);
        field.setFont(AppTheme.bodyFont());
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.borderColor()),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        field.setAlignmentX(LEFT_ALIGNMENT);
        return field;
    }

    private void handleRegister(String name, String email, String password, String confirm) {
        if (!password.equals(confirm)) {
            AppTheme.showError(frame, "Mật khẩu xác nhận không khớp!");
            return;
        }
        try {
            AuthService authService = new AuthService();
            authService.register(email, password, name);
            authService.login(email, password);
            AppTheme.showSuccess(frame, "Đăng ký thành công! Chào mừng " + name);
            onLoginSuccess.run();
        } catch (Exception ex) {
            AppTheme.showError(frame, ex.getMessage());
        }
    }

    private void showLogin() {
        frame.getContentPane().removeAll();
        frame.getContentPane().add(new LoginScreen(frame, onLoginSuccess));
        frame.revalidate();
        frame.repaint();
    }
}
