package PropertyMarketPlaceSystem.Helpers;

import java.util.Scanner;

/**
 * Utility class to simplify console printing and coloring.
 * Uses ANSI escape codes to print colored text in the terminal.
 */
public class ConsolePrinter {

    // Reset
    public static final String RESET = "\u001B[0m";

    // Colors
    public static final String RED = "\u001B[31m";
    public static final String GREEN = "\u001B[32m";
    public static final String YELLOW = "\u001B[33m";
    public static final String BLUE = "\u001B[34m";
    public static final String CYAN = "\u001B[36m";

    // Bold
    public static final String BOLD = "\u001B[1m";

    /**
     * Print a normal message + a new line.
     */
    public static void print(String message) {
        System.out.println(message);
    }

    /**
     * Print a normal message without a new line
     */
    public static void printn(String message) {
        System.out.print(message);
    }


    /** Prompts for one line of input. */
    public static String prompt(Scanner scanner, String message) {
        printn(message);
        return scanner.nextLine();
    }

    /**
     * Print a success message in green.
     */
    public static void success(String message) {
        System.out.println(GREEN + message + RESET);
    }

    /**
     * Print an error message in red.
     */
    public static void error(String message) {
        System.out.println(RED + message + RESET);
    }

    /**
     * Print a warning message in yellow.
     */
    public static void warning(String message) {
        System.out.println(YELLOW + message + RESET);
    }

    /**
     * Print an informational message in blue.
     */
    public static void info(String message) {
        System.out.println(BLUE + message + RESET);
    }

    /**
     * Print a section title in bold cyan.
     */
    public static void title(String message) {
        System.out.println("\n" + BOLD + CYAN + "==== " + message + " ====" + RESET);
    }

    /**
     * Print a separator line.
     */
    public static void line() {
        System.out.println("-------------------------------------");
    }
}