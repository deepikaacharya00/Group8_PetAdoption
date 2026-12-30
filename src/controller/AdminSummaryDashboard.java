package controller;

/**
 * Opens the admin dashboard. Only {@link Login} should open it, for an admin
 * account.
 */
public final class AdminSummaryDashboard {

    private final view.AdminSummaryDashboard dashboardView;
    private final String adminEmail;

    public AdminSummaryDashboard(view.AdminSummaryDashboard dashboardView, String adminEmail) {
        this.dashboardView = dashboardView;
        this.adminEmail = adminEmail;
        dashboardView.addUserManagementListener(event -> openUserManagement());
        dashboardView.addReportsListener(event -> openReports());
        dashboardView.addLostAndFoundListener(event -> openReports());
        dashboardView.addLogoutListener(event -> logout());
    }

    public void open() {
        dashboardView.setLocationRelativeTo(null);
        dashboardView.setVisible(true);
    }

    private void openUserManagement() {
        new controller.RoleBasedAccess(new view.RoleBasedAccess(), adminEmail).open();
        dashboardView.dispose();
    }

    private void openReports() {
        new controller.ReportManagementAndStatusHistory(
                new view.ReportManagementAndStatusHistory(), adminEmail).open();
        dashboardView.dispose();
    }

    private void logout() {
        new controller.Login(new view.Login()).open();
        dashboardView.dispose();
    }
}
