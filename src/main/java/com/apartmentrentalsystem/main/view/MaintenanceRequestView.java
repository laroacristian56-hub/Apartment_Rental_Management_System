package com.apartmentrentalsystem.main.view;

import com.apartmentrentalsystem.main.model.MaintenanceRequest;
import com.apartmentrentalsystem.main.model.Unit;
import com.apartmentrentalsystem.main.model.User;
import com.apartmentrentalsystem.main.service.MaintenanceRequestService;
import com.apartmentrentalsystem.main.service.UnitService;
import com.apartmentrentalsystem.main.service.UserService;
import java.util.List;
import java.util.Scanner;

public class MaintenanceRequestView {
    private final MaintenanceRequestService requestService;
    private final UnitService unitService;
    private final UserService userService;
    private final Scanner scanner;

    public MaintenanceRequestView(MaintenanceRequestService requestService, UnitService unitService,
                                  UserService userService, Scanner scanner) {
        this.requestService = requestService;
        this.unitService = unitService;
        this.userService = userService;
        this.scanner = scanner;
    }

    public void showMenu() {
        int choice = -1;
        while (choice != 0) {
            InputHelper.printHeader("MAINTENANCE REQUESTS");
            ConsoleUi.menuItem("1", "Add request", "Log a property issue");
            ConsoleUi.menuItem("2", "View requests", "Browse resident requests");
            ConsoleUi.menuItem("3", "View request", "Choose a request to inspect");
            ConsoleUi.menuItem("4", "Update request", "Assign or change status");
            ConsoleUi.menuItem("5", "Delete request", "Remove a request record");
            ConsoleUi.menuItem("0", "Back", "Return to dashboard");
            choice = InputHelper.readMenuChoice(scanner, "\n  Select an option: ", 5);

            switch (choice) {
                case 1:
                    addRequest();
                    break;
                case 2:
                    viewAllRequests();
                    break;
                case 3:
                    findRequest();
                    break;
                case 4:
                    updateRequest();
                    break;
                case 5:
                    deleteRequest();
                    break;
                case 0:
                    System.out.println("Returning to main menu...");
                    break;
                default:
                    System.out.println("Invalid choice. Try again.");
            }
            if (choice != 0) ConsoleUi.pause(scanner);
        }
    }

    private void addRequest() {
        ConsoleUi.clearScreen();
        List<Unit> units = unitService.getAllUnits();
        List<User> tenants = userService.getAllUsers().stream()
            .filter(user -> "TENANT".equalsIgnoreCase(user.getRole()) && user.isActive()).toList();
        List<User> staff = userService.getAllUsers().stream()
            .filter(user -> "STAFF".equalsIgnoreCase(user.getRole()) && user.isActive()).toList();
        if (units.isEmpty() || tenants.isEmpty()) {
            System.out.println("Add a unit and an active tenant before creating a request.");
            return;
        }
        int unitId = chooseUnit(units, "Choose a unit");
        int tenantId = chooseUser(tenants, "Choose a tenant");
        Integer assignedTo = staff.isEmpty() ? null : chooseOptionalStaff(staff);
        String title = InputHelper.readRequiredText(scanner, "Issue title", 100);
        String description = InputHelper.readRequiredText(scanner, "Description", 5000);
        String priority = InputHelper.readOption(scanner, "Priority", List.of("LOW", "MEDIUM", "HIGH"), "MEDIUM");

        MaintenanceRequest req = new MaintenanceRequest(0, unitId, tenantId, assignedTo,
            title, description, priority, "OPEN", "");
        if (requestService.addRequest(req)) {
            System.out.println("Maintenance request added successfully!");
        } else {
            System.out.println("Failed to add request. Check the selected unit and tenant, title, and description.");
        }
    }

    private void viewAllRequests() {
        ConsoleUi.clearScreen();
        List<MaintenanceRequest> requests = requestService.getAllRequests();
        if (requests.isEmpty()) {
            System.out.println("No maintenance requests found.");
            return;
        }
        System.out.println("\n  MAINTENANCE QUEUE");
        System.out.printf("  %-8s %-10s %-10s %-12s %-28s %-12s %s%n", "REQUEST", "UNIT", "TENANT", "ASSIGNED TO", "TITLE", "PRIORITY", "STATUS");
        System.out.println("  -----------------------------------------------------------------------------------------------------");
        for (MaintenanceRequest r : requests) {
            System.out.printf("  %-8d %-10d %-10d %-12s %-28.28s %-12s %s%n", r.getRequestId(), r.getUnitId(),
                r.getTenantId(), r.getAssignedTo() == null ? "Unassigned" : r.getAssignedTo().toString(),
                r.getTitle(), r.getPriority(), r.getStatus());
        }
    }

    private void findRequest() {
        ConsoleUi.clearScreen();
        MaintenanceRequest request = chooseRequest("Choose a request to view");
        if (request == null) return;
        Unit unit = unitService.getUnitById(request.getUnitId());
        User tenant = userService.getUserById(request.getTenantId());
        System.out.println("Request #" + request.getRequestId() + " | Unit: " + (unit == null ? "Unknown" : unit.getUnitNumber())
            + " | Tenant: " + (tenant == null ? "Unknown" : tenant.getFullName()) + " | Title: " + request.getTitle()
            + " | Description: " + request.getDescription() + " | Priority: " + request.getPriority()
            + " | Status: " + request.getStatus() + " | Resolution: " + request.getResolutionNote());
    }

    private void updateRequest() {
        ConsoleUi.clearScreen();
        MaintenanceRequest existing = chooseRequest("Choose a request to update");
        if (existing == null) return;
        List<Unit> units = unitService.getAllUnits();
        if (!units.isEmpty()) existing.setUnitId(chooseUnitWithDefault(units, existing.getUnitId()));
        List<User> tenants = userService.getAllUsers().stream().filter(user -> "TENANT".equalsIgnoreCase(user.getRole())).toList();
        if (!tenants.isEmpty()) existing.setTenantId(chooseUserWithDefault(tenants, existing.getTenantId(), "tenant"));
        List<User> staff = userService.getAllUsers().stream().filter(user -> "STAFF".equalsIgnoreCase(user.getRole())).toList();
        if (!staff.isEmpty()) existing.setAssignedTo(chooseStaffWithDefault(staff, existing.getAssignedTo()));
        existing.setTitle(InputHelper.readTextWithDefault(scanner, "New title", existing.getTitle(), 100));
        existing.setDescription(InputHelper.readTextWithDefault(scanner, "New description", existing.getDescription(), 5000));
        existing.setPriority(InputHelper.readOption(scanner, "New priority", List.of("LOW", "MEDIUM", "HIGH"), existing.getPriority().toUpperCase()));
        existing.setStatus(InputHelper.readOption(scanner, "New status", List.of("OPEN", "IN_PROGRESS", "RESOLVED", "CANCELLED"), existing.getStatus().toUpperCase()));
        existing.setResolutionNote(InputHelper.readTextWithDefault(scanner, "Resolution note", existing.getResolutionNote(), 5000));

        if (requestService.updateRequest(existing)) {
            System.out.println("Maintenance request updated successfully!");
        } else {
            System.out.println("Failed to update maintenance request.");
        }
    }

    private void deleteRequest() {
        ConsoleUi.clearScreen();
        MaintenanceRequest request = chooseRequest("Choose a request to delete");
        if (request == null) return;
        if (requestService.deleteRequest(request.getRequestId())) {
            System.out.println("Maintenance request deleted successfully!");
        } else {
            System.out.println("Failed to delete maintenance request (ID may not exist).");
        }
    }

    private int chooseUnit(List<Unit> units, String label) {
        ConsoleUi.choiceListStart("Apartment units", label + " by number.");
        for (int i = 0; i < units.size(); i++) ConsoleUi.choiceItem(i + 1,
            units.get(i).getUnitNumber() + " | " + units.get(i).getUnitType(), units.get(i).getStatus());
        return units.get(InputHelper.readChoice(scanner, label + " (number): ", units.size()) - 1).getUnitId();
    }

    private MaintenanceRequest chooseRequest(String prompt) {
        List<MaintenanceRequest> requests = requestService.getAllRequests();
        if (requests.isEmpty()) {
            System.out.println("No maintenance requests found.");
            return null;
        }
        ConsoleUi.choiceListStart("Maintenance requests", prompt + " by number.");
        for (int i = 0; i < requests.size(); i++) {
            MaintenanceRequest request = requests.get(i);
            Unit unit = unitService.getUnitById(request.getUnitId());
            User tenant = userService.getUserById(request.getTenantId());
            ConsoleUi.choiceItem(i + 1, request.getTitle(),
                (unit == null ? "Unknown unit" : "Unit " + unit.getUnitNumber()) + " | "
                    + (tenant == null ? "Unknown tenant" : tenant.getFullName()) + " | " + request.getStatus()
                    + " | Priority " + request.getPriority());
        }
        return requests.get(InputHelper.readChoice(scanner, "  " + prompt + " (number): ", requests.size()) - 1);
    }

    private int chooseUnitWithDefault(List<Unit> units, int currentId) {
        int currentChoice = findUserChoiceForUnit(units, currentId);
        ConsoleUi.choiceListStart("Change apartment", "Enter keeps the current apartment.");
        for (int i = 0; i < units.size(); i++) ConsoleUi.choiceItem(i + 1, units.get(i).getUnitNumber(), units.get(i).getStatus());
        int choice = InputHelper.readChoiceOrKeep(scanner, "Unit choice", units.size(), currentChoice);
        return units.get(choice - 1).getUnitId();
    }

    private int findUserChoiceForUnit(List<Unit> units, int unitId) {
        for (int i = 0; i < units.size(); i++) if (units.get(i).getUnitId() == unitId) return i + 1;
        return 1;
    }

    private int chooseUser(List<User> users, String label) {
        ConsoleUi.choiceListStart("Tenants", label + " by number. Enter keeps the current tenant.");
        for (int i = 0; i < users.size(); i++) ConsoleUi.choiceItem(i + 1, users.get(i).getFullName(), users.get(i).getEmail());
        return users.get(InputHelper.readChoice(scanner, label + " (number): ", users.size()) - 1).getUserId();
    }

    private int chooseUserWithDefault(List<User> users, int currentId, String label) {
        ConsoleUi.choiceListStart("Change tenant", "Current tenant is marked below. Enter keeps them.");
        int currentChoice = 1;
        for (int i = 0; i < users.size(); i++) {
            User user = users.get(i);
            if (user.getUserId() == currentId) currentChoice = i + 1;
            ConsoleUi.choiceItem(i + 1, user.getFullName() + (user.getUserId() == currentId ? "  [CURRENT]" : ""), user.getEmail());
        }
        int choice = InputHelper.readChoiceOrKeep(scanner, label + " choice", users.size(), currentChoice);
        return users.get(choice - 1).getUserId();
    }

    private Integer chooseOptionalStaff(List<User> staff) {
        ConsoleUi.choiceListStart("Assign staff", "Optional. Press Enter to leave unassigned.");
        for (int i = 0; i < staff.size(); i++) ConsoleUi.choiceItem(i + 1, staff.get(i).getFullName(), "Staff member");
        int choice = InputHelper.readChoiceOrSkip(scanner, "Staff choice", staff.size());
        return choice == 0 ? null : staff.get(choice - 1).getUserId();
    }

    private Integer chooseStaffWithDefault(List<User> staff, Integer currentId) {
        ConsoleUi.choiceListStart("Available staff", "Enter keeps the current assignment.");
        for (int i = 0; i < staff.size(); i++) ConsoleUi.choiceItem(i + 1, staff.get(i).getFullName(), "Staff member");
        if (currentId == null) {
            int choice = InputHelper.readChoiceOrSkip(scanner, "Staff choice", staff.size());
            return choice == 0 ? null : staff.get(choice - 1).getUserId();
        }
        int currentChoice = 1;
        for (int i = 0; i < staff.size(); i++) if (staff.get(i).getUserId() == currentId) currentChoice = i + 1;
        int choice = InputHelper.readChoiceOrKeep(scanner, "Staff choice", staff.size(), currentChoice);
        return staff.get(choice - 1).getUserId();
    }
}
