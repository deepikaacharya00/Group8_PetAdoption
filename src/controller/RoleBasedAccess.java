/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

import dao.UserDao;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import model.UserRole;

/**
 *
 * @author Kevin Rai
 */
/**
 * Lets an admin see every account and change its role.
 */
public final class RoleBasedAccess {

    private final view.RoleBasedAccess roleView;
    private final String adminEmail;
    private final UserDao userDao = new UserDao();

    public RoleBasedAccess(view.RoleBasedAccess roleView, String adminEmail) {
        this.roleView = roleView;
        this.adminEmail = adminEmail;
        roleView.addDashboardListener(event -> openDashboard());
        roleView.addReportsListener(event -> openReports());
        roleView.addMakeAdminListener(event -> changeRole(UserRole.ADMIN));
        roleView.addMakeAdopterListener(event -> changeRole(UserRole.ADOPTER));
    }

    public void open() {
        loadAccounts();
        roleView.setLocationRelativeTo(null);
        roleView.setVisible(true);
    }

    private void openDashboard() {
        new controller.AdminSummaryDashboard(new view.AdminSummaryDashboard(), adminEmail).open();
        roleView.dispose();
    }

    private void openReports() {
        new controller.ReportManagementAndStatusHistory(
                new view.ReportManagementAndStatusHistory(), adminEmail).open();
        roleView.dispose();
    }

    private void loadAccounts() {
        try {
            roleView.setAccounts(userDao.findAccounts());
        } catch (SQLException ex) {
            showDatabaseError();
        }
    }

    private void changeRole(UserRole newRole) {
        String userEmail = roleView.getSelectedEmail();
        if (userEmail == null) {
            JOptionPane.showMessageDialog(roleView, "Select a user first.");
            return;
        }
        if (userEmail.equalsIgnoreCase(adminEmail)) {
            JOptionPane.showMessageDialog(roleView, "You cannot change your own role.");
            return;
        }
        try {
            if (userDao.changeRole(adminEmail, userEmail, newRole)) {
                loadAccounts();
                JOptionPane.showMessageDialog(roleView, userEmail + " is now " + newRole + ".");
            } else {
                JOptionPane.showMessageDialog(roleView, "Could not change this user's role.");
            }
        } catch (SQLException ex) {
            showDatabaseError();
        }
    }

    private void showDatabaseError() {
        JOptionPane.showMessageDialog(roleView,
                "Could not reach the database. Check that MySQL is running.",
                "Database error", JOptionPane.ERROR_MESSAGE);
    }
}
