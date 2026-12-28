package com.apartmentrentalsystem.main.view;

import com.apartmentrentalsystem.main.model.Payment;
import com.apartmentrentalsystem.main.model.Invoice;
import com.apartmentrentalsystem.main.service.InvoiceService;
import com.apartmentrentalsystem.main.service.PaymentService;
import java.util.List;
import java.util.Scanner;

public class PaymentView {
    private final PaymentService paymentService;
    private final InvoiceService invoiceService;
    private final Scanner scanner;

    public PaymentView(PaymentService paymentService, InvoiceService invoiceService, Scanner scanner) {
        this.paymentService = paymentService;
        this.invoiceService = invoiceService;
        this.scanner = scanner;
    }

    public void showMenu(int currentUserId) {
        int choice = -1;
        while (choice != 0) {
            InputHelper.printHeader("PAYMENT MANAGEMENT");
            ConsoleUi.menuItem("1", "Record payment", "Apply a payment to an invoice");
            ConsoleUi.menuItem("2", "View payments", "Browse payment history");
            ConsoleUi.menuItem("3", "View payment", "Choose a payment to inspect");
            ConsoleUi.menuItem("4", "Delete payment", "Remove a payment record");
            ConsoleUi.menuItem("0", "Back", "Return to dashboard");
            choice = InputHelper.readMenuChoice(scanner, "\n  Select an option: ", 4);

            switch (choice) {
                case 1:
                    recordPayment(currentUserId);
                    break;
                case 2:
                    viewAllPayments();
                    break;
                case 3:
                    findPayment();
                    break;
                case 4:
                    deletePayment();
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

    private void recordPayment(int currentUserId) {
        ConsoleUi.clearScreen();
        List<Invoice> invoices = invoiceService.getAllInvoices().stream()
            .filter(invoice -> invoice.getTotalDue() > paymentService.getTotalPaidForInvoice(invoice.getInvoiceId()))
            .toList();
        if (invoices.isEmpty()) {
            System.out.println("There are no invoices with an outstanding balance.");
            return;
        }
        ConsoleUi.choiceListStart("Invoices with balance", "Choose an invoice to record a payment against.");
        for (int i = 0; i < invoices.size(); i++) {
            Invoice invoice = invoices.get(i);
            double balance = invoice.getTotalDue() - paymentService.getTotalPaidForInvoice(invoice.getInvoiceId());
            ConsoleUi.choiceItem(i + 1, "Invoice for " + invoice.getBillingMonth(),
                "Outstanding balance: " + InputHelper.money(balance));
        }
        int invoiceId = invoices.get(InputHelper.readChoice(scanner, "Choose an invoice (number): ", invoices.size()) - 1).getInvoiceId();
        double balance = invoices.stream().filter(invoice -> invoice.getInvoiceId() == invoiceId).findFirst().orElseThrow().getTotalDue()
            - paymentService.getTotalPaidForInvoice(invoiceId);
        double amount = InputHelper.readPositiveDoubleAtMost(scanner, "Amount paid", balance);
        String method = InputHelper.readOption(scanner, "Payment method", List.of("CASH", "BANK_TRANSFER", "EWALLET"), "CASH");
        String reference = InputHelper.readOptionalText(scanner, "Reference number", 100);

        Payment payment = new Payment(0, invoiceId, currentUserId, amount, method, reference, null);
        if (paymentService.recordPayment(payment)) {
            System.out.println("Payment recorded! Invoice status updated automatically.");
        } else {
            System.out.println("Failed to record payment. Check the selected invoice and amount.");
        }
    }

    private void viewAllPayments() {
        ConsoleUi.clearScreen();
        List<Payment> payments = paymentService.getAllPayments();
        if (payments.isEmpty()) {
            System.out.println("No payments found.");
            return;
        }
        System.out.println("\n  PAYMENT HISTORY");
        System.out.printf("  %-8s %-10s %-12s %-16s %-18s %-20s %s%n", "PAYMENT", "INVOICE", "RECORDED BY", "AMOUNT", "METHOD", "REFERENCE", "DATE");
        System.out.println("  ------------------------------------------------------------------------------------------------------");
        for (Payment p : payments) {
            System.out.printf("  %-8d %-10d %-12d %-16s %-18s %-20.20s %s%n", p.getPaymentId(), p.getInvoiceId(),
                p.getRecordedBy(), InputHelper.money(p.getAmountPaid()), p.getPaymentMethod(),
                p.getReferenceNumber() == null ? "-" : p.getReferenceNumber(), p.getPaymentDate());
        }
    }

    private void findPayment() {
        ConsoleUi.clearScreen();
        Payment payment = choosePayment("Choose a payment to view");
        if (payment == null) return;
        Invoice invoice = invoiceService.getInvoiceById(payment.getInvoiceId());
        System.out.println("Payment #" + payment.getPaymentId() + " | Invoice month: "
            + (invoice == null ? "Unknown" : invoice.getBillingMonth()) + " | Amount: " + InputHelper.money(payment.getAmountPaid())
            + " | Method: " + payment.getPaymentMethod() + " | Reference: " + payment.getReferenceNumber()
            + " | Date: " + payment.getPaymentDate());
    }

    private void deletePayment() {
        ConsoleUi.clearScreen();
        Payment payment = choosePayment("Choose a payment to delete");
        if (payment == null) return;
        if (paymentService.deletePayment(payment.getPaymentId())) {
            System.out.println("Payment deleted successfully!");
        } else {
            System.out.println("Failed to delete payment (ID may not exist).");
        }
    }

    private Payment choosePayment(String prompt) {
        List<Payment> payments = paymentService.getAllPayments();
        if (payments.isEmpty()) {
            System.out.println("No payments found.");
            return null;
        }
        ConsoleUi.choiceListStart("Payments", prompt + " by number.");
        for (int i = 0; i < payments.size(); i++) {
            Payment payment = payments.get(i);
            Invoice invoice = invoiceService.getInvoiceById(payment.getInvoiceId());
            ConsoleUi.choiceItem(i + 1, InputHelper.money(payment.getAmountPaid()) + " | " + payment.getPaymentMethod(),
                "Invoice month " + (invoice == null ? "Unknown" : invoice.getBillingMonth()) + " | " + payment.getPaymentDate()
                    + " | " + (payment.getReferenceNumber() == null ? "No reference" : payment.getReferenceNumber()));
        }
        return payments.get(InputHelper.readChoice(scanner, "  " + prompt + " (number): ", payments.size()) - 1);
    }
}
