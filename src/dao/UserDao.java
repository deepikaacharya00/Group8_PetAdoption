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

public class UserDao {
    private final MySqlConnection mysql = new MySqlConnection();

    public boolean checkUser(UserData user) throws SQLException {
        String sql = "SELECT 1 FROM users WHERE username = ? OR email = ? LIMIT 1";
        try (Connection conn = openDatabase()) {
            try (PreparedStatement statement = conn.prepareStatement(sql)) {
                statement.setString(1, user.getUsername());
                statement.setString(2, user.getEmail());
                try (ResultSet result = statement.executeQuery()) {
                    return result.next();
                }
            }
        }
    }

    public boolean signup(UserData user) throws SQLException {
        String sql = "INSERT INTO users (username, fullname, email, password_hash) VALUES (?, ?, ?, ?)";
        try (Connection conn = openDatabase()) {
            try (PreparedStatement statement = conn.prepareStatement(sql)) {
                statement.setString(1, user.getUsername());
                statement.setString(2, user.getFullname());
                statement.setString(3, user.getEmail());
                statement.setString(4, hashPassword(user.getPassword()));
                return statement.executeUpdate() == 1;
            }
        }
    }

    public boolean login(String email, char[] password) throws SQLException {
        String sql = "SELECT password_hash FROM users WHERE email = ? LIMIT 1";
        try (Connection conn = openDatabase();
             PreparedStatement statement = conn.prepareStatement(sql)) {
            statement.setString(1, email);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() && verifyPassword(password, result.getString("password_hash"));
            }
        }
    }

    private Connection openDatabase() throws SQLException {
        Connection conn = mysql.openConnection();
        if (conn == null) {
            throw new SQLException("Could not connect to MySQL. Start the local MySQL server and enter the correct database password.");
        }
        conn.setCatalog("pawconnect");
        return conn;
    }

    private String hashPassword(String password) throws SQLException {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, 120_000, 256);
        try {
            byte[] hash = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec).getEncoded();
            Base64.Encoder encoder = Base64.getEncoder();
            return "pbkdf2_sha256$120000$" + encoder.encodeToString(salt)
                    + "$" + encoder.encodeToString(hash);
        } catch (GeneralSecurityException ex) {
            throw new SQLException("Could not secure password.", ex);
        } finally {
            spec.clearPassword();
        }
    }

    private boolean verifyPassword(char[] password, String encodedPassword) throws SQLException {
        if (encodedPassword == null) {
            return false;
        }
        String[] parts = encodedPassword.split("\\$", -1);
        if (parts.length != 4 || !"pbkdf2_sha256".equals(parts[0])) {
            return false;
        }

        try {
            int iterations = Integer.parseInt(parts[1]);
            if (iterations < 1 || iterations > 1_000_000) {
                return false;
            }
            Base64.Decoder decoder = Base64.getDecoder();
            byte[] salt = decoder.decode(parts[2]);
            byte[] expectedHash = decoder.decode(parts[3]);
            PBEKeySpec spec = new PBEKeySpec(password, salt, iterations, expectedHash.length * 8);
            try {
                byte[] actualHash = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                        .generateSecret(spec).getEncoded();
                return MessageDigest.isEqual(expectedHash, actualHash);
            } finally {
                spec.clearPassword();
            }
        } catch (IllegalArgumentException ex) {
            return false;
        } catch (GeneralSecurityException ex) {
            throw new SQLException("Could not verify password.", ex);
        }
    }
}