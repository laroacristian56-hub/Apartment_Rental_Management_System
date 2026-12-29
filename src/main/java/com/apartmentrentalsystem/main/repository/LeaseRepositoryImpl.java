package com.apartmentrentalsystem.main.repository;

import com.apartmentrentalsystem.main.config.Database;
import com.apartmentrentalsystem.main.model.Lease;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class LeaseRepositoryImpl implements LeaseRepository {

    @Override
    public boolean create(Lease lease) {
        String sql = "INSERT INTO leases (unit_id, tenant_id, start_date, end_date, agreed_rent, security_deposit, status) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, lease.getUnitId());
            ps.setInt(2, lease.getTenantId());
            ps.setString(3, lease.getStartDate());
            ps.setString(4, lease.getEndDate());
            ps.setDouble(5, lease.getAgreedRent());
            ps.setDouble(6, lease.getSecurityDeposit());
            ps.setString(7, lease.getStatus());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error saving lease: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean createAndOccupyAvailableUnit(Lease lease) {
        String claimUnitSql = "UPDATE units SET status = 'OCCUPIED' WHERE unit_id = ? AND status = 'AVAILABLE'";
        String insertLeaseSql = "INSERT INTO leases (unit_id, tenant_id, start_date, end_date, agreed_rent, security_deposit, status) VALUES (?, ?, ?, ?, ?, ?, ?)";
        String lockTenantSql = "SELECT user_id FROM users WHERE user_id = ? FOR UPDATE";
        String activeLeaseSql = "SELECT lease_id FROM leases WHERE tenant_id = ? AND UPPER(status) = 'ACTIVE' LIMIT 1";

        try (Connection conn = Database.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // Serialize lease creation for the same tenant so concurrent requests
                // cannot both pass the active-lease check.
                try (PreparedStatement lockTenant = conn.prepareStatement(lockTenantSql)) {
                    lockTenant.setInt(1, lease.getTenantId());
                    try (ResultSet tenant = lockTenant.executeQuery()) {
                        if (!tenant.next()) {
                            conn.rollback();
                            return false;
                        }
                    }
                }
                try (PreparedStatement activeLease = conn.prepareStatement(activeLeaseSql)) {
                    activeLease.setInt(1, lease.getTenantId());
                    try (ResultSet active = activeLease.executeQuery()) {
                        if (active.next()) {
                            conn.rollback();
                            return false;
                        }
                    }
                }

                try (PreparedStatement claim = conn.prepareStatement(claimUnitSql)) {
                    claim.setInt(1, lease.getUnitId());
                    if (claim.executeUpdate() != 1) {
                        conn.rollback();
                        return false;
                    }
                }

                try (PreparedStatement insert = conn.prepareStatement(insertLeaseSql)) {
                    insert.setInt(1, lease.getUnitId());
                    insert.setInt(2, lease.getTenantId());
                    insert.setString(3, lease.getStartDate());
                    insert.setString(4, lease.getEndDate());
                    insert.setDouble(5, lease.getAgreedRent());
                    insert.setDouble(6, lease.getSecurityDeposit());
                    insert.setString(7, lease.getStatus());
                    if (insert.executeUpdate() != 1) {
                        conn.rollback();
                        return false;
                    }
                }

                conn.commit();
                return true;
            } catch (SQLException e) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }
                throw e;
            }
        } catch (SQLException e) {
            System.out.println("Error creating lease: " + e.getMessage());
            return false;
        }
    }

    @Override
    public Lease findById(int leaseId) {
        String sql = "SELECT * FROM leases WHERE lease_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, leaseId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error finding lease: " + e.getMessage());
        }
        return null;
    }

    @Override
    public List<Lease> findByTenantId(int tenantId) {
        List<Lease> list = new ArrayList<>();
        String sql = "SELECT * FROM leases WHERE tenant_id = ? ORDER BY lease_id ASC";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, tenantId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error loading tenant leases: " + e.getMessage());
        }
        return list;
    }

    @Override
    public List<Lease> findAll() {
        List<Lease> list = new ArrayList<>();
        String sql = "SELECT * FROM leases ORDER BY lease_id ASC";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.out.println("Error loading leases: " + e.getMessage());
        }
        return list;
    }

    @Override
    public boolean update(Lease lease) {
        String sql = "UPDATE leases SET unit_id = ?, tenant_id = ?, start_date = ?, end_date = ?, agreed_rent = ?, security_deposit = ?, status = ? WHERE lease_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, lease.getUnitId());
            ps.setInt(2, lease.getTenantId());
            ps.setString(3, lease.getStartDate());
            ps.setString(4, lease.getEndDate());
            ps.setDouble(5, lease.getAgreedRent());
            ps.setDouble(6, lease.getSecurityDeposit());
            ps.setString(7, lease.getStatus());
            ps.setInt(8, lease.getLeaseId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error updating lease: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean delete(int leaseId) {
        String sql = "DELETE FROM leases WHERE lease_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, leaseId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error deleting lease: " + e.getMessage());
            return false;
        }
    }

    private Lease mapRow(ResultSet rs) throws SQLException {
        Lease lease = new Lease(
            rs.getInt("lease_id"),
            rs.getInt("unit_id"),
            rs.getInt("tenant_id"),
            rs.getString("start_date"),
            rs.getString("end_date"),
            rs.getDouble("agreed_rent"),
            rs.getDouble("security_deposit"),
            rs.getString("status")
        );
        lease.setCreatedAt(rs.getString("created_at"));
        return lease;
    }
}
