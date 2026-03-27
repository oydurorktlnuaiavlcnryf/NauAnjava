# 💡 BRIEF: NấuĂn - Ứng Dụng Chia Sẻ Công Thức Nấu Ăn

**Ngày tạo:** 2026-03-23
**Loại dự án:** Đồ án môn học
**Nền tảng:** Java Desktop (IntelliJ IDEA, JDK 17, JavaFX, MySQL)

---

## 1. VẤN ĐỀ CẦN GIẢI QUYẾT
Sinh viên cần một ứng dụng chia sẻ công thức nấu ăn hoàn chỉnh để nộp đồ án.
Ứng dụng cần đầy đủ CRUD, phân quyền, tương tác người dùng, và quản trị hệ thống.

## 2. GIẢI PHÁP
Xây dựng ứng dụng JavaFX Desktop kết nối MySQL, gồm:
- Hệ thống đăng ký/đăng nhập với mã hóa mật khẩu
- Quản lý công thức nấu ăn (CRUD)
- Tương tác: Đánh giá, bình luận, yêu thích
- Cá nhân hóa: Gợi ý, checklist, dark mode
- Admin panel: Quản lý user và duyệt công thức

## 3. ĐỐI TƯỢNG SỬ DỤNG
- **User:** Người dùng bình thường - xem, tạo, đánh giá công thức
- **Manager:** Quản lý nội dung - duyệt/ẩn công thức
- **Admin:** Quản trị hệ thống - quản lý user, thống kê

## 4. TECH STACK
- **Language:** Java 17
- **UI:** JavaFX
- **Database:** MySQL/MariaDB (localhost:3306, root, no password)
- **IDE:** IntelliJ IDEA
- **Build:** Standard IntelliJ project (no Maven/Gradle - plain .iml)
- **Libraries:** mysql-connector-java, bcrypt (jBCrypt)

## 5. TÍNH NĂNG

### 🚀 MVP (Core):
- [x] Đăng ký/Đăng nhập (BCrypt)
- [x] Quản lý hồ sơ cá nhân
- [x] CRUD Công thức nấu ăn
- [x] Tìm kiếm/Lọc công thức
- [x] Đánh giá 5 sao
- [x] Bình luận
- [x] Lưu yêu thích
- [x] Phân quyền User/Manager/Admin
- [x] Admin panel

### 🎁 Phase 2:
- [x] Lịch sử xem
- [x] Chia sẻ (copy link)
- [x] Gợi ý công thức
- [x] Checklist bước nấu
- [x] Dark/Light mode
- [x] Chỉnh cỡ chữ

## 6. DATABASE
- MySQL trên localhost:3306
- User: root, Password: (trống)
- Tự động tạo database + tables khi chạy

## 7. BƯỚC TIẾP THEO
→ Build toàn bộ project hoàn chỉnh, auto-run
