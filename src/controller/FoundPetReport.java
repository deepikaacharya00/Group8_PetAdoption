package controller;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Container;
import java.awt.FlowLayout;
import java.awt.Window;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/**
 * Connects the existing FoundPetReport form rows to validation and database
 * saving.
 */
public class FoundPetReport {

    private final view.FoundPetReport reportView;
    private final dao.FoundPetReport reportDao = new dao.FoundPetReport();

    private final JComboBox<String> speciesInput = new JComboBox<>(
            new String[]{"Dog", "Cat", "Bird", "Other"});
    private final JTextField breedInput = new JTextField();
    private final JTextField colorInput = new JTextField();
    private final JTextField locationInput = new JTextField();
    private final JTextField dateInput = new JTextField();
    private final JTextField finderNameInput = new JTextField();
    private final JTextField finderPhoneInput = new JTextField();
    private final JTextField finderEmailInput = new JTextField();
    private final JTextArea descriptionInput = new JTextArea(3, 20);

    public FoundPetReport(view.FoundPetReport reportView) {
        if (reportView == null) {
            throw new IllegalArgumentException("FoundPetReport view cannot be null.");
        }
        this.reportView = reportView;
        installInputs();
    }

    private void installInputs() {
        java.awt.Font inputFont = new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 14);
        speciesInput.setFont(inputFont);
        breedInput.setFont(inputFont);
        colorInput.setFont(inputFont);
        locationInput.setFont(inputFont);
        dateInput.setFont(inputFont);
        finderNameInput.setFont(inputFont);
        finderPhoneInput.setFont(inputFont);
        finderEmailInput.setFont(inputFont);
        descriptionInput.setFont(inputFont);

        attachInput(reportView, "species", speciesInput);
        attachInput(reportView, "breed", breedInput);
        attachInput(reportView, "color", colorInput);
        attachInput(reportView, "found location", locationInput);
        dateInput.setToolTipText("YYYY-MM-DD");
        attachInput(reportView, "found date", dateInput);
        attachInput(reportView, "finder name", finderNameInput);
        attachInput(reportView, "finder phone", finderPhoneInput);
        attachInput(reportView, "finder email", finderEmailInput);
        descriptionInput.setLineWrap(true);
        descriptionInput.setWrapStyleWord(true);
        JScrollPane descriptionScroll = new JScrollPane(descriptionInput);
        descriptionScroll.setPreferredSize(new java.awt.Dimension(360, 90));
        attachInput(reportView, "description", descriptionScroll);

        Component design = reportView.getComponentCount() == 0
                ? null : reportView.getComponent(0);
        reportView.removeAll();
        reportView.setLayout(new BorderLayout(0, 8));
        if (design != null) {
            JScrollPane formScroll = new JScrollPane((Component) design);
            formScroll.setBorder(null);
            formScroll.getVerticalScrollBar().setUnitIncrement(16);
            reportView.add(formScroll, BorderLayout.CENTER);
        }

        JButton submitButton = new JButton("Submit Report");
        JButton clearButton = new JButton("Clear");
        JButton cancelButton = new JButton("Cancel");
        submitButton.addActionListener(event -> submit());
        clearButton.addActionListener(event -> clearFields());
        cancelButton.addActionListener(event -> close());
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.add(cancelButton);
        actions.add(clearButton);
        actions.add(submitButton);
        reportView.add(actions, BorderLayout.SOUTH);
        reportView.revalidate();
        reportView.repaint();
    }

    private boolean attachInput(Container parent, String labelText, Component input) {
        for (Component child : parent.getComponents()) {
            if (child instanceof JLabel) {
                JLabel label = (JLabel) child;
                String normalized = label.getText().toLowerCase().replace(":", "").trim();
                if (normalized.contains(labelText)) {
                    Container row = label.getParent();
                    row.remove(label);
                    row.setLayout(new BorderLayout(8, 0));
                    label.setFont(label.getFont().deriveFont(
                            java.awt.Font.BOLD, 14.0f));
                    label.setPreferredSize(new java.awt.Dimension(160, 36));
                    if (input instanceof JScrollPane) {
                        row.setPreferredSize(new java.awt.Dimension(560, 100));
                    } else {
                        row.setPreferredSize(new java.awt.Dimension(560, 40));
                    }
                    row.add(label, BorderLayout.WEST);
                    row.add(input, BorderLayout.CENTER);
                    row.revalidate();
                    return true;
                }
            }
            if (child instanceof Container && attachInput((Container) child, labelText, input)) {
                return true;
            }
        }
        return false;
    }

    private void submit() {
        String problem = validateForm();
        if (problem != null) {
            JOptionPane.showMessageDialog(reportView, problem,
                    "Check found-pet details", JOptionPane.WARNING_MESSAGE);
            return;
        }

        model.FoundPetReport report = new model.FoundPetReport(
                speciesInput.getSelectedItem().toString(), breedInput.getText().trim(),
                colorInput.getText().trim(), locationInput.getText().trim(),
                LocalDate.parse(dateInput.getText().trim()), finderNameInput.getText().trim(),
                finderPhoneInput.getText().trim(), finderEmailInput.getText().trim(),
                descriptionInput.getText().trim());
        try {
            if (reportDao.save(report)) {
                JOptionPane.showMessageDialog(reportView,
                        "Found pet report saved successfully.", "Report submitted",
                        JOptionPane.INFORMATION_MESSAGE);
                clearFields();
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
        if (locationInput.getText().trim().isEmpty()
                || dateInput.getText().trim().isEmpty()
                || finderNameInput.getText().trim().isEmpty()
                || finderPhoneInput.getText().trim().isEmpty()
                || descriptionInput.getText().trim().isEmpty()) {
            return "Fill in found location, found date, your name, phone and description.";
        }
        String email = finderEmailInput.getText().trim();
        if (!email.isEmpty() && !email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            return "Enter a valid email address.";
        }
        try {
            if (LocalDate.parse(dateInput.getText().trim()).isAfter(LocalDate.now())) {
                return "Found date cannot be in the future.";
            }
        } catch (DateTimeParseException ex) {
            return "Use YYYY-MM-DD for the found date.";
        }
        return null;
    }

    private void clearFields() {
        speciesInput.setSelectedIndex(0);
        breedInput.setText("");
        colorInput.setText("");
        locationInput.setText("");
        dateInput.setText("");
        finderNameInput.setText("");
        finderPhoneInput.setText("");
        finderEmailInput.setText("");
        descriptionInput.setText("");
    }

    private void close() {
        Window window = SwingUtilities.getWindowAncestor(reportView);
        if (window != null) {
            window.dispose();
        }
    }
}
