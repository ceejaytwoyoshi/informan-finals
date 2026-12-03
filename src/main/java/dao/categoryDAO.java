package dao;

import db.DBConnection;
import java.sql.*;
import java.util.Scanner;

public class categoryDAO {
    // Ask Helper
    private static String ask(Scanner sc, String label, String current) {
        System.out.printf("%s [%s]: ", label, current);
        String input = sc.nextLine().trim();
        return input.isEmpty() ? current : input;
    }

    // CREATE
    public static void create(Scanner sc) throws SQLException {
        String sqlQuery = "INSERT INTO category (category_name, description) VALUES (?, ?)";
        String name, description;
        System.out.print("Category Name: ");
        name = sc.nextLine().trim();
        System.out.print("Category Description: ");
        description = sc.nextLine().trim();


        System.out.println("Save this Category?\n" +
                "Type Y for YES, or N for NO.");
        if (!sc.nextLine().trim().equalsIgnoreCase("Y")) {
            System.out.println("Cancelled.");
            return;
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sqlQuery)) {
            ps.setString(1, name);
            ps.setString(2, description);
            ps.executeUpdate();
        }
    }

    // READ
    public static void listAll() throws SQLException {
        String sqlQuery = "SELECT category_id, category_name, description FROM category ORDER BY category_id";
        String printFormat = "%-4s %-25s %s%n";

        System.out.println("=".repeat(175));
        System.out.printf(printFormat, "ID", "Category Name", "Description");
        System.out.println("-".repeat(175));
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sqlQuery);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                System.out.printf(printFormat,
                        rs.getInt("category_id"),
                        rs.getString("category_name"),
                        rs.getString("description"));
            }
        }
        System.out.println("=".repeat(175));
    }

    // Update

    public static void update(Scanner sc) {
        System.out.print("Enter category ID to update: ");
        String id = sc.nextLine().trim();

        String selectQuery = "SELECT * FROM category WHERE category_id = ?";
        String updateQuery =
                """
                UPDATE category
                SET category_name = ?, description = ?
                WHERE category_id = ?
                """;

        try (Connection conn = DBConnection.getConnection()){
            // get initial values
            String name, description;

            try (PreparedStatement ps = conn.prepareStatement(selectQuery)){
                ps.setString(1, id);
                try (ResultSet rs = ps.executeQuery()){
                    if (!rs.next()){
                        System.out.println("Category not found.");
                        return;
                    }
                    name        = rs.getString("category_name");
                    description = rs.getString("description");
                }
            }

            // ask for new values

            System.out.println("Press Enter to keep the current value");
            name        = ask(sc, "Category Name", name);
            description = ask(sc, "Category Description", description);

            // save

            try (PreparedStatement ps = conn.prepareStatement(updateQuery)){
                ps.setString(1, name);
                ps.setString(2, description);
                ps.setInt(3, Integer.parseInt(id));

                ps.executeUpdate();
                System.out.println("Description successfully updated!");
            }

        } catch (SQLException e) {
            if (e.getErrorCode() == 1048) {
                System.out.println("Error: category not found.");
            } else if (e.getErrorCode() == 1062) {
                System.out.println("Error: category name already exists.");
            } else {
                System.out.println("Error updating item: " + e.getMessage());
            }
        }


    }

    // DELETE
    public static void delete(Scanner sc) {
        System.out.print("Enter category ID to delete: ");
        int categoryId = Integer.parseInt(sc.nextLine().trim());

        String sqlQuery = "DELETE FROM category WHERE category_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sqlQuery)) {

            ps.setInt(1, categoryId);

            System.out.print("Delete Category? (Y/N): ");
            if (!sc.nextLine().trim().equalsIgnoreCase("Y")) {
                System.out.println("Deletion Cancelled.");
                return;
            }

            if (ps.executeUpdate() > 0) {
                System.out.println("Category successfully deleted!");
            } else {
                System.out.println("Category not found.");
            }

        } catch (SQLException e) {
            if (e.getErrorCode() == 1451) {
                System.out.println("Cannot delete: this category still contains items.");
            } else {
                System.out.println("Error deleting category: " + e.getMessage());
            }
        }
    }
}