/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

import java.sql.SQLException;
import javax.swing.JOptionPane;

/**
 *
 * @author Kevin Rai
 */
/**
 * Shows adopters the found-pet reports that an admin has approved.
 */
public final class FoundPets {

    private final view.FoundPets petsView;
    private final String accountEmail;
    private final dao.FoundPetReport foundReportDao = new dao.FoundPetReport();

    public FoundPets(view.FoundPets petsView, String accountEmail) {
        this.petsView = petsView;
        this.accountEmail = accountEmail;
        petsView.addDiscoverPetsListener(event -> openBrowsePets());
        petsView.addReportListener(event -> openReportForm());
    }

    public void open() {
        loadPets();
        petsView.setLocationRelativeTo(null);
        petsView.setVisible(true);
    }

    private void loadPets() {
        try {
            petsView.setPets(foundReportDao.findApproved());
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(petsView,
                    "Could not load the found pets. Check that MySQL is running.",
                    "Database error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openBrowsePets() {
        new controller.BrowsePets(new view.BrowsePets(), accountEmail).open();
        petsView.dispose();
    }

    private void openReportForm() {
        new controller.FoundPetReport(new view.FoundPetReport(), accountEmail).open();
        petsView.dispose();
    }
}
