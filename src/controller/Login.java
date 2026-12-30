package controller;

import dao.UserDao;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.util.Arrays;
import javax.swing.JOptionPane;
import model.UserRole;
import view.SignUpView;

/** Handles the Login form without changing its designed layout. */
public final class Login {
    private final UserDao userDao = new UserDao();
    private final view.Login userView;

    public Login(view.Login userView) {
        this.userView = userView;
        userView.addLoginListener(new LoginListener());
        userView.addSignupListener(event -> openSignup());
        userView.addResetPasswordListener(event -> openResetPassword());
    }

    public void open() {
        userView.setLocationRelativeTo(null);
        userView.setVisible(true);
    }

    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(() -> new Login(new view.Login()).open());
    }

    private void openSignup() {
        SignUpView signupView = new SignUpView();
        new controller.SignupController(signupView).open();
        userView.dispose();
    }

    private void openResetPassword() {
        view.ResetPassword resetView = new view.ResetPassword();
        new controller.ResetPassword(resetView).open();
        userView.dispose();
    }

    private final class LoginListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent event) {
            String email = userView.getEmailField().getText().trim();
            char[] password = userView.getPasswordField().getPassword();
            try {
                if (email.isEmpty() || password.length == 0) {
                    JOptionPane.showMessageDialog(userView, "Enter your email and password.");
                    return;
                }
                if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
                    JOptionPane.showMessageDialog(userView, "Enter a valid email address.");
                    return;
                }
                UserRole role = userDao.login(email, password);
                if (role == null) {
                    JOptionPane.showMessageDialog(userView,
                            "Email or password is incorrect.", "Login failed",
                            JOptionPane.WARNING_MESSAGE);
                    return;
                }

                if (role == UserRole.ADMIN) {
                    new controller.AdminSummaryDashboard(new view.AdminSummaryDashboard(), email).open();
                } else {
                    new controller.BrowsePets(new view.BrowsePets(), email).open();
                }
                userView.dispose();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(userView,
                        "Could not log in. Check MySQL and the PawConnect database.",
                        "Database error", JOptionPane.ERROR_MESSAGE);
            } finally {
                Arrays.fill(password, '\0');
            }
        }
    }
}
