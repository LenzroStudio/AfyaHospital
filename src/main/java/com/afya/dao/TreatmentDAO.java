package com.afya.dao;

import com.afya.models.Treatment;
import com.afya.util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TreatmentDAO {
    public static boolean addTreatment(Treatment treatment) {
        String sql = "INSERT INTO Treatment (patient_id, doctor_id, nurse_id, diagnosis, treatment_details, issue_date, return_date) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, treatment.getPatientId());
            stmt.setInt(2, treatment.getDoctorId());
            stmt.setInt(3, treatment.getNurseId());
            stmt.setString(4, treatment.getDiagnosis());
            stmt.setString(5, treatment.getTreatmentDetails());
            stmt.setString(6, treatment.getIssueDate());
            stmt.setString(7, treatment.getReturnDate());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static List<Treatment> getAllTreatments() {
        List<Treatment> treatments = new ArrayList<>();
        String sql = "SELECT * FROM Treatment";
        try (Connection conn = DBUtil.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Treatment treatment = new Treatment(
                        rs.getInt("treatment_id"),
                        rs.getInt("patient_id"),
                        rs.getInt("doctor_id"),
                        rs.getInt("nurse_id"),
                        rs.getString("diagnosis"),
                        rs.getString("treatment_details"),
                        rs.getString("issue_date"),
                        rs.getString("return_date"));
                treatments.add(treatment);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return treatments;
    }

    public static boolean updateTreatment(Treatment treatment) {
        String sql = "UPDATE Treatment SET patient_id=?, doctor_id=?, nurse_id=?, diagnosis=?, treatment_details=?, issue_date=?, return_date=? WHERE treatment_id=?";
        try (Connection conn = DBUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, treatment.getPatientId());
            stmt.setInt(2, treatment.getDoctorId());
            stmt.setInt(3, treatment.getNurseId());
            stmt.setString(4, treatment.getDiagnosis());
            stmt.setString(5, treatment.getTreatmentDetails());
            stmt.setString(6, treatment.getIssueDate());
            stmt.setString(7, treatment.getReturnDate());
            stmt.setInt(8, treatment.getTreatmentId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean deleteTreatment(int treatmentId) {
        String sql = "DELETE FROM Treatment WHERE treatment_id=?";
        try (Connection conn = DBUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, treatmentId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}