package controller;

import dao.UserDao;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.DataTruncation;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.Locale;
import javax.swing.JOptionPane;
import model.UserData;

public final class SignupController {
    private final UserDao userDao = new UserDao();
    private final view.SignUpView userView;

    public SignupController(view.SignUpView userView) {
        this.userView = userView;
        userView.addCreateAccountListener(new AddUserListener());
        userView.addLoginListener(event -> openLogin());
    }

    public void open() {
        userView.pack();
        userView.setLocationRelativeTo(null);
        userView.setVisible(true);
    }

    /** Lets NetBeans run this screen directly with Run File. */
    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(() -> {
            view.SignUpView signupView = new view.SignUpView();
            new SignupController(signupView).open();
        });
    }

    private void openLogin() {
        view.Login loginView = new view.Login();
        new controller.Login(loginView).open();
        userView.dispose();
    }

    private final class AddUserListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent event) {
            String fullName = userView.getEnteredFullName();
            String email = userView.getEnteredEmail().toLowerCase(Locale.ROOT);
            char[] password = userView.getPasswordField().getPassword();
            char[] confirmation = userView.getConfirmPasswordField().getPassword();

            try {
                if (fullName.isEmpty() || email.isEmpty()
                        || password.length == 0 || confirmation.length == 0) {
                    JOptionPane.showMessageDialog(userView, "Please fill in all fields.");
                    return;
                }

                if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
                    JOptionPane.showMessageDialog(userView, "Enter a valid email address.");
                    return;
                }

                if (password.length < 8) {
                    JOptionPane.showMessageDialog(userView,
                            "Use a password with at least 8 characters.");
                    return;
                }

                if (!Arrays.equals(password, confirmation)) {
                    JOptionPane.showMessageDialog(userView, "The passwords do not match.");
                    return;
                }

                if (!userView.getTermsCheckBox().isSelected()) {
                    JOptionPane.showMessageDialog(userView,
                            "Please agree to the terms of service and privacy policy.");
                    return;
                }

                UserData user = new UserData(email, fullName, email, new String(password));
                if (userDao.checkUser(user)) {
                    JOptionPane.showMessageDialog(userView,
                            "That email is already registered.", "Account exists",
                            JOptionPane.WARNING_MESSAGE);
                    return;
                }
                if (!userDao.signup(user)) {
                    JOptionPane.showMessageDialog(userView,
                            "Account could not be created. Please try again.",
                            "Signup failed", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                JOptionPane.showMessageDialog(userView,
                        "Account created. You can log in now.", "Success",
                        JOptionPane.INFORMATION_MESSAGE);
                openLogin();
            } catch (DataTruncation ex) {
                JOptionPane.showMessageDialog(userView,
                        "Your name or email is too long. Please shorten it.",
                        "Signup failed", JOptionPane.WARNING_MESSAGE);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(userView,
                        "Could not create the account. Check MySQL and try again.",
                        "Signup failed", JOptionPane.ERROR_MESSAGE);
            } finally {
                Arrays.fill(password, (char) 0);
                Arrays.fill(confirmation, (char) 0);
            }
        }
    }
}