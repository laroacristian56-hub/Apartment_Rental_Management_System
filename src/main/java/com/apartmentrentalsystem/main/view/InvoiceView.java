package com.apartmentrentalsystem.main.view;

import com.apartmentrentalsystem.main.model.Invoice;
import com.apartmentrentalsystem.main.model.Lease;
import com.apartmentrentalsystem.main.model.Unit;
import com.apartmentrentalsystem.main.model.User;
import com.apartmentrentalsystem.main.service.InvoiceService;
import com.apartmentrentalsystem.main.service.LeaseService;
import com.apartmentrentalsystem.main.service.UnitService;
import com.apartmentrentalsystem.main.service.UserService;
import java.util.List;
import java.util.Scanner;

public class InvoiceView {
    private final InvoiceService invoiceService;
    private final LeaseService leaseService;
    private final UnitService unitService;
    private final UserService userService;
    private final Scanner scanner;

    public InvoiceView(InvoiceService invoiceService, LeaseService leaseService, UnitService unitService,
                       UserService userService, Scanner scanner) {
        this.invoiceService = invoiceService;
        this.leaseService = leaseService;
        this.unitService = unitService;
        this.userService = userService;
        this.scanner = scanner;
    }

    public void showMenu() {
        int choice = -1;
        while (choice != 0) {
            InputHelper.printHeader("INVOICE MANAGEMENT");
            ConsoleUi.menuItem("1", "Generate invoice", "Create a monthly bill");
            ConsoleUi.menuItem("2", "View invoices", "Browse billing records");
            ConsoleUi.menuItem("3", "View invoice", "Choose a bill to inspect");
            ConsoleUi.menuItem("4", "Update invoice", "Edit billing information");
            ConsoleUi.menuItem("5", "Delete invoice", "Remove an invoice");
            ConsoleUi.menuItem("0", "Back", "Return to dashboard");
            choice = InputHelper.readMenuChoice(scanner, "\n  Select an option: ", 5);

            switch (choice) {
                case 1:
                    addInvoice();
                    break;
                case 2:
                    viewAllInvoices();
                    break;
                case 3:
                    findInvoice();
                    break;
                case 4:
                    updateInvoice();
                    break;
                case 5:
                    deleteInvoice();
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

    private void addInvoice() {
        ConsoleUi.clearScreen();
        List<Lease> leases = leaseService.getAllLeases().stream()
            .filter(lease -> "ACTIVE".equalsIgnoreCase(lease.getStatus())).toList();
        if (leases.isEmpty()) {
            System.out.println("No active leases found. Create a lease before generating an invoice.");
            return;
        }
        ConsoleUi.choiceListStart("Active leases", "Choose the lease to bill.");
        for (int i = 0; i < leases.size(); i++) {
            Lease lease = leases.get(i);
            Unit unit = unitService.getUnitById(lease.getUnitId());
            User tenant = userService.getUserById(lease.getTenantId());
            ConsoleUi.choiceItem(i + 1, tenant == null ? "Unknown tenant" : tenant.getFullName(),
                (unit == null ? "Unit #" + lease.getUnitId() : "Unit " + unit.getUnitNumber())
                    + " | " + InputHelper.money(lease.getAgreedRent()) + " per month");
        }
        Lease selectedLease = leases.get(InputHelper.readChoice(scanner, "Choose a lease (number): ", leases.size()) - 1);
        int leaseId = selectedLease.getLeaseId();
        System.out.print("  Billing month (YYYY-MM-DD, e.g. 2026-01-01): ");
        String billingMonth = InputHelper.readDateString(scanner);
        String dueDate = InputHelper.readDateOnOrAfter(scanner, "Due date", billingMonth);
        double rent = InputHelper.readPositiveDoubleWithDefault(scanner, "Rent amount", selectedLease.getAgreedRent());
        double utility = InputHelper.readDoubleWithDefault(scanner, "Utility fee", 0);
        double lateFee = InputHelper.readDoubleWithDefault(scanner, "Late fee", 0);

        Invoice invoice = new Invoice(0, leaseId, billingMonth, dueDate, rent, utility, lateFee, 0, "UNPAID");
        if (invoiceService.addInvoice(invoice)) {
            System.out.println("Invoice generated! Total Due: " + invoice.getTotalDue());
        } else {
            System.out.println("Failed to generate invoice. Check the selected lease and amounts.");
        }
    }

    private void viewAllInvoices() {
        ConsoleUi.clearScreen();
        List<Invoice> invoices = invoiceService.getAllInvoices();
        if (invoices.isEmpty()) {
            System.out.println("No invoices found.");
            return;
        }
        System.out.println("\n  INVOICES");
        System.out.printf("  %-8s %-8s %-12s %-12s %-14s %-14s %-12s %-14s %s%n", "INVOICE", "LEASE", "MONTH", "DUE", "RENT", "UTILITY", "LATE FEE", "TOTAL", "STATUS");
        System.out.println("  ------------------------------------------------------------------------------------------------------------");
        for (Invoice inv : invoices) {
            System.out.printf("  %-8d %-8d %-12s %-12s %-14s %-14s %-12s %-14s %s%n", inv.getInvoiceId(), inv.getLeaseId(),
                inv.getBillingMonth(), inv.getDueDate(), InputHelper.money(inv.getRentAmount()),
                InputHelper.money(inv.getUtilityFee()), InputHelper.money(inv.getLateFee()),
                InputHelper.money(inv.getTotalDue()), inv.getStatus());
        }
    }

    private void findInvoice() {
        ConsoleUi.clearScreen();
        Invoice invoice = chooseInvoice("Choose an invoice to view");
        if (invoice == null) return;
        Lease lease = leaseService.getLeaseById(invoice.getLeaseId());
        Unit unit = lease == null ? null : unitService.getUnitById(lease.getUnitId());
        User tenant = lease == null ? null : userService.getUserById(lease.getTenantId());
        System.out.println("Invoice #" + invoice.getInvoiceId() + " | Tenant: " + (tenant == null ? "Unknown" : tenant.getFullName())
            + " | Unit: " + (unit == null ? "Unknown" : unit.getUnitNumber()) + " | Month: " + invoice.getBillingMonth()
            + " | Due: " + invoice.getDueDate() + " | Total: " + InputHelper.money(invoice.getTotalDue())
            + " | Status: " + invoice.getStatus());
    }

    private void updateInvoice() {
        ConsoleUi.clearScreen();
        Invoice existing = chooseInvoice("Choose an invoice to update");
        if (existing == null) return;
        List<Lease> leases = leaseService.getAllLeases();
        if (!leases.isEmpty()) {
            ConsoleUi.choiceListStart("Change invoice lease", "Current lease is marked below. Enter keeps it.");
            for (int i = 0; i < leases.size(); i++) {
                Lease lease = leases.get(i);
                Unit unit = unitService.getUnitById(lease.getUnitId());
                User tenant = userService.getUserById(lease.getTenantId());
                ConsoleUi.choiceItem(i + 1, (tenant == null ? "Unknown tenant" : tenant.getFullName())
                        + (lease.getLeaseId() == existing.getLeaseId() ? "  [CURRENT]" : ""),
                    (unit == null ? "Unit #" + lease.getUnitId() : "Unit " + unit.getUnitNumber())
                        + " | " + lease.getStartDate() + " to " + lease.getEndDate()
                        + " | " + InputHelper.money(lease.getAgreedRent()) + "/mo | " + lease.getStatus());
            }
            int currentChoice = 1;
            for (int i = 0; i < leases.size(); i++) if (leases.get(i).getLeaseId() == existing.getLeaseId()) currentChoice = i + 1;
            int leaseChoice = InputHelper.readChoiceOrKeep(scanner, "Lease choice (number)", leases.size(), currentChoice);
            existing.setLeaseId(leases.get(leaseChoice - 1).getLeaseId());
        }
        existing.setBillingMonth(InputHelper.readDateWithDefault(scanner, "New billing month", existing.getBillingMonth()));
        existing.setDueDate(InputHelper.readDateWithDefaultOnOrAfter(scanner, "New due date", existing.getDueDate(), existing.getBillingMonth()));
        existing.setRentAmount(InputHelper.readPositiveDoubleWithDefault(scanner, "New rent amount", existing.getRentAmount()));
        existing.setUtilityFee(InputHelper.readDoubleWithDefault(scanner, "New utility fee", existing.getUtilityFee()));
        existing.setLateFee(InputHelper.readDoubleWithDefault(scanner, "New late fee", existing.getLateFee()));
        existing.setStatus(InputHelper.readOption(scanner, "New status", List.of("UNPAID", "PARTIAL", "PAID", "OVERDUE"), existing.getStatus().toUpperCase()));

        if (invoiceService.updateInvoice(existing)) {
            System.out.println("Invoice updated successfully! Total Due: " + existing.getTotalDue());
        } else {
            System.out.println("Failed to update invoice.");
        }
    }

    private void deleteInvoice() {
        ConsoleUi.clearScreen();
        Invoice invoice = chooseInvoice("Choose an invoice to delete");
        if (invoice == null) return;
        if (invoiceService.deleteInvoice(invoice.getInvoiceId())) {
            System.out.println("Invoice deleted successfully!");
        } else {
            System.out.println("Failed to delete invoice (ID may not exist or has payments).");
        }
    }

    private Invoice chooseInvoice(String prompt) {
        List<Invoice> invoices = invoiceService.getAllInvoices();
        if (invoices.isEmpty()) {
            System.out.println("No invoices found.");
            return null;
        }
        ConsoleUi.choiceListStart("Invoices", prompt + " by number.");
        for (int i = 0; i < invoices.size(); i++) {
            Invoice invoice = invoices.get(i);
            Lease lease = leaseService.getLeaseById(invoice.getLeaseId());
            Unit unit = lease == null ? null : unitService.getUnitById(lease.getUnitId());
            User tenant = lease == null ? null : userService.getUserById(lease.getTenantId());
            ConsoleUi.choiceItem(i + 1, tenant == null ? "Unknown tenant" : tenant.getFullName(),
                (unit == null ? "Unknown unit" : "Unit " + unit.getUnitNumber()) + " | Billing " + invoice.getBillingMonth()
                    + " | Due " + invoice.getDueDate() + " | Total " + InputHelper.money(invoice.getTotalDue())
                    + " | " + invoice.getStatus());
        }
        return invoices.get(InputHelper.readChoice(scanner, "  " + prompt + " (number): ", invoices.size()) - 1);
    }
}
