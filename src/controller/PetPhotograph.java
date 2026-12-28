package controller;

import java.sql.SQLException;
import javax.swing.JOptionPane;

public final class PetPhotograph {
    private final view.PetPhotographManagement petView;
    private final String accountEmail;
    private final String petName;
    private final dao.PetPhotograph petDao = new dao.PetPhotograph();

    /** Shows Bruno, the pet the form is designed around. */
    public PetPhotograph(view.PetPhotographManagement petView, String accountEmail) {
        this(petView, accountEmail, model.PetProfile.find("Bruno"));
    }

    /** @param accountEmail the logged-in user's email, or null for a visitor. */
    public PetPhotograph(view.PetPhotographManagement petView, String accountEmail,
            model.PetProfile pet) {
        this.petView = petView;
        this.accountEmail = accountEmail;
        this.petName = pet.getName();
        petView.showPet(pet);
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

    private boolean isLoggedIn() {
        if (accountEmail != null && !accountEmail.isBlank()) {
            return true;
        }
        JOptionPane.showMessageDialog(petView,
                "Log in to your PawConnect account to do this.",
                "Log in needed", JOptionPane.INFORMATION_MESSAGE);
        return false;
    }

    private void saveFavourite() {
        if (!isLoggedIn()) {
            return;
        }
        try {
            boolean saved = petDao.saveFavourite(accountEmail, petName);
            String message = saved
                    ? petName + " has been saved to your favourites."
                    : petName + " is already in your favourites.";
            JOptionPane.showMessageDialog(petView, message,
                    "PawConnect favourites", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException ex) {
            showDatabaseError();
        }
    }

    private void requestShelterContact() {
        if (!isLoggedIn()) {
            return;
        }
        try {
            boolean saved = petDao.requestShelterContact(accountEmail, petName);
            String message = saved
                    ? "Your request about " + petName + " was saved for the PawConnect shelter."
                    : "A shelter-contact request for " + petName + " is already saved.";
            JOptionPane.showMessageDialog(petView, message,
                    "Shelter contact", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException ex) {
            showDatabaseError();
        }
    }

    private void applyToAdopt() {
        JOptionPane.showMessageDialog(petView,
                "The adoption application for " + petName + " is not connected to a form yet.",
                "Apply to adopt", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showDatabaseError() {
        JOptionPane.showMessageDialog(petView,
                "Could not save this request. Check that MySQL is running and try again.",
                "Database error", JOptionPane.ERROR_MESSAGE);
    }
}
