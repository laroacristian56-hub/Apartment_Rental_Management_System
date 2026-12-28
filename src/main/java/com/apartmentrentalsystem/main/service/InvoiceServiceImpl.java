package com.apartmentrentalsystem.main.service;

import com.apartmentrentalsystem.main.model.Invoice;
import com.apartmentrentalsystem.main.repository.InvoiceRepository;
import java.util.List;

public class InvoiceServiceImpl implements InvoiceService {
    private final InvoiceRepository invoiceRepository;

    public InvoiceServiceImpl(InvoiceRepository invoiceRepository) {
        this.invoiceRepository = invoiceRepository;
    }

    @Override
    public boolean addInvoice(Invoice invoice) {
        if (!isValidInvoice(invoice)) {
            return false;
        }
        invoice.setTotalDue(invoice.getRentAmount() + invoice.getUtilityFee() + invoice.getLateFee());
        if (invoice.getStatus() == null || invoice.getStatus().isBlank()) {
            invoice.setStatus("UNPAID");
        }
        return invoiceRepository.create(invoice);
    }

    @Override
    public Invoice getInvoiceById(int invoiceId) {
        return invoiceRepository.findById(invoiceId);
    }

    @Override
    public List<Invoice> getInvoicesByTenantId(int tenantId) {
        return invoiceRepository.findByTenantId(tenantId);
    }

    @Override
    public List<Invoice> getAllInvoices() {
        return invoiceRepository.findAll();
    }

    @Override
    public boolean updateInvoice(Invoice invoice) {
        if (!isValidInvoice(invoice)) {
            return false;
        }
        if (invoiceRepository.findById(invoice.getInvoiceId()) == null) {
            return false;
        }
        invoice.setTotalDue(invoice.getRentAmount() + invoice.getUtilityFee() + invoice.getLateFee());
        return invoiceRepository.update(invoice);
    }

    @Override
    public boolean deleteInvoice(int invoiceId) {
        if (invoiceRepository.findById(invoiceId) == null) {
            return false;
        }
        return invoiceRepository.delete(invoiceId);
    }

    private boolean isValidInvoice(Invoice invoice) {
        if (invoice == null) {
            return false;
        }
        if (invoice.getLeaseId() <= 0) {
            return false;
        }
        if (invoice.getBillingMonth() == null || invoice.getBillingMonth().isBlank()
                || invoice.getDueDate() == null || invoice.getDueDate().isBlank()) {
            return false;
        }
        return invoice.getRentAmount() > 0 && invoice.getUtilityFee() >= 0 && invoice.getLateFee() >= 0;
    }
}
