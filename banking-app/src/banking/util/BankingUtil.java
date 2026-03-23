package banking.util;

import java.util.Random;

public class BankingUtil {
    private static int accountCounter = 1000;
    private static int txnCounter = 1;
    private static final Random rng = new Random();

    public static String generateAccountNumber() {
        accountCounter++;
        return "ACC" + String.format("%07d", accountCounter);
    }

    public static String generateTransactionId() {
        return "TXN" + String.format("%06d", txnCounter++);
    }

    public static void printDivider() {
        System.out.println("─".repeat(70));
    }

    public static void printDoubleDivider() {
        System.out.println("═".repeat(70));
    }

    public static void printHeader(String title) {
        printDoubleDivider();
        int padding = (70 - title.length()) / 2;
        System.out.println(" ".repeat(padding) + title);
        printDoubleDivider();
    }

    public static void printSuccess(String msg) {
        System.out.println("\n✔  " + msg);
    }

    public static void printError(String msg) {
        System.out.println("\n✘  ERROR: " + msg);
    }

    public static void printInfo(String msg) {
        System.out.println("ℹ  " + msg);
    }
}
