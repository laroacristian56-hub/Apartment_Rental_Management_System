package com.apartmentrentalsystem.main.service;

import com.apartmentrentalsystem.main.model.Payment;
import java.util.List;

public interface PaymentService {
    boolean recordPayment(Payment payment);
    boolean addPayment(Payment payment);
    Payment getPaymentById(int paymentId);
    List<Payment> getPaymentsByInvoiceId(int invoiceId);
    double getTotalPaidForInvoice(int invoiceId);
    List<Payment> getAllPayments();
    boolean updatePayment(Payment payment);
    boolean deletePayment(int paymentId);
}
