package com.apartmentrentalsystem.main.service;

import com.apartmentrentalsystem.main.model.AuditLog;
import com.apartmentrentalsystem.main.repository.AuditLogRepository;
import java.util.List;

public class AuditLogServiceImpl implements AuditLogService {
    private final AuditLogRepository auditLogRepository;

    public AuditLogServiceImpl(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @Override
    public void log(Integer userId, String action, String details) {
        if (action == null || action.isBlank()) {
            return;
        }
        auditLogRepository.create(new AuditLog(0, userId, action, details, null));
    }

    @Override
    public boolean addLog(AuditLog log) {
        if (log == null || log.getAction() == null || log.getAction().isBlank()) {
            return false;
        }
        return auditLogRepository.create(log);
    }

    @Override
    public AuditLog getLogById(int logId) {
        return auditLogRepository.findById(logId);
    }

    @Override
    public List<AuditLog> getAllLogs() {
        return auditLogRepository.findAll();
    }

    @Override
    public boolean updateLog(AuditLog log) {
        if (log == null || log.getAction() == null || log.getAction().isBlank()) {
            return false;
        }
        if (auditLogRepository.findById(log.getLogId()) == null) {
            return false;
        }
        return auditLogRepository.update(log);
    }

    @Override
    public boolean deleteLog(int logId) {
        if (auditLogRepository.findById(logId) == null) {
            return false;
        }
        return auditLogRepository.delete(logId);
    }
}
