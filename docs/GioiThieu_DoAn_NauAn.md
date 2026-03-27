# ĐỒ ÁN: NẤU ĂN - ỨNG DỤNG CHIA SẺ CÔNG THỨC NẤU ĂN

---

## 1. GIỚI THIỆU TỔNG QUAN

### 1.1. Tên đồ án
**NấuĂn** – Ứng dụng Web chia sẻ công thức nấu ăn Việt Nam

### 1.2. Mô tả
NấuĂn là một ứng dụng web Full-Stack được xây dựng bằng **Java Spring Boot**, cho phép người dùng chia sẻ, tìm kiếm và lưu trữ các công thức nấu ăn. Ứng dụng hướng đến việc tạo ra một cộng đồng yêu thích ẩm thực, nơi mọi người có thể đăng tải công thức, đánh giá, bình luận và lưu các món ăn yêu thích.

### 1.3. Mục tiêu
- Xây dựng nền tảng chia sẻ công thức nấu ăn trực tuyến hoàn chỉnh
- Áp dụng kiến trúc **MVC (Model-View-Controller)** với Spring Boot
- Thiết kế và triển khai **RESTful API** theo chuẩn
- Quản lý cơ sở dữ liệu quan hệ với **MySQL** và **JPA/Hibernate**
- Bảo mật ứng dụng với **Spring Security** và mã hóa mật khẩu **BCrypt**
- Xây dựng giao diện người dùng responsive với **HTML/CSS/JavaScript (Vanilla)**

---

## 2. CÔNG NGHỆ SỬ DỤNG

### 2.1. Backend
| Công nghệ | Phiên bản | Mô tả |
|------------|-----------|-------|
| **Java** | 17 | Ngôn ngữ lập trình chính |
| **Spring Boot** | 3.2.3 | Framework xây dựng ứng dụng web |
| **Spring Data JPA** | (tích hợp) | ORM Framework, tương tác cơ sở dữ liệu |
| **Spring Security** | (tích hợp) | Bảo mật, mã hóa mật khẩu BCrypt |
| **Hibernate** | (tích hợp) | JPA Implementation, quản lý entity |
| **Thymeleaf** | (tích hợp) | Template Engine |
| **Lombok** | (tích hợp) | Giảm boilerplate code |
| **Maven** | - | Quản lý dependencies và build |

### 2.2. Database
| Công nghệ | Mô tả |
|------------|-------|
| **MySQL** | Hệ quản trị cơ sở dữ liệu quan hệ |
| **MySQL Connector/J** | JDBC driver kết nối Java - MySQL |

### 2.3. Frontend
| Công nghệ | Mô tả |
|------------|-------|
| **HTML5** | Cấu trúc trang web |
| **CSS3** | Thiết kế giao diện (style.css ~20KB) |
| **JavaScript (Vanilla)** | Logic giao diện, SPA-like behavior (app.js ~39KB) |

### 2.4. Kiến trúc
- **Mô hình MVC** (Model - View - Controller)
- **RESTful API** cho giao tiếp Client - Server
- **Session-based Authentication** để quản lý phiên đăng nhập
- **Single Page Application (SPA)** pattern trên Frontend

---

## 3. CẤU TRÚC DỰ ÁN

```
NauAnjava/
├── pom.xml                          # Maven - quản lý dependencies
├── src/main/java/com/nauan/
│   ├── NauAnApplication.java        # Entry point - Khởi chạy ứng dụng
│   ├── config/
│   │   ├── SecurityConfig.java      # Cấu hình Spring Security
│   │   └── DataSeeder.java          # Khởi tạo dữ liệu mẫu
│   ├── model/                       # Lớp Entity (9 entity)
│   │   ├── User.java                # Người dùng
│   │   ├── Recipe.java              # Công thức nấu ăn
│   │   ├── Category.java            # Danh mục món ăn
│   │   ├── Ingredient.java          # Nguyên liệu
│   │   ├── RecipeStep.java          # Bước nấu
│   │   ├── Comment.java             # Bình luận
│   │   ├── Rating.java              # Đánh giá (sao)
│   │   ├── Favorite.java            # Danh sách yêu thích
│   │   └── ViewHistory.java         # Lịch sử xem
│   ├── repository/                  # Lớp truy vấn (9 repository)
│   │   ├── UserRepository.java
│   │   ├── RecipeRepository.java
│   │   ├── CategoryRepository.java
│   │   ├── IngredientRepository.java
│   │   ├── RecipeStepRepository.java
│   │   ├── CommentRepository.java
│   │   ├── RatingRepository.java
│   │   ├── FavoriteRepository.java
│   │   └── ViewHistoryRepository.java
│   ├── service/                     # Lớp xử lý logic nghiệp vụ
│   │   ├── RecipeService.java       # Logic liên quan đến công thức
│   │   └── UserService.java         # Logic liên quan đến người dùng
│   └── controller/                  # Lớp API Controller
│       ├── AuthController.java      # API Xác thực (/api/auth/*)
│       ├── RecipeController.java    # API Công thức (/api/recipes/*)
│       └── AdminController.java     # API Quản trị (/api/admin/*)
├── src/main/resources/
│   ├── application.properties       # Cấu hình ứng dụng
│   └── static/
│       ├── index.html               # Trang HTML chính (SPA)
│       ├── css/style.css            # Giao diện CSS (~20KB)
│       └── js/app.js                # Logic JavaScript (~39KB)
```

---

## 4. THIẾT KẾ CƠ SỞ DỮ LIỆU

### 4.1. Sơ đồ quan hệ (ERD)
Cơ sở dữ liệu gồm **9 bảng** chính với các mối quan hệ:

```
┌──────────┐      ┌──────────────┐      ┌────────────┐
│  users   │──1:N─│   recipes    │──1:N─│ ingredients │
│          │      │              │      └────────────┘
│ id       │      │ id           │
│ email    │      │ title        │      ┌──────────────┐
│ password │      │ description  │──1:N─│ recipe_steps │
│ display  │      │ image_path   │      └──────────────┘
│ name     │      │ cook_time    │
│ role     │      │ difficulty   │      ┌────────────┐
│ is_locked│      │ category_id  │──N:1─│ categories │
└──────────┘      │ user_id      │      └────────────┘
     │            │ status       │
     │            └──────────────┘
     │                  │
     │    ┌─────────┐   │    ┌──────────┐
     └─N:M│favorites│M:N┘    │ comments │
          └─────────┘        │ (1:N)    │
     │                       └──────────┘
     │    ┌─────────┐
     └─N:M│ ratings │M:N─── recipes
          └─────────┘
     │    ┌──────────────┐
     └─1:N│ view_history │N:1── recipes
          └──────────────┘
```

### 4.2. Chi tiết các bảng

**Bảng `users` (Người dùng)**
| Trường | Kiểu | Mô tả |
|--------|------|-------|
| id | INT (PK, AI) | Mã người dùng |
| email | VARCHAR (UNIQUE) | Email đăng nhập |
| password_hash | VARCHAR | Mật khẩu đã mã hóa BCrypt |
| display_name | VARCHAR | Tên hiển thị |
| avatar_path | VARCHAR | Đường dẫn ảnh đại diện |
| bio | TEXT | Giới thiệu bản thân |
| role | VARCHAR | Vai trò: USER / ADMIN / MANAGER |
| is_locked | BOOLEAN | Trạng thái khóa tài khoản |
| created_at | TIMESTAMP | Thời điểm tạo tài khoản |

**Bảng `recipes` (Công thức)**
| Trường | Kiểu | Mô tả |
|--------|------|-------|
| id | INT (PK, AI) | Mã công thức |
| title | VARCHAR | Tên món ăn |
| description | TEXT | Mô tả món ăn |
| image_path | VARCHAR | Đường dẫn hình ảnh |
| cook_time_minutes | INT | Thời gian nấu (phút) |
| difficulty | VARCHAR | Độ khó: EASY / MEDIUM / HARD |
| category_id | INT (FK) | Mã danh mục |
| user_id | INT (FK) | Mã người đăng |
| status | VARCHAR | Trạng thái: APPROVED / PENDING / REJECTED |
| created_at | TIMESTAMP | Thời điểm tạo |
| updated_at | TIMESTAMP | Thời điểm cập nhật |

**Các bảng phụ:**
- `categories`: Danh mục món ăn (id, name)
- `ingredients`: Nguyên liệu (id, recipe_id, name, quantity, unit)
- `recipe_steps`: Các bước nấu (id, recipe_id, step_number, description)
- `comments`: Bình luận (id, recipe_id, user_id, content, created_at)
- `ratings`: Đánh giá sao (id, recipe_id, user_id, stars)
- `favorites`: Lưu yêu thích (id, recipe_id, user_id, created_at)
- `view_history`: Lịch sử xem (id, recipe_id, user_id, viewed_at)

---

## 5. CHỨC NĂNG CHÍNH

### 5.1. Quản lý Người dùng (Authentication & Authorization)
- **Đăng ký tài khoản** mới với email, mật khẩu (mã hóa BCrypt), tên hiển thị
- **Đăng nhập** bằng email và mật khẩu, lưu session trên server
- **Đăng xuất** và hủy session
- **Xem và chỉnh sửa hồ sơ** cá nhân (tên, bio)
- **Đổi mật khẩu** với xác minh mật khẩu cũ
- **Reset mật khẩu** về mặc định qua email
- **Xóa tài khoản** cá nhân
- Phân quyền 3 vai trò: **USER**, **ADMIN**, **MANAGER**

### 5.2. Quản lý Công thức nấu ăn (Recipe CRUD)
- **Tạo công thức mới**: Tiêu đề, mô tả, hình ảnh, thời gian nấu, độ khó, danh mục
- **Thêm nguyên liệu**: Tên, số lượng, đơn vị cho mỗi công thức
- **Thêm các bước nấu**: Mô tả từng bước theo thứ tự
- **Xem chi tiết** công thức với đầy đủ thông tin
- **Chỉnh sửa** công thức (chỉ tác giả hoặc admin)
- **Xóa** công thức (chỉ tác giả hoặc admin)
- **Xem danh sách** công thức của bản thân

### 5.3. Tìm kiếm và Lọc
- **Tìm kiếm** theo từ khóa (tên món, mô tả)
- **Lọc theo danh mục** (Món chính, Tráng miệng, Đồ uống, ...)
- **Lọc theo độ khó** (Dễ, Trung bình, Khó)
- Kết hợp nhiều tiêu chí lọc cùng lúc

### 5.4. Tương tác Cộng đồng
- **Đánh giá sao** (1-5 sao) cho mỗi công thức
- **Bình luận** trên công thức và xóa bình luận
- **Lưu yêu thích** và xem danh sách món yêu thích
- **Lịch sử xem** các công thức đã xem gần đây
- **Gợi ý công thức** tự động dựa trên sở thích cá nhân

### 5.5. Quản trị hệ thống (Admin Panel)
- **Dashboard thống kê**: Tổng số người dùng, công thức, lượt xem
- **Quản lý người dùng**: Xem danh sách, khóa/mở khóa tài khoản, thay đổi vai trò, xóa tài khoản
- **Kiểm duyệt công thức**: Phê duyệt, từ chối, thay đổi trạng thái bài đăng
- Phân quyền chỉ ADMIN và MANAGER được truy cập

---

## 6. KIẾN TRÚC HỆ THỐNG

### 6.1. Mô hình tổng quan

```
┌─────────────────────────────────────────────────┐
│                   CLIENT (Browser)               │
│   ┌────────────────────────────────────────────┐ │
│   │  index.html + style.css + app.js (SPA)     │ │
│   │  → Giao diện responsive                   │ │
│   │  → Gửi HTTP Request (fetch API)           │ │
│   └────────────────────────────────────────────┘ │
└───────────────────────┬─────────────────────────┘
                        │ HTTP (REST API)
                        ▼
┌─────────────────────────────────────────────────┐
│              SERVER (Spring Boot 3.2.3)          │
│                                                  │
│  ┌──────────────┐  ┌────────────────────────┐   │
│  │  Security    │  │ Controllers (REST API) │   │
│  │  Config      │  │                        │   │
│  │  (BCrypt,    │  │  AuthController        │   │
│  │   CSRF off,  │  │  /api/auth/*           │   │
│  │   Session)   │  │                        │   │
│  └──────────────┘  │  RecipeController      │   │
│                     │  /api/recipes/*        │   │
│                     │                        │   │
│                     │  AdminController       │   │
│                     │  /api/admin/*          │   │
│                     └───────────┬────────────┘   │
│                                 │                 │
│                     ┌───────────▼────────────┐   │
│                     │    Services            │   │
│                     │    (Business Logic)    │   │
│                     │  RecipeService         │   │
│                     │  UserService           │   │
│                     └───────────┬────────────┘   │
│                                 │                 │
│                     ┌───────────▼────────────┐   │
│                     │   Repositories (JPA)   │   │
│                     │   9 Repository classes │   │
│                     │   Spring Data JPA      │   │
│                     └───────────┬────────────┘   │
└─────────────────────────────────┼────────────────┘
                                  │ JDBC
                                  ▼
                     ┌────────────────────────┐
                     │     MySQL Database     │
                     │     (nauandb)          │
                     │     9 Tables           │
                     │     Port: 3306         │
                     └────────────────────────┘
```

### 6.2. Luồng xử lý Request

1. **Client** gửi HTTP Request (GET/POST/PUT/DELETE) từ trình duyệt
2. **Spring Security** kiểm tra request (CSRF disabled, permitAll)
3. **Controller** nhận request, kiểm tra session authentication
4. **Service** thực hiện logic nghiệp vụ, transaction management
5. **Repository** (JPA) thực hiện truy vấn database
6. **Response** được trả về dưới dạng JSON cho Client

---

## 7. API ENDPOINTS

### 7.1. Authentication API (`/api/auth`)
| Method | Endpoint | Chức năng |
|--------|----------|-----------|
| POST | `/api/auth/register` | Đăng ký tài khoản mới |
| POST | `/api/auth/login` | Đăng nhập |
| POST | `/api/auth/logout` | Đăng xuất |
| GET | `/api/auth/me` | Lấy thông tin user hiện tại |
| POST | `/api/auth/change-password` | Đổi mật khẩu |
| POST | `/api/auth/reset-password` | Reset mật khẩu |
| PUT | `/api/auth/profile` | Cập nhật hồ sơ |
| DELETE | `/api/auth/account` | Xóa tài khoản |

### 7.2. Recipe API (`/api/recipes`)
| Method | Endpoint | Chức năng |
|--------|----------|-----------|
| GET | `/api/recipes` | Danh sách & tìm kiếm công thức |
| GET | `/api/recipes/{id}` | Chi tiết công thức |
| POST | `/api/recipes` | Tạo công thức mới |
| PUT | `/api/recipes/{id}` | Cập nhật công thức |
| DELETE | `/api/recipes/{id}` | Xóa công thức |
| GET | `/api/recipes/my` | Công thức của tôi |
| GET | `/api/recipes/suggestions` | Gợi ý công thức |
| GET | `/api/recipes/favorites` | Danh sách yêu thích |
| POST | `/api/recipes/{id}/favorite` | Thêm/bỏ yêu thích |
| GET | `/api/recipes/{id}/is-favorite` | Kiểm tra yêu thích |
| POST | `/api/recipes/{id}/rate` | Đánh giá sao |
| GET | `/api/recipes/{id}/my-rating` | Xem đánh giá của tôi |
| GET | `/api/recipes/{id}/comments` | Danh sách bình luận |
| POST | `/api/recipes/{id}/comments` | Thêm bình luận |
| DELETE | `/api/recipes/comments/{id}` | Xóa bình luận |
| GET | `/api/recipes/history` | Lịch sử xem |
| GET | `/api/recipes/categories` | Danh sách danh mục |

### 7.3. Admin API (`/api/admin`)
| Method | Endpoint | Chức năng |
|--------|----------|-----------|
| GET | `/api/admin/stats` | Thống kê hệ thống |
| GET | `/api/admin/users` | Danh sách người dùng |
| PUT | `/api/admin/users/{id}/toggle-lock` | Khóa/mở tài khoản |
| PUT | `/api/admin/users/{id}/role` | Thay đổi vai trò |
| DELETE | `/api/admin/users/{id}` | Xóa người dùng |
| GET | `/api/admin/recipes` | Danh sách công thức (theo status) |
| PUT | `/api/admin/recipes/{id}/status` | Đổi trạng thái công thức |

---

## 8. BẢO MẬT

### 8.1. Các biện pháp bảo mật đã triển khai
- **Mã hóa mật khẩu BCrypt**: Tất cả mật khẩu được hash bằng thuật toán BCrypt trước khi lưu vào database, không lưu plaintext
- **Session-based Authentication**: Sử dụng HttpSession để quản lý phiên đăng nhập, kiểm tra session ở mọi endpoint cần xác thực
- **Phân quyền theo vai trò (RBAC)**: 3 cấp độ quyền hạn - USER, MANAGER, ADMIN
- **Kiểm tra quyền sở hữu**: Chỉ tác giả bài viết hoặc Admin mới có thể sửa/xóa công thức
- **Khóa tài khoản**: Admin có thể khóa tài khoản vi phạm
- **Spring Security Filter Chain**: Cấu hình tùy chỉnh với CSRF disabled cho REST API

---

## 9. GIAO DIỆN NGƯỜI DÙNG (FRONTEND)

### 9.1. Đặc điểm thiết kế
- **Single Page Application (SPA)**: Toàn bộ ứng dụng chạy trên 1 trang HTML duy nhất (`index.html`)
- **Vanilla JavaScript**: Không sử dụng framework frontend (React, Vue, ...), viết JavaScript thuần (~39KB logic)
- **Responsive Design**: Giao diện tương thích đa thiết bị (Desktop, Tablet, Mobile)
- **CSS tùy chỉnh**: Thiết kế giao diện hoàn toàn bằng CSS thuần (~20KB styling)
- **Toast Notification**: Hệ thống thông báo popup cho các hành động

### 9.2. Các trang chính
- **Trang chủ**: Hiển thị danh sách công thức, tìm kiếm, lọc
- **Chi tiết công thức**: Xem đầy đủ nguyên liệu, bước nấu, bình luận, đánh giá
- **Tạo/Sửa công thức**: Form nhập liệu đầy đủ
- **Hồ sơ cá nhân**: Thông tin user, công thức đã đăng
- **Trang yêu thích**: Danh sách công thức đã lưu
- **Lịch sử xem**: Các công thức đã xem gần đây
- **Trang Admin**: Dashboard thống kê, quản lý user, kiểm duyệt bài

---

## 10. DỮ LIỆU MẪU (DATA SEEDER)

Ứng dụng có hệ thống **DataSeeder** tự động khởi tạo dữ liệu mẫu khi chạy lần đầu (~20KB logic), bao gồm:
- **Danh mục mẫu**: Các danh mục món ăn (Món chính, Tráng miệng, Đồ uống, ...)
- **Tài khoản mẫu**: Admin và User để test
- **Công thức mẫu**: Nhiều công thức nấu ăn Việt Nam với đầy đủ nguyên liệu và bước nấu

---

## 11. HƯỚNG DẪN CÀI ĐẶT VÀ CHẠY

### 11.1. Yêu cầu hệ thống
- **Java JDK** 17 trở lên
- **MySQL Server** 5.7+ hoặc 8.0+
- **Maven** 3.x
- **IDE**: IntelliJ IDEA, Eclipse, hoặc VS Code

### 11.2. Các bước cài đặt
1. Clone dự án về máy
2. Tạo database MySQL tên `nauandb` (hoặc để Spring Boot tự tạo)
3. Cấu hình kết nối database trong file `application.properties`
4. Chạy lệnh: `mvn spring-boot:run`
5. Truy cập: `http://localhost:8080`

### 11.3. Cấu hình chính (`application.properties`)
- Database URL: `jdbc:mysql://localhost:3306/nauandb`
- Server port: **8080**
- File upload tối đa: **10MB**
- Hibernate DDL: **update** (tự tạo/cập nhật bảng)

---

## 12. KẾT LUẬN

### 12.1. Thành quả đạt được
- Xây dựng thành công ứng dụng web Full-Stack hoàn chỉnh với **Java Spring Boot**
- Triển khai đầy đủ các tính năng CRUD, tìm kiếm, lọc, đánh giá, bình luận
- Thiết kế cơ sở dữ liệu quan hệ với 9 bảng có mối quan hệ rõ ràng
- Áp dụng các design pattern: MVC, Repository Pattern, Service Layer
- RESTful API với **25+ endpoints** đầy đủ
- Bảo mật với BCrypt, session-based auth, phân quyền RBAC
- Giao diện responsive SPA với Vanilla JavaScript

### 12.2. Kiến thức áp dụng
- **Lập trình Java OOP**: Encapsulation, Entity class, Service pattern
- **Spring Boot Framework**: IoC/DI, Auto Configuration, REST Controller
- **Spring Data JPA**: Repository interface, Custom queries, Transaction management
- **Spring Security**: SecurityFilterChain, BCryptPasswordEncoder
- **MySQL & Hibernate**: Entity mapping, Relationship, DDL auto-update
- **RESTful API Design**: HTTP Methods, Status codes, JSON response
- **Frontend Development**: SPA pattern, Fetch API, DOM manipulation
- **Software Architecture**: MVC pattern, Layered architecture, Separation of Concerns

### 12.3. Hướng phát triển
- Tích hợp **JWT Authentication** thay thế session
- Thêm chức năng **upload hình ảnh** thực tế
- Tích hợp **AI gợi ý món ăn** thông minh hơn
- Triển khai **Docker** và deploy lên cloud
- Thêm tính năng **chia sẻ mạng xã hội**
- Xây dựng **ứng dụng mobile** (Android/iOS)

---

> **Ghi chú**: Tài liệu này được tạo để phục vụ việc giới thiệu đồ án. Sử dụng với NotebookLM để tạo slide thuyết trình PowerPoint.
