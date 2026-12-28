package com.apartmentrentalsystem.main.service;

import com.apartmentrentalsystem.main.model.Unit;
import java.util.List;

public interface UnitService {
    boolean addUnit(Unit unit);
    Unit getUnitById(int unitId);
    List<Unit> getAllUnits();
    boolean updateUnit(Unit unit);
    boolean deleteUnit(int unitId);
}
