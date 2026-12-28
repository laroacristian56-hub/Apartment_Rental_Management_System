package com.apartmentrentalsystem.main.service;

import com.apartmentrentalsystem.main.model.MaintenanceRequest;
import java.util.List;

public interface MaintenanceRequestService {
    boolean addRequest(MaintenanceRequest request);
    MaintenanceRequest getRequestById(int requestId);
    List<MaintenanceRequest> getRequestsByTenantId(int tenantId);
    List<MaintenanceRequest> getAllRequests();
    boolean updateRequest(MaintenanceRequest request);
    boolean deleteRequest(int requestId);
}
