package dao;
import java.sql.Connection;
import database.MySqlConnection;
import model.UserData;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class UserDao {
    MySqlConnection mysql = new MySqlConnection();

    public boolean checkUser(UserData user) throws SQLException {
        String sql = "SELECT 1 FROM users WHERE username = ? OR email = ? LIMIT 1";
        try (Connection conn = mysql.openConnection()) {
            if (conn == null) throw new SQLException("Could not connect to MySQL.");
            conn.setCatalog("pawconnect");
            try (PreparedStatement pstm = conn.prepareStatement(sql)) {
                pstm.setString(1, user.getUsername());
                pstm.setString(2, user.getEmail());
                try (ResultSet result = pstm.executeQuery()) {
                    return result.next();
                }
            }
        }
    }

    public boolean signup(UserData user) throws SQLException {
        String sql = "INSERT INTO users (username, fullname, email, password_hash) VALUES (?, ?, ?, ?)";
        try (Connection conn = mysql.openConnection()) {
            if (conn == null) throw new SQLException("Could not connect to MySQL.");
            conn.setCatalog("pawconnect");
            try (PreparedStatement pstm = conn.prepareStatement(sql)) {
                pstm.setString(1, user.getUsername());
                pstm.setString(2, user.getFullname());
                pstm.setString(3, user.getEmail());
                pstm.setString(4, hashPassword(user.getPassword()));
                return pstm.executeUpdate() == 1;
            }
        }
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
        } catch (GeneralSecurityException e) {
            throw new SQLException("Could not secure password.", e);
        } finally {
            spec.clearPassword();
        }
    }
}
    
    
