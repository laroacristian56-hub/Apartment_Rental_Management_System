package com.apartmentrentalsystem.main.repository;

import com.apartmentrentalsystem.main.model.MaintenanceRequest;
import java.util.List;

public interface MaintenanceRequestRepository {
    boolean create(MaintenanceRequest request);
    MaintenanceRequest findById(int requestId);
    List<MaintenanceRequest> findByTenantId(int tenantId);
    List<MaintenanceRequest> findAll();
    boolean update(MaintenanceRequest request);
    boolean delete(int requestId);
}
