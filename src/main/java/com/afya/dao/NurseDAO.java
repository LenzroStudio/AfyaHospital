package com.afya.dao;

import com.afya.models.Nurse;
import com.afya.util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class NurseDAO {
    public static boolean addNurse(Nurse nurse) {
        String sql = "INSERT INTO Nurse (first_name, last_name, department, phone, shift) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, nurse.getFirstName());
            stmt.setString(2, nurse.getLastName());
            stmt.setString(3, nurse.getDepartment());
            stmt.setString(4, nurse.getPhone());
            stmt.setString(5, nurse.getShift());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static Nurse getNurseById(int nurseId) {
        String sql = "SELECT * FROM Nurse WHERE nurse_id=?";
        try (Connection conn = DBUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, nurseId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new Nurse(
                        rs.getInt("nurse_id"),
                        rs.getString("first_name"),
                        rs.getString("last_name"),
                        rs.getString("department"),
                        rs.getString("phone"),
                        rs.getString("shift"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
    
    public static List<Nurse> getAllNurses() {
        List<Nurse> nurses = new ArrayList<>();
        String sql = "SELECT * FROM Nurse";
        try (Connection conn = DBUtil.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Nurse nurse = new Nurse(
                        rs.getInt("nurse_id"),
                        rs.getString("first_name"),
                        rs.getString("last_name"),
                        rs.getString("department"),
                        rs.getString("phone"),
                        rs.getString("shift"));
                nurses.add(nurse);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return nurses;
    }

    public static boolean updateNurse(Nurse nurse) {
        String sql = "UPDATE Nurse SET first_name=?, last_name=?, department=?, phone=?, shift=? WHERE nurse_id=?";
        try (Connection conn = DBUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, nurse.getFirstName());
            stmt.setString(2, nurse.getLastName());
            stmt.setString(3, nurse.getDepartment());
            stmt.setString(4, nurse.getPhone());
            stmt.setString(5, nurse.getShift());
            stmt.setInt(6, nurse.getNurseId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean deleteNurse(int nurseId) {
        String sql = "DELETE FROM Nurse WHERE nurse_id=?";
        try (Connection conn = DBUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, nurseId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}