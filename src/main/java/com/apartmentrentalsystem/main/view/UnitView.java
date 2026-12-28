package com.apartmentrentalsystem.main.view;

import com.apartmentrentalsystem.main.model.Unit;
import com.apartmentrentalsystem.main.service.UnitService;
import java.util.List;
import java.util.Scanner;

public class UnitView {
    private final UnitService unitService;
    private final Scanner scanner;

    public UnitView(UnitService unitService, Scanner scanner) {
        this.unitService = unitService;
        this.scanner = scanner;
    }

    public void showMenu() {
        int choice = -1;
        while (choice != 0) {
            InputHelper.printHeader("UNIT MANAGEMENT");
            ConsoleUi.menuItem("1", "Add unit", "Register a rental home");
            ConsoleUi.menuItem("2", "View units", "Browse units and availability");
            ConsoleUi.menuItem("3", "View unit", "Choose a home to inspect");
            ConsoleUi.menuItem("4", "Update unit", "Edit unit information");
            ConsoleUi.menuItem("5", "Delete unit", "Remove a unit");
            ConsoleUi.menuItem("0", "Back", "Return to dashboard");
            choice = InputHelper.readMenuChoice(scanner, "\n  Select an option: ", 5);

            switch (choice) {
                case 1:
                    addUnit();
                    break;
                case 2:
                    viewAllUnits();
                    break;
                case 3:
                    findUnit();
                    break;
                case 4:
                    updateUnit();
                    break;
                case 5:
                    deleteUnit();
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

    private void addUnit() {
        ConsoleUi.clearScreen();
        String number = InputHelper.readRequiredText(scanner, "Unit number (example A-101)", 20);
        int floor = InputHelper.readNonNegativeInt(scanner, "Floor number");
        String type = InputHelper.readOption(scanner, "Unit type", List.of("STUDIO", "1BR", "2BR", "3BR"), "STUDIO");
        double rent = InputHelper.readPositiveDouble(scanner, "Monthly rent");
        String notes = InputHelper.readOptionalText(scanner, "Notes", 1000);

        Unit unit = new Unit(0, number, floor, type, rent, "AVAILABLE", notes);
        if (unitService.addUnit(unit)) {
            System.out.println("Unit added successfully!");
        } else {
            System.out.println("Failed to add unit. Check your inputs.");
        }
    }

    private void viewAllUnits() {
        ConsoleUi.clearScreen();
        List<Unit> units = unitService.getAllUnits();
        if (units.isEmpty()) {
            System.out.println("No units found.");
            return;
        }
        System.out.println("\n  RENTAL UNITS");
        System.out.printf("  %-5s %-12s %-8s %-12s %-16s %s%n", "ID", "UNIT", "FLOOR", "TYPE", "MONTHLY RENT", "STATUS");
        System.out.println("  -------------------------------------------------------------------------");
        for (Unit u : units) {
            System.out.printf("  %-5d %-12s %-8d %-12s %-16s %s%n", u.getUnitId(), u.getUnitNumber(),
                u.getFloorNumber(), u.getUnitType(), InputHelper.money(u.getMonthlyRent()), u.getStatus());
        }
    }

    private void findUnit() {
        ConsoleUi.clearScreen();
        Unit u = chooseUnit("Choose a unit to view");
        if (u == null) return;
        System.out.println("Unit: " + u.getUnitNumber() + " | Floor: " + u.getFloorNumber()
            + " | Type: " + u.getUnitType() + " | Rent: " + InputHelper.money(u.getMonthlyRent())
            + " | Status: " + u.getStatus() + " | Notes: " + u.getNotes());
    }

    private void updateUnit() {
        ConsoleUi.clearScreen();
        Unit existing = chooseUnit("Choose a unit to update");
        if (existing == null) return;
        existing.setUnitNumber(InputHelper.readTextWithDefault(scanner, "New unit number", existing.getUnitNumber(), 20));
        existing.setFloorNumber(InputHelper.readNonNegativeIntWithDefault(scanner, "New floor number", existing.getFloorNumber()));
        existing.setUnitType(InputHelper.readOption(scanner, "New unit type", List.of("STUDIO", "1BR", "2BR", "3BR"), existing.getUnitType().toUpperCase()));
        existing.setMonthlyRent(InputHelper.readPositiveDoubleWithDefault(scanner, "New monthly rent", existing.getMonthlyRent()));
        existing.setStatus(InputHelper.readOption(scanner, "New status", List.of("AVAILABLE", "OCCUPIED", "MAINTENANCE"), existing.getStatus().toUpperCase()));
        existing.setNotes(InputHelper.readTextWithDefault(scanner, "New notes", existing.getNotes(), 1000));

        if (unitService.updateUnit(existing)) {
            System.out.println("Unit updated successfully!");
        } else {
            System.out.println("Failed to update unit.");
        }
    }

    private void deleteUnit() {
        ConsoleUi.clearScreen();
        Unit unit = chooseUnit("Choose a unit to delete");
        if (unit == null) return;
        if (unitService.deleteUnit(unit.getUnitId())) {
            System.out.println("Unit deleted successfully!");
        } else {
            System.out.println("Failed to delete unit (ID may not exist or is in use).");
        }
    }

    private Unit chooseUnit(String prompt) {
        List<Unit> units = unitService.getAllUnits();
        if (units.isEmpty()) {
            System.out.println("No units found.");
            return null;
        }
        ConsoleUi.choiceListStart("Rental units", prompt + " by number.");
        for (int i = 0; i < units.size(); i++) {
            Unit unit = units.get(i);
            ConsoleUi.choiceItem(i + 1, unit.getUnitNumber() + " | " + unit.getUnitType(),
                "Floor " + unit.getFloorNumber() + " | " + InputHelper.money(unit.getMonthlyRent()) + "/month | " + unit.getStatus());
        }
        return units.get(InputHelper.readChoice(scanner, "  " + prompt + " (number): ", units.size()) - 1);
    }
}
