package controller;

import java.sql.SQLException;
import javax.swing.JOptionPane;

public final class PetPhotograph {
    private final view.PetPhotographManagement petView;
    private final String accountEmail;
    private final dao.PetPhotograph petDao = new dao.PetPhotograph();

    public PetPhotograph(view.PetPhotographManagement petView, String accountEmail) {
        this.petView = petView;
        this.accountEmail = accountEmail;
        petView.addSaveFavouriteListener(event -> saveFavourite());
        petView.addRequestShelterContactListener(event -> requestShelterContact());
        petView.addApplyToAdoptListener(event -> applyToAdopt());
    }

    public void open() {
        petView.setLocationRelativeTo(null);
        petView.setVisible(true);
    }

    /** Opens the pet page directly; account actions still require a live PawConnect database. */
    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(() ->
                new PetPhotograph(new view.PetPhotographManagement(),
                        "demo@pawconnect.local").open());
    }

    private void saveFavourite() {
        try {
            boolean saved = petDao.saveFavourite(accountEmail, "Bruno");
            String message = saved
                    ? "Bruno has been saved to your favourites."
                    : "Bruno is already in your favourites.";
            JOptionPane.showMessageDialog(petView, message,
                    "PawConnect favourites", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException ex) {
            showDatabaseError();
        }
    }

    private void requestShelterContact() {
        try {
            boolean saved = petDao.requestShelterContact(accountEmail, "Bruno");
            String message = saved
                    ? "Your request about Bruno was saved for the PawConnect shelter."
                    : "A shelter-contact request for Bruno is already saved.";
            JOptionPane.showMessageDialog(petView, message,
                    "Shelter contact", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException ex) {
            showDatabaseError();
        }
    }

    private void applyToAdopt() {
        JOptionPane.showMessageDialog(petView,
                "The adoption application for Bruno is not connected to a form yet.",
                "Apply to adopt", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showDatabaseError() {
        JOptionPane.showMessageDialog(petView,
                "Could not save this request. Check that MySQL is running and try again.",
                "Database error", JOptionPane.ERROR_MESSAGE);
    }
}
