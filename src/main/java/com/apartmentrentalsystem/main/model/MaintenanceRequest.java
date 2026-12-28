package com.apartmentrentalsystem.main.model;

/**
 * Represents one repair ticket row in the `maintenance_requests` table.
 */
public class MaintenanceRequest {
    private int requestId;
    private int unitId;
    private int tenantId;
    private Integer assignedTo; // can be null
    private String title;
    private String description;
    private String priority;    // LOW, MEDIUM, HIGH
    private String status;      // OPEN, IN_PROGRESS, RESOLVED, CANCELLED
    private String resolutionNote;
    private String createdAt;
    private String updatedAt;

    public MaintenanceRequest() {}

    public MaintenanceRequest(int requestId, int unitId, int tenantId, Integer assignedTo,
                              String title, String description, String priority,
                              String status, String resolutionNote) {
        this.requestId = requestId;
        this.unitId = unitId;
        this.tenantId = tenantId;
        this.assignedTo = assignedTo;
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.status = status;
        this.resolutionNote = resolutionNote;
    }

    public int getRequestId() { return requestId; }
    public void setRequestId(int requestId) { this.requestId = requestId; }

    public int getUnitId() { return unitId; }
    public void setUnitId(int unitId) { this.unitId = unitId; }

    public int getTenantId() { return tenantId; }
    public void setTenantId(int tenantId) { this.tenantId = tenantId; }

    public Integer getAssignedTo() { return assignedTo; }
    public void setAssignedTo(Integer assignedTo) { this.assignedTo = assignedTo; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getResolutionNote() { return resolutionNote; }
    public void setResolutionNote(String resolutionNote) { this.resolutionNote = resolutionNote; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public String getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }
}
