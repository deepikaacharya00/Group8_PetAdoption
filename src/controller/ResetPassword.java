package controller;

import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.lang.reflect.Field;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.Locale;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;


public final class ResetPassword {
    private final view.ResetPassword resetView;
    private final dao.ResetPassword resetDao = new dao.ResetPassword();
    private final JTextField emailField = new JTextField();
    private JFrame frame;

    public ResetPassword(view.ResetPassword resetView) {
        this.resetView = resetView;
        installEmailField();
        bindClick("jPanel3", this::changePassword);
        bindClick("jLabel9", this::changePassword);
        bindClick("jPanel5", this::backToLogin);
        bindClick("jLabel11", this::backToLogin);
    }

    public void open() {
        frame = new JFrame("PawConnect - Reset Password");
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setContentPane(resetView);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    /** Lets NetBeans run this screen directly with Run File. */
    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(() ->
                new ResetPassword(new view.ResetPassword()).open());
    }

    private void installEmailField() {
        JPanel inputPanel = component("jPanel4", JPanel.class);
        inputPanel.removeAll();
        inputPanel.setLayout(new BorderLayout(6, 6));
        inputPanel.setPreferredSize(new Dimension(418, 53));
        inputPanel.setMinimumSize(new Dimension(418, 53));
        inputPanel.setMaximumSize(new Dimension(418, 53));
        emailField.setOpaque(false);
        emailField.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 70, 0, 12));
        emailField.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 14));
        emailField.setToolTipText("Enter your registered email address");
        inputPanel.add(emailField, BorderLayout.CENTER);
        inputPanel.revalidate();
        inputPanel.repaint();
    }

    private void bindClick(String fieldName, Runnable action) {
        JComponent component = component(fieldName, JComponent.class);
        component.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        component.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                action.run();
            }
        });
    }

        private <T> T component(String name, Class<T> type) {
        Class<?> current = resetView.getClass();
        while (current != null) {
            try {
                java.lang.reflect.Field field = current.getDeclaredField(name);
                field.setAccessible(true);
                return type.cast(field.get(resetView));
            } catch (NoSuchFieldException ex) {
                current = current.getSuperclass();
            } catch (ReflectiveOperationException | ClassCastException ex) {
                throw new IllegalStateException("Could not access component: " + name, ex);
            }
        }
        throw new IllegalStateException("Component not found: " + name);
    }

    private void changePassword() {
        String email = emailField.getText().trim().toLowerCase(Locale.ROOT);
        if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            JOptionPane.showMessageDialog(resetView,
                    "Enter the email address registered to your account.",
                    "Check email", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JPasswordField currentPassword = new JPasswordField(18);
        JPasswordField newPassword = new JPasswordField(18);
        JPasswordField confirmPassword = new JPasswordField(18);
        JPanel fields = new JPanel(new GridLayout(0, 2, 8, 8));
        fields.add(new JLabel("Current password:"));
        fields.add(currentPassword);
        fields.add(new JLabel("New password:"));
        fields.add(newPassword);
        fields.add(new JLabel("Confirm new password:"));
        fields.add(confirmPassword);

        int choice = JOptionPane.showConfirmDialog(resetView, fields,
                "Verify your account to reset the password",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (choice != JOptionPane.OK_OPTION) {
            clear(currentPassword, newPassword, confirmPassword);
            return;
        }

        char[] current = currentPassword.getPassword();
        char[] replacement = newPassword.getPassword();
        char[] confirmation = confirmPassword.getPassword();
        try {
            if (current.length == 0 || replacement.length < 8
                    || !Arrays.equals(replacement, confirmation)) {
                JOptionPane.showMessageDialog(resetView,
                        "Enter your current password, use at least 8 characters for the new password, and confirm it.",
                        "Check password", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (!resetDao.changePassword(email, current, replacement)) {
                JOptionPane.showMessageDialog(resetView,
                        "The email or current password is incorrect.",
                        "Password not changed", JOptionPane.WARNING_MESSAGE);
                return;
            }
            JOptionPane.showMessageDialog(resetView,
                    "Password updated. You can now log in with the new password.",
                    "Password updated", JOptionPane.INFORMATION_MESSAGE);
            if (frame != null) {
                frame.dispose();
            }
            view.Login loginView = new view.Login();
            new controller.Login(loginView).open();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(resetView,
                    "Could not update the password. Check MySQL and try again.",
                    "Database error", JOptionPane.ERROR_MESSAGE);
        } finally {
            clear(currentPassword, newPassword, confirmPassword);
            Arrays.fill(current, (char) 0);
            Arrays.fill(replacement, (char) 0);
            Arrays.fill(confirmation, (char) 0);
        }
    }

    private void clear(JPasswordField... fields) {
        for (JPasswordField field : fields) {
            char[] value = field.getPassword();
            Arrays.fill(value, (char) 0);
            field.setText("");
        }
    }

    private void backToLogin() {
        if (frame != null) {
            frame.dispose();
        }
        view.Login loginView = new view.Login();
        new controller.Login(loginView).open();
    }
}
