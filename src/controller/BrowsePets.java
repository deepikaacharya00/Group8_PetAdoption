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

    public BrowsePets(view.BrowsePets browseView) {
        this.browseView = browseView;
        browseView.addPetClickListener(event -> openPetDetail());
    }

    public void open() {
        browseView.setLocationRelativeTo(null);
        browseView.setVisible(true);
    }

    private void openPetDetail() {
        view.PetPhotographManagement petView = new view.PetPhotographManagement();
        new controller.PetPhotograph(petView, "demo@pawconnect.local").open();
        browseView.dispose();
    }
}
