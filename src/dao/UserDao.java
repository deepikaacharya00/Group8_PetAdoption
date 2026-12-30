package dao;

import database.MySqlConnection;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import model.UserData;
import model.UserRole;
import java.util.ArrayList;
import java.util.List;
import model.UserAccount;

/**
 * Database operations for PawConnect accounts.
 */
public class UserDao {

    private static final int PASSWORD_ITERATIONS = 120_000;
    private static volatile boolean usersTableReady;
    private final MySqlConnection mysql = new MySqlConnection();

    public boolean checkUser(UserData user) throws SQLException {
        String sql = "SELECT 1 FROM users WHERE username = ? OR email = ? LIMIT 1";
        try (Connection connection = openDatabase(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, user.getUsername());
            statement.setString(2, user.getEmail());
            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    public boolean signup(UserData user) throws SQLException {
        String sql = "INSERT INTO users (username, fullname, email, password_hash, role) VALUES (?, ?, ?, ?, ?)";
        try (Connection connection = openDatabase(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, user.getUsername());
            statement.setString(2, user.getFullName());
            statement.setString(3, user.getEmail());
            statement.setString(4, hashPassword(user.getPassword().toCharArray()));
            statement.setString(5, UserRole.ADOPTER.name());
            return statement.executeUpdate() == 1;
        }
    }

    public List<UserAccount> findAccounts() throws SQLException {
        String sql = "SELECT fullname, email, role FROM users ORDER BY fullname";
        List<UserAccount> accounts = new ArrayList<>();
        try (Connection connection = openDatabase(); PreparedStatement statement = connection.prepareStatement(sql); ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                accounts.add(new UserAccount(
                        result.getString("fullname"),
                        result.getString("email"),
                        UserRole.fromDatabase(result.getString("role"))));
            }
        }
        return accounts;
    }

    /**
     * @return how many accounts have this role
     */
    public int countByRole(UserRole role) throws SQLException {
        String sql = "SELECT COUNT(*) FROM users WHERE role = ?";
        try (Connection connection = openDatabase(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, role.name());
            try (ResultSet result = statement.executeQuery()) {
                result.next();
                return result.getInt(1);
            }
        }
    }

    /**
     * @return true when the role was changed. Admins cannot change their own
     * role.
     */
    public boolean changeRole(String adminEmail, String userEmail, UserRole newRole) throws SQLException {
        String sql = "UPDATE users AS target "
                + "JOIN users AS boss ON boss.email = ? AND boss.role = 'ADMIN' "
                + "SET target.role = ? "
                + "WHERE target.email = ? AND target.email <> boss.email";
        try (Connection connection = openDatabase(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, adminEmail);
            statement.setString(2, newRole.name());
            statement.setString(3, userEmail);
            return statement.executeUpdate() == 1;
        }
    }

    /**
     * @return the account's role, or null when the email or password is wrong.
     */
    public UserRole login(String email, char[] password) throws SQLException {
        String sql = "SELECT password_hash, role FROM users WHERE email = ? LIMIT 1";
        try (Connection connection = openDatabase(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next() || !verifyPassword(password, result.getString("password_hash"))) {
                    return null;
                }
                return UserRole.fromDatabase(result.getString("role"));
            }
        }
    }

    public boolean changePassword(String email, char[] currentPassword,
            char[] newPassword) throws SQLException {
        String select = "SELECT password_hash FROM users WHERE email = ? LIMIT 1";
        try (Connection connection = openDatabase(); PreparedStatement lookup = connection.prepareStatement(select)) {
            lookup.setString(1, email);
            String oldHash;
            try (ResultSet result = lookup.executeQuery()) {
                if (!result.next()) {
                    return false;
                }
                oldHash = result.getString("password_hash");
            }
            if (!verifyPassword(currentPassword, oldHash)) {
                return false;
            }
            String update = "UPDATE users SET password_hash = ? WHERE email = ?";
            try (PreparedStatement statement = connection.prepareStatement(update)) {
                statement.setString(1, hashPassword(newPassword));
                statement.setString(2, email);
                return statement.executeUpdate() == 1;
            }
        }
    }

    private Connection openDatabase() throws SQLException {
        Connection connection = mysql.openConnection();
        if (connection == null) {
            throw new SQLException("Could not connect to MySQL. Start MySQL and check the PawConnect database credentials.");
        }
        try {
            connection.setCatalog("pawconnect");
            prepareUsersTable(connection);
            return connection;
        } catch (SQLException ex) {
            mysql.closeConnection(connection);
            throw ex;
        }
    }

    /**
     * Creates the users table on a new computer, and adds the role column to an
     * older one.
     */
    private void prepareUsersTable(Connection connection) throws SQLException {
        if (usersTableReady) {
            return;
        }
        String create = "CREATE TABLE IF NOT EXISTS users ("
                + "id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,"
                + "username VARCHAR(254) NOT NULL UNIQUE,"
                + "fullname VARCHAR(120) NOT NULL,"
                + "email VARCHAR(254) NOT NULL UNIQUE,"
                + "password_hash VARCHAR(255) NOT NULL,"
                + "role VARCHAR(20) NOT NULL DEFAULT 'ADOPTER',"
                + "created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP"
                + ")";
        String findRole = "SELECT 1 FROM information_schema.columns WHERE table_schema = DATABASE() "
                + "AND table_name = 'users' AND column_name = 'role'";
        try (Statement statement = connection.createStatement()) {
            statement.execute(create);
            boolean hasRole;
            try (ResultSet result = statement.executeQuery(findRole)) {
                hasRole = result.next();
            }
            if (!hasRole) {
                statement.execute("ALTER TABLE users ADD COLUMN role VARCHAR(20) NOT NULL DEFAULT 'ADOPTER'");
            }
        }
        usersTableReady = true;
    }

    private String hashPassword(char[] password) throws SQLException {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        PBEKeySpec spec = new PBEKeySpec(password, salt, PASSWORD_ITERATIONS, 256);
        try {
            byte[] hash = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec).getEncoded();
            Base64.Encoder encoder = Base64.getEncoder();
            return "pbkdf2_sha256$" + PASSWORD_ITERATIONS + "$"
                    + encoder.encodeToString(salt) + "$" + encoder.encodeToString(hash);
        } catch (GeneralSecurityException ex) {
            throw new SQLException("Could not secure the password.", ex);
        } finally {
            spec.clearPassword();
        }
    }

    private boolean verifyPassword(char[] password, String encoded) throws SQLException {
        if (encoded == null) {
            return false;
        }
        String[] parts = encoded.split("\\$", -1);
        if (parts.length != 4 || !"pbkdf2_sha256".equals(parts[0])) {
            return false;
        }
        try {
            int iterations = Integer.parseInt(parts[1]);
            if (iterations < 1 || iterations > 1_000_000) {
                return false;
            }
            byte[] salt = Base64.getDecoder().decode(parts[2]);
            byte[] expected = Base64.getDecoder().decode(parts[3]);
            PBEKeySpec spec = new PBEKeySpec(password, salt, iterations, expected.length * 8);
            try {
                byte[] actual = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                        .generateSecret(spec).getEncoded();
                return MessageDigest.isEqual(expected, actual);
            } finally {
                spec.clearPassword();
            }
        } catch (IllegalArgumentException ex) {
            return false;
        } catch (GeneralSecurityException ex) {
            throw new SQLException("Could not verify the password.", ex);
        }
    }
}
