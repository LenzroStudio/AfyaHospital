package com.afya.dao;

import com.afya.models.SupplyUsage;
import com.afya.util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SupplyUsageDAO {
    public static boolean addUsage(SupplyUsage usage) {
        String sql = "INSERT INTO SupplyUsage (supply_id, user_type, user_id, quantity_used, usage_date) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, usage.getSupplyId());
            stmt.setString(2, usage.getUserType());
            stmt.setInt(3, usage.getUserId());
            stmt.setInt(4, usage.getQuantityUsed());
            stmt.setString(5, usage.getUsageDate());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static List<SupplyUsage> getAllUsages() {
        List<SupplyUsage> usages = new ArrayList<>();
        String sql = "SELECT * FROM SupplyUsage";
        try (Connection conn = DBUtil.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                SupplyUsage usage = new SupplyUsage(
                        rs.getInt("usage_id"),
                        rs.getInt("supply_id"),
                        rs.getString("user_type"),
                        rs.getInt("user_id"),
                        rs.getInt("quantity_used"),
                        rs.getString("usage_date"));
                usages.add(usage);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return usages;
    }

    // Optionally add filtering by supply, user, date etc.
}