package controller;

import dao.UserDao;
import java.sql.SQLException;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import javax.swing.JOptionPane;
import model.ReportSummary;
import model.UserRole;
import view.AdminSummaryDashboard.OverviewRow;

/**
 * Opens the admin dashboard. Only {@link Login} should open it, for an admin
 * account.
 */
public final class AdminSummaryDashboard {

    private final view.AdminSummaryDashboard dashboardView;
    private final String adminEmail;
    private final dao.FoundPetReport foundReportDao = new dao.FoundPetReport();
    private final dao.LostPetReportDao lostReportDao = new dao.LostPetReportDao();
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
            List<ReportSummary> found = foundReportDao.findAll();
            List<ReportSummary> lost = lostReportDao.findAll();
            List<ReportSummary> all = new ArrayList<>(found);
            all.addAll(lost);
            all.sort(Comparator.comparing(ReportSummary::submittedOn).reversed());

            int[] foundByMonth = countByMonth(found);
            int[] lostByMonth = countByMonth(lost);
            dashboardView.setSummary(
                    all.size(),
                    countStatus(all, "PENDING"),
                    foundByMonth[5] + lostByMonth[5],
                    countStatus(all, "APPROVED"),
                    userDao.countByRole(UserRole.ADOPTER));
            dashboardView.setChart(foundByMonth, lostByMonth);
            dashboardView.setOverviewRows(newestRows(all));
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(dashboardView,
                    "Could not load the dashboard numbers. Check that MySQL is running.",
                    "Database error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private int countStatus(List<ReportSummary> reports, String status) {
        int count = 0;
        for (ReportSummary report : reports) {
            if (report.status().equals(status)) {
                count++;
            }
        }
        return count;
    }

    /**
     * @return 6 counts, from five months ago to this month
     */
    private int[] countByMonth(List<ReportSummary> reports) {
        int[] counts = new int[6];
        YearMonth thisMonth = YearMonth.now();
        for (ReportSummary report : reports) {
            long monthsAgo = ChronoUnit.MONTHS.between(
                    YearMonth.from(report.submittedOn()), thisMonth);
            if (monthsAgo >= 0 && monthsAgo < 6) {
                counts[5 - (int) monthsAgo]++;
            }
        }
        return counts;
    }

    /**
     * @return up to five of the newest reports
     */
    private List<OverviewRow> newestRows(List<ReportSummary> reports) {
        DateTimeFormatter format = DateTimeFormatter.ofPattern("d MMM yyyy");
        List<OverviewRow> rows = new ArrayList<>();
        for (ReportSummary report : reports) {
            if (rows.size() == 5) {
                break;
            }
            rows.add(new OverviewRow(
                    report.petDetail() + " (" + report.type() + ")",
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
