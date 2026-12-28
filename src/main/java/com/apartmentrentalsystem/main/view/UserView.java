package com.apartmentrentalsystem.main.view;

import com.apartmentrentalsystem.main.model.User;
import com.apartmentrentalsystem.main.service.UserService;
import java.util.List;
import java.util.Scanner;

public class UserView {
    private final UserService userService;
    private final Scanner scanner;

    public UserView(UserService userService, Scanner scanner) {
        this.userService = userService;
        this.scanner = scanner;
    }

    public void showMenu() {
        int choice = -1;
        while (choice != 0) {
            InputHelper.printHeader("USER MANAGEMENT");
            ConsoleUi.menuItem("1", "Add user", "Create an account");
            ConsoleUi.menuItem("2", "View users", "Browse all accounts");
            ConsoleUi.menuItem("3", "View user", "Choose an account to inspect");
            ConsoleUi.menuItem("4", "Update user", "Edit account details");
            ConsoleUi.menuItem("5", "Delete user", "Remove an account");
            ConsoleUi.menuItem("6", "Test login", "Check sign-in details");
            ConsoleUi.menuItem("0", "Back", "Return to dashboard");
            choice = InputHelper.readMenuChoice(scanner, "\n  Select an option: ", 6);

            switch (choice) {
                case 1:
                    addUser();
                    break;
                case 2:
                    viewAllUsers();
                    break;
                case 3:
                    findUser();
                    break;
                case 4:
                    updateUser();
                    break;
                case 5:
                    deleteUser();
                    break;
                case 6:
                    testLogin();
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

    private void addUser() {
        ConsoleUi.clearScreen();
        String fullName = InputHelper.readRequiredText(scanner, "Full name", 100);
        String email = InputHelper.readEmail(scanner, "Email");
        String phone = InputHelper.readPhone(scanner, "Phone");
        String password = InputHelper.readPassword(scanner, "Password");
        String role = InputHelper.readOption(scanner, "Role", List.of("ADMIN", "STAFF", "TENANT"), "TENANT");

        User user = new User(0, fullName, email, phone, password, role, true, null);
        if (userService.addUser(user)) {
            System.out.println(ConsoleUi.success("User added successfully."));
        } else {
            System.out.println(ConsoleUi.error("Could not add user. Check the details and email address."));
        }
    }

    private void viewAllUsers() {
        ConsoleUi.clearScreen();
        List<User> users = userService.getAllUsers();
        if (users.isEmpty()) {
            System.out.println("No users found.");
            return;
        }
        System.out.println("\n  USERS");
        System.out.printf("  %-5s %-25s %-30s %-18s %-10s %s%n", "ID", "FULL NAME", "EMAIL", "PHONE", "ROLE", "ACTIVE");
        System.out.println("  -----------------------------------------------------------------------------------------------");
        for (User u : users) {
            System.out.printf("  %-5d %-25.25s %-30.30s %-18.18s %-10s %s%n", u.getUserId(), u.getFullName(),
                u.getEmail(), u.getPhone() == null ? "-" : u.getPhone(), u.getRole(), u.isActive() ? "Yes" : "No");
        }
    }

    private void findUser() {
        ConsoleUi.clearScreen();
        User u = chooseUser("Choose a user to view");
        if (u == null) return;
        System.out.println("User: " + u.getFullName() + " | Email: " + u.getEmail()
            + " | Phone: " + u.getPhone() + " | Role: " + u.getRole()
            + " | Active: " + u.isActive());
    }

    private void updateUser() {
        ConsoleUi.clearScreen();
        User existing = chooseUser("Choose a user to update");
        if (existing == null) return;
        existing.setFullName(InputHelper.readTextWithDefault(scanner, "New full name", existing.getFullName(), 100));
        existing.setEmail(InputHelper.readEmailWithDefault(scanner, existing.getEmail()));
        existing.setPhone(InputHelper.readPhoneWithDefault(scanner, existing.getPhone()));
        String newPassword = InputHelper.readPasswordWithDefault(scanner);
        if (newPassword != null) existing.setPasswordHash(newPassword);
        existing.setRole(InputHelper.readOption(scanner, "New role", List.of("ADMIN", "STAFF", "TENANT"), existing.getRole().toUpperCase()));
        existing.setActive(InputHelper.readBooleanWithDefault(scanner, existing.isActive()));

        if (userService.updateUser(existing)) {
            System.out.println("User updated successfully!");
        } else {
            System.out.println("Failed to update user.");
        }
    }

    private void deleteUser() {
        ConsoleUi.clearScreen();
        User user = chooseUser("Choose a user to delete");
        if (user == null) return;
        if (userService.deleteUser(user.getUserId())) {
            System.out.println("User deleted successfully!");
        } else {
            System.out.println("Failed to delete user (ID may not exist or is in use).");
        }
    }

    private void testLogin() {
        ConsoleUi.clearScreen();
        String email = InputHelper.readEmail(scanner, "Email");
        String password = InputHelper.readPassword(scanner, "Password");
        if (userService.login(email, password)) {
            System.out.println("Login successful!");
        } else {
            System.out.println("Invalid email/password or inactive account.");
        }
    }

    private User chooseUser(String prompt) {
        List<User> users = userService.getAllUsers();
        if (users.isEmpty()) {
            System.out.println("No users found.");
            return null;
        }
        ConsoleUi.choiceListStart("Users", prompt + " by number.");
        for (int i = 0; i < users.size(); i++) {
            User user = users.get(i);
            ConsoleUi.choiceItem(i + 1, user.getFullName(), user.getEmail() + " | " + user.getRole()
                + " | " + (user.isActive() ? "Active" : "Inactive"));
        }
        return users.get(InputHelper.readChoice(scanner, "  " + prompt + " (number): ", users.size()) - 1);
    }
}
