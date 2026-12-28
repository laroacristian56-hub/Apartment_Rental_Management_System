package com.apartmentrentalsystem.main.view;

import com.apartmentrentalsystem.main.model.AuditLog;
import com.apartmentrentalsystem.main.model.Invoice;
import com.apartmentrentalsystem.main.model.Lease;
import com.apartmentrentalsystem.main.model.MaintenanceRequest;
import com.apartmentrentalsystem.main.model.Payment;
import com.apartmentrentalsystem.main.model.Unit;
import com.apartmentrentalsystem.main.model.User;
import com.apartmentrentalsystem.main.service.AuditLogService;
import com.apartmentrentalsystem.main.service.InvoiceService;
import com.apartmentrentalsystem.main.service.LeaseService;
import com.apartmentrentalsystem.main.service.MaintenanceRequestService;
import com.apartmentrentalsystem.main.service.PaymentService;
import com.apartmentrentalsystem.main.service.UnitService;
import com.apartmentrentalsystem.main.service.UserService;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.Scanner;

public class AuditLogView {
    private final AuditLogService auditLogService;
    private final UnitService unitService;
    private final LeaseService leaseService;
    private final InvoiceService invoiceService;
    private final PaymentService paymentService;
    private final MaintenanceRequestService requestService;
    private final UserService userService;
    private final Scanner scanner;

    public AuditLogView(AuditLogService auditLogService, UnitService unitService,
                        LeaseService leaseService, InvoiceService invoiceService,
                        PaymentService paymentService, MaintenanceRequestService requestService,
                        UserService userService, Scanner scanner) {
        this.auditLogService = auditLogService;
        this.unitService = unitService;
        this.leaseService = leaseService;
        this.invoiceService = invoiceService;
        this.paymentService = paymentService;
        this.requestService = requestService;
        this.userService = userService;
        this.scanner = scanner;
    }

    public void showMenu() {
        int choice = -1;
        while (choice != 0) {
            InputHelper.printHeader("REPORTS AND AUDIT LOGS");
            ConsoleUi.menuItem("1", "Property overview", "Occupancy, billing, and service activity");
            ConsoleUi.menuItem("2", "Audit history", "Browse recorded system activity");
            ConsoleUi.menuItem("3", "Add audit note", "Record a manual entry");
            ConsoleUi.menuItem("0", "Back", "Return to dashboard");
            choice = InputHelper.readMenuChoice(scanner, "\n  Select an option: ", 3);

            switch (choice) {
                case 1:
                    showSummaryReport();
                    break;
                case 2:
                    viewAllLogs();
                    break;
                case 3:
                    addLog();
                    break;
                case 0:
                    System.out.println("Returning...");
                    break;
                default:
                    System.out.println("Invalid choice. Try again.");
            }
            if (choice != 0) ConsoleUi.pause(scanner);
        }
    }

    private void showSummaryReport() {
        ConsoleUi.clearScreen();
        List<Unit> units = unitService.getAllUnits();
        int availableUnits = 0;
        int occupiedUnits = 0;
        for (Unit u : units) {
            if ("AVAILABLE".equalsIgnoreCase(u.getStatus())) availableUnits++;
            if ("OCCUPIED".equalsIgnoreCase(u.getStatus())) occupiedUnits++;
        }

        List<Lease> leases = leaseService.getAllLeases();
        int activeLeases = 0;
        for (Lease l : leases) {
            if ("ACTIVE".equalsIgnoreCase(l.getStatus())) activeLeases++;
        }

        List<Invoice> invoices = invoiceService.getAllInvoices();
        int unpaidInvoices = 0;
        for (Invoice inv : invoices) {
            if (!"PAID".equalsIgnoreCase(inv.getStatus())) unpaidInvoices++;
        }

        double totalCollected = 0;
        for (Payment p : paymentService.getAllPayments()) {
            totalCollected += p.getAmountPaid();
        }

        int openRequests = 0;
        for (MaintenanceRequest r : requestService.getAllRequests()) {
            if ("OPEN".equalsIgnoreCase(r.getStatus()) || "IN_PROGRESS".equalsIgnoreCase(r.getStatus())) {
                openRequests++;
            }
        }

        InputHelper.printHeader("PROPERTY OVERVIEW");
        System.out.println("  +----------------------+----------------------+----------------------+");
        System.out.printf("  | %-20s | %-20s | %-20s |%n", "UNITS", "ACTIVE LEASES", "OPEN REQUESTS");
        System.out.printf("  | %-20s | %-20s | %-20d |%n", units.size() + " total", activeLeases + " total", openRequests);
        System.out.printf("  | %-20s | %-20s | %-20s |%n", availableUnits + " available", unpaidInvoices + " unpaid bills", "Need attention");
        System.out.println("  +----------------------+----------------------+----------------------+");
        System.out.println("\n  Total payments collected: " + ConsoleUi.color(InputHelper.money(totalCollected), "1;32"));

        System.out.println("\n  UNPAID INVOICES");
        List<Invoice> unpaidInvoiceList = invoices.stream()
            .filter(invoice -> !"PAID".equalsIgnoreCase(invoice.getStatus()))
            .toList();
        if (unpaidInvoiceList.isEmpty()) {
            System.out.println("  No unpaid invoices found.");
        } else {
            Map<Integer, Lease> leasesById = new HashMap<>();
            for (Lease lease : leases) leasesById.put(lease.getLeaseId(), lease);
            Map<Integer, User> usersById = new HashMap<>();
            for (User user : userService.getAllUsers()) usersById.put(user.getUserId(), user);
            Map<Integer, Unit> unitsById = new HashMap<>();
            for (Unit unit : units) unitsById.put(unit.getUnitId(), unit);

            System.out.printf("  %-7s %-20s %-12s %-12s %-12s %-15s %-12s%n",
                "INVOICE", "TENANT", "UNIT", "BILLING", "DUE DATE", "TOTAL DUE", "STATUS");
            System.out.println("  -----------------------------------------------------------------------------------------------");
            for (Invoice invoice : unpaidInvoiceList) {
                Lease lease = leasesById.get(invoice.getLeaseId());
                User tenant = lease == null ? null : usersById.get(lease.getTenantId());
                Unit unit = lease == null ? null : unitsById.get(lease.getUnitId());
                System.out.printf("  %-7d %-20.20s %-12.12s %-12s %-12s %-15s %-12s%n",
                    invoice.getInvoiceId(), tenant == null ? "Unknown tenant" : tenant.getFullName(),
                    unit == null ? "Unknown unit" : unit.getUnitNumber(), invoice.getBillingMonth(),
                    invoice.getDueDate(), InputHelper.money(invoice.getTotalDue()), invoice.getStatus());
            }
        }

        System.out.println("\n  ACTIVE LEASE CONTRACTS");
        List<Lease> activeLeaseList = leases.stream()
            .filter(lease -> "ACTIVE".equalsIgnoreCase(lease.getStatus()))
            .toList();
        if (activeLeaseList.isEmpty()) {
            System.out.println("  No active leases found.");
            return;
        }

        Map<Integer, Unit> unitsById = new HashMap<>();
        for (Unit unit : units) unitsById.put(unit.getUnitId(), unit);
        Map<Integer, User> usersById = new HashMap<>();
        for (User user : userService.getAllUsers()) usersById.put(user.getUserId(), user);

        System.out.printf("  %-7s %-20s %-12s %-12s %-12s %-15s %-15s%n",
            "LEASE", "TENANT", "UNIT", "START", "END", "MONTHLY RENT", "DEPOSIT");
        System.out.println("  -----------------------------------------------------------------------------------------------");
        for (Lease lease : activeLeaseList) {
            User tenant = usersById.get(lease.getTenantId());
            Unit unit = unitsById.get(lease.getUnitId());
            String tenantName = tenant == null ? "Unknown tenant" : tenant.getFullName();
            String unitNumber = unit == null ? "Unknown unit" : unit.getUnitNumber();
            System.out.printf("  %-7d %-20.20s %-12.12s %-12s %-12s %-15s %-15s%n",
                lease.getLeaseId(), tenantName, unitNumber, lease.getStartDate(), lease.getEndDate(),
                InputHelper.money(lease.getAgreedRent()), InputHelper.money(lease.getSecurityDeposit()));
        }
    }

    private void viewAllLogs() {
        ConsoleUi.clearScreen();
        List<AuditLog> logs = auditLogService.getAllLogs();
        if (logs.isEmpty()) {
            System.out.println("No audit logs found.");
            return;
        }
        System.out.println("\n  ACTIVITY HISTORY");
        System.out.printf("  %-8s %-10s %-22s %-38s %s%n", "LOG", "USER", "ACTION", "DETAILS", "CREATED AT");
        System.out.println("  --------------------------------------------------------------------------------------------------------");
        for (AuditLog log : logs) {
            System.out.printf("  %-8d %-10s %-22.22s %-38.38s %s%n", log.getLogId(),
                log.getUserId() == null ? "System" : log.getUserId().toString(), log.getAction(),
                log.getDetails() == null ? "-" : log.getDetails(), log.getCreatedAt());
        }
    }

    private void addLog() {
        ConsoleUi.clearScreen();
        List<User> users = userService.getAllUsers();
        ConsoleUi.choiceListStart("Audit user", "Choose the account linked to this action.");
        ConsoleUi.choiceItem(0, "System action", "No user account attached");
        for (int i = 0; i < users.size(); i++) {
            ConsoleUi.choiceItem(i + 1, users.get(i).getFullName(), users.get(i).getRole() + " | " + users.get(i).getEmail());
        }
        int userChoice = InputHelper.readMenuChoice(scanner, "  Choose an audit user (number): ", users.size());
        Integer userId = userChoice == 0 ? null : users.get(userChoice - 1).getUserId();
        String action = InputHelper.readRequiredText(scanner, "Action", 100);
        String details = InputHelper.readOptionalText(scanner, "Details", 5000);

        AuditLog log = new AuditLog(0, userId, action, details, null);
        if (auditLogService.addLog(log)) {
            System.out.println("Audit log added successfully!");
        } else {
            System.out.println("Failed to add audit log. Action cannot be empty.");
        }
    }
}
