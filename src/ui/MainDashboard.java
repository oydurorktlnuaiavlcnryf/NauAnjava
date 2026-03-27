package ui;

import model.*;
import service.*;
import util.AppTheme;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class MainDashboard extends JPanel {
    private final JFrame frame;
    private final RecipeService recipeService = new RecipeService();
    private final UserService userService = new UserService();
    private JPanel contentPanel;
    private JTextField searchField;
    private JComboBox<String> categoryFilter;
    private JComboBox<String> difficultyFilter;
    private List<Category> categories;

    public MainDashboard(JFrame frame) {
        this.frame = frame;
        setLayout(new BorderLayout());
        setBackground(AppTheme.bg());
        loadCategories();
        buildUI();
        loadRecipes(null, null, null, null);
    }

    private void loadCategories() {
        try { categories = recipeService.getCategories(); } catch (Exception e) { categories = List.of(); }
    }

    private void buildUI() {
        add(createTopBar(), BorderLayout.NORTH);
        contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(AppTheme.bg());
        JScrollPane scroll = new JScrollPane(contentPanel);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);
    }

    private JPanel createTopBar() {
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(AppTheme.cardBg());
        topBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, AppTheme.borderColor()),
                BorderFactory.createEmptyBorder(10, 20, 10, 20)));

        // Left: Logo
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        leftPanel.setOpaque(false);
        JLabel logo = new JLabel("\uD83C\uDF73 NấuĂn");
        logo.setFont(AppTheme.headingFont());
        logo.setForeground(AppTheme.PRIMARY);
        leftPanel.add(logo);
        topBar.add(leftPanel, BorderLayout.WEST);

        // Center: Search + Filters
        JPanel centerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        centerPanel.setOpaque(false);

        searchField = new JTextField(18);
        searchField.setFont(AppTheme.bodyFont());
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.borderColor()),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        searchField.setToolTipText("Tìm theo tên hoặc nguyên liệu...");
        centerPanel.add(searchField);

        categoryFilter = new JComboBox<>();
        categoryFilter.addItem("Tất cả loại");
        for (Category c : categories) categoryFilter.addItem(c.getName());
        categoryFilter.setFont(AppTheme.smallFont());
        centerPanel.add(categoryFilter);

        difficultyFilter = new JComboBox<>(new String[]{"Tất cả độ khó", "EASY", "MEDIUM", "HARD"});
        difficultyFilter.setFont(AppTheme.smallFont());
        centerPanel.add(difficultyFilter);

        JButton searchBtn = AppTheme.primaryButton("🔍 Tìm");
        searchBtn.addActionListener(e -> doSearch());
        centerPanel.add(searchBtn);

        searchField.addActionListener(e -> doSearch());
        topBar.add(centerPanel, BorderLayout.CENTER);

        // Right: Nav buttons
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        rightPanel.setOpaque(false);

        User user = AuthService.getCurrentUser();

        JButton addBtn = AppTheme.successButton("➕ Thêm công thức");
        addBtn.addActionListener(e -> showRecipeForm(null));
        rightPanel.add(addBtn);

        JButton myRecipesBtn = AppTheme.infoButton("📖 Công thức của tôi");
        myRecipesBtn.addActionListener(e -> showMyRecipes());
        rightPanel.add(myRecipesBtn);

        JButton favBtn = AppTheme.styledButton("❤️ Yêu thích", new Color(200, 50, 100));
        favBtn.addActionListener(e -> showFavorites());
        rightPanel.add(favBtn);

        JButton historyBtn = AppTheme.styledButton("📜 Lịch sử", new Color(100, 100, 180));
        historyBtn.addActionListener(e -> showHistory());
        rightPanel.add(historyBtn);

        JButton suggestBtn = AppTheme.styledButton("💡 Gợi ý", new Color(180, 130, 50));
        suggestBtn.addActionListener(e -> showSuggestions());
        rightPanel.add(suggestBtn);

        if (AuthService.isManager() || AuthService.isAdmin()) {
            JButton adminBtn = AppTheme.styledButton("⚙️ Quản trị", new Color(80, 80, 80));
            adminBtn.addActionListener(e -> showAdminPanel());
            rightPanel.add(adminBtn);
        }

        JButton profileBtn = AppTheme.styledButton("👤 " + user.getDisplayName(), new Color(100, 120, 150));
        profileBtn.addActionListener(e -> showProfile());
        rightPanel.add(profileBtn);

        JButton settingsBtn = AppTheme.styledButton("⚙", new Color(130, 130, 140));
        settingsBtn.addActionListener(e -> showSettings());
        rightPanel.add(settingsBtn);

        JButton logoutBtn = AppTheme.dangerButton("Đăng xuất");
        logoutBtn.addActionListener(e -> {
            AuthService.logout();
            frame.getContentPane().removeAll();
            frame.getContentPane().add(new LoginScreen(frame, () -> {
                frame.getContentPane().removeAll();
                frame.getContentPane().add(new MainDashboard(frame));
                frame.revalidate();
                frame.repaint();
            }));
            frame.revalidate();
            frame.repaint();
        });
        rightPanel.add(logoutBtn);
        topBar.add(rightPanel, BorderLayout.EAST);

        return topBar;
    }

    private void doSearch() {
        String keyword = searchField.getText().isBlank() ? null : searchField.getText().trim();
        Integer catId = null;
        if (categoryFilter.getSelectedIndex() > 0) {
            catId = categories.get(categoryFilter.getSelectedIndex() - 1).getId();
        }
        String diff = difficultyFilter.getSelectedIndex() > 0 ? (String) difficultyFilter.getSelectedItem() : null;
        loadRecipes(keyword, catId, diff, null);
    }

    private void loadRecipes(String keyword, Integer categoryId, String difficulty, Integer maxTime) {
        contentPanel.removeAll();
        try {
            List<Recipe> recipes = recipeService.searchRecipes(keyword, categoryId, difficulty, maxTime);
            if (recipes.isEmpty()) {
                JLabel empty = AppTheme.label("Không tìm thấy công thức nào.");
                empty.setHorizontalAlignment(SwingConstants.CENTER);
                empty.setBorder(BorderFactory.createEmptyBorder(50, 0, 0, 0));
                contentPanel.add(empty);
            } else {
                JPanel grid = new JPanel(new GridLayout(0, 3, 15, 15));
                grid.setOpaque(false);
                grid.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
                for (Recipe r : recipes) grid.add(createRecipeCard(r));
                contentPanel.add(grid);
            }
        } catch (Exception e) {
            AppTheme.showError(frame, "Lỗi tải danh sách: " + e.getMessage());
        }
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private JPanel createRecipeCard(Recipe recipe) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(AppTheme.cardBg());
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.borderColor()),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)));
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // Image placeholder
        JPanel imgPanel = new JPanel();
        imgPanel.setPreferredSize(new Dimension(250, 140));
        imgPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 140));
        imgPanel.setBackground(new Color(AppTheme.PRIMARY.getRed(), AppTheme.PRIMARY.getGreen(), AppTheme.PRIMARY.getBlue(), 30));
        JLabel imgLabel = new JLabel("\uD83C\uDF72", SwingConstants.CENTER);
        imgLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 40));
        imgPanel.setLayout(new BorderLayout());
        imgPanel.add(imgLabel, BorderLayout.CENTER);
        imgPanel.setAlignmentX(LEFT_ALIGNMENT);
        card.add(imgPanel);
        card.add(Box.createVerticalStrut(10));

        // Title
        JLabel titleLbl = new JLabel(recipe.getTitle());
        titleLbl.setFont(AppTheme.subheadingFont());
        titleLbl.setForeground(AppTheme.textColor());
        titleLbl.setAlignmentX(LEFT_ALIGNMENT);
        card.add(titleLbl);
        card.add(Box.createVerticalStrut(5));

        // Category + Difficulty
        String meta = (recipe.getCategoryName() != null ? recipe.getCategoryName() : "Chưa phân loại")
                + " • " + difficultyVi(recipe.getDifficulty())
                + " • " + recipe.getCookTimeMinutes() + " phút";
        JLabel metaLbl = new JLabel(meta);
        metaLbl.setFont(AppTheme.smallFont());
        metaLbl.setForeground(AppTheme.textSecondary());
        metaLbl.setAlignmentX(LEFT_ALIGNMENT);
        card.add(metaLbl);
        card.add(Box.createVerticalStrut(5));

        // Rating + Author
        JLabel ratingLbl = new JLabel(AppTheme.starString(recipe.getAvgRating()) + " (" + recipe.getRatingCount() + ") • bởi " + (recipe.getAuthorName() != null ? recipe.getAuthorName() : "Ẩn danh"));
        ratingLbl.setFont(AppTheme.smallFont());
        ratingLbl.setForeground(AppTheme.STAR_COLOR);
        ratingLbl.setAlignmentX(LEFT_ALIGNMENT);
        card.add(ratingLbl);

        // Click to view detail
        card.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { showRecipeDetail(recipe.getId()); }
            public void mouseEntered(MouseEvent e) { card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(AppTheme.PRIMARY, 2),
                    BorderFactory.createEmptyBorder(14, 14, 14, 14))); }
            public void mouseExited(MouseEvent e) { card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(AppTheme.borderColor()),
                    BorderFactory.createEmptyBorder(15, 15, 15, 15))); }
        });

        return card;
    }

    private String difficultyVi(String diff) {
        if (diff == null) return "Trung bình";
        return switch (diff) {
            case "EASY" -> "Dễ";
            case "HARD" -> "Khó";
            default -> "Trung bình";
        };
    }

    // ============ Navigation ============
    private void showRecipeDetail(int recipeId) {
        frame.getContentPane().removeAll();
        frame.getContentPane().add(new RecipeDetailView(frame, recipeId, this::goHome));
        frame.revalidate();
        frame.repaint();
    }

    private void showRecipeForm(Recipe existing) {
        frame.getContentPane().removeAll();
        frame.getContentPane().add(new RecipeFormView(frame, existing, this::goHome));
        frame.revalidate();
        frame.repaint();
    }

    private void showMyRecipes() {
        contentPanel.removeAll();
        try {
            List<Recipe> recipes = recipeService.getMyRecipes(AuthService.getCurrentUser().getId());
            if (recipes.isEmpty()) {
                contentPanel.add(AppTheme.label("Bạn chưa có công thức nào. Hãy tạo công thức mới!"));
            } else {
                JPanel grid = new JPanel(new GridLayout(0, 3, 15, 15));
                grid.setOpaque(false);
                grid.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
                for (Recipe r : recipes) grid.add(createRecipeCard(r));
                contentPanel.add(grid);
            }
        } catch (Exception e) { AppTheme.showError(frame, e.getMessage()); }
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void showFavorites() {
        contentPanel.removeAll();
        try {
            List<Integer> favIds = recipeService.getFavoriteIds(AuthService.getCurrentUser().getId());
            if (favIds.isEmpty()) {
                contentPanel.add(AppTheme.label("Chưa có công thức yêu thích nào."));
            } else {
                JPanel grid = new JPanel(new GridLayout(0, 3, 15, 15));
                grid.setOpaque(false);
                grid.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
                for (int id : favIds) {
                    Recipe r = recipeService.getRecipeDetail(id, 0);
                    if (r != null) grid.add(createRecipeCard(r));
                }
                contentPanel.add(grid);
            }
        } catch (Exception e) { AppTheme.showError(frame, e.getMessage()); }
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void showHistory() {
        contentPanel.removeAll();
        try {
            List<Integer> historyIds = recipeService.getViewHistory(AuthService.getCurrentUser().getId());
            if (historyIds.isEmpty()) {
                contentPanel.add(AppTheme.label("Chưa có lịch sử xem."));
            } else {
                JPanel grid = new JPanel(new GridLayout(0, 3, 15, 15));
                grid.setOpaque(false);
                grid.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
                for (int id : historyIds) {
                    Recipe r = recipeService.getRecipeDetail(id, 0);
                    if (r != null) grid.add(createRecipeCard(r));
                }
                contentPanel.add(grid);
            }
        } catch (Exception e) { AppTheme.showError(frame, e.getMessage()); }
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void showSuggestions() {
        contentPanel.removeAll();
        try {
            List<Recipe> suggestions = recipeService.getSuggestions(AuthService.getCurrentUser().getId());
            JLabel header = AppTheme.headingLabel("💡 Gợi ý cho bạn");
            header.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));
            contentPanel.add(header);
            if (suggestions.isEmpty()) {
                contentPanel.add(AppTheme.label("Chưa có gợi ý. Hãy thêm công thức hoặc đánh giá để nhận gợi ý!"));
            } else {
                JPanel grid = new JPanel(new GridLayout(0, 3, 15, 15));
                grid.setOpaque(false);
                grid.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));
                for (Recipe r : suggestions) grid.add(createRecipeCard(r));
                contentPanel.add(grid);
            }
        } catch (Exception e) { AppTheme.showError(frame, e.getMessage()); }
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void showAdminPanel() {
        frame.getContentPane().removeAll();
        frame.getContentPane().add(new AdminPanel(frame, this::goHome));
        frame.revalidate();
        frame.repaint();
    }

    private void showProfile() {
        frame.getContentPane().removeAll();
        frame.getContentPane().add(new ProfileView(frame, this::goHome));
        frame.revalidate();
        frame.repaint();
    }

    private void showSettings() {
        frame.getContentPane().removeAll();
        frame.getContentPane().add(new SettingsView(frame, this::goHome));
        frame.revalidate();
        frame.repaint();
    }

    private void goHome() {
        frame.getContentPane().removeAll();
        frame.getContentPane().add(new MainDashboard(frame));
        frame.revalidate();
        frame.repaint();
    }
}
