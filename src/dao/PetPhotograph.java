package dao;

import database.MySqlConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** Stores pet favourites and shelter contact requests for the signed-in user. */
public class PetPhotograph {
    private final MySqlConnection mysql = new MySqlConnection();

    public boolean saveFavourite(String email, String petName) throws SQLException {
        String create = "CREATE TABLE IF NOT EXISTS pet_favourites ("
                + "id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,"
                + "user_email VARCHAR(254) NOT NULL, pet_name VARCHAR(120) NOT NULL,"
                + "created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,"
                + "UNIQUE KEY uq_pet_favourite (user_email, pet_name))";
        String insert = "INSERT IGNORE INTO pet_favourites (user_email, pet_name) VALUES (?, ?)";
        try (Connection connection = openDatabase()) {
            createTable(connection, create);
            try (PreparedStatement statement = connection.prepareStatement(insert)) {
                statement.setString(1, email);
                statement.setString(2, petName);
                return statement.executeUpdate() == 1;
            }
        }
    }

    public boolean requestShelterContact(String email, String petName) throws SQLException {
        String create = "CREATE TABLE IF NOT EXISTS shelter_contact_requests ("
                + "id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,"
                + "user_email VARCHAR(254) NOT NULL, pet_name VARCHAR(120) NOT NULL,"
                + "created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,"
                + "UNIQUE KEY uq_shelter_request (user_email, pet_name))";
        String insert = "INSERT IGNORE INTO shelter_contact_requests (user_email, pet_name) VALUES (?, ?)";
        try (Connection connection = openDatabase()) {
            createTable(connection, create);
            try (PreparedStatement statement = connection.prepareStatement(insert)) {
                statement.setString(1, email);
                statement.setString(2, petName);
                return statement.executeUpdate() == 1;
            }
        }
    }

    private Connection openDatabase() throws SQLException {
        Connection connection = mysql.openConnection();
        if (connection == null) {
            throw new SQLException("Could not connect to the PawConnect database.");
        }
        connection.setCatalog("pawconnect");
        return connection;
    }

    private void createTable(Connection connection, String sql) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.executeUpdate();
        }
    }
}
