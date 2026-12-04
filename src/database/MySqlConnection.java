package database;
import java.sql.Connection;
import java.sql.DriverManager;

public class MySqlConnection implements DatabaseConnection {
    public Connection openConnection() {
        try {
            String password = System.getenv("PAWCONNECT_DB_PASSWORD");
            if (password == null || password.isBlank()) {
                throw new IllegalStateException("Set PAWCONNECT_DB_PASSWORD before connecting.");
            }
            String username = "root";
            String database = "pawconnect";
            Connection connection = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/" + database, username, password);
            System.out.println("Connection Successful");
            return connection;
        } catch (Exception e) {
            System.out.println(e);
        }
        return null;
    }

    public void closeConnection(Connection conn) {
        try {
            if (conn != null && !conn.isClosed()) {
                conn.close();
            }
        } catch (Exception e) {
            System.out.print(e);
        }
    }
}
