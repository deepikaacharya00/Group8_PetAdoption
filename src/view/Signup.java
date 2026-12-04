package view;

import java.awt.GridLayout;
import java.awt.event.ActionListener;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

public class Signup extends JFrame {

    private final JTextField usernameField = new JTextField();
    private final JTextField fullnameField = new JTextField();
    private final JTextField emailField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();
    private final JButton addUserButton = new JButton("Create Account");

    public Signup() {
        setTitle("PawConnect - Create Account");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel panel = new JPanel(new GridLayout(5, 2, 8, 8));
        panel.add(new JLabel("Username"));
        panel.add(usernameField);
        panel.add(new JLabel("Full name"));
        panel.add(fullnameField);
        panel.add(new JLabel("Email"));
        panel.add(emailField);
        panel.add(new JLabel("Password"));
        panel.add(passwordField);
        panel.add(new JLabel());
        panel.add(addUserButton);

        setContentPane(panel);
        pack();
        setLocationRelativeTo(null);
    }

    public JTextField getUsernameField() { return usernameField; }
    public JTextField getFullnameField() { return fullnameField; }
    public JTextField getEmailField() { return emailField; }
    public JPasswordField getPasswordField() { return passwordField; }

    public void addAddUserListener(ActionListener listener) {
        addUserButton.addActionListener(listener);
    }

    public void clearFields() {
        usernameField.setText("");
        fullnameField.setText("");
        emailField.setText("");
        passwordField.setText("");
    }
}
