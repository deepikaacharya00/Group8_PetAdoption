package controller;

import dao.LostPetReportDao;
import java.awt.Window;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import model.LostPetReportData;
import view.LostPetReport;

public class LostPetReportController {

    private final LostPetReport reportView;
    private final LostPetReportDao reportDao = new LostPetReportDao();

    public LostPetReportController(LostPetReport reportView) {
        if (reportView == null) {
            throw new IllegalArgumentException("LostPetReport view cannot be null.");
        }
        this.reportView = reportView;
        reportView.addSubmitListener(event -> submitReport());
        reportView.addClearListener(event -> reportView.clearFields());
        reportView.addCancelListener(event -> closeWindow());
    }

    public void open() {
        reportView.setVisible(true);
    }

    private void closeWindow() {
        Window window = SwingUtilities.getWindowAncestor(reportView);
        if (window != null) {
            window.dispose();
        }
    }

    private void submitReport() {
        String problem = validateForm();
        if (problem != null) {
            JOptionPane.showMessageDialog(reportView, problem,
                    "Check report details", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            if (reportDao.save(createReport())) {
                JOptionPane.showMessageDialog(reportView,
                        "Lost pet report saved successfully.", "Report submitted",
                        JOptionPane.INFORMATION_MESSAGE);
                reportView.clearFields();
            } else {
                JOptionPane.showMessageDialog(reportView,
                        "The report could not be saved. Please try again.",
                        "Report not saved", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(reportView,
                    "Could not save the report. Check MySQL is running and the database password is correct.",
                    "Database error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private LostPetReportData createReport() {
        return new LostPetReportData(
                reportView.getPetName().trim(),
                reportView.getSpecies(),
                reportView.getBreed().trim(),
                reportView.getColorAndMarks().trim(),
                reportView.getLastSeenLocation().trim(),
                LocalDate.parse(reportView.getLastSeenDate().trim()),
                reportView.getReporterName().trim(),
                reportView.getReporterPhone().trim(),
                reportView.getReporterEmail().trim(),
                reportView.getDescription().trim(),
                "");
    }

    private String validateForm() {
        if (reportView.getPetName().trim().isEmpty()
                || reportView.getLastSeenLocation().trim().isEmpty()
                || reportView.getLastSeenDate().trim().isEmpty()
                || reportView.getReporterName().trim().isEmpty()
                || reportView.getReporterPhone().trim().isEmpty()
                || reportView.getDescription().trim().isEmpty()) {
            return "Fill in Pet Name, Last Seen Location, Last Seen Date, Reporter Name, Phone and Description.";
        }

        String email = reportView.getReporterEmail().trim();
        if (!email.isEmpty() && !email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            return "Enter a valid email address.";
        }

        try {
            if (LocalDate.parse(reportView.getLastSeenDate().trim()).isAfter(LocalDate.now())) {
                return "Last-seen date cannot be in the future.";
            }
        } catch (DateTimeParseException ex) {
            return "Use YYYY-MM-DD for the last-seen date.";
        }
        return null;
    }
}
