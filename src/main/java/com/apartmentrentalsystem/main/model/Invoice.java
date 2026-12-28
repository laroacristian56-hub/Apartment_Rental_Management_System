package com.apartmentrentalsystem.main.model;

/**
 * Represents one row in the `invoices` table.
 */
public class Invoice {
    private int invoiceId;
    private int leaseId;
    private String billingMonth; // YYYY-MM-DD
    private String dueDate;      // YYYY-MM-DD
    private double rentAmount;
    private double utilityFee;
    private double lateFee;
    private double totalDue;
    private String status;       // UNPAID, PARTIAL, PAID, OVERDUE
    private String createdAt;

    public Invoice() {}

    public Invoice(int invoiceId, int leaseId, String billingMonth, String dueDate,
                   double rentAmount, double utilityFee, double lateFee, double totalDue, String status) {
        this.invoiceId = invoiceId;
        this.leaseId = leaseId;
        this.billingMonth = billingMonth;
        this.dueDate = dueDate;
        this.rentAmount = rentAmount;
        this.utilityFee = utilityFee;
        this.lateFee = lateFee;
        this.totalDue = totalDue;
        this.status = status;
    }

    public int getInvoiceId() { return invoiceId; }
    public void setInvoiceId(int invoiceId) { this.invoiceId = invoiceId; }

    public int getLeaseId() { return leaseId; }
    public void setLeaseId(int leaseId) { this.leaseId = leaseId; }

    public String getBillingMonth() { return billingMonth; }
    public void setBillingMonth(String billingMonth) { this.billingMonth = billingMonth; }

    public String getDueDate() { return dueDate; }
    public void setDueDate(String dueDate) { this.dueDate = dueDate; }

    public double getRentAmount() { return rentAmount; }
    public void setRentAmount(double rentAmount) { this.rentAmount = rentAmount; }

    public double getUtilityFee() { return utilityFee; }
    public void setUtilityFee(double utilityFee) { this.utilityFee = utilityFee; }

    public double getLateFee() { return lateFee; }
    public void setLateFee(double lateFee) { this.lateFee = lateFee; }

    public double getTotalDue() { return totalDue; }
    public void setTotalDue(double totalDue) { this.totalDue = totalDue; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}
