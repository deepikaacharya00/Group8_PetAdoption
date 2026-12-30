package controller;

import dao.UserDao;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import model.UserRole;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import model.ReportSummary;
import view.AdminSummaryDashboard.OverviewRow;

/**
 * Opens the admin dashboard. Only {@link Login} should open it, for an admin
 * account.
 */
public final class AdminSummaryDashboard {

    private final view.AdminSummaryDashboard dashboardView;
    private final String adminEmail;
    private final dao.FoundPetReport foundReportDao = new dao.FoundPetReport();
    private final UserDao userDao = new UserDao();

    public AdminSummaryDashboard(view.AdminSummaryDashboard dashboardView, String adminEmail) {
        this.dashboardView = dashboardView;
        this.adminEmail = adminEmail;
        dashboardView.addUserManagementListener(event -> openUserManagement());
        dashboardView.addReportsListener(event -> openReports());
        dashboardView.addLostAndFoundListener(event -> openReports());
        dashboardView.addLogoutListener(event -> logout());
    }

    public void open() {
        loadSummary();
        dashboardView.setLocationRelativeTo(null);
        dashboardView.setVisible(true);
    }

    private void loadSummary() {
        try {
            dashboardView.setSummary(
                    foundReportDao.countByStatus("APPROVED"),
                    foundReportDao.countByStatus("PENDING"),
                    userDao.countByRole(UserRole.ADOPTER));
            dashboardView.setOverviewRows(recentReports());
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(dashboardView,
                    "Could not load the dashboard numbers. Check that MySQL is running.",
                    "Database error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * @return up to five of the newest reports
     */
    private List<OverviewRow> recentReports() throws SQLException {
        DateTimeFormatter format = DateTimeFormatter.ofPattern("d MMM yyyy");
        List<OverviewRow> rows = new ArrayList<>();
        for (ReportSummary report : foundReportDao.findAll()) {
            if (rows.size() == 5) {
                break;
            }
            rows.add(new OverviewRow(
                    report.petDetail(),
                    report.reportedBy(),
                    report.submittedOn().format(format),
                    report.status()));
        }
        return rows;
    }

    private void openUserManagement() {
        new controller.RoleBasedAccess(new view.RoleBasedAccess(), adminEmail).open();
        dashboardView.dispose();
    }

    private void openReports() {
        new controller.ReportManagementAndStatusHistory(
                new view.ReportManagementAndStatusHistory(), adminEmail).open();
        dashboardView.dispose();
    }

    private void logout() {
        new controller.Login(new view.Login()).open();
        dashboardView.dispose();
    }
}
