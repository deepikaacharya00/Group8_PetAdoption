package controller;

import java.sql.SQLException;
import java.time.LocalDate;
import javax.swing.JOptionPane;

/**
 * Connects the FoundPetReport form to validation and database saving.
 */
public class FoundPetReport {

    private final view.FoundPetReport reportView;
    private final String accountEmail;
    private final dao.FoundPetReport reportDao = new dao.FoundPetReport();

    /**
     * @param accountEmail the email of the account that is logged in
     */
    public FoundPetReport(view.FoundPetReport reportView, String accountEmail) {
        if (reportView == null) {
            throw new IllegalArgumentException("FoundPetReport view cannot be null.");
        }
        this.reportView = reportView;
        this.accountEmail = accountEmail;
        reportView.addSubmitListener(event -> submit());
        reportView.addClearListener(event -> reportView.clearFields());
        reportView.addDiscoverPetsListener(event -> openBrowsePets());
        reportView.addFoundPetsListener(event -> openFoundPets());
    }

    public void open() {
        reportView.setLocationRelativeTo(null);
        reportView.setVisible(true);
    }

    private void openFoundPets() {
        new controller.FoundPets(new view.FoundPets(), accountEmail).open();
        reportView.dispose();
    }

    private void openBrowsePets() {
        new controller.BrowsePets(new view.BrowsePets(), accountEmail).open();
        reportView.dispose();
    }

    /**
     * Lets NetBeans run this screen directly with Run File.
     */
    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(()
                -> new FoundPetReport(new view.FoundPetReport(), "test@example.com").open());
    }

    private void submit() {
        String problem = validateForm();
        if (problem != null) {
            JOptionPane.showMessageDialog(reportView, problem,
                    "Check found-pet details", JOptionPane.WARNING_MESSAGE);
            return;
        }

        model.FoundPetReport report = new model.FoundPetReport(
                reportView.getSpecies(),
                reportView.getBreed().trim(),
                reportView.getColor().trim(),
                reportView.getFoundLocation().trim(),
                LocalDate.parse(reportView.getFoundDate().trim()),
                reportView.getFinderName().trim(),
                reportView.getFinderPhone().trim(),
                reportView.getFinderEmail().trim(),
                reportView.getDescription().trim());
        try {
            if (reportDao.save(report, accountEmail)) {
                JOptionPane.showMessageDialog(reportView,
                        "Report saved. Others can see it once an admin approves it.", "Report submitted",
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

    private String validateForm() {
        if (reportView.getFoundLocation().trim().isEmpty()
                || reportView.getFoundDate().trim().isEmpty()
                || reportView.getFinderName().trim().isEmpty()
                || reportView.getFinderPhone().trim().isEmpty()
                || reportView.getDescription().trim().isEmpty()) {
            return "Fill in found location, found date, your name, phone and description.";
        }
        String email = reportView.getFinderEmail().trim();
        if (!email.isEmpty() && !email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            return "Enter a valid email address.";
        }
        return ReportRules.firstProblem(
                ReportRules.checkDate("Found date", reportView.getFoundDate()),
                ReportRules.checkPhone(reportView.getFinderPhone()),
                ReportRules.checkLength("Breed", reportView.getBreed(), 100),
                ReportRules.checkLength("Color", reportView.getColor(), 255),
                ReportRules.checkLength("Found location", reportView.getFoundLocation(), 255),
                ReportRules.checkLength("Your name", reportView.getFinderName(), 120),
                ReportRules.checkLength("Email", reportView.getFinderEmail(), 254),
                ReportRules.checkDescription(reportView.getDescription()));
    }
}
