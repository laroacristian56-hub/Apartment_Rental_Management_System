package com.apartmentrentalsystem.main.repository;

import com.apartmentrentalsystem.main.model.Unit;
import java.util.List;

public interface UnitRepository {
    boolean create(Unit unit);
    Unit findById(int unitId);
    List<Unit> findAll();
    boolean update(Unit unit);
    boolean delete(int unitId);
}
