package com.apartmentrentalsystem.main.repository;

import com.apartmentrentalsystem.main.config.Database;
import com.apartmentrentalsystem.main.model.Unit;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UnitRepositoryImpl implements UnitRepository {

    @Override
    public boolean create(Unit unit) {
        String sql = "INSERT INTO units (unit_number, floor_number, unit_type, monthly_rent, status, notes) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, unit.getUnitNumber());
            ps.setInt(2, unit.getFloorNumber());
            ps.setString(3, unit.getUnitType());
            ps.setDouble(4, unit.getMonthlyRent());
            ps.setString(5, unit.getStatus());
            ps.setString(6, unit.getNotes());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error saving unit: " + e.getMessage());
            return false;
        }
    }

    @Override
    public Unit findById(int unitId) {
        String sql = "SELECT * FROM units WHERE unit_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, unitId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error finding unit: " + e.getMessage());
        }
        return null;
    }

    @Override
    public List<Unit> findAll() {
        List<Unit> list = new ArrayList<>();
        String sql = "SELECT * FROM units ORDER BY unit_id ASC";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.out.println("Error loading units: " + e.getMessage());
        }
        return list;
    }

    @Override
    public boolean update(Unit unit) {
        String sql = "UPDATE units SET unit_number = ?, floor_number = ?, unit_type = ?, monthly_rent = ?, status = ?, notes = ? WHERE unit_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, unit.getUnitNumber());
            ps.setInt(2, unit.getFloorNumber());
            ps.setString(3, unit.getUnitType());
            ps.setDouble(4, unit.getMonthlyRent());
            ps.setString(5, unit.getStatus());
            ps.setString(6, unit.getNotes());
            ps.setInt(7, unit.getUnitId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error updating unit: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean delete(int unitId) {
        String sql = "DELETE FROM units WHERE unit_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, unitId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error deleting unit: " + e.getMessage());
            return false;
        }
    }

    private Unit mapRow(ResultSet rs) throws SQLException {
        return new Unit(
            rs.getInt("unit_id"),
            rs.getString("unit_number"),
            rs.getInt("floor_number"),
            rs.getString("unit_type"),
            rs.getDouble("monthly_rent"),
            rs.getString("status"),
            rs.getString("notes")
        );
    }
}
