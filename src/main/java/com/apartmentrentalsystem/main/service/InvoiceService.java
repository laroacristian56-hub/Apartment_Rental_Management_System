package com.apartmentrentalsystem.main.service;

import com.apartmentrentalsystem.main.model.Invoice;
import java.util.List;

public interface InvoiceService {
    boolean addInvoice(Invoice invoice);
    Invoice getInvoiceById(int invoiceId);
    List<Invoice> getInvoicesByTenantId(int tenantId);
    List<Invoice> getAllInvoices();
    boolean updateInvoice(Invoice invoice);
    boolean deleteInvoice(int invoiceId);
}
