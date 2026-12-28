package com.apartmentrentalsystem.main.model;

import java.sql.Timestamp;

/**
 * Represents one payment transaction row in the `payments` table.
 */
public class Payment {
    private int paymentId;
    private int invoiceId;
    private int recordedBy;
    private double amountPaid;
    private String paymentMethod;
    private String referenceNumber;
    private Timestamp paymentDate;

    public Payment() {}

    public Payment(int paymentId, int invoiceId, int recordedBy, double amountPaid,
                   String paymentMethod, String referenceNumber, Timestamp paymentDate) {
        this.paymentId = paymentId;
        this.invoiceId = invoiceId;
        this.recordedBy = recordedBy;
        this.amountPaid = amountPaid;
        this.paymentMethod = paymentMethod;
        this.referenceNumber = referenceNumber;
        this.paymentDate = paymentDate;
    }

    public int getPaymentId() { return paymentId; }
    public void setPaymentId(int paymentId) { this.paymentId = paymentId; }

    public int getInvoiceId() { return invoiceId; }
    public void setInvoiceId(int invoiceId) { this.invoiceId = invoiceId; }

    public int getRecordedBy() { return recordedBy; }
    public void setRecordedBy(int recordedBy) { this.recordedBy = recordedBy; }

    public double getAmountPaid() { return amountPaid; }
    public void setAmountPaid(double amountPaid) { this.amountPaid = amountPaid; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public String getReferenceNumber() { return referenceNumber; }
    public void setReferenceNumber(String referenceNumber) { this.referenceNumber = referenceNumber; }

    public Timestamp getPaymentDate() { return paymentDate; }
    public void setPaymentDate(Timestamp paymentDate) { this.paymentDate = paymentDate; }
}
