package database;

import java.sql.*;

public class DatabaseConfig {
    private static final String URL = "jdbc:mysql://localhost:3306/";
    private static final String DB_NAME = "nauandb";
    private static final String FULL_URL = URL + DB_NAME + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&characterEncoding=UTF-8";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    private static DatabaseConfig instance;

    private DatabaseConfig() {}

    public static DatabaseConfig getInstance() {
        if (instance == null) {
            instance = new DatabaseConfig();
        }
        return instance;
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(FULL_URL, USER, PASSWORD);
    }

    public void initializeDatabase() {
        createDatabase();
        createTables();
        insertDefaultData();
    }

    private void createDatabase() {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS " + DB_NAME
                    + " CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci");
            System.out.println("[DB] Database '" + DB_NAME + "' ready.");
        } catch (SQLException e) {
            System.err.println("[DB] Error creating database: " + e.getMessage());
            throw new RuntimeException(e);
        }
    }

    private void createTables() {
        String[] ddl = {
            """
            CREATE TABLE IF NOT EXISTS users (
                id INT AUTO_INCREMENT PRIMARY KEY,
                email VARCHAR(255) NOT NULL UNIQUE,
                password_hash VARCHAR(255) NOT NULL,
                display_name VARCHAR(100) NOT NULL,
                avatar_path VARCHAR(500) DEFAULT '',
                bio VARCHAR(1000) DEFAULT '',
                role ENUM('USER','MANAGER','ADMIN') DEFAULT 'USER',
                is_locked BOOLEAN DEFAULT FALSE,
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            )
            """,
            """
            CREATE TABLE IF NOT EXISTS categories (
                id INT AUTO_INCREMENT PRIMARY KEY,
                name VARCHAR(100) NOT NULL UNIQUE
            )
            """,
            """
            CREATE TABLE IF NOT EXISTS recipes (
                id INT AUTO_INCREMENT PRIMARY KEY,
                title VARCHAR(255) NOT NULL,
                description TEXT,
                image_path VARCHAR(500) DEFAULT '',
                cook_time_minutes INT DEFAULT 0,
                difficulty ENUM('EASY','MEDIUM','HARD') DEFAULT 'MEDIUM',
                category_id INT,
                user_id INT NOT NULL,
                status ENUM('PENDING','APPROVED','HIDDEN') DEFAULT 'APPROVED',
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE SET NULL,
                FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
            )
            """,
            """
            CREATE TABLE IF NOT EXISTS ingredients (
                id INT AUTO_INCREMENT PRIMARY KEY,
                recipe_id INT NOT NULL,
                name VARCHAR(200) NOT NULL,
                quantity VARCHAR(100) DEFAULT '',
                unit VARCHAR(50) DEFAULT '',
                FOREIGN KEY (recipe_id) REFERENCES recipes(id) ON DELETE CASCADE
            )
            """,
            """
            CREATE TABLE IF NOT EXISTS recipe_steps (
                id INT AUTO_INCREMENT PRIMARY KEY,
                recipe_id INT NOT NULL,
                step_number INT NOT NULL,
                description TEXT NOT NULL,
                image_path VARCHAR(500) DEFAULT '',
                FOREIGN KEY (recipe_id) REFERENCES recipes(id) ON DELETE CASCADE
            )
            """,
            """
            CREATE TABLE IF NOT EXISTS ratings (
                id INT AUTO_INCREMENT PRIMARY KEY,
                recipe_id INT NOT NULL,
                user_id INT NOT NULL,
                stars INT NOT NULL CHECK (stars >= 1 AND stars <= 5),
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                UNIQUE KEY unique_rating (recipe_id, user_id),
                FOREIGN KEY (recipe_id) REFERENCES recipes(id) ON DELETE CASCADE,
                FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
            )
            """,
            """
            CREATE TABLE IF NOT EXISTS comments (
                id INT AUTO_INCREMENT PRIMARY KEY,
                recipe_id INT NOT NULL,
                user_id INT NOT NULL,
                content TEXT NOT NULL,
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY (recipe_id) REFERENCES recipes(id) ON DELETE CASCADE,
                FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
            )
            """,
            """
            CREATE TABLE IF NOT EXISTS favorites (
                id INT AUTO_INCREMENT PRIMARY KEY,
                recipe_id INT NOT NULL,
                user_id INT NOT NULL,
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                UNIQUE KEY unique_fav (recipe_id, user_id),
                FOREIGN KEY (recipe_id) REFERENCES recipes(id) ON DELETE CASCADE,
                FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
            )
            """,
            """
            CREATE TABLE IF NOT EXISTS view_history (
                id INT AUTO_INCREMENT PRIMARY KEY,
                recipe_id INT NOT NULL,
                user_id INT NOT NULL,
                viewed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY (recipe_id) REFERENCES recipes(id) ON DELETE CASCADE,
                FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
            )
            """
        };

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            for (String sql : ddl) {
                stmt.executeUpdate(sql);
            }
            System.out.println("[DB] All tables created successfully.");
        } catch (SQLException e) {
            System.err.println("[DB] Error creating tables: " + e.getMessage());
            throw new RuntimeException(e);
        }
    }

    private void insertDefaultData() {
        String[] categories = {"Món mặn", "Món chay", "Món ngọt", "Tráng miệng", "Đồ uống", "Món nướng", "Món hấp", "Salad"};
        String insertCat = "INSERT IGNORE INTO categories (name) VALUES (?)";

        // Default admin account: admin@nauan.com / admin123
        String insertAdmin = """
            INSERT IGNORE INTO users (email, password_hash, display_name, role)
            VALUES ('admin@nauan.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Admin', 'ADMIN')
        """;

        try (Connection conn = getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(insertCat)) {
                for (String cat : categories) {
                    ps.setString(1, cat);
                    ps.executeUpdate();
                }
            }
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate(insertAdmin);
            }
            System.out.println("[DB] Default data inserted.");
        } catch (SQLException e) {
            System.err.println("[DB] Error inserting defaults: " + e.getMessage());
        }
    }
}
