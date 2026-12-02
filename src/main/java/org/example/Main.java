package org.example;

import db.DBConnection;
import ui.*;

import java.sql.*;
import java.util.*;


public class Main {
    static void main(String[] args) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            System.out.println("Database Successfully Connected.");
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        int menuChoice;
        do {
            System.out.println("=".repeat(95));
            System.out.println(
                            """
                            1. Manage Inventory Items
                            2. Manage Categories
                            3. Manage Suppliers
                            4. Inventory Reports
                            0. Exit""");
            System.out.println("=".repeat(95));
            Scanner sc = new Scanner(System.in);
            String menuInput = sc.nextLine().trim();
            try {
                menuChoice = Integer.parseInt(menuInput);
            } catch (NumberFormatException e){
                menuChoice = -1;
            }
            switch (menuChoice){
                case 1 -> itemUI.showMenu(sc);
                case 2 -> categoryUI.showMenu(sc);
                case 3 -> supplierUI.showMenu(sc);
                case 4 -> reportUI.show(sc);
                case 0 -> System.out.println("Exiting...");
                default -> System.out.println("Invalid input.");
            }
        } while (menuChoice != 0);
    }
}
