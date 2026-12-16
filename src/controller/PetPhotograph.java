package controller;

import java.awt.Cursor;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.lang.reflect.Field;
import java.sql.SQLException;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JOptionPane;

public final class PetPhotograph {
    private final view.PetPhotograph petView;
    private final String accountEmail;
    private final dao.PetPhotograph petDao = new dao.PetPhotograph();
    private JFrame frame;

    public PetPhotograph(view.PetPhotograph petView, String accountEmail) {
        this.petView = petView;
        this.accountEmail = accountEmail;
        bindClick("jLabel15", this::requestShelterContact);
        bindClick("jLabel21", this::saveFavourite);
    }

    public void open() {
        frame = new JFrame("PawConnect - Pet Photograph");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setContentPane(petView);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    /** Opens the pet page directly; account actions still require a live PawConnect database. */
    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(() ->
                new PetPhotograph(new view.PetPhotograph(), "demo@pawconnect.local").open());
    }

    private void bindClick(String fieldName, Runnable action) {
        try {
            Field field = petView.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            Object value = field.get(petView);
            if (!(value instanceof JComponent)) {
                throw new IllegalStateException(fieldName + " is not a Swing component.");
            }
            JComponent link = (JComponent) value;
            link.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            link.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent event) {
                    action.run();
                }
            });
        } catch (ReflectiveOperationException ex) {
            throw new IllegalStateException("Could not connect pet-photo control: " + fieldName, ex);
        }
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

    private void showDatabaseError() {
        JOptionPane.showMessageDialog(petView,
                "Could not save this request. Check that MySQL is running and try again.",
                "Database error", JOptionPane.ERROR_MESSAGE);
    }
}
