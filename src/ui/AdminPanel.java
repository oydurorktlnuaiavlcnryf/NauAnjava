package ui;

import model.*;
import service.*;
import util.AppTheme;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

public class AdminPanel extends JPanel {
    private final JFrame frame;
    private final Runnable onBack;
    private final UserService userService = new UserService();
    private final RecipeService recipeService = new RecipeService();

    public AdminPanel(JFrame frame, Runnable onBack) {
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
        JLabel heading = AppTheme.headingLabel("⚙️ Bảng Quản Trị");
        topBar.add(heading, BorderLayout.CENTER);
        add(topBar, BorderLayout.NORTH);

        // Tabbed pane
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(AppTheme.bodyFont());
        tabs.addTab("📊 Thống kê", createStatsPanel());
        tabs.addTab("👥 Quản lý người dùng", createUsersPanel());
        tabs.addTab("📖 Quản lý công thức", createRecipesPanel());
        add(tabs, BorderLayout.CENTER);
    }

    private JPanel createStatsPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(2, 3, 20, 20));
        panel.setBackground(AppTheme.bg());
        panel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        try {
            int totalUsers = userService.getTotalUsers();
            int totalRecipes = recipeService.getTotalRecipes();
            int totalViews = recipeService.getTotalViews();

            panel.add(createStatCard("👥 Tổng người dùng", String.valueOf(totalUsers), AppTheme.INFO));
            panel.add(createStatCard("📖 Tổng công thức", String.valueOf(totalRecipes), AppTheme.SUCCESS));
            panel.add(createStatCard("👁 Tổng lượt xem", String.valueOf(totalViews), AppTheme.PRIMARY));
            panel.add(createStatCard("🔒 Trạng thái hệ thống", "Hoạt động", AppTheme.SUCCESS));
            panel.add(createStatCard("💾 Database", "nauandb", AppTheme.INFO));
            panel.add(createStatCard("☕ Java Version", System.getProperty("java.version"), new Color(150, 100, 50)));
        } catch (Exception e) {
            panel.add(AppTheme.label("Lỗi tải thống kê: " + e.getMessage()));
        }
        return panel;
    }

    private JPanel createStatCard(String label, String value, Color accentColor) {
        JPanel card = AppTheme.card();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(accentColor, 2),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)));

        JLabel valLabel = new JLabel(value);
        valLabel.setFont(AppTheme.font(Font.BOLD, 32));
        valLabel.setForeground(accentColor);
        valLabel.setAlignmentX(CENTER_ALIGNMENT);
        card.add(valLabel);
        card.add(Box.createVerticalStrut(8));

        JLabel nameLabel = new JLabel(label);
        nameLabel.setFont(AppTheme.bodyFont());
        nameLabel.setForeground(AppTheme.textSecondary());
        nameLabel.setAlignmentX(CENTER_ALIGNMENT);
        card.add(nameLabel);

        return card;
    }

    private JPanel createUsersPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(AppTheme.bg());

        try {
            List<User> users = userService.getAllUsers();
            String[] cols = {"ID", "Email", "Tên", "Vai trò", "Trạng thái", "Ngày tạo", "Hành động"};
            Object[][] data = new Object[users.size()][cols.length];
            for (int i = 0; i < users.size(); i++) {
                User u = users.get(i);
                data[i] = new Object[]{u.getId(), u.getEmail(), u.getDisplayName(), u.getRole(), u.isLocked() ? "🔒 Đã khóa" : "✅ Hoạt động", u.getCreatedAt() != null ? u.getCreatedAt().toString().substring(0, 10) : "", "..."};
            }

            DefaultTableModel model = new DefaultTableModel(data, cols) { public boolean isCellEditable(int r, int c) { return c == cols.length - 1; } };
            JTable table = new JTable(model);
            table.setFont(AppTheme.bodyFont());
            table.setRowHeight(35);
            table.getTableHeader().setFont(AppTheme.subheadingFont());

            // Action column
            table.getColumn("Hành động").setCellRenderer(new ButtonRenderer());
            table.getColumn("Hành động").setCellEditor(new ButtonEditor(users, panel));

            JScrollPane scroll = new JScrollPane(table);
            panel.add(scroll, BorderLayout.CENTER);
        } catch (Exception e) {
            panel.add(AppTheme.label("Lỗi tải: " + e.getMessage()), BorderLayout.CENTER);
        }

        return panel;
    }

    private JPanel createRecipesPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(AppTheme.bg());

        // Status filter
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filterPanel.setOpaque(false);
        JComboBox<String> statusFilter = new JComboBox<>(new String[]{"APPROVED", "PENDING", "HIDDEN"});
        statusFilter.setFont(AppTheme.bodyFont());
        filterPanel.add(AppTheme.label("Trạng thái: "));
        filterPanel.add(statusFilter);

        JButton filterBtn = AppTheme.primaryButton("Lọc");
        filterBtn.addActionListener(e -> loadRecipeTable(panel, (String) statusFilter.getSelectedItem()));
        filterPanel.add(filterBtn);
        panel.add(filterPanel, BorderLayout.NORTH);

        loadRecipeTable(panel, "APPROVED");
        return panel;
    }

    private void loadRecipeTable(JPanel parent, String status) {
        try {
            List<Recipe> recipes = recipeService.getAllRecipesAdmin(status);
            String[] cols = {"ID", "Tiêu đề", "Tác giả", "Trạng thái", "Ngày tạo", "Hành động"};
            Object[][] data = new Object[recipes.size()][cols.length];
            for (int i = 0; i < recipes.size(); i++) {
                Recipe r = recipes.get(i);
                data[i] = new Object[]{r.getId(), r.getTitle(), r.getAuthorName(), r.getStatus(), r.getCreatedAt() != null ? r.getCreatedAt().toString().substring(0, 10) : "", "..."};
            }

            DefaultTableModel model = new DefaultTableModel(data, cols);
            JTable table = new JTable(model);
            table.setFont(AppTheme.bodyFont());
            table.setRowHeight(35);
            table.getTableHeader().setFont(AppTheme.subheadingFont());

            // Add popup menu for actions
            table.addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseClicked(java.awt.event.MouseEvent e) {
                    if (e.getClickCount() == 2) {
                        int row = table.getSelectedRow();
                        if (row >= 0) {
                            int recipeId = (int) table.getValueAt(row, 0);
                            String[] options = {"Duyệt", "Ẩn", "Xóa", "Hủy"};
                            int choice = JOptionPane.showOptionDialog(frame, "Chọn hành động cho công thức #" + recipeId,
                                    "Quản lý công thức", 0, JOptionPane.QUESTION_MESSAGE, null, options, options[3]);
                            try {
                                Recipe recipe = recipeService.getRecipeDetail(recipeId, 0);
                                if (recipe == null) return;
                                switch (choice) {
                                    case 0: recipe.setStatus("APPROVED"); recipeService.updateRecipe(recipe, null, null); break;
                                    case 1: recipe.setStatus("HIDDEN"); recipeService.updateRecipe(recipe, null, null); break;
                                    case 2: if (AppTheme.confirm(frame, "Xác nhận xóa?")) recipeService.deleteRecipe(recipeId); break;
                                }
                                loadRecipeTable(parent, status);
                            } catch (Exception ex) { AppTheme.showError(frame, ex.getMessage()); }
                        }
                    }
                }
            });

            // Replace center component
            BorderLayout layout = (BorderLayout) parent.getLayout();
            Component center = layout.getLayoutComponent(BorderLayout.CENTER);
            if (center != null) parent.remove(center);
            parent.add(new JScrollPane(table), BorderLayout.CENTER);
            parent.revalidate();
            parent.repaint();
        } catch (Exception e) {
            AppTheme.showError(frame, e.getMessage());
        }
    }

    // ============ Table Button Helpers ============
    class ButtonRenderer extends JButton implements TableCellRenderer {
        public ButtonRenderer() { setOpaque(true); setFont(AppTheme.smallFont()); }
        public Component getTableCellRendererComponent(JTable table, Object value, boolean sel, boolean focus, int row, int col) {
            setText("Hành động");
            setBackground(AppTheme.INFO);
            setForeground(Color.WHITE);
            return this;
        }
    }

    class ButtonEditor extends DefaultCellEditor {
        private final List<User> users;
        private final JPanel parentPanel;
        private JButton button;
        private int row;

        public ButtonEditor(List<User> users, JPanel parentPanel) {
            super(new JCheckBox());
            this.users = users;
            this.parentPanel = parentPanel;
            button = new JButton("Hành động");
            button.addActionListener(e -> {
                fireEditingStopped();
                if (row >= 0 && row < users.size()) {
                    User user = users.get(row);
                    String[] options = user.isLocked() ? new String[]{"Mở khóa", "Đổi vai trò", "Xóa", "Hủy"} : new String[]{"Khóa", "Đổi vai trò", "Xóa", "Hủy"};
                    int choice = JOptionPane.showOptionDialog(frame, "Hành động cho: " + user.getDisplayName() + " (" + user.getEmail() + ")", "Quản lý người dùng", 0, JOptionPane.QUESTION_MESSAGE, null, options, options[3]);
                    try {
                        switch (choice) {
                            case 0: userService.toggleLock(user.getId()); break;
                            case 1:
                                String[] roles = {"USER", "MANAGER", "ADMIN"};
                                String newRole = (String) JOptionPane.showInputDialog(frame, "Chọn vai trò mới:", "Đổi vai trò", JOptionPane.QUESTION_MESSAGE, null, roles, user.getRole());
                                if (newRole != null) userService.changeRole(user.getId(), newRole);
                                break;
                            case 2: if (AppTheme.confirm(frame, "Xác nhận xóa user?")) userService.deleteUser(user.getId()); break;
                        }
                        // Refresh
                        frame.getContentPane().removeAll();
                        frame.getContentPane().add(new AdminPanel(frame, onBack));
                        frame.revalidate();
                        frame.repaint();
                    } catch (Exception ex) { AppTheme.showError(frame, ex.getMessage()); }
                }
            });
        }
        public Component getTableCellEditorComponent(JTable table, Object value, boolean sel, int r, int c) { row = r; return button; }
        public Object getCellEditorValue() { return "..."; }
    }
}
