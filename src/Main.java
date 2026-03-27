import database.DatabaseConfig;
import ui.LoginScreen;
import ui.MainDashboard;
import javax.swing.*;
import java.awt.*;

public class Main {
    private static JFrame frame;

    public static void main(String[] args) {
        // Set look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        // Initialize database
        System.out.println("=== NấuĂn - Chia sẻ Công thức Nấu ăn ===");
        System.out.println("Đang khởi tạo database...");

        try {
            DatabaseConfig.getInstance().initializeDatabase();
            System.out.println("Database sẵn sàng!");
        } catch (Exception e) {
            System.err.println("Lỗi khởi tạo database: " + e.getMessage());
            JOptionPane.showMessageDialog(null,
                    "Không thể kết nối database!\n\n" +
                    "Hãy đảm bảo:\n" +
                    "1. MySQL/MariaDB đang chạy trên localhost:3306\n" +
                    "2. User 'root' không có mật khẩu\n\n" +
                    "Chi tiết lỗi: " + e.getMessage(),
                    "Lỗi Database", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Launch UI
        SwingUtilities.invokeLater(() -> {
            frame = new JFrame("NấuĂn - Chia sẻ Công thức Nấu ăn");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(1280, 800);
            frame.setMinimumSize(new Dimension(1000, 600));
            frame.setLocationRelativeTo(null);

            // Start with login screen
            Runnable onLoginSuccess = () -> {
                frame.getContentPane().removeAll();
                frame.getContentPane().add(new MainDashboard(frame));
                frame.revalidate();
                frame.repaint();
            };

            frame.getContentPane().add(new LoginScreen(frame, onLoginSuccess));
            frame.setVisible(true);

            System.out.println("Ứng dụng đã khởi chạy!");
            System.out.println("Tài khoản admin mặc định: admin@nauan.com / admin123");
        });
    }
}