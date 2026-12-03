package ui;

import java.sql.SQLException;
import java.util.Scanner;
import dao.categoryDAO;

public class categoryUI {
    public static void showMenu(Scanner sc) throws SQLException {
        int menuChoice;

        do {
            System.out.println("=".repeat(175));
            System.out.println("Item Table Options");
            System.out.println("""
                    1. Read All Categories
                    2. Add Category
                    3. Update Category
                    4. Delete Category
                    0. Exit Menu""");
            System.out.println("=".repeat(175));

            String menuInput = sc.nextLine().trim();
            try {
                menuChoice = Integer.parseInt(menuInput);
            } catch (NumberFormatException e){
                menuChoice = -1;
            }

            switch (menuChoice){
                case 1 -> categoryDAO.listAll();
                case 2 -> categoryDAO.create(sc);
                case 3 -> categoryDAO.update(sc);
                case 4 -> categoryDAO.delete(sc);
            }
        } while (menuChoice != 0);
    }
}
