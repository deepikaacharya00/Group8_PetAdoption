/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import javax.swing.JOptionPane;
import model.FoundPet;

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
    private final dao.LostPetReportDao lostReportDao = new dao.LostPetReportDao();

    public FoundPets(view.FoundPets petsView, String accountEmail) {
        this.petsView = petsView;
        this.accountEmail = accountEmail;
        petsView.addDiscoverPetsListener(event -> openBrowsePets());
        petsView.addReportListener(event -> openReportForm());
        petsView.addLostListener(event -> openLostForm());
    }

    public void open() {
        loadPets();
        petsView.setLocationRelativeTo(null);
        petsView.setVisible(true);
    }

    private void loadPets() {
        try {
            List<FoundPet> pets = new ArrayList<>(foundReportDao.findApproved());
            pets.addAll(lostReportDao.findApproved());
            pets.sort(Comparator.comparing(FoundPet::foundOn).reversed());
            petsView.setPets(pets);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(petsView,
                    "Could not load the pets. Check that MySQL is running.",
                    "Database error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openBrowsePets() {
        new controller.BrowsePets(new view.BrowsePets(), accountEmail).open();
        petsView.dispose();
    }

    private void openLostForm() {
        new controller.LostPetReportController(new view.LostPetReport(), accountEmail).open();
    }

    private void openReportForm() {
        new controller.FoundPetReport(new view.FoundPetReport(), accountEmail).open();
        petsView.dispose();
    }
}
