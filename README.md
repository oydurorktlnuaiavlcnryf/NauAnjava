# 🍳 NấuĂn - Ứng dụng Chia sẻ Công thức Nấu ăn

Ứng dụng web chia sẻ công thức nấu ăn, được xây dựng bằng **Java Spring Boot** + **HTML/CSS/JavaScript (SPA)**.

## 📋 Tính năng chính

| Tính năng | Mô tả |
|-----------|-------|
| 🔐 Đăng ký / Đăng nhập | Xác thực người dùng với mã hóa BCrypt |
| 📖 Quản lý công thức | Tạo, sửa, xóa công thức nấu ăn (nguyên liệu, các bước) |
| 📷 Upload hình ảnh | Chọn ảnh từ máy tính khi tạo/sửa công thức |
| 🔍 Tìm kiếm & Lọc | Tìm theo tên, lọc theo danh mục, độ khó |
| ⭐ Đánh giá | Đánh giá công thức từ 1-5 sao |
| 💬 Bình luận | Bình luận trên mỗi công thức |
| ❤️ Yêu thích | Lưu công thức yêu thích |
| 🕐 Lịch sử xem | Xem lại các công thức đã xem gần đây |
| 💡 Gợi ý | Gợi ý công thức dựa trên lịch sử |
| 🍽️ Kế hoạch bữa ăn | Lập kế hoạch ăn tuần (sáng/trưa/tối) + danh sách đi chợ tự động |
| 🧊 Tủ lạnh có gì? | Nhập nguyên liệu đang có → gợi ý công thức phù hợp (% khớp) |
| 📊 Dinh dưỡng | Hiển thị calories, protein, carbs, fat cho mỗi công thức |
| 🍳 Cooking Mode | Chế độ nấu ăn toàn màn hình, hướng dẫn từng bước + timer đếm ngược |
| 👤 Hồ sơ cá nhân | Cập nhật thông tin, đổi mật khẩu |
| ⚙️ Quản trị (Admin) | Quản lý người dùng, thống kê hệ thống |
| 🌙 Dark Mode | Chế độ tối tiết kiệm mắt |

## 🛠️ Công nghệ sử dụng

- **Backend**: Java 17, Spring Boot 3.2.3, Spring Data JPA, Spring Security
- **Frontend**: HTML5, CSS3, JavaScript (Single Page Application)
- **Database**: MySQL / MariaDB
- **Build Tool**: Maven
- **Template Engine**: Thymeleaf (cho index.html)

## 📁 Cấu trúc dự án

```
NauAnjava/
├── src/
│   ├── Main.java                          # Entry point (Swing - legacy)
│   ├── main/
│   │   ├── java/com/nauan/
│   │   │   ├── NauAnApplication.java      # Spring Boot main
│   │   │   ├── config/
│   │   │   │   ├── SecurityConfig.java    # Cấu hình bảo mật
│   │   │   │   ├── WebConfig.java         # Cấu hình serve upload
│   │   │   │   └── DataSeeder.java        # Seed dữ liệu mẫu
│   │   │   ├── controller/
│   │   │   │   ├── AuthController.java    # API đăng nhập/đăng ký
│   │   │   │   ├── RecipeController.java  # API công thức + upload ảnh
│   │   │   │   ├── MealPlanController.java# API kế hoạch bữa ăn
│   │   │   │   └── AdminController.java   # API quản trị
│   │   │   ├── model/                     # Entity classes (JPA)
│   │   │   ├── repository/               # Spring Data repositories
│   │   │   └── service/                   # Business logic
│   │   └── resources/
│   │       ├── application.properties     # Cấu hình ứng dụng
│   │       └── static/
│   │           ├── index.html             # Trang chính
│   │           ├── css/style.css          # Stylesheet
│   │           └── js/app.js              # SPA JavaScript
├── pom.xml                                # Maven dependencies
└── README.md
```

## ⚡ Yêu cầu hệ thống

- **Java**: JDK 17 trở lên
- **Maven**: 3.6+ (hoặc dùng Maven Wrapper `./mvnw`)
- **MySQL**: 8.0+ hoặc **MariaDB** 10.5+
- **IDE** (khuyến nghị): IntelliJ IDEA / Eclipse / VS Code

## 🚀 Hướng dẫn cài đặt & chạy

### 1. Clone dự án

```bash
git clone https://github.com/oydurorktlnuaiavlcnryf/NauAnjava.git
cd NauAnjava
```

### 2. Cài đặt MySQL/MariaDB

Đảm bảo MySQL đang chạy trên `localhost:3306` với user `root` và **không có mật khẩu** (hoặc mật khẩu rỗng).

> ⚠️ Nếu MySQL có mật khẩu, sửa file `src/main/resources/application.properties`:
> ```properties
> spring.datasource.password=YOUR_PASSWORD
> ```

Database `nauandb` sẽ được **tự động tạo** khi chạy ứng dụng (nhờ `createDatabaseIfNotExist=true`).

### 3. Build & chạy ứng dụng

```bash
# Dùng Maven
mvn spring-boot:run

# Hoặc build JAR rồi chạy
mvn clean package -DskipTests
java -jar target/NauAn-1.0.0.jar
```

### 4. Truy cập ứng dụng

Mở trình duyệt: **http://localhost:8080**

### 5. Tài khoản mặc định

| Vai trò | Email | Mật khẩu |
|---------|-------|-----------|
| Admin | admin@nauan.com | admin123 |

## ⚙️ Cấu hình

File cấu hình: `src/main/resources/application.properties`

```properties
# Database
spring.datasource.url=jdbc:mysql://localhost:3306/nauandb?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&characterEncoding=UTF-8&createDatabaseIfNotExist=true
spring.datasource.username=root
spring.datasource.password=

# Server port
server.port=8080

# File upload (max 10MB)
spring.servlet.multipart.max-file-size=10MB
spring.servlet.multipart.max-request-size=10MB
```

## 📸 Chức năng Upload ảnh

- Khi thêm/sửa công thức, nhấp vào vùng **"📷 Nhấp để chọn ảnh"** để chọn file ảnh từ máy tính
- Hỗ trợ: JPG, PNG, GIF (tối đa 10MB)
- Ảnh được lưu trong thư mục `uploads/` tại thư mục gốc dự án
- Có preview ảnh trước khi lưu

## 📝 API Endpoints

### Auth
| Method | URL | Mô tả |
|--------|-----|-------|
| POST | `/api/auth/login` | Đăng nhập |
| POST | `/api/auth/register` | Đăng ký |
| GET | `/api/auth/me` | Lấy thông tin user hiện tại |
| POST | `/api/auth/logout` | Đăng xuất |

### Recipes
| Method | URL | Mô tả |
|--------|-----|-------|
| GET | `/api/recipes` | Danh sách công thức |
| GET | `/api/recipes/{id}` | Chi tiết công thức |
| POST | `/api/recipes` | Tạo công thức mới |
| PUT | `/api/recipes/{id}` | Cập nhật công thức |
| DELETE | `/api/recipes/{id}` | Xóa công thức |
| POST | `/api/recipes/upload-image` | Upload hình ảnh |
| GET | `/api/recipes/my` | Công thức của tôi |
| GET | `/api/recipes/favorites` | Danh sách yêu thích |
| GET | `/api/recipes/history` | Lịch sử xem |
| GET | `/api/recipes/suggestions` | Gợi ý công thức |
| GET | `/api/recipes/search-by-ingredients?ingredients=...` | Tìm theo nguyên liệu |

### Meal Plan
| Method | URL | Mô tả |
|--------|-----|-------|
| GET | `/api/meal-plan?startDate=...&endDate=...` | Lấy kế hoạch tuần |
| POST | `/api/meal-plan` | Thêm công thức vào kế hoạch |
| DELETE | `/api/meal-plan/{id}` | Xóa khỏi kế hoạch |
| GET | `/api/meal-plan/shopping-list?startDate=...&endDate=...` | Danh sách đi chợ |

### Admin
| Method | URL | Mô tả |
|--------|-----|-------|
| GET | `/api/admin/stats` | Thống kê hệ thống |
| GET | `/api/admin/users` | Danh sách người dùng |
| PUT | `/api/admin/users/{id}/toggle-lock` | Khóa/mở khóa user |
| DELETE | `/api/admin/users/{id}` | Xóa user |

---

> **Đồ án môn học** - Ngôn ngữ Lập trình Ứng dụng - 2026