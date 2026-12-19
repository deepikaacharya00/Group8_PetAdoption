package group8_petadoption;

import javax.swing.SwingUtilities;

public class Group8_PetAdoption {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new controller.Login(new view.Login()).open();
        });
    }
}
