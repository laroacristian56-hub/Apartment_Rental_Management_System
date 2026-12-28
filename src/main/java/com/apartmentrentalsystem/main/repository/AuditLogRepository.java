package com.apartmentrentalsystem.main.repository;

import com.apartmentrentalsystem.main.model.AuditLog;
import java.util.List;

public interface AuditLogRepository {
    boolean create(AuditLog log);
    AuditLog findById(int logId);
    List<AuditLog> findAll();
    boolean update(AuditLog log);
    boolean delete(int logId);
}
