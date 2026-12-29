package com.apartmentrentalsystem.main.view;

import com.apartmentrentalsystem.main.model.Lease;
import com.apartmentrentalsystem.main.model.Unit;
import com.apartmentrentalsystem.main.model.User;
import com.apartmentrentalsystem.main.service.LeaseService;
import com.apartmentrentalsystem.main.service.UnitService;
import com.apartmentrentalsystem.main.service.UserService;
import java.util.List;
import java.util.Scanner;

public class LeaseView {
    private final LeaseService leaseService;
    private final UnitService unitService;
    private final UserService userService;
    private final Scanner scanner;

    public LeaseView(LeaseService leaseService, UnitService unitService, UserService userService, Scanner scanner) {
        this.leaseService = leaseService;
        this.unitService = unitService;
        this.userService = userService;
        this.scanner = scanner;
    }

    public void showMenu() {
        int choice = -1;
        while (choice != 0) {
            InputHelper.printHeader("LEASE MANAGEMENT");
            ConsoleUi.menuItem("1", "Create lease", "Choose a tenant and available home");
            ConsoleUi.menuItem("2", "View leases", "Browse rental agreements");
            ConsoleUi.menuItem("4", "Update lease", "Edit an agreement");
            ConsoleUi.menuItem("5", "Delete lease", "Remove an agreement");
            ConsoleUi.menuItem("0", "Back", "Return to dashboard");
            choice = InputHelper.readMenuChoice(scanner, "\n  Select an option: ", 4);

            switch (choice) {
                case 1:
                    addLease();
                    break;
                case 2:
                    viewAllLeases();
                    break;
                case 4:
                    updateLease();
                    break;
                case 5:
                    deleteLease();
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

    private void addLease() {
        ConsoleUi.clearScreen();
        List<Unit> availableUnits = unitService.getAllUnits().stream()
            .filter(unit -> "AVAILABLE".equalsIgnoreCase(unit.getStatus())).toList();
        List<User> tenants = userService.getAllUsers().stream()
            .filter(user -> "TENANT".equalsIgnoreCase(user.getRole()) && user.isActive())
            .filter(user -> leaseService.getLeasesByTenantId(user.getUserId()).stream()
                .noneMatch(lease -> "ACTIVE".equalsIgnoreCase(lease.getStatus())))
            .toList();
        if (availableUnits.isEmpty()) {
            System.out.println("No available units. Add or free a unit before creating a lease.");
            return;
        }
        if (tenants.isEmpty()) {
            System.out.println("No eligible tenants found. Each tenant must finish or terminate their active lease before renting another unit.");
            return;
        }
        ConsoleUi.choiceListStart("Available units", "Choose the apartment for this lease.");
        for (int i = 0; i < availableUnits.size(); i++) {
            Unit unit = availableUnits.get(i);
            ConsoleUi.choiceItem(i + 1, unit.getUnitNumber() + " | " + unit.getUnitType(),
                "Floor " + unit.getFloorNumber() + " | " + InputHelper.money(unit.getMonthlyRent()) + " per month");
        }
        int unitChoice = InputHelper.readChoice(scanner, "Choose a unit (number): ", availableUnits.size());
        Unit selectedUnit = availableUnits.get(unitChoice - 1);

        ConsoleUi.choiceListStart("Active tenants", "Choose who will rent the selected apartment.");
        for (int i = 0; i < tenants.size(); i++) {
            User tenant = tenants.get(i);
            ConsoleUi.choiceItem(i + 1, tenant.getFullName(), tenant.getEmail());
        }
        int tenantChoice = InputHelper.readChoice(scanner, "Choose a tenant (number): ", tenants.size());
        User selectedTenant = tenants.get(tenantChoice - 1);
        int unitId = selectedUnit.getUnitId();
        int tenantId = selectedTenant.getUserId();
        System.out.printf("\nCreating lease for %s in unit %s.%n", selectedTenant.getFullName(), selectedUnit.getUnitNumber());
        System.out.print("  Start date (YYYY-MM-DD): ");
        String startDate = InputHelper.readDateString(scanner);
        String endDate = InputHelper.readDateOnOrAfter(scanner, "End date", startDate);
        double agreedRent = InputHelper.readPositiveDoubleWithDefault(scanner, "Agreed monthly rent", selectedUnit.getMonthlyRent());
        double deposit = InputHelper.readDoubleWithDefault(scanner, "Security deposit", agreedRent);

        Lease lease = new Lease(0, unitId, tenantId, startDate, endDate, agreedRent, deposit, "ACTIVE");
        if (leaseService.addLease(lease)) {
            System.out.println("Lease created! Unit status automatically updated to OCCUPIED.");
        } else {
            System.out.println("Failed to add lease. Check that the unit is AVAILABLE, the tenant has no active lease, and the dates are valid.");
        }
    }

    private void viewAllLeases() {
        ConsoleUi.clearScreen();
        List<Lease> leases = leaseService.getAllLeases();
        if (leases.isEmpty()) {
            System.out.println("No leases found.");
            return;
        }
        System.out.println(ConsoleUi.color("  LEASES", "1;36"));
        System.out.printf(ConsoleUi.color("  %-5s %-12s %-24s %-12s %-12s %-14s %-14s %s%n", "1;36"), "ID", "UNIT", "TENANT", "START", "END", "RENT", "DEPOSIT", "STATUS");
        System.out.println("  --------------------------------------------------------------------------------------------------------");
        for (Lease l : leases) {
            Unit unit = unitService.getUnitById(l.getUnitId());
            User tenant = userService.getUserById(l.getTenantId());
            System.out.printf("  %-5d %-12s %-24.24s %-12s %-12s %-14s %-14s %s%n", l.getLeaseId(),
                unit == null ? "Unit #" + l.getUnitId() : unit.getUnitNumber(),
                tenant == null ? "Tenant #" + l.getTenantId() : tenant.getFullName(), l.getStartDate(), l.getEndDate(),
                InputHelper.money(l.getAgreedRent()), InputHelper.money(l.getSecurityDeposit()), l.getStatus());
        }
    }

    private void findLease() {
        ConsoleUi.clearScreen();
        Lease lease = chooseLease("Choose a lease to view");
        if (lease == null) return;
        Unit unit = unitService.getUnitById(lease.getUnitId());
        User tenant = userService.getUserById(lease.getTenantId());
        System.out.println("Lease #" + lease.getLeaseId() + " | Unit: " + (unit == null ? "Unknown" : unit.getUnitNumber())
            + " | Tenant: " + (tenant == null ? "Unknown" : tenant.getFullName()) + " | " + lease.getStartDate()
            + " to " + lease.getEndDate() + " | Rent: " + InputHelper.money(lease.getAgreedRent())
            + " | Status: " + lease.getStatus());
    }

    private void updateLease() {
        ConsoleUi.clearScreen();
        Lease existing = chooseLease("Choose a lease to update");
        if (existing == null) return;
        Unit currentUnit = unitService.getUnitById(existing.getUnitId());
        List<Unit> units = unitService.getAllUnits().stream()
            .filter(unit -> unit.getUnitId() == existing.getUnitId() || "AVAILABLE".equalsIgnoreCase(unit.getStatus())).toList();
        ConsoleUi.choiceListStart("Change apartment", "Current: " + (currentUnit == null ? "Unknown" : currentUnit.getUnitNumber()) + ". Enter keeps it.");
        for (int i = 0; i < units.size(); i++) {
            Unit unit = units.get(i);
            ConsoleUi.choiceItem(i + 1, unit.getUnitNumber() + " | " + unit.getUnitType()
                + (unit.getUnitId() == existing.getUnitId() ? "  [CURRENT]" : ""),
                unit.getStatus() + " | " + InputHelper.money(unit.getMonthlyRent()) + "/month");
        }
        int currentUnitChoice = 1;
        for (int i = 0; i < units.size(); i++) if (units.get(i).getUnitId() == existing.getUnitId()) currentUnitChoice = i + 1;
        int unitChoice = InputHelper.readChoiceOrKeep(scanner, "Unit choice (number)", units.size(), currentUnitChoice);
        existing.setUnitId(units.get(unitChoice - 1).getUnitId());
        User currentTenant = userService.getUserById(existing.getTenantId());
        ConsoleUi.choiceListStart("Change tenant", "Current: " + (currentTenant == null ? "Unknown" : currentTenant.getFullName()) + ". Enter keeps them.");
        List<User> tenants = userService.getAllUsers().stream().filter(user -> "TENANT".equalsIgnoreCase(user.getRole())).toList();
        for (int i = 0; i < tenants.size(); i++) {
            User tenant = tenants.get(i);
            ConsoleUi.choiceItem(i + 1, tenant.getFullName() + (tenant.getUserId() == existing.getTenantId() ? "  [CURRENT]" : ""), tenant.getEmail());
        }
        int currentTenantChoice = 1;
        for (int i = 0; i < tenants.size(); i++) if (tenants.get(i).getUserId() == existing.getTenantId()) currentTenantChoice = i + 1;
        int tenantChoice = InputHelper.readChoiceOrKeep(scanner, "Tenant choice (number)", tenants.size(), currentTenantChoice);
        existing.setTenantId(tenants.get(tenantChoice - 1).getUserId());
        existing.setStartDate(InputHelper.readDateWithDefault(scanner, "New start date", existing.getStartDate()));
        existing.setEndDate(InputHelper.readDateWithDefaultOnOrAfter(scanner, "New end date", existing.getEndDate(), existing.getStartDate()));
        existing.setAgreedRent(InputHelper.readPositiveDoubleWithDefault(scanner, "New agreed rent", existing.getAgreedRent()));
        existing.setSecurityDeposit(InputHelper.readDoubleWithDefault(scanner, "New security deposit", existing.getSecurityDeposit()));
        existing.setStatus(InputHelper.readOption(scanner, "New status", List.of("ACTIVE", "EXPIRED", "TERMINATED"), existing.getStatus().toUpperCase()));

        if (leaseService.updateLease(existing)) {
            System.out.println("Lease updated successfully!");
        } else {
            System.out.println("Failed to update lease.");
        }
    }

    private void deleteLease() {
        ConsoleUi.clearScreen();
        Lease lease = chooseLease("Choose a lease to delete");
        if (lease == null) return;
        if (leaseService.deleteLease(lease.getLeaseId())) {
            System.out.println("Lease deleted! Unit status returned to AVAILABLE.");
        } else {
            System.out.println("Failed to delete lease (ID may not exist or has invoices).");
        }
    }

    private Lease chooseLease(String prompt) {
        List<Lease> leases = leaseService.getAllLeases();
        if (leases.isEmpty()) {
            System.out.println("No leases found.");
            return null;
        }
        ConsoleUi.choiceListStart("Leases", prompt + " by number.");
        for (int i = 0; i < leases.size(); i++) {
            Lease lease = leases.get(i);
            Unit unit = unitService.getUnitById(lease.getUnitId());
            User tenant = userService.getUserById(lease.getTenantId());
            ConsoleUi.choiceItem(i + 1, tenant == null ? "Unknown tenant" : tenant.getFullName(),
                (unit == null ? "Unit #" + lease.getUnitId() : unit.getUnitNumber())
                    + " | " + lease.getStartDate() + " to " + lease.getEndDate()
                    + " | " + InputHelper.money(lease.getAgreedRent()) + "/mo | " + lease.getStatus());
        }
        return leases.get(InputHelper.readChoice(scanner, "  " + prompt + " (number): ", leases.size()) - 1);
    }
}
