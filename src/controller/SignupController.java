package controller;

import dao.UserDao;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.Locale;
import javax.swing.JOptionPane;
import model.UserData;
import view.Rolebasedd;

public class SignupController {
    private final UserDao userDao = new UserDao();
    private final Rolebasedd userView;

    public SignupController(Rolebasedd userView) {
        this.userView = userView;
        userView.addCreateAccountListener(new AddUserListener());
        userView.addLoginListener(event -> openLogin());
    }

    public void open() {
        userView.setVisible(true);
    }

    public void close() {
        userView.dispose();
    }

    private void openLogin() {
        view.Login loginView = new view.Login();
        new Login(loginView).open();
        userView.dispose();
    }

    private final class AddUserListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent event) {
            char[] password = userView.getPasswordField().getPassword();
            char[] confirmation = userView.getConfirmPasswordField().getPassword();
            try {
                String fullname = userView.getFullnameField().getText().trim();
                String email = userView.getEmailField().getText().trim();

                if (fullname.isEmpty() || email.isEmpty() || password.length == 0 || confirmation.length == 0) {
                    JOptionPane.showMessageDialog(userView, "Please fill in all fields.");
                    return;
                }
                if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
                    JOptionPane.showMessageDialog(userView, "Enter a valid email address.");
                    return;
                }
                if (!Arrays.equals(password, confirmation)) {
                    JOptionPane.showMessageDialog(userView, "The passwords do not match.");
                    return;
                }

                String emailValue = email.toLowerCase(Locale.ROOT);
                String passwordValue = new String(password);
                UserData user = new UserData(emailValue, fullname, emailValue, passwordValue);
                if (userDao.checkUser(user)) {
                    JOptionPane.showMessageDialog(userView, "That email is already registered.");
                } else if (userDao.signup(user)) {
                    JOptionPane.showMessageDialog(userView, "Account created. You can log in now.", "Success", JOptionPane.INFORMATION_MESSAGE);
                    userView.clearFields();
                } else {
                    JOptionPane.showMessageDialog(userView, "Account could not be created.");
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(userView, "Could not create account: " + ex.getMessage(), "Signup failed", JOptionPane.ERROR_MESSAGE);
            } finally {
                Arrays.fill(password, '\0');
                Arrays.fill(confirmation, '\0');
            }
        }
    }
}