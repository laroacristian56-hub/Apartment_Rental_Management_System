package com.apartmentrentalsystem.main.service;

import com.apartmentrentalsystem.main.model.Invoice;
import com.apartmentrentalsystem.main.model.Payment;
import com.apartmentrentalsystem.main.repository.InvoiceRepository;
import com.apartmentrentalsystem.main.repository.PaymentRepository;
import java.util.List;

public class PaymentServiceImpl implements PaymentService {
    private final PaymentRepository paymentRepository;
    private final InvoiceRepository invoiceRepository;

    public PaymentServiceImpl(PaymentRepository paymentRepository, InvoiceRepository invoiceRepository) {
        this.paymentRepository = paymentRepository;
        this.invoiceRepository = invoiceRepository;
    }

    @Override
    public boolean recordPayment(Payment payment) {
        if (!isValidPayment(payment)) {
            return false;
        }
        Invoice invoice = invoiceRepository.findById(payment.getInvoiceId());
        if (invoice == null) {
            return false;
        }
        return paymentRepository.create(payment) && refreshInvoiceStatus(invoice.getInvoiceId());
    }

    @Override
    public boolean addPayment(Payment payment) {
        return recordPayment(payment);
    }

    @Override
    public Payment getPaymentById(int paymentId) {
        return paymentRepository.findById(paymentId);
    }

    @Override
    public List<Payment> getPaymentsByInvoiceId(int invoiceId) {
        return paymentRepository.findByInvoiceId(invoiceId);
    }

    @Override
    public double getTotalPaidForInvoice(int invoiceId) {
        double sum = 0;
        for (Payment p : paymentRepository.findByInvoiceId(invoiceId)) {
            sum += p.getAmountPaid();
        }
        return sum;
    }

    @Override
    public List<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }

    @Override
    public boolean updatePayment(Payment payment) {
        if (!isValidPayment(payment)) {
            return false;
        }
        Payment existing = paymentRepository.findById(payment.getPaymentId());
        if (existing == null) {
            return false;
        }
        if (invoiceRepository.findById(payment.getInvoiceId()) == null || !paymentRepository.update(payment)) {
            return false;
        }
        boolean oldInvoiceUpdated = existing.getInvoiceId() == payment.getInvoiceId()
                || refreshInvoiceStatus(existing.getInvoiceId());
        return refreshInvoiceStatus(payment.getInvoiceId()) && oldInvoiceUpdated;
    }

    @Override
    public boolean deletePayment(int paymentId) {
        Payment existing = paymentRepository.findById(paymentId);
        if (existing == null) {
            return false;
        }
        return paymentRepository.delete(paymentId) && refreshInvoiceStatus(existing.getInvoiceId());
    }

    private boolean refreshInvoiceStatus(int invoiceId) {
        Invoice invoice = invoiceRepository.findById(invoiceId);
        if (invoice == null) return false;

        double totalPaid = getTotalPaidForInvoice(invoiceId);
        if (totalPaid <= 0) {
            invoice.setStatus("UNPAID");
        } else if (totalPaid >= invoice.getTotalDue()) {
            invoice.setStatus("PAID");
        } else {
            invoice.setStatus("PARTIAL");
        }
        return invoiceRepository.update(invoice);
    }

    private boolean isValidPayment(Payment payment) {
        if (payment == null) {
            return false;
        }
        if (payment.getInvoiceId() <= 0 || payment.getRecordedBy() <= 0) {
            return false;
        }
        if (payment.getAmountPaid() <= 0) {
            return false;
        }
        return payment.getPaymentMethod() != null && !payment.getPaymentMethod().isBlank();
    }
}
