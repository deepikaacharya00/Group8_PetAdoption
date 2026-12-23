package controller;

import java.awt.EventQueue;
import javax.swing.JFrame;

/** Opens the existing Adoption Listing screen without changing its design. */
public final class AdoptionListing {

    private AdoptionListing() {
    }

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            JFrame frame = new JFrame("PawConnect - Adoption Listing");
            frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            frame.setContentPane(new view.AdoptionListing());
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
