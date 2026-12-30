package dao;

import database.MySqlConnection;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class FoundPetReport {

    private final MySqlConnection mysql = new MySqlConnection();

    /**
     * @param submittedBy the email of the account that sent the report
     */
    public boolean save(model.FoundPetReport report, String submittedBy) throws SQLException {
        String insert = "INSERT INTO found_pet_reports (species, breed, color, "
                + "found_location, found_date, finder_name, finder_phone, finder_email, description, "
                + "submitted_by, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'PENDING')";

        try (Connection connection = mysql.openConnection()) {
            if (connection == null) {
                throw new SQLException("Could not connect to the pawconnect database.");
            }
            connection.setCatalog("pawconnect");
            prepareTable(connection);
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
                statement.setString(10, submittedBy);
                return statement.executeUpdate() == 1;
            }
        }
    }

    /**
     * Creates the table on a new computer, and adds submitted_by to an older
     * one.
     */
    private void prepareTable(Connection connection) throws SQLException {
        String create = "CREATE TABLE IF NOT EXISTS found_pet_reports ("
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
                + "submitted_by VARCHAR(254),"
                + "status VARCHAR(20) NOT NULL DEFAULT 'PENDING',"
                + "created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP"
                + ")";
        String findColumn = "SELECT 1 FROM information_schema.columns WHERE table_schema = DATABASE() "
                + "AND table_name = 'found_pet_reports' AND column_name = 'submitted_by'";
        try (Statement statement = connection.createStatement()) {
            statement.execute(create);
            boolean hasColumn;
            try (ResultSet result = statement.executeQuery(findColumn)) {
                hasColumn = result.next();
            }
            if (!hasColumn) {
                statement.execute("ALTER TABLE found_pet_reports ADD COLUMN submitted_by VARCHAR(254)");
            }
        }
    }
}
