package dao;

import db.DBConnection;
import java.sql.*;
import java.util.Scanner;

public class categoryDAO {

    // CREATE
    public static void add(Scanner sc) throws SQLException {
        String sql = "INSERT INTO category (category_name, description) VALUES (?, ?)";
        String name, description;
        System.out.print("Category Name: ");
        name = sc.nextLine().trim();
        System.out.print("Category Description: ");
        description = sc.nextLine().trim();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, description);
            ps.executeUpdate();
        }
    }

    // READ
    public static void listAll() throws SQLException {
        String sql = "SELECT category_id, category_name, description FROM category ORDER BY category_id";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                System.out.printf("%-4d %-25s %s%n",
                        rs.getInt("category_id"),
                        rs.getString("category_name"),
                        rs.getString("description"));
            }
        }
    }

    // just do the fuckin update shit later bro :sob:

    // DELETE
    public static boolean delete(Scanner sc) throws SQLException {
        System.out.print("Enter category ID to delete: ");
        String categoryId = sc.nextLine().trim();

        String sql = "DELETE FROM category WHERE category_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, Integer.parseInt(categoryId));
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            if (e.getErrorCode() == 1451) {
                System.out.println("Cannot delete: this category still contains items.");
                return false;
            }
            throw e;
        }
    }
}