package org.clinique.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseUtil {
    public static Connection getConnection() throws SQLException {
        String url = System.getenv("CLINIC_DB_URL");
        String user = System.getenv("CLINIC_DB_USER");
        String password = System.getenv("CLINIC_DB_PASSWORD");
        if (url == null || !url.startsWith("jdbc:mysql://") || user == null || user.isBlank()
                || password == null || password.isBlank()) {
            throw new SQLException("Local demo database configuration missing.");
        }
        return DriverManager.getConnection(url, user, password);
    }
}
