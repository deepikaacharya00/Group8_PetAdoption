package controller;

import dao.LostPetReportDao;
import java.awt.Window;
import java.sql.SQLException;
import java.time.LocalDate;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import model.LostPetReportData;
import view.LostPetReport;

public class LostPetReportController {

    private final LostPetReport reportView;
    private final String accountEmail;
    private final LostPetReportDao reportDao = new LostPetReportDao();

    public LostPetReportController(LostPetReport reportView, String accountEmail) {
        if (reportView == null) {
            throw new IllegalArgumentException("LostPetReport view cannot be null.");
        }
        this.reportView = reportView;
        this.accountEmail = accountEmail;
        reportView.addSubmitListener(event -> submitReport());
        reportView.addClearListener(event -> reportView.clearFields());
        reportView.addCancelListener(event -> closeWindow());
    }

    /**
     * Shows the report, creating a window for it when it is not already in one.
     */
    public void open() {
        reportView.setVisible(true);
        Window window = SwingUtilities.getWindowAncestor(reportView);
        if (window == null) {
            JFrame frame = new JFrame("PawConnect - Lost Pet Report");
            frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            frame.setContentPane(reportView);
            frame.pack();
            frame.setLocationRelativeTo(null);
            window = frame;
        }
        window.setVisible(true);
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
            if (reportDao.save(createReport(), accountEmail)) {
                JOptionPane.showMessageDialog(reportView,
                        "Report saved. An admin will review it.", "Report submitted",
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

        return ReportRules.firstProblem(
                ReportRules.checkDate("Last-seen date", reportView.getLastSeenDate()),
                ReportRules.checkPhone(reportView.getReporterPhone()),
                ReportRules.checkLength("Pet name", reportView.getPetName(), 120),
                ReportRules.checkLength("Breed", reportView.getBreed(), 100),
                ReportRules.checkLength("Color and marks", reportView.getColorAndMarks(), 255),
                ReportRules.checkLength("Last-seen location", reportView.getLastSeenLocation(), 255),
                ReportRules.checkLength("Reporter name", reportView.getReporterName(), 120),
                ReportRules.checkLength("Email", reportView.getReporterEmail(), 254),
                ReportRules.checkDescription(reportView.getDescription()));
    }
}
