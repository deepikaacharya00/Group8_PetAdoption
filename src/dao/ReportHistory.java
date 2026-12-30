/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import database.MySqlConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import model.StatusChange;

/**
 *
 * @author Kevin Rai
 */
/**
 * Remembers every status change made to a report.
 */
public class ReportHistory {

    private final MySqlConnection mysql = new MySqlConnection();

    /**
     * Creates the history table on a new computer.
     */
    public void prepareTable(Connection connection) throws SQLException {
        String create = "CREATE TABLE IF NOT EXISTS report_status_history ("
                + "id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,"
                + "report_type VARCHAR(10) NOT NULL,"
                + "report_id BIGINT NOT NULL,"
                + "old_status VARCHAR(20) NOT NULL,"
                + "new_status VARCHAR(20) NOT NULL,"
                + "changed_by VARCHAR(254) NOT NULL,"
                + "changed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP"
                + ")";
        try (Statement statement = connection.createStatement()) {
            statement.execute(create);
        }
    }

    /**
     * Adds one change, using the same connection that changed the report.
     */
    public void add(Connection connection, String reportType, long reportId,
            String oldStatus, String newStatus, String changedBy) throws SQLException {
        String sql = "INSERT INTO report_status_history "
                + "(report_type, report_id, old_status, new_status, changed_by) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, reportType);
            statement.setLong(2, reportId);
            statement.setString(3, oldStatus);
            statement.setString(4, newStatus);
            statement.setString(5, changedBy);
            statement.executeUpdate();
        }
    }

    /**
     * @return the changes made to one report, oldest first
     */
    public List<StatusChange> find(String reportType, long reportId) throws SQLException {
        String sql = "SELECT old_status, new_status, changed_by, changed_at FROM report_status_history "
                + "WHERE report_type = ? AND report_id = ? ORDER BY id";
        List<StatusChange> changes = new ArrayList<>();
        try (Connection connection = mysql.openConnection()) {
            if (connection == null) {
                throw new SQLException("Could not connect to the pawconnect database.");
            }
            connection.setCatalog("pawconnect");
            prepareTable(connection);
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, reportType);
                statement.setLong(2, reportId);
                try (ResultSet result = statement.executeQuery()) {
                    while (result.next()) {
                        changes.add(new StatusChange(
                                result.getString("old_status"),
                                result.getString("new_status"),
                                result.getString("changed_by"),
                                result.getTimestamp("changed_at").toLocalDateTime()));
                    }
                }
            }
        }
        return changes;
    }
}
