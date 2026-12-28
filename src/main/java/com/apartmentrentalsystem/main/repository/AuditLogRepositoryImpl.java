package com.apartmentrentalsystem.main.repository;

import com.apartmentrentalsystem.main.config.Database;
import com.apartmentrentalsystem.main.model.AuditLog;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class AuditLogRepositoryImpl implements AuditLogRepository {

    @Override
    public boolean create(AuditLog log) {
        String sql = "INSERT INTO audit_logs (user_id, action, details) VALUES (?, ?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, log.getUserId(), Types.INTEGER);
            ps.setString(2, log.getAction());
            ps.setString(3, log.getDetails());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error saving audit log: " + e.getMessage());
            return false;
        }
    }

    @Override
    public AuditLog findById(int logId) {
        String sql = "SELECT * FROM audit_logs WHERE log_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, logId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error finding audit log: " + e.getMessage());
        }
        return null;
    }

    @Override
    public List<AuditLog> findAll() {
        List<AuditLog> list = new ArrayList<>();
        String sql = "SELECT * FROM audit_logs ORDER BY log_id DESC";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.out.println("Error loading audit logs: " + e.getMessage());
        }
        return list;
    }

    @Override
    public boolean update(AuditLog log) {
        String sql = "UPDATE audit_logs SET user_id = ?, action = ?, details = ? WHERE log_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, log.getUserId(), Types.INTEGER);
            ps.setString(2, log.getAction());
            ps.setString(3, log.getDetails());
            ps.setInt(4, log.getLogId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error updating audit log: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean delete(int logId) {
        String sql = "DELETE FROM audit_logs WHERE log_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, logId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error deleting audit log: " + e.getMessage());
            return false;
        }
    }

    private AuditLog mapRow(ResultSet rs) throws SQLException {
        int rawUserId = rs.getInt("user_id");
        Integer userId = rs.wasNull() ? null : rawUserId;

        return new AuditLog(
            rs.getInt("log_id"),
            userId,
            rs.getString("action"),
            rs.getString("details"),
            rs.getTimestamp("created_at")
        );
    }
}
