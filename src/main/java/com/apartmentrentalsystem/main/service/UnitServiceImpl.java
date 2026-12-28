package com.apartmentrentalsystem.main.service;

import com.apartmentrentalsystem.main.model.Unit;
import com.apartmentrentalsystem.main.repository.UnitRepository;
import java.util.List;

public class UnitServiceImpl implements UnitService {
    private final UnitRepository unitRepository;

    public UnitServiceImpl(UnitRepository unitRepository) {
        this.unitRepository = unitRepository;
    }

    @Override
    public boolean addUnit(Unit unit) {
        if (!isValidUnit(unit)) {
            return false;
        }
        if (unit.getStatus() == null || unit.getStatus().isBlank()) {
            unit.setStatus("AVAILABLE");
        }
        return unitRepository.create(unit);
    }

    @Override
    public Unit getUnitById(int unitId) {
        return unitRepository.findById(unitId);
    }

    @Override
    public List<Unit> getAllUnits() {
        return unitRepository.findAll();
    }

    @Override
    public boolean updateUnit(Unit unit) {
        if (!isValidUnit(unit)) {
            return false;
        }
        if (unitRepository.findById(unit.getUnitId()) == null) {
            return false;
        }
        return unitRepository.update(unit);
    }

    @Override
    public boolean deleteUnit(int unitId) {
        if (unitRepository.findById(unitId) == null) {
            return false;
        }
        return unitRepository.delete(unitId);
    }

    private boolean isValidUnit(Unit unit) {
        if (unit == null) {
            return false;
        }
        if (unit.getUnitNumber() == null || unit.getUnitNumber().isBlank()) {
            return false;
        }
        if (unit.getUnitType() == null || unit.getUnitType().isBlank()) {
            return false;
        }
        return unit.getMonthlyRent() > 0;
    }
}
