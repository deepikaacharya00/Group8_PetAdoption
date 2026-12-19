package dao;

import database.MySqlConnection;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class FoundPetReport {

    private final MySqlConnection mysql = new MySqlConnection();

    public boolean save(model.FoundPetReport report) throws SQLException {
        String createTable = "CREATE TABLE IF NOT EXISTS found_pet_reports ("
                + "id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,"
                + "species VARCHAR(40) NOT NULL,"
                + "breed VARCHAR(100),"
                + "color VARCHAR(255),"
                + "found_location VARCHAR(255) NOT NULL,"
                + "found_date DATE NOT NULL,"
                + "finder_name VARCHAR(120) NOT NULL,"
                + "finder_phone VARCHAR(40) NOT NULL,"
                + "finder_email VARCHAR(254),"
                + "description TEXT NOT NULL,"
                + "status VARCHAR(20) NOT NULL DEFAULT 'OPEN',"
                + "created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP"
                + ")";
        String insert = "INSERT INTO found_pet_reports (species, breed, color, "
                + "found_location, found_date, finder_name, finder_phone, finder_email, description) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection = mysql.openConnection()) {
            if (connection == null) {
                throw new SQLException("Could not connect to the pawconnect database.");
            }
            connection.setCatalog("pawconnect");
            try (PreparedStatement create = connection.prepareStatement(createTable)) {
                create.execute();
            }
            try (PreparedStatement statement = connection.prepareStatement(insert)) {
                statement.setString(1, report.getSpecies());
                statement.setString(2, report.getBreed());
                statement.setString(3, report.getColor());
                statement.setString(4, report.getFoundLocation());
                statement.setDate(5, Date.valueOf(report.getFoundDate()));
                statement.setString(6, report.getFinderName());
                statement.setString(7, report.getFinderPhone());
                statement.setString(8, report.getFinderEmail());
                statement.setString(9, report.getDescription());
                return statement.executeUpdate() == 1;
            }
        }
    }
}
