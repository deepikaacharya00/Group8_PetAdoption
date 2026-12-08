package controller;

import dao.UserDao;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.util.Arrays;
import javax.swing.JOptionPane;
import view.Signup;

public class Login {
    private final UserDao userDao = new UserDao();
    private final view.Login userView;

    public Login(view.Login userView) {
        this.userView = userView;
        userView.addLoginListener(new LoginListener());
        userView.addSignupListener(event -> openSignup());
    }

    public void open() {
        userView.setVisible(true);
    }

    public void close() {
        userView.dispose();
    }

    private void openSignup() {
        Signup signupView = new Signup();
        new SignupController(signupView).open();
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
                if (userDao.login(email, password)) {
                    JOptionPane.showMessageDialog(userView, "Login successful!", "Welcome", JOptionPane.INFORMATION_MESSAGE);
                    userView.clearFields();
                } else {
                    JOptionPane.showMessageDialog(userView, "Email or password is incorrect.", "Login failed", JOptionPane.WARNING_MESSAGE);
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(userView, "Could not log in: " + ex.getMessage(), "Database error", JOptionPane.ERROR_MESSAGE);
            } finally {
                Arrays.fill(password, '\0');
            }
        }
    }
}