package com.apartmentrentalsystem.main.repository;

import com.apartmentrentalsystem.main.model.Lease;
import java.util.List;

public interface LeaseRepository {
    boolean create(Lease lease);
    default boolean createAndOccupyAvailableUnit(Lease lease) {
        return create(lease);
    }
    Lease findById(int leaseId);
    List<Lease> findByTenantId(int tenantId);
    default boolean hasActiveLeaseForTenant(int tenantId) {
        return findByTenantId(tenantId).stream()
                .anyMatch(lease -> "ACTIVE".equalsIgnoreCase(lease.getStatus()));
    }
    List<Lease> findAll();
    boolean update(Lease lease);
    boolean delete(int leaseId);
}
