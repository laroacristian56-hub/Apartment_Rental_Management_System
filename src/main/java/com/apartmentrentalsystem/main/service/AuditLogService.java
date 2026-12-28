package com.apartmentrentalsystem.main.service;

import com.apartmentrentalsystem.main.model.AuditLog;
import java.util.List;

public interface AuditLogService {
    void log(Integer userId, String action, String details);
    boolean addLog(AuditLog log);
    AuditLog getLogById(int logId);
    List<AuditLog> getAllLogs();
    boolean updateLog(AuditLog log);
    boolean deleteLog(int logId);
}
