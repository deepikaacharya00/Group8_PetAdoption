package group8_petadoption;

import javax.swing.SwingUtilities;

public class Group8_PetAdoption {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            view.Login loginView = new view.Login();
            new controller.Login(loginView).open();
        });
    }
}