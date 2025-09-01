package com.afya.util;

import java.sql.*;

public class DBUtil {
    private static final String DB_URL = "jdbc:mysql://localhost:3306/afya_hms";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "pogba666";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
    }

    // Simple admin authentication (change to hash for production!)
    public static boolean authenticateAdmin(String email, String password) {
        String query = "SELECT * FROM admin WHERE email=? AND password=?";
        try (Connection conn = getConnection();
                PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, email);
            stmt.setString(2, password);
            ResultSet rs = stmt.executeQuery();
            boolean found = rs.next();
            System.out.println("Auth query for email: " + email + ", password: " + password + " => found: " + found);
            return found;
        } catch (SQLException e) {
            System.out.println("SQL Error: " + e.getMessage());
            return false;
        }
    }
}