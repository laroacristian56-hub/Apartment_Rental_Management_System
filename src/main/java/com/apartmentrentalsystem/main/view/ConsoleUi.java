package com.apartmentrentalsystem.main.view;

import java.util.Locale;
import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

public final class ConsoleUi {
    private static final int BOX_WIDTH = 66;
    private static final boolean COLOR = supportsColor();

    private ConsoleUi() { }

    public static void enableUtf8Output() {
        setWindowsConsoleToUtf8();
        System.setOut(new PrintStream(new FileOutputStream(FileDescriptor.out), true, StandardCharsets.UTF_8));
    }

    private static void setWindowsConsoleToUtf8() {
        if (!isWindows()) return;
        try {
            Process process = new ProcessBuilder("cmd.exe", "/c", "chcp 65001 > nul").inheritIO().start();
            process.waitFor();
        } catch (java.io.IOException e) {
            // Keep UTF-8 output enabled even when the console code page cannot be changed.
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static void home() {
        clearScreen();
        border();
        boxLine("");
        boxLine("                 .--------------------.");
        boxLine("                 |  []  |  []  |  []  |");
        boxLine("                 |------+-----+-------|");
        boxLine("                 |  []  |  []  |  []  |");
        boxLine("                 |------+-----+-------|");
        boxLine("                 |  []  |  []  |  []  |");
        boxLine("                 |------+-----+-------|");
        boxLine("                 |  []  |  []  |  []  |");
        boxLine("                 |------+-----+-------|");
        boxLine("                 |  []  |  []  |  []  |");
        boxLine("                 '--------------------'");
        boxLine("");
        boxCentered("APARTMENT RENTAL MANAGEMENT", "1;97");
        boxCentered("A calmer way to manage homes, leases, and residents.", "90");
        boxLine("");
        border();
        System.out.println();
        System.out.println(color("  GET STARTED", "1;36"));
        System.out.println("  --------------------------------------------------------------");
        menuItem("1", "Sign in", "Open your workspace");
        menuItem("0", "Exit", "Close the application");
        System.out.println("  --------------------------------------------------------------");
    }

    public static void dashboard(String role, String name, String[] options) {
        clearScreen();
        System.out.println();
        border();
        boxLine(color("HOME / " + role.toUpperCase(Locale.ROOT), "1;36"));
        boxLine(color("Welcome back, " + name, "1;97"));
        border();
        System.out.println();
        System.out.println(color("  YOUR WORKSPACE", "1;36"));
        System.out.println("  --------------------------------------------------------------");
        for (String option : options) {
            String[] parts = option.split("\\|", 3);
            menuItem(parts[0], parts[1], parts.length > 2 ? parts[2] : "");
        }
        System.out.println("  --------------------------------------------------------------");
    }

    public static void menuItem(String number, String title, String detail) {
        System.out.printf("  %s  %-28s %s%n", color("[" + number + "]", "1;36"), title, color(detail, "90"));
    }

    public static void choiceListStart(String title, String instruction) {
        System.out.println();
        border();
        styledBoxLine(title.toUpperCase(Locale.ROOT), "1;36");
        styledBoxLine(instruction, "90");
        border();
    }

    public static void choiceItem(int number, String title, String details) {
        boxLine(String.format("%02d  %s", number, fit(title, BOX_WIDTH - 4)));
        if (details != null && !details.isBlank()) boxLine("    " + fit(details, BOX_WIDTH - 4));
        border();
    }

    public static void clearScreen() {
        if (System.console() != null && isWindows() && clearWindowsConsole()) return;

        System.out.print("\033[2J\033[H");
        System.out.flush();
    }

    private static boolean clearWindowsConsole() {
        try {
            Process process = new ProcessBuilder("cmd", "/c", "cls").inheritIO().start();
            return process.waitFor() == 0;
        } catch (java.io.IOException e) {
            return false;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    private static boolean isWindows() {
        return System.getProperty("os.name", "").toLowerCase(Locale.ROOT).startsWith("windows");
    }

    public static void pause(java.util.Scanner scanner) {
        System.out.print("\nPress Enter to continue...");
        scanner.nextLine();
    }

    public static String color(String text, String code) {
        return COLOR ? "\u001b[" + code + "m" + text + "\u001b[0m" : text;
    }

    public static String success(String text) { return color("  [OK] " + text, "32"); }
    public static String error(String text) { return color("  [!]  " + text, "31"); }
    public static String info(String text) { return color("  [i]  " + text, "36"); }

    private static void border() {
        System.out.println(color("  +" + "-".repeat(BOX_WIDTH) + "+", "36"));
    }

    private static void boxLine(String text) {
        System.out.printf("  |%-" + BOX_WIDTH + "s|%n", fit(text, BOX_WIDTH));
    }

    private static void styledBoxLine(String text, String style) {
        String padded = String.format("%-" + BOX_WIDTH + "s", fit(text, BOX_WIDTH));
        System.out.println("  |" + color(padded, style) + "|");
    }

    private static void boxCentered(String text, String style) {
        int padding = Math.max(0, (BOX_WIDTH - text.length()) / 2);
        boxLine(" ".repeat(padding) + color(text, style));
    }

    private static String fit(String text, int width) {
        if (text.length() <= width) return text;
        return text.substring(0, Math.max(0, width - 3)) + "...";
    }

    private static boolean supportsColor() {
        if (System.getenv("NO_COLOR") != null) return false;
        String term = System.getenv("TERM");
        return System.console() != null || System.getenv("WT_SESSION") != null
            || System.getenv("ANSICON") != null || (term != null && !term.equalsIgnoreCase("dumb"));
    }
}
