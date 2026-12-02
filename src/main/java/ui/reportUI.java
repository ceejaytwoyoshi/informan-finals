package ui;

import dao.reportDAO;
import dao.supplierDAO;
import java.util.Scanner;

public class reportUI {
    public static void show(Scanner sc) {
        int choice;

        do {
            printMenu();
            System.out.print("Enter your choice: ");

            try {
                choice = Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                choice = -1;   // anything non-numeric counts as invalid
            }

            switch (choice) {
                case 1 -> reportDAO.inventoryList("Medicine");
                case 2 -> reportDAO.inventoryList("Equipment");
                case 3 -> supplierDAO.listAll();
                case 4 -> reportDAO.suppliersWithReceipts();
                case 5 -> reportDAO.transactionReport();
                case 6 -> reportDAO.lowStock();
                case 7 -> reportDAO.expiringBatches(askDays(sc));
                case 8 -> reportDAO.masterList();
                case 0 -> { }   // back to main menu
                default -> System.out.println("Invalid choice. Please try again.");
            }

            // Pause so the report isn't pushed off screen by the menu
            if (choice >= 1 && choice <= 8) {
                System.out.print("\nPress Enter to continue...");
                sc.nextLine();
            }

        } while (choice != 0);
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("=========================================");
        System.out.println(" INVENTORY REPORTS");
        System.out.println("=========================================");
        System.out.println(" 1. Medicines Inventory List");
        System.out.println(" 2. Equipment Inventory List");
        System.out.println(" 3. Supplier List");
        System.out.println(" 4. Suppliers and Stock Receipts");
        System.out.println(" 5. Transaction Report");
        System.out.println(" 6. Low Stock Report");
        System.out.println(" 7. Expired / Expiring Batches");
        System.out.println(" 8. Master Inventory List");
        System.out.println(" 0. Back to Main Menu");
        System.out.println("=========================================");
    }

    // Asks how many days ahead to check; pressing Enter uses 30
    private static int askDays(Scanner sc) {
        System.out.print("Show batches expiring within how many days? [30]: ");
        String input = sc.nextLine().trim();
        return input.isEmpty() ? 30 : Integer.parseInt(input);
    }
}
