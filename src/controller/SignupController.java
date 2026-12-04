/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

import dao.UserDao;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JOptionPane;
import model.UserData;
import view.Signup;

/**
 * @author User
 */
public class SignupController {

    private final UserDao userDao = new UserDao();
    private final Signup userView;

    public SignupController(Signup userView) {
        this.userView = userView;
        userView.addAddUserListener(new AddUserListener());
    }

    public void open() {
        this.userView.setVisible(true);
    }

    public void close() {
        this.userView.dispose();
    }

    class AddUserListener implements ActionListener {

        @Override
        public void actionPerformed(ActionEvent e) {
            try {
                String username = userView.getUsernameField().getText().trim();
                String fullname = userView.getFullnameField().getText().trim();
                String email = userView.getEmailField().getText().trim();
                String password = new String(userView.getPasswordField().getPassword());

                if (username.isEmpty() || fullname.isEmpty() || email.isEmpty() || password.isEmpty()) {
                    JOptionPane.showMessageDialog(userView, "Please fill in all fields.");
                    return;
                }

                UserData user = new UserData(username, fullname, email, password);
                if (userDao.checkUser(user)) {
                    JOptionPane.showMessageDialog(userView, "Duplicate user");
                } else if (userDao.signup(user)) {
                    JOptionPane.showMessageDialog(
                            userView,
                            "User created successfully!",
                            "Success",
                            JOptionPane.INFORMATION_MESSAGE
                    );
                    userView.clearFields();
                } else {
                    JOptionPane.showMessageDialog(userView, "User could not be created.");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(userView, "Error adding user: " + ex.getMessage());
            }
        }
    }
}
