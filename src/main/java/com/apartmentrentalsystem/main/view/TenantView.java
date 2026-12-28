package com.apartmentrentalsystem.main.view;

import com.apartmentrentalsystem.main.model.Invoice;
import com.apartmentrentalsystem.main.model.Lease;
import com.apartmentrentalsystem.main.model.MaintenanceRequest;
import com.apartmentrentalsystem.main.model.Unit;
import com.apartmentrentalsystem.main.model.User;
import com.apartmentrentalsystem.main.service.AuditLogService;
import com.apartmentrentalsystem.main.service.InvoiceService;
import com.apartmentrentalsystem.main.service.LeaseService;
import com.apartmentrentalsystem.main.service.MaintenanceRequestService;
import com.apartmentrentalsystem.main.service.PaymentService;
import com.apartmentrentalsystem.main.service.UnitService;
import java.util.List;
import java.util.Scanner;

/**
 * Console menu for logged-in TENANT users, matching the Use Case Diagram:
 * - View Lease Details
 * - Check Billing & Balance
 * - Submit Maintenance Request
 */
public class TenantView {
    private final LeaseService leaseService;
    private final UnitService unitService;
    private final InvoiceService invoiceService;
    private final PaymentService paymentService;
    private final MaintenanceRequestService requestService;
    private final AuditLogService auditLogService;
    private final Scanner scanner;

    public TenantView(LeaseService leaseService, UnitService unitService,
                      InvoiceService invoiceService, PaymentService paymentService,
                      MaintenanceRequestService requestService, AuditLogService auditLogService,
                      Scanner scanner) {
        this.leaseService = leaseService;
        this.unitService = unitService;
        this.invoiceService = invoiceService;
        this.paymentService = paymentService;
        this.requestService = requestService;
        this.auditLogService = auditLogService;
        this.scanner = scanner;
    }

    public void showMenu(User tenant) {
        int choice = -1;
        while (choice != 0) {
            InputHelper.printHeader("TENANT PORTAL / " + tenant.getFullName());
            ConsoleUi.menuItem("1", "My lease", "View your home and agreement");
            ConsoleUi.menuItem("2", "Billing and balance", "Review invoices and payments");
            ConsoleUi.menuItem("3", "Request maintenance", "Tell us about an issue");
            ConsoleUi.menuItem("4", "My requests", "Check request progress");
            ConsoleUi.menuItem("0", "Log out", "Return to the home screen");
            choice = InputHelper.readMenuChoice(scanner, "\n  Select an option: ", 4);

            switch (choice) {
                case 1:
                    viewLeaseDetails(tenant);
                    break;
                case 2:
                    checkBillingAndBalance(tenant);
                    break;
                case 3:
                    submitMaintenanceRequest(tenant);
                    break;
                case 4:
                    viewMyRequests(tenant);
                    break;
                case 0:
                    auditLogService.log(tenant.getUserId(), "LOGOUT", "Tenant logged out.");
                    System.out.println("Logged out.");
                    break;
                default:
                    System.out.println("Invalid choice. Try again.");
            }
            if (choice != 0) ConsoleUi.pause(scanner);
        }
    }

    private void viewLeaseDetails(User tenant) {
        ConsoleUi.clearScreen();
        List<Lease> leases = leaseService.getLeasesByTenantId(tenant.getUserId());
        if (leases.isEmpty()) {
            System.out.println("You have no lease records yet.");
            return;
        }
        System.out.println("\n  YOUR LEASES");
        System.out.printf("  %-7s %-12s %-12s %-12s %-16s %-16s %s%n", "LEASE", "UNIT", "START", "END", "MONTHLY RENT", "DEPOSIT", "STATUS");
        System.out.println("  ------------------------------------------------------------------------------------------------");
        for (Lease l : leases) {
            Unit unit = unitService.getUnitById(l.getUnitId());
            String unitLabel = (unit != null) ? unit.getUnitNumber() : ("Unit #" + l.getUnitId());
            System.out.printf("  %-7d %-12s %-12s %-12s %-16s %-16s %s%n", l.getLeaseId(), unitLabel,
                l.getStartDate(), l.getEndDate(), InputHelper.money(l.getAgreedRent()),
                InputHelper.money(l.getSecurityDeposit()), l.getStatus());
        }
    }

    private void checkBillingAndBalance(User tenant) {
        ConsoleUi.clearScreen();
        List<Invoice> invoices = invoiceService.getInvoicesByTenantId(tenant.getUserId());
        if (invoices.isEmpty()) {
            System.out.println("You have no invoices yet.");
            return;
        }
        double grandBalance = 0;
        System.out.println("\n  BILLING OVERVIEW");
        System.out.printf("  %-9s %-12s %-12s %-15s %-15s %-15s %s%n", "INVOICE", "MONTH", "DUE DATE", "TOTAL", "PAID", "BALANCE", "STATUS");
        System.out.println("  --------------------------------------------------------------------------------------------------");
        for (Invoice inv : invoices) {
            double paid = paymentService.getTotalPaidForInvoice(inv.getInvoiceId());
            double balance = inv.getTotalDue() - paid;
            if (balance < 0) {
                balance = 0;
            }
            grandBalance += balance;
            System.out.printf("  %-9d %-12s %-12s %-15s %-15s %-15s %s%n", inv.getInvoiceId(), inv.getBillingMonth(),
                inv.getDueDate(), InputHelper.money(inv.getTotalDue()), InputHelper.money(paid),
                InputHelper.money(balance), inv.getStatus());
        }
        System.out.println(ConsoleUi.color("\n  TOTAL OUTSTANDING: " + InputHelper.money(grandBalance), "1;36"));
    }

    private void submitMaintenanceRequest(User tenant) {
        ConsoleUi.clearScreen();
        List<Lease> activeLeases = leaseService.getLeasesByTenantId(tenant.getUserId()).stream()
            .filter(lease -> "ACTIVE".equalsIgnoreCase(lease.getStatus())).toList();
        if (activeLeases.isEmpty()) {
            System.out.println("No active lease found. Contact the property staff for help with a request.");
            return;
        }
        int unitId;
        if (activeLeases.size() == 1) {
            unitId = activeLeases.get(0).getUnitId();
            Unit unit = unitService.getUnitById(unitId);
            System.out.println("Request is for your leased unit: " + (unit == null ? "Unit #" + unitId : unit.getUnitNumber()));
        } else {
            ConsoleUi.choiceListStart("Your leased apartments", "Choose which apartment needs attention.");
            for (int i = 0; i < activeLeases.size(); i++) {
                Unit unit = unitService.getUnitById(activeLeases.get(i).getUnitId());
                ConsoleUi.choiceItem(i + 1,
                    unit == null ? "Unit #" + activeLeases.get(i).getUnitId() : unit.getUnitNumber(), "Active lease");
            }
            unitId = activeLeases.get(InputHelper.readChoice(scanner, "Choose a unit (number): ", activeLeases.size()) - 1).getUnitId();
        }
        String title = InputHelper.readRequiredText(scanner, "Issue title", 100);
        String description = InputHelper.readRequiredText(scanner, "Description", 5000);
        String priority = InputHelper.readOption(scanner, "Priority", List.of("LOW", "MEDIUM", "HIGH"), "MEDIUM");

        MaintenanceRequest req = new MaintenanceRequest(0, unitId, tenant.getUserId(), null,
            title, description, priority, "OPEN", "");
        if (requestService.addRequest(req)) {
            auditLogService.log(tenant.getUserId(), "SUBMIT_MAINTENANCE", "Unit " + unitId + ": " + title);
            System.out.println("Maintenance request submitted!");
        } else {
            System.out.println("Failed to submit request. Check your unit, title, and description.");
        }
    }

    private void viewMyRequests(User tenant) {
        ConsoleUi.clearScreen();
        List<MaintenanceRequest> requests = requestService.getRequestsByTenantId(tenant.getUserId());
        if (requests.isEmpty()) {
            System.out.println("You have no maintenance requests.");
            return;
        }
        System.out.println("\nID | UnitID | Title | Priority | Status | Resolution Note");
        System.out.println("-------------------------------------------------------------------");
        for (MaintenanceRequest r : requests) {
            System.out.println(r.getRequestId() + " | " + r.getUnitId() + " | " + r.getTitle()
                + " | " + r.getPriority() + " | " + r.getStatus() + " | " + r.getResolutionNote());
        }
    }
}
