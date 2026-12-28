package com.apartmentrentalsystem.main.model;

/**
 * Represents one row in the `leases` table.
 */
public class Lease {
    private int leaseId;
    private int unitId;
    private int tenantId;
    private String startDate; // YYYY-MM-DD
    private String endDate;   // YYYY-MM-DD
    private double agreedRent;
    private double securityDeposit;
    private String status;    // ACTIVE, EXPIRED, TERMINATED
    private String createdAt;

    public Lease() {}

    public Lease(int leaseId, int unitId, int tenantId, String startDate, String endDate,
                 double agreedRent, double securityDeposit, String status) {
        this.leaseId = leaseId;
        this.unitId = unitId;
        this.tenantId = tenantId;
        this.startDate = startDate;
        this.endDate = endDate;
        this.agreedRent = agreedRent;
        this.securityDeposit = securityDeposit;
        this.status = status;
    }

    public int getLeaseId() { return leaseId; }
    public void setLeaseId(int leaseId) { this.leaseId = leaseId; }

    public int getUnitId() { return unitId; }
    public void setUnitId(int unitId) { this.unitId = unitId; }

    public int getTenantId() { return tenantId; }
    public void setTenantId(int tenantId) { this.tenantId = tenantId; }

    public String getStartDate() { return startDate; }
    public void setStartDate(String startDate) { this.startDate = startDate; }

    public String getEndDate() { return endDate; }
    public void setEndDate(String endDate) { this.endDate = endDate; }

    public double getAgreedRent() { return agreedRent; }
    public void setAgreedRent(double agreedRent) { this.agreedRent = agreedRent; }

    public double getSecurityDeposit() { return securityDeposit; }
    public void setSecurityDeposit(double securityDeposit) { this.securityDeposit = securityDeposit; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}
