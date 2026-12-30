/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

/**
 *
 * @author Kevin
 */
public class BrowsePets {

    private final view.BrowsePets browseView;
    private final String accountEmail;

    /**
     * Opens Browse Pets for a visitor who has not logged in.
     */
    public BrowsePets(view.BrowsePets browseView) {
        this(browseView, null);
    }

    public BrowsePets(view.BrowsePets browseView, String accountEmail) {
        this.browseView = browseView;
        this.accountEmail = accountEmail;
        browseView.addPetClickListener(event -> openPetDetail(event.getActionCommand()));
        browseView.addLostFoundListener(event -> openFoundPets());
    }

    public void open() {
        browseView.setLocationRelativeTo(null);
        browseView.setVisible(true);
    }

    private void openFoundPets() {
        new controller.FoundPets(new view.FoundPets(), accountEmail).open();
        browseView.dispose();
    }

    private void openPetDetail(String petName) {
        model.PetProfile pet = model.PetProfile.find(petName);
        if (pet == null) {
            return;
        }
        view.PetPhotographManagement petView = new view.PetPhotographManagement();
        new controller.PetPhotograph(petView, accountEmail, pet).open();
        browseView.dispose();
    }
}
