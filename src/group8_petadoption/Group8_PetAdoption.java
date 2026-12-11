package group8_petadoption;

import javax.swing.SwingUtilities;

public class Group8_PetAdoption {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            view.LostPetReport reportView = new view.LostPetReport();
            new controller.LostPetReportController(reportView);

            javax.swing.JFrame frame = new javax.swing.JFrame("PawConnect - Lost Pet Report");
            frame.setDefaultCloseOperation(javax.swing.JFrame.EXIT_ON_CLOSE);
            frame.setContentPane(reportView);
            frame.setSize(760, 760);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
