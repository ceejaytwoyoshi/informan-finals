package org.example;

import com.mysql.cj.protocol.Resultset;
import db.DBConnection;
import dao.itemDAO;

import javax.xml.transform.Result;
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
            System.out.println(
                    "1. Item Menu\n" +
                    "0. Exit");
            Scanner sc = new Scanner(System.in);
            String menuInput = sc.nextLine().trim();
            try {
                menuChoice = Integer.parseInt(menuInput);
            } catch (NumberFormatException e){
                menuChoice = -1;
            }
            switch (menuChoice){
                case 1 -> itemDAO.listAllInventory();
                case 0 -> System.out.println("Exiting...");
                default -> System.out.println("Invalid input.");
            }
        } while (menuChoice != 0);
    }
}
