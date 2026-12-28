package com.apartmentrentalsystem.main.repository;

import com.apartmentrentalsystem.main.model.Payment;
import java.util.List;

public interface PaymentRepository {
    boolean create(Payment payment);
    Payment findById(int paymentId);
    List<Payment> findByInvoiceId(int invoiceId);
    List<Payment> findAll();
    boolean update(Payment payment);
    boolean delete(int paymentId);
}
