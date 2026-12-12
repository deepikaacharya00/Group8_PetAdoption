package group8_petadoption;

import javax.swing.SwingUtilities;

public class Group8_PetAdoption {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            view.LostPetReport lostReportView = new view.LostPetReport();
            view.FoundPetReport foundReportView = new view.FoundPetReport();
            new controller.LostPetReportController(lostReportView);
            new controller.FoundPetReport(foundReportView);

            javax.swing.JTabbedPane reportTabs = new javax.swing.JTabbedPane();
            reportTabs.addTab("Lost Pet Report", lostReportView);
            reportTabs.addTab("Found Pet Report", foundReportView);

            javax.swing.JFrame frame = new javax.swing.JFrame("PawConnect - Pet Reports");
            frame.setDefaultCloseOperation(javax.swing.JFrame.EXIT_ON_CLOSE);
            frame.setContentPane(reportTabs);
            frame.setSize(800, 780);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
