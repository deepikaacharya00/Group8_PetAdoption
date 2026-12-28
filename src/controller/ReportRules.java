package controller;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * Checks shared by the lost and found report forms.
 * Each method returns the message to show, or null when the value is fine.
 */
final class ReportRules {

    private static final LocalDate EARLIEST_DATE = LocalDate.of(2000, 1, 1);
    /** Size of a MySQL TEXT column, in bytes. */
    private static final int MAX_DESCRIPTION_BYTES = 65_535;

    private ReportRules() {
    }

    static String checkLength(String label, String value, int maximum) {
        String text = value.trim();
        return text.codePointCount(0, text.length()) > maximum
                ? label + " is too long. Use " + maximum + " characters or fewer." : null;
    }

    static String checkDescription(String value) {
        return value.trim().getBytes(StandardCharsets.UTF_8).length > MAX_DESCRIPTION_BYTES
                ? "Description is too long. Please shorten it." : null;
    }

    static String checkPhone(String value) {
        String phone = value.trim();
        long digits = phone.chars().filter(Character::isDigit).count();
        boolean allowed = phone.chars().allMatch(
                c -> Character.isDigit(c) || " +-().".indexOf(c) >= 0);
        return allowed && digits >= 7 && digits <= 15
                ? null : "Enter a valid phone number with 7 to 15 digits.";
    }

    static String checkDate(String label, String value) {
        LocalDate date;
        try {
            date = LocalDate.parse(value.trim());
        } catch (DateTimeParseException ex) {
            return "Use YYYY-MM-DD for the " + label.toLowerCase(java.util.Locale.ROOT) + ".";
        }
        if (date.isAfter(LocalDate.now())) {
            return label + " cannot be in the future.";
        }
        return date.isBefore(EARLIEST_DATE)
                ? label + " is too long ago. Check the year." : null;
    }

    /** @return the first problem found, or null when there is none. */
    static String firstProblem(String... problems) {
        for (String problem : problems) {
            if (problem != null) {
                return problem;
            }
        }
        return null;
    }
}
