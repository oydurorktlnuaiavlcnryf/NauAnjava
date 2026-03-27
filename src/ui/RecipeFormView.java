package ui;

import model.*;
import service.*;
import util.AppTheme;
import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class RecipeFormView extends JPanel {
    private final JFrame frame;
    private final Recipe existingRecipe;
    private final Runnable onSave;
    private final RecipeService recipeService = new RecipeService();

    private JTextField titleField, cookTimeField, imageField;
    private JTextArea descArea;
    private JComboBox<String> categoryCombo, difficultyCombo;
    private final List<JPanel> ingredientRows = new ArrayList<>();
    private final List<JPanel> stepRows = new ArrayList<>();
    private JPanel ingredientContainer, stepContainer;

    public RecipeFormView(JFrame frame, Recipe existing, Runnable onSave) {
        this.frame = frame;
        this.existingRecipe = existing;
        this.onSave = onSave;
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
        backBtn.addActionListener(e -> onSave.run());
        topBar.add(backBtn, BorderLayout.WEST);
        JLabel heading = AppTheme.headingLabel(existingRecipe != null ? "✏️ Sửa Công Thức" : "➕ Thêm Công Thức Mới");
        topBar.add(heading, BorderLayout.CENTER);
        add(topBar, BorderLayout.NORTH);

        // Form
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(AppTheme.bg());
        form.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

        // Title
        form.add(formLabel("Tên công thức *"));
        titleField = formTextField("");
        if (existingRecipe != null) titleField.setText(existingRecipe.getTitle());
        form.add(titleField);
        form.add(Box.createVerticalStrut(12));

        // Description
        form.add(formLabel("Mô tả"));
        descArea = new JTextArea(3, 40);
        descArea.setFont(AppTheme.bodyFont());
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        descArea.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.borderColor()),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        if (existingRecipe != null && existingRecipe.getDescription() != null) descArea.setText(existingRecipe.getDescription());
        descArea.setAlignmentX(LEFT_ALIGNMENT);
        descArea.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        form.add(descArea);
        form.add(Box.createVerticalStrut(12));

        // Category + Difficulty + Cook time
        JPanel rowPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        rowPanel.setOpaque(false);
        rowPanel.setAlignmentX(LEFT_ALIGNMENT);

        List<Category> tempCats;
        try { tempCats = recipeService.getCategories(); } catch (Exception e) { tempCats = List.of(); }
        final List<Category> cats = tempCats;

        categoryCombo = new JComboBox<>();
        categoryCombo.addItem("Chọn loại");
        for (Category c : cats) categoryCombo.addItem(c.getName());
        categoryCombo.setFont(AppTheme.bodyFont());
        if (existingRecipe != null && existingRecipe.getCategoryId() > 0) {
            for (int i = 0; i < cats.size(); i++) {
                if (cats.get(i).getId() == existingRecipe.getCategoryId()) {
                    categoryCombo.setSelectedIndex(i + 1);
                    break;
                }
            }
        }
        rowPanel.add(new JLabel("Loại: ")); rowPanel.add(categoryCombo);

        difficultyCombo = new JComboBox<>(new String[]{"EASY", "MEDIUM", "HARD"});
        difficultyCombo.setFont(AppTheme.bodyFont());
        if (existingRecipe != null) difficultyCombo.setSelectedItem(existingRecipe.getDifficulty());
        else difficultyCombo.setSelectedItem("MEDIUM");
        rowPanel.add(new JLabel("  Độ khó: ")); rowPanel.add(difficultyCombo);

        cookTimeField = new JTextField("30", 5);
        cookTimeField.setFont(AppTheme.bodyFont());
        if (existingRecipe != null) cookTimeField.setText(String.valueOf(existingRecipe.getCookTimeMinutes()));
        rowPanel.add(new JLabel("  Thời gian (phút): ")); rowPanel.add(cookTimeField);

        form.add(rowPanel);
        form.add(Box.createVerticalStrut(12));

        // Image path
        form.add(formLabel("Đường dẫn hình ảnh (tùy chọn)"));
        imageField = formTextField("");
        if (existingRecipe != null && existingRecipe.getImagePath() != null) imageField.setText(existingRecipe.getImagePath());
        form.add(imageField);
        form.add(Box.createVerticalStrut(20));

        // Ingredients section
        form.add(formLabel("🥕 Nguyên liệu"));
        form.add(Box.createVerticalStrut(5));
        ingredientContainer = new JPanel();
        ingredientContainer.setLayout(new BoxLayout(ingredientContainer, BoxLayout.Y_AXIS));
        ingredientContainer.setOpaque(false);
        ingredientContainer.setAlignmentX(LEFT_ALIGNMENT);

        if (existingRecipe != null) {
            for (Ingredient ing : existingRecipe.getIngredients()) {
                addIngredientRow(ing.getName(), ing.getQuantity(), ing.getUnit());
            }
        }
        if (ingredientRows.isEmpty()) addIngredientRow("", "", "");
        form.add(ingredientContainer);
        form.add(Box.createVerticalStrut(5));

        JButton addIngBtn = AppTheme.styledButton("+ Thêm nguyên liệu", new Color(100, 160, 100));
        addIngBtn.setAlignmentX(LEFT_ALIGNMENT);
        addIngBtn.addActionListener(e -> { addIngredientRow("", "", ""); form.revalidate(); });
        form.add(addIngBtn);
        form.add(Box.createVerticalStrut(20));

        // Steps section
        form.add(formLabel("📝 Các bước thực hiện"));
        form.add(Box.createVerticalStrut(5));
        stepContainer = new JPanel();
        stepContainer.setLayout(new BoxLayout(stepContainer, BoxLayout.Y_AXIS));
        stepContainer.setOpaque(false);
        stepContainer.setAlignmentX(LEFT_ALIGNMENT);

        if (existingRecipe != null) {
            for (RecipeStep step : existingRecipe.getSteps()) {
                addStepRow(step.getDescription());
            }
        }
        if (stepRows.isEmpty()) addStepRow("");
        form.add(stepContainer);
        form.add(Box.createVerticalStrut(5));

        JButton addStepBtn = AppTheme.styledButton("+ Thêm bước", new Color(100, 160, 100));
        addStepBtn.setAlignmentX(LEFT_ALIGNMENT);
        addStepBtn.addActionListener(e -> { addStepRow(""); form.revalidate(); });
        form.add(addStepBtn);
        form.add(Box.createVerticalStrut(30));

        // Save button
        JButton saveBtn = AppTheme.primaryButton(existingRecipe != null ? "💾 Cập nhật" : "💾 Lưu công thức");
        saveBtn.setMaximumSize(new Dimension(300, 50));
        saveBtn.setAlignmentX(LEFT_ALIGNMENT);
        saveBtn.addActionListener(e -> handleSave(cats));
        form.add(saveBtn);

        JScrollPane scroll = new JScrollPane(form);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);
    }

    private void addIngredientRow(String name, String qty, String unit) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 2));
        row.setOpaque(false);
        row.setAlignmentX(LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        JTextField nameF = new JTextField(name, 15);
        nameF.setFont(AppTheme.bodyFont());
        nameF.setToolTipText("Tên nguyên liệu");
        row.add(nameF);

        JTextField qtyF = new JTextField(qty, 6);
        qtyF.setFont(AppTheme.bodyFont());
        qtyF.setToolTipText("Số lượng");
        row.add(qtyF);

        JTextField unitF = new JTextField(unit, 6);
        unitF.setFont(AppTheme.bodyFont());
        unitF.setToolTipText("Đơn vị");
        row.add(unitF);

        JButton removeBtn = new JButton("✕");
        removeBtn.setForeground(AppTheme.DANGER);
        removeBtn.setBorderPainted(false);
        removeBtn.setContentAreaFilled(false);
        removeBtn.addActionListener(e -> {
            ingredientContainer.remove(row);
            ingredientRows.remove(row);
            ingredientContainer.revalidate();
            ingredientContainer.repaint();
        });
        row.add(removeBtn);

        ingredientRows.add(row);
        ingredientContainer.add(row);
    }

    private void addStepRow(String desc) {
        JPanel row = new JPanel(new BorderLayout(5, 0));
        row.setOpaque(false);
        row.setAlignmentX(LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        JLabel numLabel = AppTheme.label("Bước " + (stepRows.size() + 1) + ":");
        numLabel.setPreferredSize(new Dimension(70, 30));
        row.add(numLabel, BorderLayout.WEST);

        JTextField descF = new JTextField(desc);
        descF.setFont(AppTheme.bodyFont());
        row.add(descF, BorderLayout.CENTER);

        JButton removeBtn = new JButton("✕");
        removeBtn.setForeground(AppTheme.DANGER);
        removeBtn.setBorderPainted(false);
        removeBtn.setContentAreaFilled(false);
        removeBtn.addActionListener(e -> {
            stepContainer.remove(row);
            stepRows.remove(row);
            renumberSteps();
            stepContainer.revalidate();
            stepContainer.repaint();
        });
        row.add(removeBtn, BorderLayout.EAST);

        stepRows.add(row);
        stepContainer.add(row);
    }

    private void renumberSteps() {
        for (int i = 0; i < stepRows.size(); i++) {
            JPanel row = stepRows.get(i);
            JLabel lbl = (JLabel) row.getComponent(0);
            lbl.setText("Bước " + (i + 1) + ":");
        }
    }

    private JLabel formLabel(String text) {
        JLabel lbl = AppTheme.label(text);
        lbl.setFont(AppTheme.subheadingFont());
        lbl.setAlignmentX(LEFT_ALIGNMENT);
        return lbl;
    }

    private JTextField formTextField(String value) {
        JTextField f = new JTextField(value, 30);
        f.setFont(AppTheme.bodyFont());
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.borderColor()),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        f.setAlignmentX(LEFT_ALIGNMENT);
        return f;
    }

    private void handleSave(List<Category> cats) {
        String title = titleField.getText().trim();
        if (title.isEmpty()) { AppTheme.showError(frame, "Tên công thức không được để trống!"); return; }

        try {
            Recipe recipe = existingRecipe != null ? existingRecipe : new Recipe();
            recipe.setTitle(title);
            recipe.setDescription(descArea.getText().trim());
            recipe.setImagePath(imageField.getText().trim());
            recipe.setDifficulty((String) difficultyCombo.getSelectedItem());

            try { recipe.setCookTimeMinutes(Integer.parseInt(cookTimeField.getText().trim())); }
            catch (NumberFormatException e) { recipe.setCookTimeMinutes(30); }

            if (categoryCombo.getSelectedIndex() > 0 && cats.size() >= categoryCombo.getSelectedIndex()) {
                recipe.setCategoryId(cats.get(categoryCombo.getSelectedIndex() - 1).getId());
            }

            if (existingRecipe == null) {
                recipe.setUserId(AuthService.getCurrentUser().getId());
            }

            // Collect ingredients
            List<Ingredient> ingredients = new ArrayList<>();
            for (JPanel row : ingredientRows) {
                JTextField nameF = (JTextField) row.getComponent(0);
                JTextField qtyF = (JTextField) row.getComponent(1);
                JTextField unitF = (JTextField) row.getComponent(2);
                String name = nameF.getText().trim();
                if (!name.isEmpty()) {
                    ingredients.add(new Ingredient(0, name, qtyF.getText().trim(), unitF.getText().trim()));
                }
            }

            // Collect steps
            List<RecipeStep> steps = new ArrayList<>();
            for (int i = 0; i < stepRows.size(); i++) {
                JPanel row = stepRows.get(i);
                JTextField descF = (JTextField) row.getComponent(1);
                String desc = descF.getText().trim();
                if (!desc.isEmpty()) {
                    steps.add(new RecipeStep(0, i + 1, desc));
                }
            }

            if (existingRecipe != null) {
                recipeService.updateRecipe(recipe, ingredients, steps);
                AppTheme.showSuccess(frame, "Cập nhật công thức thành công!");
            } else {
                recipeService.createRecipe(recipe, ingredients, steps);
                AppTheme.showSuccess(frame, "Tạo công thức thành công!");
            }
            onSave.run();
        } catch (Exception ex) {
            AppTheme.showError(frame, "Lỗi: " + ex.getMessage());
        }
    }
}
