package dao;

import java.sql.SQLException;

public final class ResetPassword {
    private final UserDao users = new UserDao();

    public boolean changePassword(String email, char[] currentPassword,
            char[] newPassword) throws SQLException {
        return users.changePassword(email, currentPassword, newPassword);
    }
}
