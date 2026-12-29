package com.apartmentrentalsystem.main.service;

import com.apartmentrentalsystem.main.model.Lease;
import com.apartmentrentalsystem.main.model.Unit;
import com.apartmentrentalsystem.main.repository.LeaseRepository;
import com.apartmentrentalsystem.main.repository.UnitRepository;
import java.util.List;

public class LeaseServiceImpl implements LeaseService {
    private final LeaseRepository leaseRepository;
    private final UnitRepository unitRepository;

    public LeaseServiceImpl(LeaseRepository leaseRepository, UnitRepository unitRepository) {
        this.leaseRepository = leaseRepository;
        this.unitRepository = unitRepository;
    }

    @Override
    public boolean addLease(Lease lease) {
        if (!isValidLease(lease)) {
            return false;
        }
        if (leaseRepository.hasActiveLeaseForTenant(lease.getTenantId())) {
            return false;
        }
        Unit unit = unitRepository.findById(lease.getUnitId());
        if (unit == null || !"AVAILABLE".equalsIgnoreCase(unit.getStatus())) {
            return false;
        }
        if (lease.getStatus() == null || lease.getStatus().isBlank()) {
            lease.setStatus("ACTIVE");
        }
        boolean created = leaseRepository.createAndOccupyAvailableUnit(lease);
        if (created) {
            // The JDBC repository changes this status in the same transaction.
            // This also keeps simple in-memory repositories in sync.
            Unit savedUnit = unitRepository.findById(lease.getUnitId());
            if (savedUnit != null && "AVAILABLE".equalsIgnoreCase(savedUnit.getStatus())) {
                savedUnit.setStatus("OCCUPIED");
                if (!unitRepository.update(savedUnit)) return false;
            }
        }
        return created;
    }

    @Override
    public Lease getLeaseById(int leaseId) {
        return leaseRepository.findById(leaseId);
    }

    @Override
    public List<Lease> getLeasesByTenantId(int tenantId) {
        return leaseRepository.findByTenantId(tenantId);
    }

    @Override
    public List<Lease> getAllLeases() {
        return leaseRepository.findAll();
    }

    @Override
    public boolean updateLease(Lease lease) {
        if (!isValidLease(lease)) {
            return false;
        }
        if (leaseRepository.findById(lease.getLeaseId()) == null) {
            return false;
        }
        boolean updated = leaseRepository.update(lease);
        if (updated && (lease.getStatus().equalsIgnoreCase("TERMINATED")
                || lease.getStatus().equalsIgnoreCase("EXPIRED"))) {
            Unit unit = unitRepository.findById(lease.getUnitId());
            if (unit != null) {
                unit.setStatus("AVAILABLE");
                unitRepository.update(unit);
            }
        }
        return updated;
    }

    @Override
    public boolean deleteLease(int leaseId) {
        Lease existing = leaseRepository.findById(leaseId);
        if (existing == null) {
            return false;
        }
        boolean deleted = leaseRepository.delete(leaseId);
        if (deleted) {
            Unit unit = unitRepository.findById(existing.getUnitId());
            if (unit != null) {
                unit.setStatus("AVAILABLE");
                unitRepository.update(unit);
            }
        }
        return deleted;
    }

    private boolean isValidLease(Lease lease) {
        if (lease == null) {
            return false;
        }
        if (lease.getUnitId() <= 0 || lease.getTenantId() <= 0) {
            return false;
        }
        if (lease.getStartDate() == null || lease.getStartDate().isBlank()
                || lease.getEndDate() == null || lease.getEndDate().isBlank()) {
            return false;
        }
        // YYYY-MM-DD strings compare cleanly in chronological order
        if (lease.getEndDate().compareTo(lease.getStartDate()) < 0) {
            return false;
        }
        return lease.getAgreedRent() > 0 && lease.getSecurityDeposit() >= 0;
    }
}
