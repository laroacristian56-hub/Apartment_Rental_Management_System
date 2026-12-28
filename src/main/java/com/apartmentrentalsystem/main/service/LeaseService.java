package com.apartmentrentalsystem.main.service;

import com.apartmentrentalsystem.main.model.Lease;
import java.util.List;

public interface LeaseService {
    boolean addLease(Lease lease);
    Lease getLeaseById(int leaseId);
    List<Lease> getLeasesByTenantId(int tenantId);
    List<Lease> getAllLeases();
    boolean updateLease(Lease lease);
    boolean deleteLease(int leaseId);
}
