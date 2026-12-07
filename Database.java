import java.security.SecureRandom;
import java.security.MessageDigest;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Locale;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

final class Database {
    private static final int PASSWORD_ITERATIONS = 120000;
    private static final SecureRandom RANDOM = new SecureRandom();

    private Database() {}

    static Connection connect() throws SQLException {
        String url = setting("DB_URL",
                "jdbc:mysql://127.0.0.1:3306/tubespbol?createDatabaseIfNotExist=true&useSSL=false"
                        + "&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta&connectTimeout=5000&socketTimeout=10000");
        String user = setting("DB_USER", "root");
        String password = passwordSetting("DB_PASSWORD", "");
        return DriverManager.getConnection(url, user, password);
    }

    private static String setting(String name, String fallback) {
        String prop = System.getProperty(name);
        if (prop != null && !prop.trim().isEmpty()) return prop.trim();
        String env = System.getenv(name);
        return env == null || env.trim().isEmpty() ? fallback : env.trim();
    }

    private static String passwordSetting(String name, String fallback) {
        String prop = System.getProperty(name);
        if (prop != null) return prop;
        String env = System.getenv(name);
        return env == null ? fallback : env;
    }

    static void initialize() throws SQLException {
        try (Connection connection = connect(); Statement statement = connection.createStatement()) {
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS books ("
                    + "id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,"
                    + "title VARCHAR(255) NOT NULL, author VARCHAR(255) NOT NULL,"
                    + "category VARCHAR(120) NOT NULL, price BIGINT NOT NULL,"
                    + "image_path VARCHAR(500) NOT NULL, description TEXT NOT NULL,"
                    + "stock INT NOT NULL DEFAULT 0,"
                    + "is_deleted TINYINT(1) NOT NULL DEFAULT 0)");
            try (ResultSet col = statement.executeQuery(
                    "SELECT COUNT(*) FROM information_schema.COLUMNS "
                            + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'books' "
                            + "AND COLUMN_NAME = 'is_deleted'")) {
                if (col.next() && col.getLong(1) == 0) {
                    statement.executeUpdate(
                            "ALTER TABLE books ADD COLUMN is_deleted TINYINT(1) NOT NULL DEFAULT 0");
                }
            }
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS users ("
                    + "id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,"
                    + "full_name VARCHAR(255) NOT NULL, username VARCHAR(80) NOT NULL UNIQUE,"
                    + "email VARCHAR(255) NOT NULL UNIQUE, password_hash VARCHAR(255) NOT NULL,"
                    + "role VARCHAR(40) NOT NULL DEFAULT 'Pelanggan',"
                    + "status VARCHAR(40) NOT NULL DEFAULT 'Aktif')");
            statement.executeUpdate(
                    "UPDATE users SET role = 'Pelanggan' WHERE LOWER(TRIM(role)) NOT IN ('admin', 'pelanggan')");
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS orders ("
                    + "id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,"
                    + "user_id BIGINT NULL, customer_name VARCHAR(255) NOT NULL,"
                    + "phone VARCHAR(60) NOT NULL DEFAULT '', address TEXT NOT NULL,"
                    + "payment_method VARCHAR(120) NOT NULL DEFAULT '',"
                    + "total BIGINT NOT NULL, status VARCHAR(40) NOT NULL,"
                    + "created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,"
                    + "CONSTRAINT fk_orders_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL)");
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS order_items ("
                    + "id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,"
                    + "order_id BIGINT NOT NULL, book_id BIGINT NULL,"
                    + "title VARCHAR(255) NOT NULL, quantity INT NOT NULL,"
                    + "unit_price BIGINT NOT NULL,"
                    + "CONSTRAINT fk_order_items_order FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE)");
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS wishlist ("
                    + "id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,"
                    + "user_id BIGINT NOT NULL, book_id BIGINT NOT NULL,"
                    + "created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,"
                    + "CONSTRAINT uq_wishlist_user_book UNIQUE (user_id, book_id),"
                    + "CONSTRAINT fk_wishlist_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,"
                    + "CONSTRAINT fk_wishlist_book FOREIGN KEY (book_id) REFERENCES books(id) ON DELETE CASCADE)");
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS cart_items ("
                    + "id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,"
                    + "user_id BIGINT NOT NULL, book_id BIGINT NOT NULL,"
                    + "quantity INT NOT NULL DEFAULT 1,"
                    + "created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,"
                    + "updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,"
                    + "CONSTRAINT uq_cart_user_book UNIQUE (user_id, book_id),"
                    + "CONSTRAINT fk_cart_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,"
                    + "CONSTRAINT fk_cart_book FOREIGN KEY (book_id) REFERENCES books(id) ON DELETE CASCADE)");
        }
        seedBooks();
        seedDefaultAdmin();
    }

    private static void seedDefaultAdmin() throws SQLException {
        String checkSql = "SELECT COUNT(*) FROM users WHERE role = 'Admin' "
                + "OR LOWER(username) = 'admin123' OR LOWER(email) = 'admin123'";
        String insertSql = "INSERT INTO users (full_name, username, email, password_hash, role, status) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection connection = connect(); Statement lock = connection.createStatement()) {
            lock.execute("LOCK TABLES users WRITE");
            try {
                try (ResultSet rows = lock.executeQuery(checkSql)) {
                    rows.next();
                    if (rows.getLong(1) != 0) return;
                }
                try (PreparedStatement insert = connection.prepareStatement(insertSql)) {
                    insert.setString(1, "Administrator");
                    insert.setString(2, "Admin123");
                    insert.setString(3, "Admin123");
                    insert.setString(4, hashPassword("admin123"));
                    insert.setString(5, "Admin");
                    insert.setString(6, "Aktif");
                    insert.executeUpdate();
                }
            } finally {
                lock.execute("UNLOCK TABLES");
            }
        }
    }

    private static void seedBooks() throws SQLException {
        Object[][] books = {
                {"Bumi", "Tere Liye", "Fiksi Petualangan", 92000, "assets/Bumi.jpeg", "Raib adalah remaja SMA yang memiliki kemampuan unik bisa menghilang dengan menutup wajahnya.", 15},
                {"Hujan", "Tere Liye", "Fiksi Ilmiah & Romansa", 90000, "assets/Hujan.jpeg", "Kisah Lail dan perjalanan hidupnya setelah bencana besar.", 8},
                {"Si Anak Cahaya", "Tere Liye", "Fiksi Inspiratif", 85000, "assets/SiAnakCahaya.jpg", "Kisah Nurmas, seorang gadis kecil ceria dan tangguh dari pedalaman Sumatra.", 3},
                {"Guru Aini", "Andrea Hirata", "Fiksi Pendidikan", 92000, "assets/GuruAini.png", "Kisah guru matematika idealis yang mengajar di pelosok.", 20},
                {"Negeri 5 Menara", "A. Fuadi", "Fiksi Inspiratif", 110000, "assets/Negeri5Menara.jpg", "Perjalanan Alif menuntut ilmu di Pondok Madani.", 12},
                {"Loneliness Is My Best Friend", "Alvi Syahrin", "Self Improvement", 94000, "assets/LonelinessIsMyBestFriend.jpg", "Buku tentang kesepian dan cara memahaminya.", 4},
                {"Overthinking Is My Hobby", "Alvi Syahrin", "Self Improvement", 94000, "assets/OverthinkingIsMyHobby,AndIHateIt.jpg", "Panduan untuk meredam kebiasaan overthinking.", 18},
                {"Laskar Pelangi", "Andrea Hirata", "Fiksi Pendidikan", 90000, "assets/LaskarPelangi.jpg", "Kisah perjuangan anak-anak Belitung meraih pendidikan.", 25},
                {"Ayahku (Bukan) Pembohong", "Tere Liye", "Fiksi Inspiratif", 85000, "assets/AyahkuBukanPembohong.jpg", "Dam tumbuh dengan kisah-kisah luar biasa dari ayahnya.", 10},
                {"Moga Bunda Disayang Allah", "Tere Liye", "Drama Inspiratif", 85000, "assets/MogaBundaDisayangAllah.jpeg", "Kisah Melati dan perjuangan untuk berkomunikasi.", 7},
                {"Janji", "Tere Liye", "Fiksi Psikologis", 90000, "assets/Janji.jpeg", "Kisah tiga santri yang menjalani perjalanan pencarian makna.", 14},
                {"Dia adalah Kakakku", "Tere Liye", "Drama Keluarga", 85000, "assets/DiaAdalahKakakku.jpg", "Kisah perjuangan Laisa untuk keluarganya.", 2}
        };
        String sql = "INSERT INTO books (title, author, category, price, image_path, description, stock) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = connect(); Statement lock = connection.createStatement()) {
            lock.execute("LOCK TABLES books WRITE");
            try {
                try (ResultSet rows = lock.executeQuery("SELECT COUNT(*) FROM books")) {
                    rows.next();
                    if (rows.getLong(1) != 0) return;
                }
                try (PreparedStatement insert = connection.prepareStatement(sql)) {
                    for (Object[] book : books) {
                        for (int i = 0; i < book.length; i++) insert.setObject(i + 1, book[i]);
                        insert.addBatch();
                    }
                    insert.executeBatch();
                }
            } finally {
                lock.execute("UNLOCK TABLES");
            }
        }
    }

    static List<Book> getBooks() throws SQLException {
        List<Book> books = new ArrayList<>();
        String sql = "SELECT id, title, author, category, price, image_path, description, stock "
                + "FROM books WHERE is_deleted = 0 ORDER BY id";
        try (Connection connection = connect();
             Statement statement = connection.createStatement();
             ResultSet rows = statement.executeQuery(sql)) {
            while (rows.next()) {
                books.add(new Book(rows.getInt("id"), rows.getString("title"), rows.getString("author"),
                        rows.getString("category"), rows.getInt("price"), rows.getString("image_path"),
                        rows.getString("description"), rows.getInt("stock")));
            }
        }
        return books;
    }

    static int insertBook(Book book) throws SQLException {
        String sql = "INSERT INTO books (title, author, category, price, image_path, description, stock) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = connect();
             PreparedStatement insert = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bindBook(insert, book);
            insert.executeUpdate();
            try (ResultSet keys = insert.getGeneratedKeys()) {
                if (!keys.next()) throw new SQLException("Database tidak mengembalikan ID buku.");
                return keys.getInt(1);
            }
        }
    }

    static void updateBook(Book book) throws SQLException {
        String sql = "UPDATE books SET title=?, author=?, category=?, price=?, image_path=?, description=?, stock=? "
                + "WHERE id=? AND is_deleted = 0";
        try (Connection connection = connect(); PreparedStatement update = connection.prepareStatement(sql)) {
            update.setString(1, book.title);
            update.setString(2, book.author);
            update.setString(3, book.category);
            update.setInt(4, book.price);
            update.setString(5, book.imagePath);
            update.setString(6, book.description);
            update.setInt(7, book.stock);
            update.setInt(8, book.id);
            if (update.executeUpdate() != 1) throw new SQLException("Buku tidak ditemukan.");
        }
    }

    private static void bindBook(PreparedStatement statement, Book book) throws SQLException {
        statement.setString(1, book.title);
        statement.setString(2, book.author);
        statement.setString(3, book.category);
        statement.setInt(4, book.price);
        statement.setString(5, book.imagePath);
        statement.setString(6, book.description);
        statement.setInt(7, book.stock);
    }

    static boolean hasActiveOrdersForBook(int id) throws SQLException {
        String sql = "SELECT COUNT(*) FROM order_items oi "
                + "JOIN orders o ON oi.order_id = o.id "
                + "WHERE oi.book_id = ? AND TRIM(LOWER(o.status)) NOT IN ('selesai', 'dibatalkan')";
        try (Connection connection = connect();
             PreparedStatement check = connection.prepareStatement(sql)) {
            check.setInt(1, id);
            try (ResultSet rows = check.executeQuery()) {
                return rows.next() && rows.getLong(1) > 0;
            }
        }
    }

    static void deleteBook(int id) throws SQLException {
        try (Connection connection = connect()) {
            connection.setAutoCommit(false);
            try {
                String activeOrderSql = "SELECT COUNT(*) FROM order_items oi "
                        + "JOIN orders o ON oi.order_id = o.id "
                        + "WHERE oi.book_id = ? AND TRIM(LOWER(o.status)) NOT IN ('selesai', 'dibatalkan')";
                try (PreparedStatement checkOrders = connection.prepareStatement(activeOrderSql)) {
                    checkOrders.setInt(1, id);
                    try (ResultSet rows = checkOrders.executeQuery()) {
                        if (rows.next() && rows.getLong(1) > 0) {
                            throw new SQLException(
                                    "Buku tidak dapat dihapus selama masih ada pesanan yang belum Selesai atau Dibatalkan.");
                        }
                    }
                }
                try (PreparedStatement delWishlist = connection.prepareStatement(
                        "DELETE FROM wishlist WHERE book_id=?")) {
                    delWishlist.setInt(1, id);
                    delWishlist.executeUpdate();
                }
                try (PreparedStatement delCart = connection.prepareStatement(
                        "DELETE FROM cart_items WHERE book_id=?")) {
                    delCart.setInt(1, id);
                    delCart.executeUpdate();
                }
                try (PreparedStatement softDelete = connection.prepareStatement(
                        "UPDATE books SET is_deleted = 1 WHERE id=? AND is_deleted = 0")) {
                    softDelete.setInt(1, id);
                    if (softDelete.executeUpdate() != 1) throw new SQLException("Buku tidak ditemukan.");
                }
                connection.commit();
            } catch (SQLException ex) {
                connection.rollback();
                throw ex;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    static final class UserAccount {
        final int id;
        final String fullName;
        final String username;
        final String email;
        final String role;
        final String status;

        UserAccount(int id, String fullName, String username, String email, String role, String status) {
            this.id = id;
            this.fullName = fullName;
            this.username = username;
            this.email = email;
            this.role = role;
            this.status = status;
        }
    }

    private static String normalizeRole(String role) {
        if (role != null && "Admin".equalsIgnoreCase(role.trim())) {
            return "Admin";
        }
        return "Pelanggan";
    }

    static List<UserAccount> getUsers() throws SQLException {
        List<UserAccount> users = new ArrayList<>();
        try (Connection connection = connect();
             Statement statement = connection.createStatement();
             ResultSet rows = statement.executeQuery(
                     "SELECT id, full_name, username, email, role, status FROM users ORDER BY id")) {
            while (rows.next()) {
                users.add(new UserAccount(rows.getInt("id"), rows.getString("full_name"),
                        rows.getString("username"), rows.getString("email"),
                        normalizeRole(rows.getString("role")), rows.getString("status")));
            }
        }
        return users;
    }

    static int createUser(String fullName, String username, String email, String password,
                          String role, String status) throws SQLException {
        String normalizedRole = normalizeRole(role);
        String sql = "INSERT INTO users (full_name, username, email, password_hash, role, status) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection connection = connect(); PreparedStatement insert = connection.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {
            insert.setString(1, fullName);
            insert.setString(2, username);
            insert.setString(3, email);
            insert.setString(4, hashPassword(password));
            insert.setString(5, normalizedRole);
            insert.setString(6, status);
            insert.executeUpdate();
            try (ResultSet keys = insert.getGeneratedKeys()) {
                if (!keys.next()) throw new SQLException("Database tidak mengembalikan ID pengguna.");
                return keys.getInt(1);
            }
        } catch (SQLException ex) {
            throw userWriteError(ex);
        }
    }

    static void updateUser(int id, String role, String status) throws SQLException {
        updateUser(id, role, status, null);
    }

    static void updateUser(int id, String role, String status, Integer actorUserId)
            throws SQLException {
        String normalizedRole = normalizeRole(role);
        if (actorUserId != null && id == actorUserId
                && (!"Admin".equalsIgnoreCase(normalizedRole) || !"Aktif".equalsIgnoreCase(status))) {
            throw new SQLException("Anda tidak dapat menonaktifkan atau menurunkan role akun yang sedang digunakan untuk login.");
        }
        try (Connection connection = connect()) {
            connection.setAutoCommit(false);
            try {
                boolean wasActiveAdmin = false;
                try (PreparedStatement checkTarget = connection.prepareStatement(
                        "SELECT role, status FROM users WHERE id=? FOR UPDATE")) {
                    checkTarget.setInt(1, id);
                    try (ResultSet rs = checkTarget.executeQuery()) {
                        if (!rs.next()) throw new SQLException("Pengguna tidak ditemukan.");
                        wasActiveAdmin = "Admin".equalsIgnoreCase(rs.getString("role"))
                                && "Aktif".equalsIgnoreCase(rs.getString("status"));
                    }
                }
                boolean remainsActiveAdmin = "Admin".equalsIgnoreCase(normalizedRole) && "Aktif".equalsIgnoreCase(status);
                if (wasActiveAdmin && !remainsActiveAdmin && countActiveAdmins(connection) <= 1) {
                    throw new SQLException("Tidak dapat menonaktifkan atau mengubah role satu-satunya akun Admin yang aktif.");
                }
                try (PreparedStatement update = connection.prepareStatement(
                        "UPDATE users SET role=?, status=? WHERE id=?")) {
                    update.setString(1, normalizedRole);
                    update.setString(2, status);
                    update.setInt(3, id);
                    if (update.executeUpdate() != 1) throw new SQLException("Pengguna tidak ditemukan.");
                }
                connection.commit();
            } catch (SQLException ex) {
                connection.rollback();
                throw userWriteError(ex);
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    static UserAccount updateProfile(int userId, String fullName, String username,
                                     String currentPassword, String newPassword) throws SQLException {
        String trimmedName = fullName == null ? "" : fullName.trim();
        String trimmedUsername = username == null ? "" : username.trim();
        if (trimmedName.isEmpty()) throw new SQLException("Nama lengkap wajib diisi.");
        if (trimmedUsername.isEmpty()) throw new SQLException("Username wajib diisi.");
        if (trimmedUsername.matches(".*\\s+.*")) throw new SQLException("Username tidak boleh mengandung spasi.");

        boolean changePassword = newPassword != null && !newPassword.isEmpty();
        if (changePassword) {
            if (currentPassword == null || currentPassword.isEmpty()) {
                throw new SQLException("Password lama wajib diisi untuk mengubah password.");
            }
            if (newPassword.length() < 8) {
                throw new SQLException("Password baru harus memiliki minimal 8 karakter.");
            }
        }

        try (Connection connection = connect()) {
            try (PreparedStatement checkDup = connection.prepareStatement(
                    "SELECT COUNT(*) FROM users WHERE LOWER(username)=LOWER(?) AND id<>?")) {
                checkDup.setString(1, trimmedUsername);
                checkDup.setInt(2, userId);
                try (ResultSet rows = checkDup.executeQuery()) {
                    if (rows.next() && rows.getLong(1) > 0) {
                        throw new SQLException("Username sudah digunakan oleh pengguna lain.");
                    }
                }
            }

            String email;
            String role;
            String status;
            String currentHash;
            try (PreparedStatement query = connection.prepareStatement(
                    "SELECT email, password_hash, role, status FROM users WHERE id=?")) {
                query.setInt(1, userId);
                try (ResultSet row = query.executeQuery()) {
                    if (!row.next()) throw new SQLException("Pengguna tidak ditemukan.");
                    email = row.getString("email");
                    currentHash = row.getString("password_hash");
                    role = normalizeRole(row.getString("role"));
                    status = row.getString("status");
                }
            }

            if (changePassword) {
                if (!verifyPassword(currentPassword, currentHash)) {
                    throw new SQLException("Password lama tidak sesuai.");
                }
                String newHash = hashPassword(newPassword);
                try (PreparedStatement update = connection.prepareStatement(
                        "UPDATE users SET full_name=?, username=?, password_hash=? WHERE id=?")) {
                    update.setString(1, trimmedName);
                    update.setString(2, trimmedUsername);
                    update.setString(3, newHash);
                    update.setInt(4, userId);
                    if (update.executeUpdate() != 1) throw new SQLException("Pengguna tidak ditemukan.");
                }
            } else {
                try (PreparedStatement update = connection.prepareStatement(
                        "UPDATE users SET full_name=?, username=? WHERE id=?")) {
                    update.setString(1, trimmedName);
                    update.setString(2, trimmedUsername);
                    update.setInt(3, userId);
                    if (update.executeUpdate() != 1) throw new SQLException("Pengguna tidak ditemukan.");
                }
            }

            return new UserAccount(userId, trimmedName, trimmedUsername, email, role, status);
        } catch (SQLException ex) {
            throw userWriteError(ex);
        }
    }

    static void deleteUser(int id) throws SQLException {
        deleteUser(id, null);
    }

    static void deleteUser(int id, Integer actorUserId) throws SQLException {
        if (actorUserId != null && id == actorUserId) {
            throw new SQLException("Akun yang sedang digunakan untuk login tidak dapat dihapus.");
        }
        try (Connection connection = connect()) {
            connection.setAutoCommit(false);
            try {
                boolean isActiveAdmin = false;
                try (PreparedStatement checkTarget = connection.prepareStatement(
                        "SELECT role, status FROM users WHERE id=? FOR UPDATE")) {
                    checkTarget.setInt(1, id);
                    try (ResultSet rs = checkTarget.executeQuery()) {
                        if (!rs.next()) throw new SQLException("Pengguna tidak ditemukan.");
                        isActiveAdmin = "Admin".equalsIgnoreCase(rs.getString("role"))
                                && "Aktif".equalsIgnoreCase(rs.getString("status"));
                    }
                }
                if (isActiveAdmin && countActiveAdmins(connection) <= 1) {
                    throw new SQLException("Tidak dapat menghapus satu-satunya akun Admin yang aktif.");
                }
                try (PreparedStatement delete = connection.prepareStatement("DELETE FROM users WHERE id=?")) {
                    delete.setInt(1, id);
                    if (delete.executeUpdate() != 1) throw new SQLException("Pengguna tidak ditemukan.");
                }
                connection.commit();
            } catch (SQLException ex) {
                connection.rollback();
                throw ex;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    private static long countActiveAdmins(Connection connection) throws SQLException {
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(
                     "SELECT COUNT(*) FROM users WHERE LOWER(role)='admin' AND LOWER(status)='aktif'")) {
            return rs.next() ? rs.getLong(1) : 0;
        }
    }

    static UserAccount registerUser(String fullName, String username, String email, String password)
            throws SQLException {
        int id = createUser(fullName, username, email, password, "Pelanggan", "Aktif");
        return new UserAccount(id, fullName, username, email, "Pelanggan", "Aktif");
    }

    static UserAccount authenticate(String login, String password) throws SQLException {
        String sql = "SELECT id, full_name, username, email, password_hash, role, status "
                + "FROM users WHERE LOWER(email)=LOWER(?) OR LOWER(username)=LOWER(?)";
        try (Connection connection = connect(); PreparedStatement query = connection.prepareStatement(sql)) {
            query.setString(1, login);
            query.setString(2, login);
            try (ResultSet row = query.executeQuery()) {
                if (!row.next() || !"Aktif".equals(row.getString("status"))
                        || !verifyPassword(password, row.getString("password_hash"))) {
                    return null;
                }
                return new UserAccount(row.getInt("id"), row.getString("full_name"),
                        row.getString("username"), row.getString("email"),
                        normalizeRole(row.getString("role")), row.getString("status"));
            }
        }
    }

    private static String hashPassword(String password) throws SQLException {
        if (password == null || password.length() < 8) {
            throw new SQLException("Password harus memiliki minimal 8 karakter.");
        }
        byte[] salt = new byte[16];
        RANDOM.nextBytes(salt);
        byte[] hash = derivePassword(password.toCharArray(), salt, PASSWORD_ITERATIONS);
        return PASSWORD_ITERATIONS + ":" + Base64.getEncoder().encodeToString(salt)
                + ":" + Base64.getEncoder().encodeToString(hash);
    }

    private static boolean verifyPassword(String password, String encoded) throws SQLException {
        if (password == null || encoded == null) return false;
        String[] parts = encoded.split(":", 3);
        if (parts.length != 3) return false;
        try {
            int iterations = Integer.parseInt(parts[0]);
            byte[] salt = Base64.getDecoder().decode(parts[1]);
            byte[] expected = Base64.getDecoder().decode(parts[2]);
            if (iterations < 1 || iterations > 1000000) return false;
            byte[] actual = derivePassword(password.toCharArray(), salt, iterations);
            return MessageDigest.isEqual(actual, expected);
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }

    private static byte[] derivePassword(char[] password, byte[] salt, int iterations) throws SQLException {
        PBEKeySpec spec = new PBEKeySpec(password, salt, iterations, 256);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (java.security.GeneralSecurityException ex) {
            throw new SQLException("Tidak dapat memproses password.", ex);
        } finally {
            spec.clearPassword();
            java.util.Arrays.fill(password, '\0');
        }
    }

    private static SQLException userWriteError(SQLException ex) {
        if ("23000".equals(ex.getSQLState())) {
            return new SQLException("Username atau email sudah terdaftar.", ex);
        }
        return ex;
    }

    static List<Order> getOrders(Integer userId) throws SQLException {
        return getOrders(userId, null);
    }

    static List<Order> getOrders(Integer userId, String customerName) throws SQLException {
        List<Order> orders = new ArrayList<>();
        String trimmedName = customerName == null ? "" : customerName.trim();
        String whereClause;
        if (userId == null) {
            whereClause = trimmedName.isEmpty() ? "" : "WHERE LOWER(customer_name)=LOWER(?) ";
        } else if (trimmedName.isEmpty()) {
            whereClause = "WHERE user_id=? ";
        } else {
            whereClause = "WHERE (user_id=? OR (user_id IS NULL AND LOWER(customer_name)=LOWER(?))) ";
        }
        String sql = "SELECT id, customer_name, phone, address, payment_method, created_at, total, status FROM orders "
                + whereClause + "ORDER BY created_at DESC, id DESC";
        try (Connection connection = connect(); PreparedStatement query = connection.prepareStatement(sql)) {
            if (userId != null) {
                query.setInt(1, userId);
                if (!trimmedName.isEmpty()) query.setString(2, trimmedName);
            } else if (!trimmedName.isEmpty()) {
                query.setString(1, trimmedName);
            }
            try (ResultSet rows = query.executeQuery()) {
                while (rows.next()) {
                    int id = rows.getInt("id");
                    List<CartItem> items = getOrderItems(connection, id);
                    Timestamp createdAt = rows.getTimestamp("created_at");
                    String date = new java.text.SimpleDateFormat(
                            "d MMMM yyyy 'pukul' HH.mm", Locale.forLanguageTag("id-ID")).format(createdAt);
                    Order order = new Order(orderNumber(id), date, items,
                            rows.getLong("total"), rows.getString("status"));
                    order.customerName = rows.getString("customer_name");
                    order.phone = rows.getString("phone");
                    order.address = rows.getString("address");
                    order.paymentMethod = rows.getString("payment_method");
                    orders.add(order);
                }
            }
        }
        return orders;
    }

    private static List<CartItem> getOrderItems(Connection connection, int orderId) throws SQLException {
        List<CartItem> items = new ArrayList<>();
        String sql = "SELECT oi.book_id, oi.title, oi.quantity, oi.unit_price, "
                + "COALESCE(b.image_path, '') AS image_path, "
                + "COALESCE(b.author, '') AS author, "
                + "COALESCE(b.category, '') AS category "
                + "FROM order_items oi LEFT JOIN books b ON oi.book_id = b.id "
                + "WHERE oi.order_id=? ORDER BY oi.id";
        try (PreparedStatement query = connection.prepareStatement(sql)) {
            query.setInt(1, orderId);
            try (ResultSet rows = query.executeQuery()) {
                while (rows.next()) {
                    int bookId = rows.getInt("book_id");
                    String imagePath = rows.getString("image_path");
                    String author = rows.getString("author");
                    String category = rows.getString("category");
                    Book book = new Book(bookId, rows.getString("title"), author, category,
                            rows.getInt("unit_price"), imagePath, "", 0);
                    items.add(new CartItem(book, rows.getInt("quantity")));
                }
            }
        }
        return items;
    }

    static Order createOrder(String customerName, String phone, String address, String paymentMethod,
                             List<CartItem> items, Integer userId) throws SQLException {
        if (items.isEmpty()) throw new SQLException("Keranjang checkout kosong.");
        try (Connection connection = connect()) {
            connection.setAutoCommit(false);
            try {
                long subtotal = 0;
                List<Integer> currentPrices = new ArrayList<>();
                for (CartItem item : items) {
                    try (PreparedStatement lock = connection.prepareStatement(
                            "SELECT price, stock FROM books WHERE id=? AND is_deleted = 0 FOR UPDATE")) {
                        lock.setInt(1, item.book.id);
                        try (ResultSet row = lock.executeQuery()) {
                            if (!row.next() || row.getInt("stock") < item.qty) {
                                throw new SQLException("Stok buku \"" + item.book.title + "\" tidak mencukupi atau buku sudah tidak tersedia.");
                            }
                            int price = row.getInt("price");
                            if (price != item.book.price) {
                                throw new SQLException("Harga buku \"" + item.book.title
                                        + "\" berubah. Muat ulang katalog sebelum checkout.");
                            }
                            currentPrices.add(price);
                            subtotal += (long) price * item.qty;
                        }
                    }
                }

                long total = subtotal + 10000;
                String sql = "INSERT INTO orders (user_id, customer_name, phone, address, payment_method, total, status) "
                        + "VALUES (?, ?, ?, ?, ?, ?, 'Pending')";
                long orderId;
                try (PreparedStatement insert = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    if (userId == null) insert.setNull(1, java.sql.Types.BIGINT);
                    else insert.setInt(1, userId);
                    insert.setString(2, customerName);
                    insert.setString(3, phone);
                    insert.setString(4, address);
                    insert.setString(5, paymentMethod);
                    insert.setLong(6, total);
                    insert.executeUpdate();
                    try (ResultSet keys = insert.getGeneratedKeys()) {
                        if (!keys.next()) throw new SQLException("Database tidak mengembalikan ID pesanan.");
                        orderId = keys.getLong(1);
                    }
                }

                for (int i = 0; i < items.size(); i++) {
                    CartItem item = items.get(i);
                    try (PreparedStatement updateStock = connection.prepareStatement(
                            "UPDATE books SET stock=stock-? WHERE id=? AND is_deleted = 0 AND stock>=?")) {
                        updateStock.setInt(1, item.qty);
                        updateStock.setInt(2, item.book.id);
                        updateStock.setInt(3, item.qty);
                        if (updateStock.executeUpdate() != 1) {
                            throw new SQLException("Stok buku \"" + item.book.title + "\" berubah. Muat ulang katalog.");
                        }
                    }
                    try (PreparedStatement insertItem = connection.prepareStatement(
                            "INSERT INTO order_items (order_id, book_id, title, quantity, unit_price) "
                                    + "VALUES (?, ?, ?, ?, ?)")) {
                        insertItem.setLong(1, orderId);
                        insertItem.setInt(2, item.book.id);
                        insertItem.setString(3, item.book.title);
                        insertItem.setInt(4, item.qty);
                        insertItem.setInt(5, currentPrices.get(i));
                        insertItem.executeUpdate();
                    }
                }
                if (userId != null) {
                    for (CartItem item : items) {
                        try (PreparedStatement delCart = connection.prepareStatement(
                                "DELETE FROM cart_items WHERE user_id=? AND book_id=?")) {
                            delCart.setInt(1, userId);
                            delCart.setInt(2, item.book.id);
                            delCart.executeUpdate();
                        }
                        try (PreparedStatement delWishlist = connection.prepareStatement(
                                "DELETE FROM wishlist WHERE user_id=? AND book_id=?")) {
                            delWishlist.setInt(1, userId);
                            delWishlist.setInt(2, item.book.id);
                            delWishlist.executeUpdate();
                        }
                    }
                }
                connection.commit();
                Order created = new Order(orderNumber((int) orderId),
                        new java.text.SimpleDateFormat("d MMMM yyyy 'pukul' HH.mm",
                                Locale.forLanguageTag("id-ID")).format(new java.util.Date()),
                        items, total, "Pending");
                created.customerName = customerName;
                created.phone = phone;
                created.address = address;
                created.paymentMethod = paymentMethod;
                return created;
            } catch (SQLException ex) {
                connection.rollback();
                throw ex;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    static String saveAdminOrder(String orderId, String customerName, String item, long amount, String status)
            throws SQLException {
        try (Connection connection = connect()) {
            connection.setAutoCommit(false);
            try {
                long id;
                if (orderId == null) {
                    String sql = "INSERT INTO orders (customer_name, address, total, status) VALUES (?, '', ?, ?)";
                    try (PreparedStatement insert = connection.prepareStatement(
                            sql, Statement.RETURN_GENERATED_KEYS)) {
                        insert.setString(1, customerName);
                        insert.setLong(2, amount);
                        insert.setString(3, status);
                        insert.executeUpdate();
                        try (ResultSet keys = insert.getGeneratedKeys()) {
                            if (!keys.next()) throw new SQLException("Database tidak mengembalikan ID pesanan.");
                            id = keys.getLong(1);
                        }
                    }
                    try (PreparedStatement itemInsert = connection.prepareStatement(
                            "INSERT INTO order_items (order_id, title, quantity, unit_price) VALUES (?, ?, 1, ?)")) {
                        itemInsert.setLong(1, id);
                        itemInsert.setString(2, item);
                        itemInsert.setLong(3, amount);
                        itemInsert.executeUpdate();
                    }
                } else {
                    id = parseId(orderId, "ORD-");
                    try (PreparedStatement update = connection.prepareStatement(
                            "UPDATE orders SET customer_name=?, total=?, status=? WHERE id=?")) {
                        update.setString(1, customerName);
                        update.setLong(2, amount);
                        update.setString(3, status);
                        update.setLong(4, id);
                        if (update.executeUpdate() != 1) throw new SQLException("Pesanan tidak ditemukan.");
                    }
                    try (PreparedStatement check = connection.prepareStatement(
                            "SELECT COUNT(*) FROM order_items WHERE order_id=?")) {
                        check.setLong(1, id);
                        try (ResultSet rs = check.executeQuery()) {
                            if (rs.next() && rs.getInt(1) == 0) {
                                try (PreparedStatement itemInsert = connection.prepareStatement(
                                        "INSERT INTO order_items (order_id, title, quantity, unit_price) VALUES (?, ?, 1, ?)")) {
                                    itemInsert.setLong(1, id);
                                    itemInsert.setString(2, item);
                                    itemInsert.setLong(3, amount);
                                    itemInsert.executeUpdate();
                                }
                            }
                        }
                    }
                }
                connection.commit();
                return orderNumber((int) id);
            } catch (SQLException ex) {
                connection.rollback();
                throw ex;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    private static void restoreOrderStock(Connection connection, int orderId) throws SQLException {
        try (PreparedStatement selectItems = connection.prepareStatement(
                "SELECT book_id, quantity FROM order_items WHERE order_id=? AND book_id IS NOT NULL")) {
            selectItems.setInt(1, orderId);
            try (ResultSet rs = selectItems.executeQuery()) {
                while (rs.next()) {
                    int bookId = rs.getInt("book_id");
                    int qty = rs.getInt("quantity");
                    try (PreparedStatement restoreStock = connection.prepareStatement(
                            "UPDATE books SET stock=stock+? WHERE id=?")) {
                        restoreStock.setInt(1, qty);
                        restoreStock.setInt(2, bookId);
                        restoreStock.executeUpdate();
                    }
                }
            }
        }
    }

    static void updateOrderStatus(String orderId, String status) throws SQLException {
        int id = parseId(orderId, "ORD-");
        try (Connection connection = connect()) {
            connection.setAutoCommit(false);
            try {
                String currentStatus;
                try (PreparedStatement check = connection.prepareStatement(
                        "SELECT status FROM orders WHERE id=? FOR UPDATE")) {
                    check.setInt(1, id);
                    try (ResultSet rs = check.executeQuery()) {
                        if (!rs.next()) throw new SQLException("Pesanan tidak ditemukan.");
                        currentStatus = rs.getString("status");
                        if ("Selesai".equalsIgnoreCase(currentStatus)
                                || "Dibatalkan".equalsIgnoreCase(currentStatus)) {
                            throw new SQLException("Pesanan yang sudah berstatus " + currentStatus
                                    + " tidak dapat diubah lagi.");
                        }
                    }
                }
                if ("Dibatalkan".equalsIgnoreCase(status)) {
                    restoreOrderStock(connection, id);
                }
                try (PreparedStatement update = connection.prepareStatement("UPDATE orders SET status=? WHERE id=?")) {
                    update.setString(1, status);
                    update.setInt(2, id);
                    if (update.executeUpdate() != 1) throw new SQLException("Pesanan tidak ditemukan.");
                }
                connection.commit();
            } catch (SQLException ex) {
                connection.rollback();
                throw ex;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    static void deleteOrder(String orderId) throws SQLException {
        try (Connection connection = connect()) {
            connection.setAutoCommit(false);
            try {
                int id = parseId(orderId, "ORD-");
                try (PreparedStatement check = connection.prepareStatement(
                        "SELECT status FROM orders WHERE id=? FOR UPDATE")) {
                    check.setInt(1, id);
                    try (ResultSet rs = check.executeQuery()) {
                        if (!rs.next()) throw new SQLException("Pesanan tidak ditemukan.");
                        String currentStatus = rs.getString("status");
                        if ("Selesai".equalsIgnoreCase(currentStatus)
                                || "Dibatalkan".equalsIgnoreCase(currentStatus)) {
                            throw new SQLException("Pesanan yang sudah berstatus " + currentStatus
                                    + " tidak dapat dihapus.");
                        }
                    }
                }
                restoreOrderStock(connection, id);
                try (PreparedStatement delete = connection.prepareStatement("DELETE FROM orders WHERE id=?")) {
                    delete.setInt(1, id);
                    if (delete.executeUpdate() != 1) throw new SQLException("Pesanan tidak ditemukan.");
                }
                connection.commit();
            } catch (SQLException ex) {
                connection.rollback();
                throw ex;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    private static int parseId(String value, String prefix) throws SQLException {
        try {
            return Integer.parseInt(value.substring(prefix.length()));
        } catch (RuntimeException ex) {
            throw new SQLException("ID data tidak valid.", ex);
        }
    }

    static String bookNumber(int id) {
        return String.format("BK-%03d", id);
    }

    static String userNumber(int id) {
        return String.format("USR-%03d", id);
    }

    static String orderNumber(int id) {
        return String.format("ORD-%03d", id);
    }

    static List<Book> getWishlist(int userId) throws SQLException {
        List<Book> list = new ArrayList<>();
        String sql = "SELECT b.id, b.title, b.author, b.category, b.price, b.image_path, b.description, b.stock "
                + "FROM wishlist w JOIN books b ON w.book_id = b.id "
                + "WHERE w.user_id = ? AND b.is_deleted = 0 ORDER BY w.id DESC";
        try (Connection connection = connect(); PreparedStatement query = connection.prepareStatement(sql)) {
            query.setInt(1, userId);
            try (ResultSet rows = query.executeQuery()) {
                while (rows.next()) {
                    list.add(new Book(rows.getInt("id"), rows.getString("title"), rows.getString("author"),
                            rows.getString("category"), rows.getInt("price"), rows.getString("image_path"),
                            rows.getString("description"), rows.getInt("stock")));
                }
            }
        }
        return list;
    }

    static void addToWishlist(int userId, int bookId) throws SQLException {
        String sql = "INSERT INTO wishlist (user_id, book_id) VALUES (?, ?) "
                + "ON DUPLICATE KEY UPDATE created_at = CURRENT_TIMESTAMP";
        try (Connection connection = connect(); PreparedStatement insert = connection.prepareStatement(sql)) {
            insert.setInt(1, userId);
            insert.setInt(2, bookId);
            insert.executeUpdate();
        }
    }

    static void removeFromWishlist(int userId, int bookId) throws SQLException {
        String sql = "DELETE FROM wishlist WHERE user_id = ? AND book_id = ?";
        try (Connection connection = connect(); PreparedStatement delete = connection.prepareStatement(sql)) {
            delete.setInt(1, userId);
            delete.setInt(2, bookId);
            delete.executeUpdate();
        }
    }

    static List<CartItem> getCart(int userId) throws SQLException {
        List<CartItem> list = new ArrayList<>();
        String sql = "SELECT c.quantity, b.id, b.title, b.author, b.category, b.price, b.image_path, b.description, b.stock "
                + "FROM cart_items c JOIN books b ON c.book_id = b.id "
                + "WHERE c.user_id = ? AND b.is_deleted = 0 ORDER BY c.id ASC";
        try (Connection connection = connect(); PreparedStatement query = connection.prepareStatement(sql)) {
            query.setInt(1, userId);
            try (ResultSet rows = query.executeQuery()) {
                while (rows.next()) {
                    Book book = new Book(rows.getInt("id"), rows.getString("title"), rows.getString("author"),
                            rows.getString("category"), rows.getInt("price"), rows.getString("image_path"),
                            rows.getString("description"), rows.getInt("stock"));
                    list.add(new CartItem(book, rows.getInt("quantity")));
                }
            }
        }
        return list;
    }

    static void saveOrUpdateCartItem(int userId, int bookId, int quantity) throws SQLException {
        String sql = "INSERT INTO cart_items (user_id, book_id, quantity) VALUES (?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE quantity = ?";
        try (Connection connection = connect(); PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setInt(2, bookId);
            stmt.setInt(3, quantity);
            stmt.setInt(4, quantity);
            stmt.executeUpdate();
        }
    }

    static void removeFromCart(int userId, int bookId) throws SQLException {
        String sql = "DELETE FROM cart_items WHERE user_id = ? AND book_id = ?";
        try (Connection connection = connect(); PreparedStatement delete = connection.prepareStatement(sql)) {
            delete.setInt(1, userId);
            delete.setInt(2, bookId);
            delete.executeUpdate();
        }
    }

    static void clearCart(int userId) throws SQLException {
        String sql = "DELETE FROM cart_items WHERE user_id = ?";
        try (Connection connection = connect(); PreparedStatement delete = connection.prepareStatement(sql)) {
            delete.setInt(1, userId);
            delete.executeUpdate();
        }
    }
}
