/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import javax.swing.JOptionPane;
import model.ReportSummary;
import model.StatusChange;
import view.ReportManagementAndStatusHistory.ReportRow;

/**
 *
 * @author Kevin Rai
 */
/**
 * Shows the reports to an admin, who can approve or reject them.
 */
/**
 * Shows the reports to an admin, who can approve or reject them.
 *
 * @author Kevin Rai
 */
public final class ReportManagementAndStatusHistory {

    private final view.ReportManagementAndStatusHistory reportView;
    private final String adminEmail;
    private final dao.FoundPetReport foundReportDao = new dao.FoundPetReport();
    private final dao.LostPetReportDao lostReportDao = new dao.LostPetReportDao();
    private final dao.ReportHistory historyDao = new dao.ReportHistory();

    public ReportManagementAndStatusHistory(
            view.ReportManagementAndStatusHistory reportView, String adminEmail) {
        this.reportView = reportView;
        this.adminEmail = adminEmail;
        reportView.addApproveListener(event -> changeStatus("APPROVED"));
        reportView.addRejectListener(event -> changeStatus("REJECTED"));
        reportView.addDashboardListener(event -> openDashboard());
        reportView.setReportHistoryHandler(report -> showHistory(report));
    }

    public void open() {
        loadReports();
        reportView.setLocationRelativeTo(null);
        reportView.setVisible(true);
    }

    private void openDashboard() {
        new controller.AdminSummaryDashboard(new view.AdminSummaryDashboard(), adminEmail).open();
        reportView.dispose();
    }

    private void changeStatus(String newStatus) {
        ReportRow report = reportView.getSelectedReport();
        if (report == null) {
            JOptionPane.showMessageDialog(reportView, "Select a report first.");
            return;
        }
        if (report.getReportStatus().equals(newStatus)) {
            JOptionPane.showMessageDialog(reportView, "This report is already " + newStatus + ".");
            return;
        }
        try {
            long reportId = Long.parseLong(report.getId());
            boolean changed;
            if (report.getReportType().equals("Lost")) {
                changed = lostReportDao.changeStatus(reportId, newStatus, adminEmail);
            } else {
                changed = foundReportDao.changeStatus(reportId, newStatus, adminEmail);
            }
            if (changed) {
                loadReports();
                JOptionPane.showMessageDialog(reportView, "Report " + reportId + " is now " + newStatus + ".");
            } else {
                JOptionPane.showMessageDialog(reportView, "Could not change this report's status.");
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(reportView,
                    "Could not save the change. Check that MySQL is running.",
                    "Database error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showHistory(ReportRow report) {
        try {
            List<StatusChange> changes = historyDao.find(
                    report.getReportType(), Long.parseLong(report.getId()));
            if (changes.isEmpty()) {
                JOptionPane.showMessageDialog(reportView, "No status changes have been recorded yet.");
                return;
            }
            DateTimeFormatter format = DateTimeFormatter.ofPattern("d MMM yyyy, HH:mm");
            StringBuilder text = new StringBuilder();
            for (StatusChange change : changes) {
                text.append(change.changedAt().format(format))
                        .append(":  ").append(change.oldStatus())
                        .append(" to ").append(change.newStatus())
                        .append(", by ").append(change.changedBy())
                        .append("\n");
            }
            JOptionPane.showMessageDialog(reportView, text.toString(),
                    "History of report " + report.getId(), JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(reportView,
                    "Could not load the history. Check that MySQL is running.",
                    "Database error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadReports() {
        try {
            List<ReportSummary> reports = new ArrayList<>(foundReportDao.findAll());
            reports.addAll(lostReportDao.findAll());
            reports.sort(Comparator.comparing(ReportSummary::submittedOn).reversed());

            List<ReportRow> rows = new ArrayList<>();
            for (ReportSummary report : reports) {
                rows.add(new ReportRow(
                        String.valueOf(report.id()),
                        report.petDetail(),
                        report.type(),
                        report.reportedBy(),
                        report.status(),
                        "View History"));
            }
            reportView.setReportRows(rows);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(reportView,
                    "Could not load the reports. Check that MySQL is running.",
                    "Database error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
