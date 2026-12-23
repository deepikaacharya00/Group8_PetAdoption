package database;

import java.sql.Connection;

public interface DatabaseConnection {

    Connection openConnection();

    void closeConnection(Connection conn);
}
