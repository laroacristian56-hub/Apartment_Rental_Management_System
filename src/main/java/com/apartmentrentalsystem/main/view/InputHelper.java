package com.apartmentrentalsystem.main.view;

import java.text.NumberFormat;
import java.util.Locale;
import java.util.Scanner;

/**
 * Shared console input helpers so Views do not crash on invalid numbers or dates.
 */
public class InputHelper {

    public static void printHeader(String title) {
        ConsoleUi.clearScreen();
        System.out.println();
        System.out.println(ConsoleUi.color("  +------------------------------------------------------------------+", "36"));
        System.out.printf("  | %-66s |%n", title.length() > 66 ? title.substring(0, 63) + "..." : title);
        System.out.println(ConsoleUi.color("  +------------------------------------------------------------------+", "36"));
        System.out.println();
    }

    public static int readChoice(Scanner scanner, String prompt, int max) {
        while (true) {
            System.out.print(prompt);
            int choice = readInt(scanner);
            if (choice >= 1 && choice <= max) return choice;
            System.out.printf("Choose a number from 1 to %d.%n", max);
        }
    }

    public static int readChoiceOrKeep(Scanner scanner, String prompt, int max, int currentChoice) {
        while (true) {
            System.out.print(prompt + " (Enter to keep): ");
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) return currentChoice;
            try {
                int choice = Integer.parseInt(input);
                if (choice >= 1 && choice <= max) return choice;
            } catch (NumberFormatException ignored) {
                // Show the range prompt below.
            }
            System.out.printf("Choose a number from 1 to %d, or press Enter to keep.%n", max);
        }
    }

    public static int readChoiceOrSkip(Scanner scanner, String prompt, int max) {
        while (true) {
            System.out.print(prompt + " (Enter to skip): ");
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) return 0;
            try {
                int choice = Integer.parseInt(input);
                if (choice >= 1 && choice <= max) return choice;
            } catch (NumberFormatException ignored) {
                // Show the range prompt below.
            }
            System.out.printf("Choose a number from 1 to %d, or press Enter to skip.%n", max);
        }
    }

    public static int readMenuChoice(Scanner scanner, String prompt, int max) {
        while (true) {
            System.out.print(prompt);
            int choice = readInt(scanner);
            if (choice >= 0 && choice <= max) return choice;
            System.out.printf("Choose a number from 0 to %d.%n", max);
        }
    }

    public static String readRequiredText(Scanner scanner, String label, int maxLength) {
        while (true) {
            System.out.print("  " + label + ": ");
            String value = scanner.nextLine().trim();
            if (value.isEmpty()) {
                System.out.println("  This field is required.");
            } else if (value.length() > maxLength) {
                System.out.printf("  Keep this to %d characters or fewer.%n", maxLength);
            } else {
                return value;
            }
        }
    }

    public static String readOptionalText(Scanner scanner, String label, int maxLength) {
        while (true) {
            System.out.print("  " + label + " (optional): ");
            String value = scanner.nextLine().trim();
            if (value.length() <= maxLength) return value;
            System.out.printf("  Keep this to %d characters or fewer.%n", maxLength);
        }
    }

    public static String readTextWithDefault(Scanner scanner, String label, String current, int maxLength) {
        while (true) {
            System.out.printf("  %s [%s] (Enter to keep): ", label, current == null ? "" : current);
            String value = scanner.nextLine().trim();
            if (value.isEmpty()) return current == null ? "" : current;
            if (value.length() <= maxLength) return value;
            System.out.printf("  Keep this to %d characters or fewer.%n", maxLength);
        }
    }

    public static String readPasswordWithDefault(Scanner scanner) {
        while (true) {
            System.out.print("  New password (Enter to keep current): ");
            String password = scanner.nextLine();
            if (password.isEmpty()) return null;
            if (!password.isBlank() && password.length() <= 255) return password;
            System.out.println("  Password must contain a character and be 255 characters or fewer.");
        }
    }

    public static String readPhoneWithDefault(Scanner scanner, String current) {
        while (true) {
            System.out.printf("  New phone [%s] (Enter to keep): ", current == null ? "" : current);
            String phone = scanner.nextLine().trim();
            if (phone.isEmpty()) return current == null ? "" : current;
            int digits = phone.replaceAll("\\D", "").length();
            if (phone.length() <= 20 && digits >= 7 && digits <= 15 && phone.matches("[+0-9() .-]+")) return phone;
            System.out.println("  Enter a valid phone number with 7 to 15 digits.");
        }
    }

    public static String readEmail(Scanner scanner, String label) {
        while (true) {
            String email = readRequiredText(scanner, label, 100);
            if (email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) return email;
            System.out.println("  Enter a valid email address, such as name@example.com.");
        }
    }

    public static String readEmailWithDefault(Scanner scanner, String current) {
        while (true) {
            System.out.printf("  New email [%s] (Enter to keep): ", current);
            String email = scanner.nextLine().trim();
            if (email.isEmpty()) return current;
            if (email.length() <= 100 && email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) return email;
            System.out.println("  Enter a valid email address, such as name@example.com.");
        }
    }

    public static String readPhone(Scanner scanner, String label) {
        while (true) {
            System.out.print("  " + label + " (optional): ");
            String phone = scanner.nextLine().trim();
            int digits = phone.replaceAll("\\D", "").length();
            if (phone.isEmpty() || (phone.length() <= 20 && digits >= 7 && digits <= 15 && phone.matches("[+0-9() .-]+"))) return phone;
            System.out.println("  Enter a valid phone number with 7 to 15 digits (or leave it blank).");
        }
    }

    public static String readPassword(Scanner scanner, String label) {
        while (true) {
            System.out.print("  " + label + ": ");
            String password = scanner.nextLine();
            if (!password.isBlank() && password.length() <= 255) return password;
            System.out.println("  Password is required and must be 255 characters or fewer.");
        }
    }

    public static int readPositiveInt(Scanner scanner, String label) {
        while (true) {
            System.out.print("  " + label + ": ");
            int value = readInt(scanner);
            if (value > 0) return value;
            System.out.println("  Enter a number greater than zero.");
        }
    }

    public static int readNonNegativeInt(Scanner scanner, String label) {
        while (true) {
            System.out.print("  " + label + ": ");
            int value = readInt(scanner);
            if (value >= 0) return value;
            System.out.println("  Enter zero or a positive number.");
        }
    }

    public static int readNonNegativeIntWithDefault(Scanner scanner, String label, int defaultValue) {
        while (true) {
            System.out.printf("  %s [%d] (Enter to keep): ", label, defaultValue);
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) return defaultValue;
            try {
                int value = Integer.parseInt(input);
                if (value >= 0) return value;
            } catch (NumberFormatException ignored) {
                // Ask again when the floor is not a whole number.
            }
            System.out.println("  Enter zero or a positive whole number.");
        }
    }

    public static double readPositiveDouble(Scanner scanner, String label) {
        while (true) {
            System.out.print("  " + label + ": ");
            double value = readDouble(scanner);
            if (Double.isFinite(value) && value > 0 && value <= 99_999_999.99) return value;
            System.out.println("  Enter an amount greater than zero and no more than 99,999,999.99.");
        }
    }

    public static double readNonNegativeDouble(Scanner scanner, String label) {
        while (true) {
            System.out.print("  " + label + ": ");
            double value = readDouble(scanner);
            if (Double.isFinite(value) && value >= 0 && value <= 99_999_999.99) return value;
            System.out.println("  Enter an amount from 0 to 99,999,999.99.");
        }
    }

    public static double readDoubleWithDefault(Scanner scanner, String label, double defaultValue) {
        while (true) {
            System.out.printf("%s [%s] (press Enter to use default): ", label, money(defaultValue));
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) return defaultValue;
            try {
                double value = Double.parseDouble(input);
                if (Double.isFinite(value) && value >= 0 && value <= 99_999_999.99) return value;
            } catch (NumberFormatException ignored) {
                // Show the same friendly prompt again for malformed input.
            }
            System.out.println("Enter a valid amount of 0 or more.");
        }
    }

    public static double readPositiveDoubleWithDefault(Scanner scanner, String label, double defaultValue) {
        while (true) {
            System.out.printf("  %s [%s] (press Enter to use default): ", label, money(defaultValue));
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) return defaultValue;
            try {
                double value = Double.parseDouble(input);
                if (Double.isFinite(value) && value > 0 && value <= 99_999_999.99) return value;
            } catch (NumberFormatException ignored) {
                // Ask again when the amount is not a number.
            }
            System.out.println("  Enter an amount greater than zero and no more than 99,999,999.99.");
        }
    }

    public static double readPositiveDoubleAtMost(Scanner scanner, String label, double maximum) {
        while (true) {
            System.out.printf("  %s (up to %s): ", label, money(maximum));
            double value = readDouble(scanner);
            if (Double.isFinite(value) && value > 0 && value <= maximum) return value;
            System.out.println("  Enter an amount greater than zero and no more than the outstanding balance.");
        }
    }

    public static String readDateWithDefault(Scanner scanner, String label, String defaultValue) {
        while (true) {
            System.out.printf("%s [%s] (press Enter to keep): ", label, defaultValue);
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) return defaultValue;
            if (isValidDate(input)) return input;
            System.out.println("Enter a real date in YYYY-MM-DD format.");
        }
    }

    public static String readDateWithDefaultOnOrAfter(Scanner scanner, String label, String defaultValue, String earliestDate) {
        while (true) {
            System.out.printf("  %s [%s] (Enter to keep): ", label, defaultValue);
            String value = scanner.nextLine().trim();
            if (value.isEmpty()) value = defaultValue;
            if (isValidDate(value) && !isBefore(value, earliestDate)) return value;
            System.out.println("  Enter a real date on or after " + earliestDate + ".");
        }
    }

    public static String readDateOnOrAfter(Scanner scanner, String label, String earliestDate) {
        while (true) {
            System.out.print("  " + label + " (YYYY-MM-DD): ");
            String value = scanner.nextLine().trim();
            if (isValidDate(value) && !isBefore(value, earliestDate)) return value;
            System.out.println("  Enter a real date on or after " + earliestDate + ".");
        }
    }

    public static String money(double amount) {
        NumberFormat numberFormat = NumberFormat.getNumberInstance(Locale.US);
        numberFormat.setMinimumFractionDigits(2);
        numberFormat.setMaximumFractionDigits(2);
        return "\u20B1" + numberFormat.format(amount);
    }

    public static String readOption(Scanner scanner, String label, java.util.List<String> options, String defaultValue) {
        ConsoleUi.choiceListStart(label, "Enter a number or type an option. Press Enter for the shown default.");
        for (int i = 0; i < options.size(); i++) {
            String option = options.get(i);
            ConsoleUi.choiceItem(i + 1, option, option.equalsIgnoreCase(defaultValue) ? "Current default" : "");
        }
        while (true) {
            System.out.printf("  %s (number or option) [%s]: ", label, defaultValue);
            String input = scanner.nextLine().trim().toUpperCase();
            if (input.isEmpty()) return defaultValue;
            if (options.contains(input)) return input;
            try {
                int choice = Integer.parseInt(input);
                if (choice >= 1 && choice <= options.size()) return options.get(choice - 1);
            } catch (NumberFormatException ignored) {
                // Show the same simple validation message for text and number inputs.
            }
            System.out.println("Choose one of the listed options.");
        }
    }

    public static int readInt(Scanner scanner) {
        while (true) {
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.print("Please enter a valid whole number: ");
            }
        }
    }

    public static Integer readNullableInt(Scanner scanner) {
        while (true) {
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                return null;
            }
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.print("Please enter a valid whole number (or press Enter to skip): ");
            }
        }
    }

    public static double readDouble(Scanner scanner) {
        while (true) {
            try {
                return Double.parseDouble(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
            System.out.print("Please enter a valid decimal number: ");
            }
        }
    }

    public static boolean readBoolean(Scanner scanner) {
        while (true) {
            String input = scanner.nextLine().trim().toLowerCase();
            if (input.equals("true") || input.equals("yes") || input.equals("y") || input.equals("1")) {
                return true;
            }
            if (input.equals("false") || input.equals("no") || input.equals("n") || input.equals("0")) {
                return false;
            }
            System.out.print("Please enter true or false: ");
        }
    }

    public static boolean readBooleanWithDefault(Scanner scanner, boolean defaultValue) {
        while (true) {
            System.out.printf("  Active account (yes/no) [%s]: ", defaultValue ? "yes" : "no");
            String input = scanner.nextLine().trim().toLowerCase(Locale.ROOT);
            if (input.isEmpty()) return defaultValue;
            if (input.equals("yes") || input.equals("y") || input.equals("true")) return true;
            if (input.equals("no") || input.equals("n") || input.equals("false")) return false;
            System.out.println("  Enter yes or no, or press Enter to keep the current value.");
        }
    }

    public static String readDateString(Scanner scanner) {
        while (true) {
            String input = scanner.nextLine().trim();
            if (isValidDate(input)) {
                return input;
            }
            System.out.print("Please enter a real date as YYYY-MM-DD (e.g. 2026-01-15): ");
        }
    }

    private static boolean isValidDate(String input) {
        try {
            java.time.LocalDate.parse(input);
            return true;
        } catch (java.time.format.DateTimeParseException e) {
            return false;
        }
    }

    private static boolean isBefore(String date, String earliestDate) {
        try {
            return java.time.LocalDate.parse(date).isBefore(java.time.LocalDate.parse(earliestDate));
        } catch (java.time.format.DateTimeParseException e) {
            return true;
        }
    }
}
