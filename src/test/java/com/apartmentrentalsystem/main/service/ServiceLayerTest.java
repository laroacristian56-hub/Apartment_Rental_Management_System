package com.apartmentrentalsystem.main.service;

import com.apartmentrentalsystem.main.model.AuditLog;
import com.apartmentrentalsystem.main.model.Invoice;
import com.apartmentrentalsystem.main.model.Lease;
import com.apartmentrentalsystem.main.model.MaintenanceRequest;
import com.apartmentrentalsystem.main.model.Payment;
import com.apartmentrentalsystem.main.model.Unit;
import com.apartmentrentalsystem.main.model.User;
import com.apartmentrentalsystem.main.repository.AuditLogRepository;
import com.apartmentrentalsystem.main.repository.InvoiceRepository;
import com.apartmentrentalsystem.main.repository.LeaseRepository;
import com.apartmentrentalsystem.main.repository.MaintenanceRequestRepository;
import com.apartmentrentalsystem.main.repository.PaymentRepository;
import com.apartmentrentalsystem.main.repository.UnitRepository;
import com.apartmentrentalsystem.main.repository.UserRepository;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests Service business rules using simple in-memory fake repositories
 * so tests run without needing a live MySQL server.
 */
class ServiceLayerTest {

    @Test
    void unitServiceValidatesAndDefaultsStatus() {
        InMemoryUnitRepo repo = new InMemoryUnitRepo();
        UnitService service = new UnitServiceImpl(repo);

        Unit invalid = new Unit(0, "A-101", 1, "STUDIO", -500, "", "");
        assertFalse(service.addUnit(invalid));

        Unit valid = new Unit(0, "A-101", 1, "STUDIO", 8500, "", "Corner unit");
        assertTrue(service.addUnit(valid));
        assertEquals("AVAILABLE", valid.getStatus());
        assertEquals(1, service.getAllUnits().size());

        assertFalse(service.deleteUnit(999));
        assertTrue(service.deleteUnit(1));
    }

    @Test
    void userServiceAuthenticatesAndPreventsDuplicates() {
        InMemoryUserRepo repo = new InMemoryUserRepo();
        UserService service = new UserServiceImpl(repo);

        User tenant = new User(0, "Juan Dela Cruz", "juan@example.com", "09171234567", "pass123", "", true, null);
        assertTrue(service.addUser(tenant));
        assertEquals("TENANT", tenant.getRole());

        User duplicate = new User(0, "Other", "juan@example.com", "", "secret", "STAFF", true, null);
        assertFalse(service.addUser(duplicate));

        User loggedIn = service.authenticate("juan@example.com", "pass123");
        assertNotNull(loggedIn);
        assertEquals("TENANT", loggedIn.getRole());
        assertNull(service.authenticate("juan@example.com", "wrong"));
    }

    @Test
    void leaseServiceUpdatesUnitStatusAndChecksDates() {
        InMemoryUnitRepo unitRepo = new InMemoryUnitRepo();
        unitRepo.create(new Unit(0, "A-101", 1, "STUDIO", 8500, "AVAILABLE", ""));

        LeaseService service = new LeaseServiceImpl(new InMemoryLeaseRepo(), unitRepo);

        Lease badDates = new Lease(0, 1, 3, "2026-05-01", "2026-04-01", 8500, 8500, "");
        assertFalse(service.addLease(badDates));

        Lease valid = new Lease(0, 1, 3, "2026-05-01", "2027-05-01", 8500, 8500, "");
        assertTrue(service.addLease(valid));
        assertEquals("ACTIVE", valid.getStatus());
        assertEquals("OCCUPIED", unitRepo.findById(1).getStatus());

        // Cannot lease an already OCCUPIED unit
        Lease second = new Lease(0, 1, 4, "2026-06-01", "2027-06-01", 8500, 8500, "");
        assertFalse(service.addLease(second));

        // Deleting lease frees the unit back to AVAILABLE
        assertTrue(service.deleteLease(1));
        assertEquals("AVAILABLE", unitRepo.findById(1).getStatus());
    }

    @Test
    void invoiceAndPaymentServicesUpdateBalanceAndStatus() {
        InMemoryInvoiceRepo invoiceRepo = new InMemoryInvoiceRepo();
        InvoiceService invoiceService = new InvoiceServiceImpl(invoiceRepo);
        PaymentService paymentService = new PaymentServiceImpl(new InMemoryPaymentRepo(), invoiceRepo);

        Invoice inv = new Invoice(0, 1, "2026-01-01", "2026-01-05", 8500, 600, 100, 0, "");
        assertTrue(invoiceService.addInvoice(inv));
        assertEquals(9200.0, inv.getTotalDue());
        assertEquals("UNPAID", inv.getStatus());

        // Partial payment sets invoice status to PARTIAL
        assertTrue(paymentService.recordPayment(new Payment(0, 1, 2, 5000, "CASH", "OR-001", null)));
        assertEquals("PARTIAL", invoiceRepo.findById(1).getStatus());

        // Remaining payment sets invoice status to PAID
        assertTrue(paymentService.recordPayment(new Payment(0, 1, 2, 4200, "EWALLET", "GC-002", null)));
        assertEquals("PAID", invoiceRepo.findById(1).getStatus());
        assertEquals(9200.0, paymentService.getTotalPaidForInvoice(1));
    }

    @Test
    void maintenanceAndAuditServicesValidateInputs() {
        MaintenanceRequestService reqService = new MaintenanceRequestServiceImpl(new InMemoryRequestRepo());
        MaintenanceRequest req = new MaintenanceRequest(0, 1, 3, null, "Leaky sink", "Kitchen pipe drips", "", "", "");
        assertTrue(reqService.addRequest(req));
        assertEquals("MEDIUM", req.getPriority());
        assertEquals("OPEN", req.getStatus());
        assertEquals(1, reqService.getRequestsByTenantId(3).size());

        AuditLogService logService = new AuditLogServiceImpl(new InMemoryAuditRepo());
        logService.log(1, "LOGIN", "Admin signed in");
        assertEquals(1, logService.getAllLogs().size());
        assertFalse(logService.addLog(new AuditLog(0, null, "   ", "bad", null)));
    }

    private static class InMemoryUserRepo implements UserRepository {
        private final List<User> items = new ArrayList<>();
        private int nextId = 1;

        @Override public boolean create(User user) { user.setUserId(nextId++); items.add(user); return true; }
        @Override public User findById(int id) { return items.stream().filter(u -> u.getUserId() == id).findFirst().orElse(null); }
        @Override public User findByEmail(String email) { return items.stream().filter(u -> u.getEmail().equals(email)).findFirst().orElse(null); }
        @Override public List<User> findAll() { return new ArrayList<>(items); }
        @Override public boolean update(User user) { return findById(user.getUserId()) != null; }
        @Override public boolean delete(int id) { return items.removeIf(u -> u.getUserId() == id); }
        @Override public boolean login(String email, String password) {
            return items.stream().anyMatch(u -> u.getEmail().equals(email) && u.getPasswordHash().equals(password) && u.isActive());
        }
    }

    private static class InMemoryUnitRepo implements UnitRepository {
        private final List<Unit> items = new ArrayList<>();
        private int nextId = 1;

        @Override public boolean create(Unit unit) { unit.setUnitId(nextId++); items.add(unit); return true; }
        @Override public Unit findById(int id) { return items.stream().filter(u -> u.getUnitId() == id).findFirst().orElse(null); }
        @Override public List<Unit> findAll() { return new ArrayList<>(items); }
        @Override public boolean update(Unit unit) { return findById(unit.getUnitId()) != null; }
        @Override public boolean delete(int id) { return items.removeIf(u -> u.getUnitId() == id); }
    }

    private static class InMemoryLeaseRepo implements LeaseRepository {
        private final List<Lease> items = new ArrayList<>();
        private int nextId = 1;

        @Override public boolean create(Lease lease) { lease.setLeaseId(nextId++); items.add(lease); return true; }
        @Override public Lease findById(int id) { return items.stream().filter(l -> l.getLeaseId() == id).findFirst().orElse(null); }
        @Override public List<Lease> findByTenantId(int tenantId) { return items.stream().filter(l -> l.getTenantId() == tenantId).toList(); }
        @Override public List<Lease> findAll() { return new ArrayList<>(items); }
        @Override public boolean update(Lease lease) { return findById(lease.getLeaseId()) != null; }
        @Override public boolean delete(int id) { return items.removeIf(l -> l.getLeaseId() == id); }
    }

    private static class InMemoryInvoiceRepo implements InvoiceRepository {
        private final List<Invoice> items = new ArrayList<>();
        private int nextId = 1;

        @Override public boolean create(Invoice inv) { inv.setInvoiceId(nextId++); items.add(inv); return true; }
        @Override public Invoice findById(int id) { return items.stream().filter(i -> i.getInvoiceId() == id).findFirst().orElse(null); }
        @Override public List<Invoice> findByTenantId(int tenantId) { return new ArrayList<>(); }
        @Override public List<Invoice> findAll() { return new ArrayList<>(items); }
        @Override public boolean update(Invoice inv) { return findById(inv.getInvoiceId()) != null; }
        @Override public boolean delete(int id) { return items.removeIf(i -> i.getInvoiceId() == id); }
    }

    private static class InMemoryPaymentRepo implements PaymentRepository {
        private final List<Payment> items = new ArrayList<>();
        private int nextId = 1;

        @Override public boolean create(Payment p) { p.setPaymentId(nextId++); items.add(p); return true; }
        @Override public Payment findById(int id) { return items.stream().filter(p -> p.getPaymentId() == id).findFirst().orElse(null); }
        @Override public List<Payment> findByInvoiceId(int invoiceId) { return items.stream().filter(p -> p.getInvoiceId() == invoiceId).toList(); }
        @Override public List<Payment> findAll() { return new ArrayList<>(items); }
        @Override public boolean update(Payment p) { return findById(p.getPaymentId()) != null; }
        @Override public boolean delete(int id) { return items.removeIf(p -> p.getPaymentId() == id); }
    }

    private static class InMemoryRequestRepo implements MaintenanceRequestRepository {
        private final List<MaintenanceRequest> items = new ArrayList<>();
        private int nextId = 1;

        @Override public boolean create(MaintenanceRequest r) { r.setRequestId(nextId++); items.add(r); return true; }
        @Override public MaintenanceRequest findById(int id) { return items.stream().filter(r -> r.getRequestId() == id).findFirst().orElse(null); }
        @Override public List<MaintenanceRequest> findByTenantId(int tenantId) { return items.stream().filter(r -> r.getTenantId() == tenantId).toList(); }
        @Override public List<MaintenanceRequest> findAll() { return new ArrayList<>(items); }
        @Override public boolean update(MaintenanceRequest r) { return findById(r.getRequestId()) != null; }
        @Override public boolean delete(int id) { return items.removeIf(r -> r.getRequestId() == id); }
    }

    private static class InMemoryAuditRepo implements AuditLogRepository {
        private final List<AuditLog> items = new ArrayList<>();
        private int nextId = 1;

        @Override public boolean create(AuditLog l) { l.setLogId(nextId++); items.add(l); return true; }
        @Override public AuditLog findById(int id) { return items.stream().filter(l -> l.getLogId() == id).findFirst().orElse(null); }
        @Override public List<AuditLog> findAll() { return new ArrayList<>(items); }
        @Override public boolean update(AuditLog l) { return findById(l.getLogId()) != null; }
        @Override public boolean delete(int id) { return items.removeIf(l -> l.getLogId() == id); }
    }
}
