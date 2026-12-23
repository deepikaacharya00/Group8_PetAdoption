package database;

import java.awt.GraphicsEnvironment;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Arrays;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;

public class MySqlConnection implements DatabaseConnection {

    private static volatile String sessionPassword;

    @Override
    public Connection openConnection() {
        String password = System.getenv("PAWCONNECT_DB_PASSWORD");
        if (password == null || password.isBlank()) {
            password = sessionPassword;
        }
        if (password == null || password.isBlank()) {
            password = requestPassword();
            if (password == null || password.isBlank()) {
                return null;
            }
            sessionPassword = password;
        }

        try {
            Connection connection = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/pawconnect", "root", password);
            return connection;
        } catch (Exception ex) {
            sessionPassword = null;
            System.err.println("MySQL connection failed. Check the MySQL service, pawconnect database, and local DB password.");
            return null;
        }
    }

    private String requestPassword() {
        if (GraphicsEnvironment.isHeadless()) {
            return null;
        }

        JPasswordField passwordField = new JPasswordField(20);
        Object[] prompt = {
            "Enter the local MySQL root password. It stays in memory for this session only.",
            passwordField
        };
        int result = JOptionPane.showConfirmDialog(
                null,
                prompt,
                "PawConnect database password",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );
        if (result != JOptionPane.OK_OPTION) {
            return null;
        }

        char[] password = passwordField.getPassword();
        try {
            return new String(password);
        } finally {
            Arrays.fill(password, '\0');
        }
    }

    @Override
    public void closeConnection(Connection connection) {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (Exception ex) {
            System.err.println("Could not close MySQL connection.");
        }
    }
}
