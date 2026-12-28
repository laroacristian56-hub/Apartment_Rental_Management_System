package com.apartmentrentalsystem.main.repository;

import com.apartmentrentalsystem.main.config.Database;
import com.apartmentrentalsystem.main.model.MaintenanceRequest;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class MaintenanceRequestRepositoryImpl implements MaintenanceRequestRepository {

    @Override
    public boolean create(MaintenanceRequest request) {
        String sql = "INSERT INTO maintenance_requests (unit_id, tenant_id, assigned_to, title, description, priority, status, resolution_note) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, request.getUnitId());
            ps.setInt(2, request.getTenantId());
            ps.setObject(3, request.getAssignedTo(), Types.INTEGER);
            ps.setString(4, request.getTitle());
            ps.setString(5, request.getDescription());
            ps.setString(6, request.getPriority());
            ps.setString(7, request.getStatus());
            ps.setString(8, request.getResolutionNote());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error saving maintenance request: " + e.getMessage());
            return false;
        }
    }

    @Override
    public MaintenanceRequest findById(int requestId) {
        String sql = "SELECT * FROM maintenance_requests WHERE request_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, requestId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error finding maintenance request: " + e.getMessage());
        }
        return null;
    }

    @Override
    public List<MaintenanceRequest> findByTenantId(int tenantId) {
        List<MaintenanceRequest> list = new ArrayList<>();
        String sql = "SELECT * FROM maintenance_requests WHERE tenant_id = ? ORDER BY request_id ASC";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, tenantId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error loading tenant maintenance requests: " + e.getMessage());
        }
        return list;
    }

    @Override
    public List<MaintenanceRequest> findAll() {
        List<MaintenanceRequest> list = new ArrayList<>();
        String sql = "SELECT * FROM maintenance_requests ORDER BY request_id ASC";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.out.println("Error loading maintenance requests: " + e.getMessage());
        }
        return list;
    }

    @Override
    public boolean update(MaintenanceRequest request) {
        String sql = "UPDATE maintenance_requests SET unit_id = ?, tenant_id = ?, assigned_to = ?, title = ?, description = ?, priority = ?, status = ?, resolution_note = ? WHERE request_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, request.getUnitId());
            ps.setInt(2, request.getTenantId());
            ps.setObject(3, request.getAssignedTo(), Types.INTEGER);
            ps.setString(4, request.getTitle());
            ps.setString(5, request.getDescription());
            ps.setString(6, request.getPriority());
            ps.setString(7, request.getStatus());
            ps.setString(8, request.getResolutionNote());
            ps.setInt(9, request.getRequestId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error updating maintenance request: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean delete(int requestId) {
        String sql = "DELETE FROM maintenance_requests WHERE request_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, requestId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error deleting maintenance request: " + e.getMessage());
            return false;
        }
    }

    private MaintenanceRequest mapRow(ResultSet rs) throws SQLException {
        int rawAssignedTo = rs.getInt("assigned_to");
        Integer assignedTo = rs.wasNull() ? null : rawAssignedTo;

        MaintenanceRequest req = new MaintenanceRequest(
            rs.getInt("request_id"),
            rs.getInt("unit_id"),
            rs.getInt("tenant_id"),
            assignedTo,
            rs.getString("title"),
            rs.getString("description"),
            rs.getString("priority"),
            rs.getString("status"),
            rs.getString("resolution_note")
        );
        req.setCreatedAt(rs.getString("created_at"));
        req.setUpdatedAt(rs.getString("updated_at"));
        return req;
    }
}
