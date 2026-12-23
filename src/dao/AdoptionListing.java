/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import database.MySqlConnection;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import model.UserData;

/**
 *
 * @author dell
 */
public class AdoptionListing{

    MySqlConnection mysql = new MySqlConnection();

    public boolean checkUser(UserData user) throws SQLException {
        String sql = "SELECT 1 FROM users WHERE password = ? OR email = ? LIMIT 1";
        try (Connection conn = mysql.openConnection()) {
            if (conn == null) {
                throw new SQLException("Could not connect to MySQL.");
            }
            conn.setCatalog("pawconnect");
            try (java.sql.PreparedStatement pstm = conn.prepareStatement(sql)) {
                pstm.setString(1, user.getPassword());
                pstm.setString(2, user.getEmail());
                try (ResultSet result = pstm.executeQuery()) {
                    return result.next();
                }
            }
        }
    }

    public boolean signup(UserData user) throws SQLException {
        String sql = "INSERT INTO users (email, password_hash) VALUES (?, ?, ?, ?)";
        try (Connection conn = mysql.openConnection()) {
            if (conn == null) {
                throw new SQLException("Could not connect to MySQL.");
            }
            conn.setCatalog("pawconnect");
            try (java.sql.PreparedStatement pstm = conn.prepareStatement(sql)) {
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
