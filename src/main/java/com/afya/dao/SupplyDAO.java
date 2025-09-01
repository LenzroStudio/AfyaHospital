package com.afya.dao;

import com.afya.models.Supply;
import com.afya.util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SupplyDAO {
    public static boolean addSupply(Supply supply) {
        String sql = "INSERT INTO Supply (name, category, quantity_available, expiry_date) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, supply.getName());
            stmt.setString(2, supply.getCategory());
            stmt.setInt(3, supply.getQuantityAvailable());
            stmt.setString(4, supply.getExpiryDate());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static Supply getSupplyById(int supplyId) {
        String sql = "SELECT * FROM Supply WHERE supply_id=?";
        try (Connection conn = DBUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, supplyId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new Supply(
                        rs.getInt("supply_id"),
                        rs.getString("name"),
                        rs.getString("category"),
                        rs.getInt("quantity_available"),
                        rs.getString("expiry_date"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public static List<Supply> getAllSupplies() {
        List<Supply> supplies = new ArrayList<>();
        String sql = "SELECT * FROM Supply";
        try (Connection conn = DBUtil.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Supply supply = new Supply(
                        rs.getInt("supply_id"),
                        rs.getString("name"),
                        rs.getString("category"),
                        rs.getInt("quantity_available"),
                        rs.getString("expiry_date"));
                supplies.add(supply);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return supplies;
    }

    public static boolean updateSupply(Supply supply) {
        String sql = "UPDATE Supply SET name=?, category=?, quantity_available=?, expiry_date=? WHERE supply_id=?";
        try (Connection conn = DBUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, supply.getName());
            stmt.setString(2, supply.getCategory());
            stmt.setInt(3, supply.getQuantityAvailable());
            stmt.setString(4, supply.getExpiryDate());
            stmt.setInt(5, supply.getSupplyId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean deleteSupply(int supplyId) {
        String sql = "DELETE FROM Supply WHERE supply_id=?";
        try (Connection conn = DBUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, supplyId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}