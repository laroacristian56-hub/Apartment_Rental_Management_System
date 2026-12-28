package com.apartmentrentalsystem.main.model;

/**
 * Represents one apartment unit row in the `units` table.
 */
public class Unit {
    private int unitId;
    private String unitNumber;
    private int floorNumber;
    private String unitType;
    private double monthlyRent;
    private String status;
    private String notes;

    public Unit() {}

    public Unit(int unitId, String unitNumber, int floorNumber, String unitType,
                double monthlyRent, String status, String notes) {
        this.unitId = unitId;
        this.unitNumber = unitNumber;
        this.floorNumber = floorNumber;
        this.unitType = unitType;
        this.monthlyRent = monthlyRent;
        this.status = status;
        this.notes = notes;
    }

    public int getUnitId() { return unitId; }
    public void setUnitId(int unitId) { this.unitId = unitId; }

    public String getUnitNumber() { return unitNumber; }
    public void setUnitNumber(String unitNumber) { this.unitNumber = unitNumber; }

    public int getFloorNumber() { return floorNumber; }
    public void setFloorNumber(int floorNumber) { this.floorNumber = floorNumber; }

    public String getUnitType() { return unitType; }
    public void setUnitType(String unitType) { this.unitType = unitType; }

    public double getMonthlyRent() { return monthlyRent; }
    public void setMonthlyRent(double monthlyRent) { this.monthlyRent = monthlyRent; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
