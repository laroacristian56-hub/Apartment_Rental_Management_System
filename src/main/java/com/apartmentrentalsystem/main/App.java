package com.apartmentrentalsystem.main;

import com.apartmentrentalsystem.main.model.User;
import com.apartmentrentalsystem.main.repository.AuditLogRepository;
import com.apartmentrentalsystem.main.repository.AuditLogRepositoryImpl;
import com.apartmentrentalsystem.main.repository.InvoiceRepository;
import com.apartmentrentalsystem.main.repository.InvoiceRepositoryImpl;
import com.apartmentrentalsystem.main.repository.LeaseRepository;
import com.apartmentrentalsystem.main.repository.LeaseRepositoryImpl;
import com.apartmentrentalsystem.main.repository.MaintenanceRequestRepository;
import com.apartmentrentalsystem.main.repository.MaintenanceRequestRepositoryImpl;
import com.apartmentrentalsystem.main.repository.PaymentRepository;
import com.apartmentrentalsystem.main.repository.PaymentRepositoryImpl;
import com.apartmentrentalsystem.main.repository.UnitRepository;
import com.apartmentrentalsystem.main.repository.UnitRepositoryImpl;
import com.apartmentrentalsystem.main.repository.UserRepository;
import com.apartmentrentalsystem.main.repository.UserRepositoryImpl;
import com.apartmentrentalsystem.main.service.AuditLogService;
import com.apartmentrentalsystem.main.service.AuditLogServiceImpl;
import com.apartmentrentalsystem.main.service.InvoiceService;
import com.apartmentrentalsystem.main.service.InvoiceServiceImpl;
import com.apartmentrentalsystem.main.service.LeaseService;
import com.apartmentrentalsystem.main.service.LeaseServiceImpl;
import com.apartmentrentalsystem.main.service.MaintenanceRequestService;
import com.apartmentrentalsystem.main.service.MaintenanceRequestServiceImpl;
import com.apartmentrentalsystem.main.service.PaymentService;
import com.apartmentrentalsystem.main.service.PaymentServiceImpl;
import com.apartmentrentalsystem.main.service.UnitService;
import com.apartmentrentalsystem.main.service.UnitServiceImpl;
import com.apartmentrentalsystem.main.service.UserService;
import com.apartmentrentalsystem.main.service.UserServiceImpl;
import com.apartmentrentalsystem.main.view.AuditLogView;
import com.apartmentrentalsystem.main.view.ConsoleUi;
import com.apartmentrentalsystem.main.view.InputHelper;
import com.apartmentrentalsystem.main.view.InvoiceView;
import com.apartmentrentalsystem.main.view.LeaseView;
import com.apartmentrentalsystem.main.view.MaintenanceRequestView;
import com.apartmentrentalsystem.main.view.PaymentView;
import com.apartmentrentalsystem.main.view.TenantView;
import com.apartmentrentalsystem.main.view.UnitView;
import com.apartmentrentalsystem.main.view.UserView;
import java.util.Scanner;

/**
 * Entry point of the Apartment Rental Management System.
 * Wires Repository -> Service -> View and shows role-based menus after Login.
 */
public class App {
    public static void main(String[] args) {
        ConsoleUi.enableUtf8Output();
        Scanner scanner = new Scanner(System.in);

        // 1. Repositories (Data Access Layer)
        UserRepository userRepo = new UserRepositoryImpl();
        UnitRepository unitRepo = new UnitRepositoryImpl();
        LeaseRepository leaseRepo = new LeaseRepositoryImpl();
        InvoiceRepository invoiceRepo = new InvoiceRepositoryImpl();
        PaymentRepository paymentRepo = new PaymentRepositoryImpl();
        MaintenanceRequestRepository requestRepo = new MaintenanceRequestRepositoryImpl();
        AuditLogRepository auditLogRepo = new AuditLogRepositoryImpl();

        // 2. Services (Business Logic Layer)
        UserService userService = new UserServiceImpl(userRepo);
        UnitService unitService = new UnitServiceImpl(unitRepo);
        LeaseService leaseService = new LeaseServiceImpl(leaseRepo, unitRepo);
        InvoiceService invoiceService = new InvoiceServiceImpl(invoiceRepo);
        PaymentService paymentService = new PaymentServiceImpl(paymentRepo, invoiceRepo);
        MaintenanceRequestService requestService = new MaintenanceRequestServiceImpl(requestRepo);
        AuditLogService auditLogService = new AuditLogServiceImpl(auditLogRepo);

        // 3. Views (Presentation Layer)
        UserView userView = new UserView(userService, scanner);
        UnitView unitView = new UnitView(unitService, scanner);
        LeaseView leaseView = new LeaseView(leaseService, unitService, userService, scanner);
        InvoiceView invoiceView = new InvoiceView(invoiceService, leaseService, unitService, userService, scanner);
        PaymentView paymentView = new PaymentView(paymentService, invoiceService, scanner);
        MaintenanceRequestView requestView = new MaintenanceRequestView(requestService, unitService, userService, scanner);
        AuditLogView auditLogView = new AuditLogView(
            auditLogService, unitService, leaseService, invoiceService, paymentService, requestService, userService, scanner
        );
        TenantView tenantView = new TenantView(
            leaseService, unitService, invoiceService, paymentService, requestService, auditLogService, scanner
        );

        // 4. Login & Authenticate Loop
        int choice = -1;
        while (choice != 0) {
            ConsoleUi.home();
            choice = InputHelper.readMenuChoice(scanner, "  Select an option: ", 1);

            if (choice == 1) {
                ConsoleUi.clearScreen();
                InputHelper.printHeader("SIGN IN TO YOUR WORKSPACE");
                System.out.println("  Enter your account details below.\n");
                String email = InputHelper.readEmail(scanner, "Email address");
                String password = InputHelper.readPassword(scanner, "Password");

                User currentUser = userService.authenticate(email, password);
                if (currentUser == null) {
                    System.out.println(ConsoleUi.error("Sign in failed. Check your details or contact an administrator."));
                    ConsoleUi.pause(scanner);
                    continue;
                }

                auditLogService.log(currentUser.getUserId(), "LOGIN", "Role: " + currentUser.getRole());
                System.out.println(ConsoleUi.success("Signed in as " + currentUser.getFullName() + "."));

                String role = currentUser.getRole().toUpperCase();
                if (role.equals("ADMIN")) {
                    showAdminMenu(currentUser, userView, unitView, leaseView, auditLogView, auditLogService, scanner);
                } else if (role.equals("STAFF")) {
                    showStaffMenu(currentUser, unitView, leaseView, invoiceView, paymentView, requestView, auditLogService, scanner);
                } else if (role.equals("TENANT")) {
                    tenantView.showMenu(currentUser);
                } else {
                    System.out.println("Unknown user role: " + role);
                }
            } else if (choice == 0) {
                System.out.println("Goodbye!");
            } else {
                System.out.println("Invalid option.");
            }
        }

        scanner.close();
    }

    private static void showAdminMenu(User admin, UserView userView, UnitView unitView,
                                      LeaseView leaseView, AuditLogView auditLogView,
                                      AuditLogService auditLogService, Scanner scanner) {
        int choice = -1;
        while (choice != 0) {
            ConsoleUi.dashboard("ADMIN", admin.getFullName(), new String[] {
                "1|User accounts|Residents, staff, and access",
                "2|Units and pricing|Availability and monthly rent",
                "3|Leases|Create and manage agreements",
                "4|Reports and audit log|Review activity and records",
                "0|Log out|Return to the home screen"
            });
            choice = InputHelper.readMenuChoice(scanner, "  Select an option: ", 4);

            switch (choice) {
                case 1:
                    userView.showMenu();
                    break;
                case 2:
                    unitView.showMenu();
                    break;
                case 3:
                    leaseView.showMenu();
                    break;
                case 4:
                    auditLogView.showMenu();
                    break;
                case 0:
                    auditLogService.log(admin.getUserId(), "LOGOUT", "Admin logged out.");
                    System.out.println("Logged out.");
                    break;
                default:
                    System.out.println("Invalid choice. Try again.");
            }
        }
    }

    private static void showStaffMenu(User staff, UnitView unitView, LeaseView leaseView,
                                      InvoiceView invoiceView, PaymentView paymentView,
                                      MaintenanceRequestView requestView,
                                      AuditLogService auditLogService, Scanner scanner) {
        int choice = -1;
        while (choice != 0) {
            ConsoleUi.dashboard("STAFF", staff.getFullName(), new String[] {
                "1|Units and pricing|Availability and monthly rent",
                "2|Leases|Create and manage agreements",
                "3|Invoices|Billing and due dates",
                "4|Payments|Record and review payments",
                "5|Maintenance requests|Track resident issues",
                "0|Log out|Return to the home screen"
            });
            choice = InputHelper.readMenuChoice(scanner, "  Select an option: ", 5);

            switch (choice) {
                case 1:
                    unitView.showMenu();
                    break;
                case 2:
                    leaseView.showMenu();
                    break;
                case 3:
                    invoiceView.showMenu();
                    break;
                case 4:
                    paymentView.showMenu(staff.getUserId());
                    break;
                case 5:
                    requestView.showMenu();
                    break;
                case 0:
                    auditLogService.log(staff.getUserId(), "LOGOUT", "Staff logged out.");
                    System.out.println("Logged out.");
                    break;
                default:
                    System.out.println("Invalid choice. Try again.");
            }
        }
    }
}
