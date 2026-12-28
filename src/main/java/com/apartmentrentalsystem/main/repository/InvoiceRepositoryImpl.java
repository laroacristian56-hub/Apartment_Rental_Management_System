package com.apartmentrentalsystem.main.repository;

import com.apartmentrentalsystem.main.config.Database;
import com.apartmentrentalsystem.main.model.Invoice;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class InvoiceRepositoryImpl implements InvoiceRepository {

    @Override
    public boolean create(Invoice inv) {
        String sql = "INSERT INTO invoices (lease_id, billing_month, due_date, rent_amount, utility_fee, late_fee, total_due, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, inv.getLeaseId());
            ps.setString(2, inv.getBillingMonth());
            ps.setString(3, inv.getDueDate());
            ps.setDouble(4, inv.getRentAmount());
            ps.setDouble(5, inv.getUtilityFee());
            ps.setDouble(6, inv.getLateFee());
            ps.setDouble(7, inv.getTotalDue());
            ps.setString(8, inv.getStatus());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error saving invoice: " + e.getMessage());
            return false;
        }
    }

    @Override
    public Invoice findById(int invoiceId) {
        String sql = "SELECT * FROM invoices WHERE invoice_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, invoiceId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error finding invoice: " + e.getMessage());
        }
        return null;
    }

    @Override
    public List<Invoice> findByTenantId(int tenantId) {
        List<Invoice> list = new ArrayList<>();
        String sql = "SELECT i.* FROM invoices i JOIN leases l ON i.lease_id = l.lease_id WHERE l.tenant_id = ? ORDER BY i.invoice_id ASC";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, tenantId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error loading tenant invoices: " + e.getMessage());
        }
        return list;
    }

    @Override
    public List<Invoice> findAll() {
        List<Invoice> list = new ArrayList<>();
        String sql = "SELECT * FROM invoices ORDER BY invoice_id ASC";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.out.println("Error loading invoices: " + e.getMessage());
        }
        return list;
    }

    @Override
    public boolean update(Invoice inv) {
        String sql = "UPDATE invoices SET lease_id = ?, billing_month = ?, due_date = ?, rent_amount = ?, utility_fee = ?, late_fee = ?, total_due = ?, status = ? WHERE invoice_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, inv.getLeaseId());
            ps.setString(2, inv.getBillingMonth());
            ps.setString(3, inv.getDueDate());
            ps.setDouble(4, inv.getRentAmount());
            ps.setDouble(5, inv.getUtilityFee());
            ps.setDouble(6, inv.getLateFee());
            ps.setDouble(7, inv.getTotalDue());
            ps.setString(8, inv.getStatus());
            ps.setInt(9, inv.getInvoiceId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error updating invoice: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean delete(int invoiceId) {
        String sql = "DELETE FROM invoices WHERE invoice_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, invoiceId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error deleting invoice: " + e.getMessage());
            return false;
        }
    }

    private Invoice mapRow(ResultSet rs) throws SQLException {
        Invoice inv = new Invoice(
            rs.getInt("invoice_id"),
            rs.getInt("lease_id"),
            rs.getString("billing_month"),
            rs.getString("due_date"),
            rs.getDouble("rent_amount"),
            rs.getDouble("utility_fee"),
            rs.getDouble("late_fee"),
            rs.getDouble("total_due"),
            rs.getString("status")
        );
        inv.setCreatedAt(rs.getString("created_at"));
        return inv;
    }
}
