package dao;

import model.FoundPet;
import database.MySqlConnection;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import model.LostPetReportData;
import model.ReportSummary;

public class LostPetReportDao {

    private final MySqlConnection mysql = new MySqlConnection();
    private final ReportHistory history = new ReportHistory();

    /**
     * @param submittedBy the email of the account that sent the report
     */
    public boolean save(LostPetReportData report, String submittedBy) throws SQLException {
        String insert = "INSERT INTO lost_pet_reports (pet_name, species, breed, "
                + "color, last_seen_location, last_seen_date, reporter_name, "
                + "reporter_phone, reporter_email, description, submitted_by, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'PENDING')";
        try (Connection connection = openDatabase(); PreparedStatement statement = connection.prepareStatement(insert)) {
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
            statement.setString(11, submittedBy);
            return statement.executeUpdate() == 1;
        }
    }

    /**
     * @return every lost-pet report, newest first
     */
    public List<ReportSummary> findAll() throws SQLException {
        String sql = "SELECT id, pet_name, reporter_name, status, created_at "
                + "FROM lost_pet_reports ORDER BY id DESC";
        List<ReportSummary> reports = new ArrayList<>();
        try (Connection connection = openDatabase(); PreparedStatement statement = connection.prepareStatement(sql); ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                reports.add(new ReportSummary(
                        result.getLong("id"),
                        result.getString("pet_name"),
                        "Lost",
                        result.getString("reporter_name"),
                        result.getString("status"),
                        result.getTimestamp("created_at").toLocalDateTime().toLocalDate()));
            }
        }
        return reports;
    }

    /**
     * @return the approved reports, without the owner's contact details
     */
    public List<FoundPet> findApproved() throws SQLException {
        String sql = "SELECT pet_name, color, last_seen_location, last_seen_date, description "
                + "FROM lost_pet_reports WHERE status = 'APPROVED'";
        List<FoundPet> pets = new ArrayList<>();
        try (Connection connection = openDatabase(); PreparedStatement statement = connection.prepareStatement(sql); ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                pets.add(new FoundPet(
                        "Lost",
                        result.getString("pet_name"),
                        result.getString("color"),
                        result.getString("last_seen_location"),
                        result.getDate("last_seen_date").toLocalDate(),
                        result.getString("description")));
            }
        }
        return pets;
    }

    /**
     * @return how many lost-pet reports have this status
     */
    public int countByStatus(String status) throws SQLException {
        String sql = "SELECT COUNT(*) FROM lost_pet_reports WHERE status = ?";
        try (Connection connection = openDatabase(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, status);
            try (ResultSet result = statement.executeQuery()) {
                result.next();
                return result.getInt(1);
            }
        }
    }

    /**
     * @return true when the status was changed. Only an admin can change it.
     */
    public boolean changeStatus(long reportId, String newStatus, String adminEmail) throws SQLException {
        String find = "SELECT status FROM lost_pet_reports WHERE id = ? FOR UPDATE";
        String update = "UPDATE lost_pet_reports AS report "
                + "JOIN users AS boss ON boss.email = ? AND boss.role = 'ADMIN' "
                + "SET report.status = ? "
                + "WHERE report.id = ? AND report.status <> ?";
        try (Connection connection = openDatabase()) {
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
                    history.add(connection, "Lost", reportId, oldStatus, newStatus, adminEmail);
                }
                connection.commit();
                return changed;
            } catch (SQLException ex) {
                connection.rollback();
                throw ex;
            }
        }
    }

    private Connection openDatabase() throws SQLException {
        Connection connection = mysql.openConnection();
        if (connection == null) {
            throw new SQLException("Could not connect to the pawconnect database.");
        }
        try {
            connection.setCatalog("pawconnect");
            prepareTable(connection);
            return connection;
        } catch (SQLException ex) {
            connection.close();
            throw ex;
        }
    }

    /**
     * Creates the table on a new computer, and updates an older one.
     */
    private void prepareTable(Connection connection) throws SQLException {
        String create = "CREATE TABLE IF NOT EXISTS lost_pet_reports ("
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
                + "submitted_by VARCHAR(254),"
                + "status VARCHAR(20) NOT NULL DEFAULT 'PENDING',"
                + "created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP"
                + ")";
        String findColumn = "SELECT 1 FROM information_schema.columns WHERE table_schema = DATABASE() "
                + "AND table_name = 'lost_pet_reports' AND column_name = 'submitted_by'";
        try (Statement statement = connection.createStatement()) {
            statement.execute(create);
            boolean hasColumn;
            try (ResultSet result = statement.executeQuery(findColumn)) {
                hasColumn = result.next();
            }
            if (!hasColumn) {
                statement.execute("ALTER TABLE lost_pet_reports ADD COLUMN submitted_by VARCHAR(254)");
                statement.execute("UPDATE lost_pet_reports SET status = 'PENDING' WHERE status = 'OPEN'");
            }
        }
    }
}
