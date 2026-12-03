package ui;

import java.sql.SQLException;
import java.util.Scanner;
import dao.supplierDAO;

public class supplierUI {
    public static void showMenu (Scanner sc){
        int menuChoice;
        do {
            System.out.println("=".repeat(175));
            System.out.println("Item Table Options");
            System.out.println("""
                    1. List Suppliers
                    2. Add Supplier
                    3. Update Supplier
                    4. Delete Supplier
                    0. Exit Menu""");
            System.out.println("=".repeat(175));

            String menuInput = sc.nextLine().trim();
            try {
                menuChoice = Integer.parseInt(menuInput);
            } catch (NumberFormatException e){
                menuChoice = -1;
            }

            switch (menuChoice){
                case 1 -> supplierDAO.listAll();
                case 2 -> supplierDAO.create(sc);
                case 3 -> supplierDAO.update(sc);
                case 4 -> supplierDAO.delete(sc);
                case 0 -> System.out.println("Exiting...");
                default -> System.out.println("Invalid input.");
            }
        } while (menuChoice != 0);
    }
}
