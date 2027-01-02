package dao;

import database.MySqlConnection;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import model.ReportSummary;
import model.FoundPet;

public class FoundPetReport {

    private final MySqlConnection mysql = new MySqlConnection();
    private final ReportHistory history = new ReportHistory();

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
     * @return every found-pet report, newest first
     */
    public List<ReportSummary> findAll() throws SQLException {
        String sql = "SELECT id, COALESCE(NULLIF(breed, ''), species) AS pet_detail, finder_name, status, created_at "
                + "FROM found_pet_reports ORDER BY id DESC";
        List<ReportSummary> reports = new ArrayList<>();
        try (Connection connection = mysql.openConnection()) {
            if (connection == null) {
                throw new SQLException("Could not connect to the pawconnect database.");
            }
            connection.setCatalog("pawconnect");
            prepareTable(connection);
            try (PreparedStatement statement = connection.prepareStatement(sql); ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    reports.add(new ReportSummary(
                            result.getLong("id"),
                            result.getString("pet_detail"),
                            "Found",
                            result.getString("finder_name"),
                            result.getString("status"),
                            result.getTimestamp("created_at").toLocalDateTime().toLocalDate()));
                }
            }
        }
        return reports;
    }

    /**
     * @return the approved reports, without the finder's contact details
     */
    public List<FoundPet> findApproved() throws SQLException {
        String sql = "SELECT COALESCE(NULLIF(breed, ''), species) AS pet, color, found_location, found_date, description "
                + "FROM found_pet_reports WHERE status = 'APPROVED' ORDER BY found_date DESC, id DESC";
        List<FoundPet> pets = new ArrayList<>();
        try (Connection connection = mysql.openConnection()) {
            if (connection == null) {
                throw new SQLException("Could not connect to the pawconnect database.");
            }
            connection.setCatalog("pawconnect");
            prepareTable(connection);
            try (PreparedStatement statement = connection.prepareStatement(sql); ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    pets.add(new FoundPet(
                            "Found",
                            result.getString("pet"),
                            result.getString("color"),
                            result.getString("found_location"),
                            result.getDate("found_date").toLocalDate(),
                            result.getString("description")));
                }
            }
        }
        return pets;
    }

    /**
     * @return how many found-pet reports have this status
     */
    public int countByStatus(String status) throws SQLException {
        String sql = "SELECT COUNT(*) FROM found_pet_reports WHERE status = ?";
        try (Connection connection = mysql.openConnection()) {
            if (connection == null) {
                throw new SQLException("Could not connect to the pawconnect database.");
            }
            connection.setCatalog("pawconnect");
            prepareTable(connection);
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, status);
                try (ResultSet result = statement.executeQuery()) {
                    result.next();
                    return result.getInt(1);
                }
            }
        }
    }

    /**
     * @return true when the status was changed. Only an admin can change it.
     */
    public boolean changeStatus(long reportId, String newStatus, String adminEmail) throws SQLException {
        String find = "SELECT status FROM found_pet_reports WHERE id = ? FOR UPDATE";
        String update = "UPDATE found_pet_reports AS report "
                + "JOIN users AS boss ON boss.email = ? AND boss.role = 'ADMIN' "
                + "SET report.status = ? "
                + "WHERE report.id = ? AND report.status <> ?";
        try (Connection connection = mysql.openConnection()) {
            if (connection == null) {
                throw new SQLException("Could not connect to the pawconnect database.");
            }
            connection.setCatalog("pawconnect");
            history.prepareTable(connection);
            connection.setAutoCommit(false);
            try {
                String oldStatus = null;
                try (PreparedStatement statement = connection.prepareStatement(find)) {
                    statement.setLong(1, reportId);
                    try (ResultSet result = statement.executeQuery()) {
                        if (result.next()) {
                            oldStatus = result.getString("status");
                        }
                    }
                }
                boolean changed;
                try (PreparedStatement statement = connection.prepareStatement(update)) {
                    statement.setString(1, adminEmail);
                    statement.setString(2, newStatus);
                    statement.setLong(3, reportId);
                    statement.setString(4, newStatus);
                    changed = statement.executeUpdate() == 1;
                }
                if (changed) {
                    history.add(connection, "Found", reportId, oldStatus, newStatus, adminEmail);
                }
                connection.commit();
                return changed;
            } catch (SQLException ex) {
                connection.rollback();
                throw ex;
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
