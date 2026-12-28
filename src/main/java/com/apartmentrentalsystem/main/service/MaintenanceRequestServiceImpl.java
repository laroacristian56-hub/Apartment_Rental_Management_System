package com.apartmentrentalsystem.main.service;

import com.apartmentrentalsystem.main.model.MaintenanceRequest;
import com.apartmentrentalsystem.main.repository.MaintenanceRequestRepository;
import java.util.List;

public class MaintenanceRequestServiceImpl implements MaintenanceRequestService {
    private final MaintenanceRequestRepository requestRepository;

    public MaintenanceRequestServiceImpl(MaintenanceRequestRepository requestRepository) {
        this.requestRepository = requestRepository;
    }

    @Override
    public boolean addRequest(MaintenanceRequest request) {
        if (!isValidRequest(request)) {
            return false;
        }
        if (request.getPriority() == null || request.getPriority().isBlank()) {
            request.setPriority("MEDIUM");
        }
        if (request.getStatus() == null || request.getStatus().isBlank()) {
            request.setStatus("OPEN");
        }
        return requestRepository.create(request);
    }

    @Override
    public MaintenanceRequest getRequestById(int requestId) {
        return requestRepository.findById(requestId);
    }

    @Override
    public List<MaintenanceRequest> getRequestsByTenantId(int tenantId) {
        return requestRepository.findByTenantId(tenantId);
    }

    @Override
    public List<MaintenanceRequest> getAllRequests() {
        return requestRepository.findAll();
    }

    @Override
    public boolean updateRequest(MaintenanceRequest request) {
        if (!isValidRequest(request)) {
            return false;
        }
        if (requestRepository.findById(request.getRequestId()) == null) {
            return false;
        }
        return requestRepository.update(request);
    }

    @Override
    public boolean deleteRequest(int requestId) {
        if (requestRepository.findById(requestId) == null) {
            return false;
        }
        return requestRepository.delete(requestId);
    }

    private boolean isValidRequest(MaintenanceRequest request) {
        if (request == null) {
            return false;
        }
        if (request.getUnitId() <= 0 || request.getTenantId() <= 0) {
            return false;
        }
        if (request.getTitle() == null || request.getTitle().isBlank()) {
            return false;
        }
        return request.getDescription() != null && !request.getDescription().isBlank();
    }
}
