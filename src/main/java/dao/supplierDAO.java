package dao;

import db.DBConnection;
import java.sql.*;
import java.util.Scanner;

public class supplierDAO {
    // Helpers
    private static String ask(Scanner sc, String label, String current) {
        System.out.printf("%s [%s]: ", label, current == null ? "none" : current);
        String input = sc.nextLine().trim();
        return input.isEmpty() ? current : input;
    }

    //Create
    public static void create(Scanner sc){
        System.out.println("Please enter the following information");
        System.out.print("Supplier Name: ");
        String s_name           = sc.nextLine().trim();
        System.out.print("Contact Person Name: ");
        String s_contactName    = sc.nextLine().trim();
        System.out.print("Phone Number: ");
        String s_phoneNumber    = sc.nextLine().trim();
        System.out.print("Email: ");
        String s_email          = sc.nextLine().trim();
        System.out.print("Address: ");
        String s_address        = sc.nextLine().trim();

        System.out.println("Save this Item?\n" +
                "Type Y for YES, or N for NO.");
        if (!sc.nextLine().trim().equalsIgnoreCase("Y")) {
            System.out.println("Cancelled.");
            return;
        }


        String sqlQuery =
                """
                INSERT INTO supplier (supplier_name, contact_person, phone, email, address)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection conn = DBConnection.getConnection();
        PreparedStatement ps = conn.prepareStatement(sqlQuery)){
            ps.setString(1, s_name);
            ps.setString(2, s_contactName);
            ps.setString(3, s_phoneNumber);
            ps.setString(4, s_email);
            ps.setString(5, s_address);
            ps.executeUpdate();
        } catch (SQLException e){
            System.out.println("Error: " + e.getMessage());
        }
    }

    //Read

    public static void listAll() {
        String sqlQuery = "SELECT * FROM supplier ORDER BY supplier_id";
        String printFormat = "%-4s %-35s %-25s %-25s %-35s %s%n";
        System.out.println("=".repeat(175));
        System.out.printf(printFormat,
                "ID", "Supplier Name", "Contact Person", "Phone Number", "Email Address", "Bldg. Address");
        System.out.println("-".repeat(175));
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sqlQuery);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()){
                System.out.printf(printFormat,
                        rs.getInt("supplier_id"),
                        rs.getString("supplier_name"),
                        rs.getString("contact_person"),
                        rs.getString("phone"),
                        rs.getString("email"),
                        rs.getString("address"));
            }
        } catch (SQLException e){
            System.out.println("Error: " + e.getMessage());
        }
        System.out.println("=".repeat(175));
    }

    //Update
    public static void update(Scanner sc) {
        System.out.print("Enter supplier ID to update: ");
        int id = Integer.parseInt(sc.nextLine().trim());

        String selectQuery = """
                SELECT supplier_name, contact_person, phone, email, address
                FROM supplier
                WHERE supplier_id = ?
                """;

        String updateQuery = """
                UPDATE supplier
                SET supplier_name = ?, contact_person = ?, phone = ?, email = ?, address = ?
                WHERE supplier_id = ?
                """;

        try (Connection conn = DBConnection.getConnection()) {

            // Step 1: get current values
            String name, contact, phone, email, address;

            try (PreparedStatement ps = conn.prepareStatement(selectQuery)) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        System.out.println("Supplier not found.");
                        return;
                    }
                    name    = rs.getString("supplier_name");
                    contact = rs.getString("contact_person");
                    phone   = rs.getString("phone");
                    email   = rs.getString("email");
                    address = rs.getString("address");
                }
            }

            // Step 2: ask for new values (Enter keeps the current one)
            System.out.println("Press Enter to keep the current value.");
            name    = ask(sc, "Supplier Name", name);
            contact = ask(sc, "Contact Person", contact);
            phone   = ask(sc, "Phone Number", phone);
            email   = ask(sc, "Email", email);
            address = ask(sc, "Address", address);

            // Step 3: save
            try (PreparedStatement ps = conn.prepareStatement(updateQuery)) {
                ps.setString(1, name);
                ps.setString(2, contact);
                ps.setString(3, phone);
                ps.setString(4, email);
                ps.setString(5, address);
                ps.setInt(6, id);

                ps.executeUpdate();
                System.out.println("Supplier successfully updated!");
            }

        } catch (SQLException e) {
            System.out.println("Error updating supplier: " + e.getMessage());
        }
    }

    //Delete
    public static void delete(Scanner sc) {
        System.out.print("Enter supplier ID to delete: ");
        int id = Integer.parseInt(sc.nextLine().trim());

        String selectQuery = "SELECT supplier_name FROM supplier WHERE supplier_id = ?";
        String deleteQuery = "DELETE FROM supplier WHERE supplier_id = ?";

        try (Connection conn = DBConnection.getConnection()) {

            // Look the supplier up first so the user can confirm
            String name;
            try (PreparedStatement ps = conn.prepareStatement(selectQuery)) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        System.out.println("Supplier not found.");
                        return;
                    }
                    name = rs.getString("supplier_name");
                }
            }

            System.out.print("Delete supplier \"" + name + "\"? (Y/N): ");
            if (!sc.nextLine().trim().equalsIgnoreCase("Y")) {
                System.out.println("Deletion Cancelled.");
                return;
            }

            try (PreparedStatement ps = conn.prepareStatement(deleteQuery)) {
                ps.setInt(1, id);
                int rows = ps.executeUpdate();
                if (rows > 0) {
                    System.out.println("Supplier successfully deleted!");
                } else {
                    System.out.println("Supplier not found.");
                }
            }

        } catch (SQLException e) {
            if (e.getErrorCode() == 1451) {
                System.out.println("Cannot delete: this supplier has stock receipts on record.");
            } else {
                System.out.println("Error deleting supplier: " + e.getMessage());
            }
        }
    }
}
