package ui;

import model.*;
import service.*;
import util.AppTheme;
import javax.swing.*;
import java.awt.*;
import java.awt.datatransfer.*;
import java.util.List;

public class RecipeDetailView extends JPanel {
    private final JFrame frame;
    private final int recipeId;
    private final Runnable onBack;
    private final RecipeService recipeService = new RecipeService();
    private Recipe recipe;

    public RecipeDetailView(JFrame frame, int recipeId, Runnable onBack) {
        this.frame = frame;
        this.recipeId = recipeId;
        this.onBack = onBack;
        setLayout(new BorderLayout());
        setBackground(AppTheme.bg());
        loadAndDisplay();
    }

    private void loadAndDisplay() {
        try {
            User currentUser = AuthService.getCurrentUser();
            recipe = recipeService.getRecipeDetail(recipeId, currentUser != null ? currentUser.getId() : 0);
            if (recipe == null) {
                add(AppTheme.label("Công thức không tồn tại."), BorderLayout.CENTER);
                return;
            }
            buildUI();
        } catch (Exception e) {
            AppTheme.showError(frame, "Lỗi: " + e.getMessage());
        }
    }

    private void buildUI() {
        // Top bar
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(AppTheme.cardBg());
        topBar.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JButton backBtn = AppTheme.styledButton("← Quay lại", new Color(100, 100, 120));
        backBtn.addActionListener(e -> onBack.run());
        topBar.add(backBtn, BorderLayout.WEST);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        actionPanel.setOpaque(false);

        // Favorite
        User currentUser = AuthService.getCurrentUser();
        try {
            boolean isFav = recipeService.isFavorite(recipeId, currentUser.getId());
            JButton favBtn = AppTheme.styledButton(isFav ? "❤️ Đã yêu thích" : "🤍 Yêu thích", new Color(200, 50, 100));
            favBtn.addActionListener(e -> {
                try {
                    recipeService.toggleFavorite(recipeId, currentUser.getId());
                    refresh();
                } catch (Exception ex) { AppTheme.showError(frame, ex.getMessage()); }
            });
            actionPanel.add(favBtn);
        } catch (Exception ignored) {}

        // Share
        JButton shareBtn = AppTheme.infoButton("🔗 Chia sẻ");
        shareBtn.addActionListener(e -> {
            String link = "https://nauan.app/recipe/" + recipeId;
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(link), null);
            AppTheme.showSuccess(frame, "Đã copy link: " + link);
        });
        actionPanel.add(shareBtn);

        // Edit/Delete if owner
        if (currentUser.getId() == recipe.getUserId() || AuthService.isAdmin()) {
            JButton editBtn = AppTheme.styledButton("✏️ Sửa", new Color(52, 152, 219));
            editBtn.addActionListener(e -> {
                frame.getContentPane().removeAll();
                frame.getContentPane().add(new RecipeFormView(frame, recipe, onBack));
                frame.revalidate();
                frame.repaint();
            });
            actionPanel.add(editBtn);

            JButton delBtn = AppTheme.dangerButton("🗑 Xóa");
            delBtn.addActionListener(e -> {
                if (AppTheme.confirm(frame, "Bạn có chắc muốn xóa công thức này?")) {
                    try { recipeService.deleteRecipe(recipeId); onBack.run(); }
                    catch (Exception ex) { AppTheme.showError(frame, ex.getMessage()); }
                }
            });
            actionPanel.add(delBtn);
        }

        topBar.add(actionPanel, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        // Content
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(AppTheme.bg());
        content.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

        // Title & meta
        JLabel title = AppTheme.headingLabel(recipe.getTitle());
        title.setFont(AppTheme.titleFont());
        title.setAlignmentX(LEFT_ALIGNMENT);
        content.add(title);
        content.add(Box.createVerticalStrut(10));

        String meta = "bởi " + (recipe.getAuthorName() != null ? recipe.getAuthorName() : "Ẩn danh")
                + " • " + (recipe.getCategoryName() != null ? recipe.getCategoryName() : "Chưa phân loại")
                + " • " + difficultyVi(recipe.getDifficulty())
                + " • " + recipe.getCookTimeMinutes() + " phút";
        JLabel metaLbl = AppTheme.label(meta);
        metaLbl.setForeground(AppTheme.textSecondary());
        metaLbl.setAlignmentX(LEFT_ALIGNMENT);
        content.add(metaLbl);
        content.add(Box.createVerticalStrut(5));

        // Rating display
        JLabel ratingLbl = new JLabel(AppTheme.starString(recipe.getAvgRating()) + " (" + recipe.getRatingCount() + " đánh giá)");
        ratingLbl.setFont(AppTheme.bodyFont());
        ratingLbl.setForeground(AppTheme.STAR_COLOR);
        ratingLbl.setAlignmentX(LEFT_ALIGNMENT);
        content.add(ratingLbl);
        content.add(Box.createVerticalStrut(15));

        // Description
        if (recipe.getDescription() != null && !recipe.getDescription().isBlank()) {
            JLabel descLbl = AppTheme.label(recipe.getDescription());
            descLbl.setAlignmentX(LEFT_ALIGNMENT);
            content.add(descLbl);
            content.add(Box.createVerticalStrut(20));
        }

        // Ingredients
        JLabel ingHeader = AppTheme.headingLabel("🥕 Nguyên liệu");
        ingHeader.setAlignmentX(LEFT_ALIGNMENT);
        content.add(ingHeader);
        content.add(Box.createVerticalStrut(8));

        JPanel ingPanel = AppTheme.card();
        ingPanel.setLayout(new BoxLayout(ingPanel, BoxLayout.Y_AXIS));
        ingPanel.setAlignmentX(LEFT_ALIGNMENT);
        ingPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        for (Ingredient ing : recipe.getIngredients()) {
            JCheckBox cb = new JCheckBox(ing.getQuantity() + " " + ing.getUnit() + " " + ing.getName());
            cb.setFont(AppTheme.bodyFont());
            cb.setOpaque(false);
            cb.setForeground(AppTheme.textColor());
            ingPanel.add(cb);
        }
        if (recipe.getIngredients().isEmpty()) {
            ingPanel.add(AppTheme.label("Chưa có nguyên liệu."));
        }
        content.add(ingPanel);
        content.add(Box.createVerticalStrut(20));

        // Steps
        JLabel stepsHeader = AppTheme.headingLabel("📝 Các bước thực hiện");
        stepsHeader.setAlignmentX(LEFT_ALIGNMENT);
        content.add(stepsHeader);
        content.add(Box.createVerticalStrut(8));

        for (RecipeStep step : recipe.getSteps()) {
            JPanel stepPanel = AppTheme.card();
            stepPanel.setLayout(new BorderLayout(10, 0));
            stepPanel.setAlignmentX(LEFT_ALIGNMENT);
            stepPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

            JCheckBox stepCb = new JCheckBox();
            stepCb.setOpaque(false);
            stepPanel.add(stepCb, BorderLayout.WEST);

            JLabel stepLabel = new JLabel("<html><b>Bước " + step.getStepNumber() + ":</b> " + step.getDescription() + "</html>");
            stepLabel.setFont(AppTheme.bodyFont());
            stepLabel.setForeground(AppTheme.textColor());
            stepPanel.add(stepLabel, BorderLayout.CENTER);

            content.add(stepPanel);
            content.add(Box.createVerticalStrut(8));
        }
        content.add(Box.createVerticalStrut(20));

        // Rating input
        JLabel rateHeader = AppTheme.headingLabel("⭐ Đánh giá");
        rateHeader.setAlignmentX(LEFT_ALIGNMENT);
        content.add(rateHeader);
        content.add(Box.createVerticalStrut(8));

        JPanel ratePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        ratePanel.setOpaque(false);
        ratePanel.setAlignmentX(LEFT_ALIGNMENT);

        int userRating;
        try { userRating = recipeService.getUserRating(recipeId, currentUser.getId()); } catch (Exception e) { userRating = 0; }

        for (int i = 1; i <= 5; i++) {
            JButton starBtn = new JButton(i <= userRating ? "★" : "☆");
            starBtn.setFont(new Font("Segoe UI", Font.PLAIN, 28));
            starBtn.setForeground(AppTheme.STAR_COLOR);
            starBtn.setBorderPainted(false);
            starBtn.setContentAreaFilled(false);
            starBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            final int stars = i;
            starBtn.addActionListener(e -> {
                try { recipeService.rateRecipe(recipeId, currentUser.getId(), stars); refresh(); }
                catch (Exception ex) { AppTheme.showError(frame, ex.getMessage()); }
            });
            ratePanel.add(starBtn);
        }
        content.add(ratePanel);
        content.add(Box.createVerticalStrut(20));

        // Comments
        JLabel cmtHeader = AppTheme.headingLabel("💬 Bình luận");
        cmtHeader.setAlignmentX(LEFT_ALIGNMENT);
        content.add(cmtHeader);
        content.add(Box.createVerticalStrut(8));

        // Comment input
        JPanel cmtInputPanel = new JPanel(new BorderLayout(8, 0));
        cmtInputPanel.setOpaque(false);
        cmtInputPanel.setAlignmentX(LEFT_ALIGNMENT);
        cmtInputPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));

        JTextField cmtField = new JTextField();
        cmtField.setFont(AppTheme.bodyFont());
        cmtField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.borderColor()),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        cmtInputPanel.add(cmtField, BorderLayout.CENTER);

        JButton cmtBtn = AppTheme.primaryButton("Gửi");
        cmtBtn.addActionListener(e -> {
            String txt = cmtField.getText().trim();
            if (!txt.isEmpty()) {
                try { recipeService.addComment(recipeId, currentUser.getId(), txt); refresh(); }
                catch (Exception ex) { AppTheme.showError(frame, ex.getMessage()); }
            }
        });
        cmtField.addActionListener(e -> cmtBtn.doClick());
        cmtInputPanel.add(cmtBtn, BorderLayout.EAST);
        content.add(cmtInputPanel);
        content.add(Box.createVerticalStrut(10));

        // Comment list
        try {
            List<Comment> comments = recipeService.getComments(recipeId);
            for (Comment c : comments) {
                JPanel cmtPanel = AppTheme.card();
                cmtPanel.setLayout(new BoxLayout(cmtPanel, BoxLayout.Y_AXIS));
                cmtPanel.setAlignmentX(LEFT_ALIGNMENT);
                cmtPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

                JPanel cmtTop = new JPanel(new BorderLayout());
                cmtTop.setOpaque(false);
                JLabel nameLabel = new JLabel(c.getUserName() != null ? c.getUserName() : "Ẩn danh");
                nameLabel.setFont(AppTheme.subheadingFont());
                nameLabel.setForeground(AppTheme.PRIMARY);
                cmtTop.add(nameLabel, BorderLayout.WEST);

                if (c.getCreatedAt() != null) {
                    JLabel dateLbl = new JLabel(c.getCreatedAt().toString().substring(0, 16));
                    dateLbl.setFont(AppTheme.smallFont());
                    dateLbl.setForeground(AppTheme.textSecondary());
                    cmtTop.add(dateLbl, BorderLayout.EAST);
                }

                cmtPanel.add(cmtTop);
                cmtPanel.add(Box.createVerticalStrut(5));

                JLabel cmtContent = new JLabel("<html>" + c.getContent() + "</html>");
                cmtContent.setFont(AppTheme.bodyFont());
                cmtContent.setForeground(AppTheme.textColor());
                cmtPanel.add(cmtContent);

                // Delete button for comment owner or admin
                if (c.getUserId() == currentUser.getId() || AuthService.isAdmin()) {
                    JButton delCmtBtn = new JButton("Xóa");
                    delCmtBtn.setFont(AppTheme.smallFont());
                    delCmtBtn.setForeground(AppTheme.DANGER);
                    delCmtBtn.setBorderPainted(false);
                    delCmtBtn.setContentAreaFilled(false);
                    delCmtBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                    delCmtBtn.addActionListener(e -> {
                        try { recipeService.deleteComment(c.getId()); refresh(); }
                        catch (Exception ex) { AppTheme.showError(frame, ex.getMessage()); }
                    });
                    cmtPanel.add(delCmtBtn);
                }

                content.add(cmtPanel);
                content.add(Box.createVerticalStrut(8));
            }
        } catch (Exception ignored) {}

        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);
    }

    private String difficultyVi(String diff) {
        if (diff == null) return "Trung bình";
        return switch (diff) { case "EASY" -> "Dễ"; case "HARD" -> "Khó"; default -> "Trung bình"; };
    }

    private void refresh() {
        removeAll();
        loadAndDisplay();
        revalidate();
        repaint();
    }
}
