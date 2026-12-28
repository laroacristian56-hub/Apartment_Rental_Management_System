package com.apartmentrentalsystem.main.repository;

import com.apartmentrentalsystem.main.model.Invoice;
import java.util.List;

public interface InvoiceRepository {
    boolean create(Invoice invoice);
    Invoice findById(int invoiceId);
    List<Invoice> findByTenantId(int tenantId);
    List<Invoice> findAll();
    boolean update(Invoice invoice);
    boolean delete(int invoiceId);
}
