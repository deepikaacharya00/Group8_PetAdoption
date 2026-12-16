package dao;

import database.MySqlConnection;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import model.UserData;

/** Database operations for PawConnect accounts. */
public class UserDao {
    private static final int PASSWORD_ITERATIONS = 120_000;
    private final MySqlConnection mysql = new MySqlConnection();

    public boolean checkUser(UserData user) throws SQLException {
        String sql = "SELECT 1 FROM users WHERE username = ? OR email = ? LIMIT 1";
        try (Connection connection = openDatabase();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, user.getUsername());
            statement.setString(2, user.getEmail());
            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    public boolean signup(UserData user) throws SQLException {
        String sql = "INSERT INTO users (username, fullname, email, password_hash) VALUES (?, ?, ?, ?)";
        try (Connection connection = openDatabase();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, user.getUsername());
            statement.setString(2, user.getFullName());
            statement.setString(3, user.getEmail());
            statement.setString(4, hashPassword(user.getPassword().toCharArray()));
            return statement.executeUpdate() == 1;
        }
    }

    public boolean login(String email, char[] password) throws SQLException {
        String sql = "SELECT password_hash FROM users WHERE email = ? LIMIT 1";
        try (Connection connection = openDatabase();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() && verifyPassword(password, result.getString("password_hash"));
            }
        }
    }

    public boolean changePassword(String email, char[] currentPassword,
            char[] newPassword) throws SQLException {
        String select = "SELECT password_hash FROM users WHERE email = ? LIMIT 1";
        try (Connection connection = openDatabase();
             PreparedStatement lookup = connection.prepareStatement(select)) {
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
        connection.setCatalog("pawconnect");
        return connection;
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