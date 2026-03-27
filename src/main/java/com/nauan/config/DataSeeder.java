package com.nauan.config;

import com.nauan.model.*;
import com.nauan.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {
    @Autowired private UserRepository userRepo;
    @Autowired private CategoryRepository categoryRepo;
    @Autowired private RecipeRepository recipeRepo;
    @Autowired private IngredientRepository ingredientRepo;
    @Autowired private RecipeStepRepository stepRepo;
    @Autowired private RatingRepository ratingRepo;
    @Autowired private CommentRepository commentRepo;
    @Autowired private BCryptPasswordEncoder encoder;

    @Override
    public void run(String... args) {
        if (categoryRepo.count() == 0) seedCategories();
        if (userRepo.count() == 0) seedUsers();
        if (recipeRepo.count() == 0) seedRecipes();
    }

    private void seedCategories() {
        List.of("Món mặn", "Món chay", "Món ngọt", "Tráng miệng", "Nước uống", "Món nướng", "Salad", "Món canh")
            .forEach(name -> categoryRepo.save(new Category(name)));
        System.out.println("[Seed] 8 categories created");
    }

    private void seedUsers() {
        User admin = new User("admin@nauan.com", encoder.encode("admin123"), "Admin NấuĂn");
        admin.setRole("ADMIN");
        admin.setBio("Quản trị viên hệ thống NấuĂn");
        userRepo.save(admin);

        User chef = new User("chef@nauan.com", encoder.encode("123456"), "Đầu Bếp Minh");
        chef.setRole("MANAGER");
        chef.setBio("Đầu bếp chuyên nghiệp 10 năm kinh nghiệm");
        userRepo.save(chef);

        User user1 = new User("user1@nauan.com", encoder.encode("123456"), "Nguyễn Văn An");
        user1.setBio("Yêu nấu ăn và chia sẻ");
        userRepo.save(user1);

        User user2 = new User("user2@nauan.com", encoder.encode("123456"), "Trần Thị Bình");
        user2.setBio("Mẹ bỉm sữa thích nấu ăn ngon cho gia đình");
        userRepo.save(user2);

        System.out.println("[Seed] 4 users created");
    }

    private void seedRecipes() {
        // Recipe 1: Phở bò
        Recipe r1 = new Recipe();
        r1.setTitle("Phở Bò Hà Nội");
        r1.setDescription("Phở bò truyền thống với nước dùng đậm đà, thơm lừng. Món ăn đặc trưng của ẩm thực Việt Nam, được yêu thích trên toàn thế giới.");
        r1.setCookTimeMinutes(120);
        r1.setDifficulty("HARD");
        r1.setCategoryId(1);
        r1.setUserId(2);
        r1.setImagePath("https://images.unsplash.com/photo-1582878826629-29b7ad1cdc43?w=600");
        recipeRepo.save(r1);
        ingredientRepo.saveAll(List.of(
            new Ingredient(r1.getId(), "Xương bò", "1", "kg"),
            new Ingredient(r1.getId(), "Thịt bò tái", "300", "g"),
            new Ingredient(r1.getId(), "Bánh phở", "500", "g"),
            new Ingredient(r1.getId(), "Hành tây", "2", "củ"),
            new Ingredient(r1.getId(), "Gừng", "1", "củ"),
            new Ingredient(r1.getId(), "Quế", "2", "thanh"),
            new Ingredient(r1.getId(), "Hoa hồi", "3", "cánh"),
            new Ingredient(r1.getId(), "Nước mắm", "3", "muỗng canh"),
            new Ingredient(r1.getId(), "Hành lá, ngò gai", "1", "bó"),
            new Ingredient(r1.getId(), "Giá đỗ", "200", "g")
        ));
        stepRepo.saveAll(List.of(
            new RecipeStep(r1.getId(), 1, "Rửa sạch xương bò, chần qua nước sôi để loại bỏ bọt bẩn"),
            new RecipeStep(r1.getId(), 2, "Nướng hành tây và gừng trên bếp đến khi thơm, cháy xém nhẹ"),
            new RecipeStep(r1.getId(), 3, "Cho xương bò vào nồi lớn, đổ 3 lít nước, đun sôi rồi hạ lửa nhỏ. Hầm 3-4 tiếng"),
            new RecipeStep(r1.getId(), 4, "Cho hành tây, gừng nướng, quế, hoa hồi vào nồi nước dùng"),
            new RecipeStep(r1.getId(), 5, "Nêm nước mắm, muối, đường vừa ăn. Lọc nước dùng qua rây"),
            new RecipeStep(r1.getId(), 6, "Trụng bánh phở qua nước sôi, xếp vào tô. Xếp thịt bò tái lên trên"),
            new RecipeStep(r1.getId(), 7, "Chan nước dùng nóng, rắc hành lá, ngò gai. Ăn kèm giá đỗ, chanh, tương ớt")
        ));

        // Recipe 2: Bún chả
        Recipe r2 = new Recipe();
        r2.setTitle("Bún Chả Hà Nội");
        r2.setDescription("Bún chả với thịt nướng thơm lừng, nước chấm chua ngọt đặc trưng. Món ăn nổi tiếng từ Hà Nội đã được cả thế giới biết đến.");
        r2.setCookTimeMinutes(60);
        r2.setDifficulty("MEDIUM");
        r2.setCategoryId(1);
        r2.setUserId(2);
        r2.setImagePath("https://images.unsplash.com/photo-1529692236671-f1f6cf9683ba?w=600");
        recipeRepo.save(r2);
        ingredientRepo.saveAll(List.of(
            new Ingredient(r2.getId(), "Thịt ba chỉ", "300", "g", 510, 27, 0, 45),
            new Ingredient(r2.getId(), "Thịt nạc vai", "200", "g", 286, 40, 0, 14),
            new Ingredient(r2.getId(), "Bún tươi", "500", "g", 550, 5, 120, 0.5),
            new Ingredient(r2.getId(), "Nước mắm", "4", "muỗng canh", 20, 3, 1, 0),
            new Ingredient(r2.getId(), "Đường", "3", "muỗng canh", 48, 0, 12, 0),
            new Ingredient(r2.getId(), "Tỏi băm", "2", "muỗng canh", 9, 0.4, 2, 0),
            new Ingredient(r2.getId(), "Rau sống các loại", "1", "đĩa", 15, 1, 3, 0)
        ));
        stepRepo.saveAll(List.of(
            new RecipeStep(r2.getId(), 1, "Thái thịt ba chỉ thành miếng mỏng, ướp với nước mắm, đường, tỏi băm 30 phút", 30),
            new RecipeStep(r2.getId(), 2, "Băm thịt nạc vai, nặn thành từng viên tròn, ướp tương tự", 5),
            new RecipeStep(r2.getId(), 3, "Nướng thịt trên bếp than hoa cho đến khi vàng thơm, cháy xém nhẹ", 15),
            new RecipeStep(r2.getId(), 4, "Pha nước chấm: nước mắm + đường + nước ấm + chanh + tỏi ớt"),
            new RecipeStep(r2.getId(), 5, "Bày bún ra đĩa, thịt nướng vào bát nước chấm, ăn kèm rau sống")
        ));

        // Recipe 3: Gỏi cuốn
        Recipe r3 = new Recipe();
        r3.setTitle("Gỏi Cuốn Tôm Thịt");
        r3.setDescription("Gỏi cuốn tươi mát với tôm, thịt heo, bún, rau sống cuộn trong bánh tráng. Chấm với tương đậu phộng béo ngậy.");
        r3.setCookTimeMinutes(30);
        r3.setDifficulty("EASY");
        r3.setCategoryId(1);
        r3.setUserId(3);
        r3.setImagePath("https://images.unsplash.com/photo-1562967916-eb82221dfb92?w=600");
        recipeRepo.save(r3);
        ingredientRepo.saveAll(List.of(
            new Ingredient(r3.getId(), "Tôm sú", "200", "g", 180, 36, 0, 2),
            new Ingredient(r3.getId(), "Thịt ba chỉ luộc", "200", "g", 340, 18, 0, 30),
            new Ingredient(r3.getId(), "Bánh tráng", "10", "tấm", 170, 3, 38, 0.5),
            new Ingredient(r3.getId(), "Bún tươi", "200", "g", 220, 2, 48, 0.2),
            new Ingredient(r3.getId(), "Rau xà lách, húng quế", "1", "bó", 10, 1, 2, 0),
            new Ingredient(r3.getId(), "Tương đậu phộng", "100", "ml", 188, 6, 16, 12)
        ));
        stepRepo.saveAll(List.of(
            new RecipeStep(r3.getId(), 1, "Luộc tôm, bóc vỏ, bổ đôi. Luộc thịt ba chỉ, thái lát mỏng", 10),
            new RecipeStep(r3.getId(), 2, "Nhúng bánh tráng qua nước ấm cho mềm, trải lên mặt phẳng"),
            new RecipeStep(r3.getId(), 3, "Đặt rau, bún, thịt, tôm lên bánh tráng, cuộn chặt tay"),
            new RecipeStep(r3.getId(), 4, "Chấm với tương đậu phộng hoặc nước mắm pha")
        ));

        // Recipe 4: Cơm tấm
        Recipe r4 = new Recipe();
        r4.setTitle("Cơm Tấm Sườn Bì Chả");
        r4.setDescription("Cơm tấm Sài Gòn đặc trưng với sườn nướng than hoa, bì heo giòn giòn và chả trứng hấp thơm ngon. Ăn kèm nước mắm chua ngọt.");
        r4.setCookTimeMinutes(90);
        r4.setDifficulty("MEDIUM");
        r4.setCategoryId(1);
        r4.setUserId(3);
        r4.setImagePath("https://images.unsplash.com/photo-1455619452474-d2be8b1e70cd?w=600");
        recipeRepo.save(r4);
        ingredientRepo.saveAll(List.of(
            new Ingredient(r4.getId(), "Sườn non", "500", "g"),
            new Ingredient(r4.getId(), "Gạo tấm", "400", "g"),
            new Ingredient(r4.getId(), "Trứng", "3", "quả"),
            new Ingredient(r4.getId(), "Bì heo", "200", "g"),
            new Ingredient(r4.getId(), "Thịt heo xay", "200", "g"),
            new Ingredient(r4.getId(), "Dưa leo, cà chua", "2", "quả")
        ));
        stepRepo.saveAll(List.of(
            new RecipeStep(r4.getId(), 1, "Ướp sườn với sả, tỏi, nước mắm, đường, dầu hào trong 2 giờ"),
            new RecipeStep(r4.getId(), 2, "Nướng sườn trên bếp than hoa, phết mỡ hành, nướng đến khi vàng đậm"),
            new RecipeStep(r4.getId(), 3, "Trộn thịt xay với trứng, nấm mèo, hấp 20 phút thành chả"),
            new RecipeStep(r4.getId(), 4, "Nấu cơm tấm, bày ra đĩa cùng sườn, bì, chả, dưa leo")
        ));

        // Recipe 5: Bánh mì
        Recipe r5 = new Recipe();
        r5.setTitle("Bánh Mì Thịt Nguội");
        r5.setDescription("Bánh mì Việt Nam giòn rụm với nhân thịt nguội, pate, rau sống và nước sốt đặc biệt. Được CNN bình chọn là sandwich ngon nhất thế giới!");
        r5.setCookTimeMinutes(20);
        r5.setDifficulty("EASY");
        r5.setCategoryId(1);
        r5.setUserId(2);
        r5.setImagePath("https://images.unsplash.com/photo-1600688640154-9619e002df30?w=600");
        recipeRepo.save(r5);
        ingredientRepo.saveAll(List.of(
            new Ingredient(r5.getId(), "Bánh mì", "2", "ổ"),
            new Ingredient(r5.getId(), "Pate gan", "50", "g"),
            new Ingredient(r5.getId(), "Chả lụa", "100", "g"),
            new Ingredient(r5.getId(), "Jambon", "100", "g"),
            new Ingredient(r5.getId(), "Đồ chua", "100", "g"),
            new Ingredient(r5.getId(), "Dưa leo, ớt, ngò", "1", "ít")
        ));
        stepRepo.saveAll(List.of(
            new RecipeStep(r5.getId(), 1, "Nướng bánh mì cho giòn, xẻ dọc"),
            new RecipeStep(r5.getId(), 2, "Phết pate đều bên trong"),
            new RecipeStep(r5.getId(), 3, "Xếp thịt nguội, chả lụa, jambon vào"),
            new RecipeStep(r5.getId(), 4, "Thêm đồ chua, dưa leo, ớt, rau mùi, xịt nước tương/maggi")
        ));

        // Recipe 6: Chè
        Recipe r6 = new Recipe();
        r6.setTitle("Chè Ba Màu");
        r6.setDescription("Chè ba màu mát lạnh với đậu đỏ, đậu xanh, rau câu và nước cốt dừa béo ngậy. Món tráng miệng hoàn hảo cho ngày hè nóng bức.");
        r6.setCookTimeMinutes(45);
        r6.setDifficulty("EASY");
        r6.setCategoryId(3);
        r6.setUserId(4);
        r6.setImagePath("https://images.unsplash.com/photo-1563805042-7684c019e1cb?w=600");
        recipeRepo.save(r6);
        ingredientRepo.saveAll(List.of(
            new Ingredient(r6.getId(), "Đậu đỏ", "200", "g"),
            new Ingredient(r6.getId(), "Đậu xanh", "200", "g"),
            new Ingredient(r6.getId(), "Rau câu", "50", "g"),
            new Ingredient(r6.getId(), "Nước cốt dừa", "200", "ml"),
            new Ingredient(r6.getId(), "Đường", "150", "g"),
            new Ingredient(r6.getId(), "Đá bào", "", "")
        ));
        stepRepo.saveAll(List.of(
            new RecipeStep(r6.getId(), 1, "Ngâm đậu đỏ và đậu xanh qua đêm, nấu chín mềm với đường"),
            new RecipeStep(r6.getId(), 2, "Nấu rau câu theo hướng dẫn, để nguội, cắt hạt lựu"),
            new RecipeStep(r6.getId(), 3, "Xếp từng lớp: đậu đỏ, đậu xanh, rau câu vào ly"),
            new RecipeStep(r6.getId(), 4, "Rưới nước cốt dừa lên trên, thêm đá bào")
        ));

        // Recipe 7: Bò lúc lắc
        Recipe r7 = new Recipe();
        r7.setTitle("Bò Lúc Lắc");
        r7.setDescription("Bò lúc lắc kiểu Việt - thịt bò mềm juicy, lửa lớn xào nhanh với tỏi và tiêu đen. Ăn kèm cơm trắng nóng hổi hoặc salad.");
        r7.setCookTimeMinutes(25);
        r7.setDifficulty("MEDIUM");
        r7.setCategoryId(1);
        r7.setUserId(2);
        r7.setImagePath("https://images.unsplash.com/photo-1504674900247-0877df9cc836?w=600");
        recipeRepo.save(r7);
        ingredientRepo.saveAll(List.of(
            new Ingredient(r7.getId(), "Thịt bò thăn", "400", "g"),
            new Ingredient(r7.getId(), "Tỏi", "5", "tép"),
            new Ingredient(r7.getId(), "Tiêu đen", "1", "muỗng cà phê"),
            new Ingredient(r7.getId(), "Dầu hào", "2", "muỗng canh"),
            new Ingredient(r7.getId(), "Nước tương", "1", "muỗng canh"),
            new Ingredient(r7.getId(), "Hành tây", "1", "củ"),
            new Ingredient(r7.getId(), "Ớt chuông", "1", "trái")
        ));
        stepRepo.saveAll(List.of(
            new RecipeStep(r7.getId(), 1, "Thái bò thành khối vuông 2cm, ướp dầu hào, nước tương, tỏi băm, tiêu 20 phút"),
            new RecipeStep(r7.getId(), 2, "Bắc chảo lửa lớn, cho dầu ăn nóng già"),
            new RecipeStep(r7.getId(), 3, "Cho bò vào xào nhanh tay, đảo liên tục 2 phút (giữ medium rare)"),
            new RecipeStep(r7.getId(), 4, "Thêm hành tây, ớt chuông, xào thêm 1 phút. Nêm lại cho vừa")
        ));

        // Recipe 8: Canh chua
        Recipe r8 = new Recipe();
        r8.setTitle("Canh Chua Cá Lóc");
        r8.setDescription("Canh chua miền Tây đậm đà vị chua ngọt từ me, thơm, cà chua. Cá lóc tươi ngon nấu cùng các loại rau đồng quê.");
        r8.setCookTimeMinutes(40);
        r8.setDifficulty("MEDIUM");
        r8.setCategoryId(8);
        r8.setUserId(4);
        r8.setImagePath("https://images.unsplash.com/photo-1547592166-23ac45744acd?w=600");
        recipeRepo.save(r8);
        ingredientRepo.saveAll(List.of(
            new Ingredient(r8.getId(), "Cá lóc", "500", "g"),
            new Ingredient(r8.getId(), "Me", "50", "g"),
            new Ingredient(r8.getId(), "Thơm (dứa)", "1/2", "trái"),
            new Ingredient(r8.getId(), "Cà chua", "3", "trái"),
            new Ingredient(r8.getId(), "Đậu bắp", "100", "g"),
            new Ingredient(r8.getId(), "Giá đỗ", "100", "g"),
            new Ingredient(r8.getId(), "Rau ngổ", "1", "bó")
        ));
        stepRepo.saveAll(List.of(
            new RecipeStep(r8.getId(), 1, "Cá lóc làm sạch, cắt khúc. Me ngâm nước ấm, lọc lấy nước chua"),
            new RecipeStep(r8.getId(), 2, "Đun nước sôi, cho cà chua, thơm vào nấu trước"),
            new RecipeStep(r8.getId(), 3, "Cho nước me, cá lóc vào, nêm nước mắm, đường"),
            new RecipeStep(r8.getId(), 4, "Khi cá chín, cho đậu bắp, giá đỗ. Tắt bếp, rắc rau ngổ thái nhỏ")
        ));

        // Recipe 9: Sinh tố bơ
        Recipe r9 = new Recipe();
        r9.setTitle("Sinh Tố Bơ");
        r9.setDescription("Sinh tố bơ béo ngậy, thơm lừng và bổ dưỡng. Thức uống hoàn hảo cho bữa sáng hoặc bữa phụ. Giàu vitamin và chất xơ.");
        r9.setCookTimeMinutes(5);
        r9.setDifficulty("EASY");
        r9.setCategoryId(5);
        r9.setUserId(3);
        r9.setImagePath("https://images.unsplash.com/photo-1638176066666-ffb2f013c7dd?w=600");
        recipeRepo.save(r9);
        ingredientRepo.saveAll(List.of(
            new Ingredient(r9.getId(), "Bơ chín", "1", "trái"),
            new Ingredient(r9.getId(), "Sữa đặc", "3", "muỗng canh"),
            new Ingredient(r9.getId(), "Đá viên", "5", "viên"),
            new Ingredient(r9.getId(), "Sữa tươi", "100", "ml")
        ));
        stepRepo.saveAll(List.of(
            new RecipeStep(r9.getId(), 1, "Bổ đôi bơ, lấy thịt cho vào máy xay"),
            new RecipeStep(r9.getId(), 2, "Thêm sữa đặc, sữa tươi và đá viên"),
            new RecipeStep(r9.getId(), 3, "Xay nhuyễn trong 30 giây. Rót ra ly, thưởng thức!")
        ));

        // Recipe 10: Gà nướng mật ong
        Recipe r10 = new Recipe();
        r10.setTitle("Gà Nướng Mật Ong");
        r10.setDescription("Gà nướng mật ong vàng óng, bóng mượt với hương thơm ngào ngạt. Thịt gà mềm ngọt, da giòn rụm - món ăn hấp dẫn cho tiệc gia đình.");
        r10.setCookTimeMinutes(75);
        r10.setDifficulty("MEDIUM");
        r10.setCategoryId(6);
        r10.setUserId(2);
        r10.setImagePath("https://images.unsplash.com/photo-1598103442097-8b74394b95c6?w=600");
        recipeRepo.save(r10);
        ingredientRepo.saveAll(List.of(
            new Ingredient(r10.getId(), "Đùi gà", "4", "cái"),
            new Ingredient(r10.getId(), "Mật ong", "3", "muỗng canh"),
            new Ingredient(r10.getId(), "Nước tương", "2", "muỗng canh"),
            new Ingredient(r10.getId(), "Tỏi băm", "2", "muỗng canh"),
            new Ingredient(r10.getId(), "Bơ", "30", "g"),
            new Ingredient(r10.getId(), "Tiêu, muối", "", "vừa đủ")
        ));
        stepRepo.saveAll(List.of(
            new RecipeStep(r10.getId(), 1, "Trộn mật ong, nước tương, tỏi băm, tiêu. Ướp gà 2 giờ trong tủ lạnh"),
            new RecipeStep(r10.getId(), 2, "Làm nóng lò nướng 200°C. Xếp gà lên khay có lót giấy bạc"),
            new RecipeStep(r10.getId(), 3, "Nướng 45 phút, cứ 15 phút lại phết thêm nước ướp"),
            new RecipeStep(r10.getId(), 4, "Phết bơ tan chảy lên gà, nướng thêm 10 phút cho vàng đều")
        ));

        // Add some ratings and comments
        try {
            ratingRepo.save(new Rating(r1.getId(), 3, 5));
            ratingRepo.save(new Rating(r1.getId(), 4, 5));
            ratingRepo.save(new Rating(r2.getId(), 3, 4));
            ratingRepo.save(new Rating(r2.getId(), 4, 5));
            ratingRepo.save(new Rating(r3.getId(), 2, 4));
            ratingRepo.save(new Rating(r4.getId(), 2, 5));
            ratingRepo.save(new Rating(r5.getId(), 3, 5));
            ratingRepo.save(new Rating(r5.getId(), 4, 4));
            ratingRepo.save(new Rating(r6.getId(), 3, 4));
            ratingRepo.save(new Rating(r7.getId(), 4, 5));
            ratingRepo.save(new Rating(r8.getId(), 3, 4));
            ratingRepo.save(new Rating(r9.getId(), 2, 5));
            ratingRepo.save(new Rating(r10.getId(), 3, 5));

            Comment c1 = new Comment(); c1.setRecipeId(r1.getId()); c1.setUserId(3); c1.setContent("Phở nấu kiểu này ngon lắm, nước dùng trong veo!"); commentRepo.save(c1);
            Comment c2 = new Comment(); c2.setRecipeId(r1.getId()); c2.setUserId(4); c2.setContent("Mình nấu theo hướng dẫn thành công, cảm ơn chia sẻ ❤️"); commentRepo.save(c2);
            Comment c3 = new Comment(); c3.setRecipeId(r2.getId()); c3.setUserId(3); c3.setContent("Bún chả nướng than hoa thơm quá trời!"); commentRepo.save(c3);
            Comment c4 = new Comment(); c4.setRecipeId(r5.getId()); c4.setUserId(4); c4.setContent("Bánh mì Việt Nam mãi đỉnh 🔥"); commentRepo.save(c4);
            Comment c5 = new Comment(); c5.setRecipeId(r7.getId()); c5.setUserId(3); c5.setContent("Bò lúc lắc xào lửa lớn mới ngon!"); commentRepo.save(c5);
            Comment c6 = new Comment(); c6.setRecipeId(r10.getId()); c6.setUserId(4); c6.setContent("Gà nướng mật ong vàng ruộm, cả nhà ai cũng thích"); commentRepo.save(c6);
        } catch (Exception e) {
            System.out.println("[Seed] Ratings/Comments warning: " + e.getMessage());
        }

        System.out.println("[Seed] 10 recipes with ingredients, steps, ratings, comments created!");
    }
}
