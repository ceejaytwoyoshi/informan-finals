package dao;

import db.DBConnection;

import java.sql.*;
import java.util.Scanner;

public class itemDAO {
    // Ask Helper
    private static String ask(Scanner sc, String label, String current) {
        System.out.printf("%s [%s]: ", label, current);
        String input = sc.nextLine().trim();
        return input.isEmpty() ? current : input;
    }

    // Create
    public static void create(Scanner sc) throws SQLException {

        System.out.println("Please enter the following information");
        System.out.print("Item Code    : ");
        String i_code = sc.nextLine().trim();
        System.out.print("Item Name    : ");
        String i_name = sc.nextLine().trim();
        System.out.print("Item Type    : ");
        String i_type = sc.nextLine().trim();
        System.out.print("Category     : ");
        String i_category = sc.nextLine().trim();
        System.out.print("Unit         : ");
        String i_unit = sc.nextLine().trim();
        System.out.print("Reorder Level: ");
        int i_reorderLevel = Integer.parseInt(sc.nextLine().trim());

        System.out.println("Save this Item?\n" +
                "Type Y for YES, or N for NO.");
        if (!sc.nextLine().trim().equalsIgnoreCase("Y")) {
            System.out.println("Cancelled.");
            return;
        }


        String sqlQuery = """
                INSERT INTO item (item_code, item_name, item_type, unit, reorder_level, category_id)
                VALUES (?, ?, ?, ?, ?, (SELECT category_id FROM category WHERE category_name = ?))
                """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sqlQuery)){

            ps.setString(1, i_code);
            ps.setString(2, i_name);
            ps.setString(3, i_type);
            ps.setString(4, i_unit);
            ps.setInt(5, i_reorderLevel);
            ps.setString(6, i_category);

            ps.executeUpdate();
            System.out.println("Item added!");
        } catch (SQLException e){
            if (e.getErrorCode() == 1062) {
                System.out.println("Error: Item code already exists.");
            } else if (e.getErrorCode() == 1048) {
                System.out.println("Error: Category not found.");
            } else {
                System.out.println("Error adding item: " + e.getMessage());
            }
        }
    }


    // Read (and its subfunctions)

    public static void read(Scanner sc) throws SQLException {
        int menuChoice;

        do {
            System.out.println("Select what part of the table you want to view.");
            System.out.println("=".repeat(175));
            System.out.println("""
                    Options
                    1. View All
                    2. Search by Keyword
                    3. Search by Item Code
                    0. Exit Menu""");
            System.out.println("=".repeat(175));


            String menuInput = sc.nextLine().trim();
            try {
                menuChoice = Integer.parseInt(menuInput);
            } catch (NumberFormatException e){
                menuChoice = -1;
            }

            switch (menuChoice){
                case 1 -> listAll();
                case 2 -> searchByKeyword(sc);
                case 3 -> searchByCode(sc);
                case 0 -> System.out.println("Exiting...");
                default -> {
                    System.out.println("Invalid input.");
                }
            }
        } while (menuChoice != 0);
    }


    // List All
    public static void listAll() throws SQLException {
        String sqlQuery = """
        SELECT item.item_id, item.item_code, item.item_name, item.item_type, item.unit, item.is_active, category.category_name from item
        JOIN category ON category.category_id = item.category_id
        ORDER BY item.item_id
        """;

        String printFormat = "%-5s %-9s %-26s %-10s %-9s %-8s %-20s%n";

        System.out.println("=".repeat(175));
        System.out.printf(printFormat,
                "ID", "Code", "Item Name", "Type", "Unit", "Active", "Category");
        System.out.println("-".repeat(175));
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sqlQuery);
             ResultSet rs = ps.executeQuery()){
            while (rs.next()){
                System.out.printf(printFormat,
                        rs.getInt("item_id"),
                        rs.getString("item_code"),
                        rs.getString("item_name"),
                        rs.getString("item_type"),
                        rs.getString("unit"),
                        rs.getBoolean("is_active") ? "Yes" : "No",
                        rs.getString("category_name"));
            }
        }
        System.out.println("=".repeat(175));
    }

    // Search by Keyword
    public static void searchByKeyword(Scanner sc){
        System.out.println("Please enter your keyword: ");
        String input = sc.nextLine().trim().toLowerCase();

        String selectQuery = """
                SELECT item.item_id, item.item_code, item.item_name, item.item_type, item.unit, item.reorder_level, item.is_active, category.category_name
                FROM item
                JOIN category ON category.category_id = item.category_id
                WHERE item.item_code LIKE ?
                OR item.item_name LIKE ?
                OR item.item_type LIKE ?
                OR item.unit LIKE ?
                OR category.category_name LIKE ?
                ORDER BY item.item_code;
                """;

        String pattern = "%" + input + "%";
        String format = "%-5s %-9s %-26s %-10s %-9s %-8s %-24s%n";




        try(Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(selectQuery)){

            for (int i = 1; i <= 5; i++){
                ps.setString(i, pattern);
            }

            try(ResultSet rs = ps.executeQuery()){
                if (!rs.next()){
                    System.out.println("No matching items found.");
                    return;
                }

                System.out.println("=".repeat(175));
                System.out.printf(format,
                        "ID", "Code", "Item Name", "Type", "Unit", "Active", "Category");
                System.out.println("-".repeat(175));

                while (rs.next()) {
                    System.out.printf(format,
                            rs.getInt("item_id"),
                            rs.getString("item_code"),
                            rs.getString("item_name"),
                            rs.getString("item_type"),
                            rs.getString("unit"),
                            rs.getBoolean("is_active") ? "Yes" : "No",
                            rs.getString("category_name"));
                }
                System.out.println("=".repeat(175));
            }
        } catch (SQLException e) {
            System.out.println("Error searching for item: " + e.getMessage());
        }
    }

    // Search by Item Code
    public static void searchByCode(Scanner sc) {
        System.out.println("Please enter item code: ");
        String input = sc.nextLine().trim();

        String selectQuery = """
                SELECT item.item_code, item.item_name, item.item_type, item.unit, item.reorder_level, item.is_active, category.category_name
                FROM item 
                JOIN category ON category.category_id = item.category_id
                WHERE item.item_code = ?
                """;


        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(selectQuery);){

            ps.setString(1, input);

            try (ResultSet rs = ps.executeQuery()){
                if (rs.next()){
                    System.out.printf("Item Code          : %s%n", rs.getString("item_code"));
                    System.out.printf("Item Name          : %s%n", rs.getString("item_name"));
                    System.out.printf("Item Type          : %s%n", rs.getString("item_type"));
                    System.out.printf("Category           : %s%n", rs.getString("category_name"));
                    System.out.printf("Unit               : %s%n", rs.getString("unit"));
                    System.out.printf("Reorder Level      : %s%n", rs.getString("reorder_level"));
                    System.out.printf("Status             : %s%n",
                            rs.getBoolean("is_active") ? "Active" : "Inactive");
                } else {
                    System.out.println("Item code " + input + "not found.");
                }
            }
        } catch (SQLException e) {
            System.out.println("Error searching for item: " + e.getMessage());
        }
    }

    // Update

    public static void update(Scanner sc) throws SQLException {
        System.out.println("Enter item code to update: ");
        String code = sc.nextLine().trim();

        String selectQuery = """
                SELECT item.item_name, item.item_type, item.unit, item.reorder_level, category.category_name
                FROM item 
                JOIN category ON category.category_id = item.category_id
                WHERE item.item_code = ?
                """;
        String updateQuery = """
                UPDATE item
                SET item_name = ?, item_type = ?, unit = ?, reorder_level = ?,
                category_id = (SELECT category_id FROM category WHERE category_name = ?)
                WHERE item_code = ?
                """;

        try (Connection conn = DBConnection.getConnection()) {
            // Step 1: fetch current values
            String name, type, unit, category;
            int reorder;
            try (PreparedStatement ps = conn.prepareStatement(selectQuery)) {
                ps.setString(1, code);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        System.out.println("Item not found.");
                        return;
                    }
                    name     = rs.getString("item_name");
                    type     = rs.getString("item_type");
                    unit     = rs.getString("unit");
                    reorder  = rs.getInt("reorder_level");
                    category = rs.getString("category_name");
                }
            }

            // Step 2: ask for new values (Enter keeps the current one)
            System.out.println("Press Enter to keep the current value.");
            name     = ask(sc, "Item Name", name);
            type     = ask(sc, "Item Type", type);
            unit     = ask(sc, "Unit", unit);
            reorder  = Integer.parseInt(ask(sc, "Reorder Level", String.valueOf(reorder)));
            category = ask(sc, "Category", category);

            // Step 3: save
            try (PreparedStatement ps = conn.prepareStatement(updateQuery)) {
                ps.setString(1, name);
                ps.setString(2, type);
                ps.setString(3, unit);
                ps.setInt(4, reorder);
                ps.setString(5, category);
                ps.setString(6, code);

                ps.executeUpdate();
                System.out.println("Item successfully updated!");
            }

        } catch (SQLException e) {
            if (e.getErrorCode() == 1048) {
                System.out.println("Error: category not found.");
            } else {
                System.out.println("Error updating item: " + e.getMessage());
            }
        }
    }

    // Deactivate (NOT Delete)

    public static void deactivate(Scanner sc){
        System.out.print("Enter item code to deactivate: ");
        String code = sc.nextLine().trim();

        String sql = "UPDATE item SET is_active = FALSE WHERE item_code = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            System.out.print("Deactivate Item? (Y/N): ");
            if (!sc.nextLine().trim().equalsIgnoreCase("Y")) {
                System.out.println("Deletion Cancelled.");
                return;
            }

            ps.setString(1, code);
            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println("Item deactivated.");
            } else {
                System.out.println("Item not found.");
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
