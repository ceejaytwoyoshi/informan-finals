package ui;

import java.sql.SQLException;
import java.util.Scanner;
import dao.itemDAO;

public class itemUI {
    // Show Main Menu
    public static void showMenu(Scanner sc) throws SQLException {
        int menuChoice;

        do {
            System.out.println("=".repeat(175));
            System.out.println("Item Table Options");
            System.out.println("""
                    1. Read Items
                    2. Add Item
                    3. Update Item
                    4. Deactivate Item
                    0. Exit Menu""");
            System.out.println("=".repeat(175));

            String menuInput = sc.nextLine().trim();
            try {
                menuChoice = Integer.parseInt(menuInput);
            } catch (NumberFormatException e){
                menuChoice = -1;
            }

            switch (menuChoice){
                case 1 -> itemDAO.read(sc);
                case 2 -> itemDAO.create(sc);
                case 3 -> itemDAO.update(sc);
                case 4 -> itemDAO.deactivate(sc);
                case 0 -> System.out.println("Exiting...");
                default -> System.out.println("Invalid input.");
            }
        } while (menuChoice != 0);
    }
}
