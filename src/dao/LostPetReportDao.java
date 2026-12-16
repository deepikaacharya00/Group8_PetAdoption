package dao;

import database.MySqlConnection;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import model.LostPetReportData;

public class LostPetReportDao {

    private final MySqlConnection mysql = new MySqlConnection();

    public boolean save(LostPetReportData report) throws SQLException {
        String createTable = "CREATE TABLE IF NOT EXISTS lost_pet_reports ("
                + "id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,"
                + "pet_name VARCHAR(120) NOT NULL,"
                + "species VARCHAR(40) NOT NULL,"
                + "breed VARCHAR(100),"
                + "color VARCHAR(255),"
                + "last_seen_location VARCHAR(255) NOT NULL,"
                + "last_seen_date DATE NOT NULL,"
                + "reporter_name VARCHAR(120) NOT NULL,"
                + "reporter_phone VARCHAR(40) NOT NULL,"
                + "reporter_email VARCHAR(254),"
                + "description TEXT NOT NULL,"
                + "status VARCHAR(20) NOT NULL DEFAULT 'OPEN',"
                + "created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP"
                + ")";
        String insert = "INSERT INTO lost_pet_reports (pet_name, species, breed, "
                + "color, last_seen_location, last_seen_date, reporter_name, "
                + "reporter_phone, reporter_email, description) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection = mysql.openConnection()) {
            if (connection == null) {
                throw new SQLException("Could not connect to the pawconnect database.");
            }
            connection.setCatalog("pawconnect");
            try (PreparedStatement create = connection.prepareStatement(createTable)) {
                create.execute();
            }
            try (PreparedStatement statement = connection.prepareStatement(insert)) {
                statement.setString(1, report.getPetName());
                statement.setString(2, report.getSpecies());
                statement.setString(3, report.getBreed());
                statement.setString(4, report.getColor());
                statement.setString(5, report.getLastSeenLocation());
                statement.setDate(6, Date.valueOf(report.getLastSeenDate()));
                statement.setString(7, report.getReporterName());
                statement.setString(8, report.getReporterPhone());
                statement.setString(9, report.getReporterEmail());
                statement.setString(10, report.getDescription());
                return statement.executeUpdate() == 1;
            }
        }
    }
}
