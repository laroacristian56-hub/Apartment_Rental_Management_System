package com.apartmentrentalsystem.main.repository;

import com.apartmentrentalsystem.main.config.Database;
import com.apartmentrentalsystem.main.model.Payment;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PaymentRepositoryImpl implements PaymentRepository {

    @Override
    public boolean create(Payment payment) {
        String sql = "INSERT INTO payments (invoice_id, recorded_by, amount_paid, payment_method, reference_number) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, payment.getInvoiceId());
            ps.setInt(2, payment.getRecordedBy());
            ps.setDouble(3, payment.getAmountPaid());
            ps.setString(4, payment.getPaymentMethod());
            ps.setString(5, payment.getReferenceNumber());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error saving payment: " + e.getMessage());
            return false;
        }
    }

    @Override
    public Payment findById(int paymentId) {
        String sql = "SELECT * FROM payments WHERE payment_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, paymentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error finding payment: " + e.getMessage());
        }
        return null;
    }

    @Override
    public List<Payment> findByInvoiceId(int invoiceId) {
        List<Payment> list = new ArrayList<>();
        String sql = "SELECT * FROM payments WHERE invoice_id = ? ORDER BY payment_id ASC";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, invoiceId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error loading payments for invoice: " + e.getMessage());
        }
        return list;
    }

    @Override
    public List<Payment> findAll() {
        List<Payment> list = new ArrayList<>();
        String sql = "SELECT * FROM payments ORDER BY payment_id ASC";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.out.println("Error loading payments: " + e.getMessage());
        }
        return list;
    }

    @Override
    public boolean update(Payment payment) {
        String sql = "UPDATE payments SET invoice_id = ?, recorded_by = ?, amount_paid = ?, payment_method = ?, reference_number = ? WHERE payment_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, payment.getInvoiceId());
            ps.setInt(2, payment.getRecordedBy());
            ps.setDouble(3, payment.getAmountPaid());
            ps.setString(4, payment.getPaymentMethod());
            ps.setString(5, payment.getReferenceNumber());
            ps.setInt(6, payment.getPaymentId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error updating payment: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean delete(int paymentId) {
        String sql = "DELETE FROM payments WHERE payment_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, paymentId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error deleting payment: " + e.getMessage());
            return false;
        }
    }

    private Payment mapRow(ResultSet rs) throws SQLException {
        return new Payment(
            rs.getInt("payment_id"),
            rs.getInt("invoice_id"),
            rs.getInt("recorded_by"),
            rs.getDouble("amount_paid"),
            rs.getString("payment_method"),
            rs.getString("reference_number"),
            rs.getTimestamp("payment_date")
        );
    }
}
