package service;

import connection.ConnectionManager;

import java.sql.*;

public class BusinessLogic {

    public static void registerMember(String name, String email) {

        String sql = "INSERT INTO Members(Name, Email) VALUES (?, ?)";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setString(2, email);

            ps.executeUpdate();

            System.out.println("Member registered successfully.");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void addBook(String title, String isbn) {

        String sql = "INSERT INTO Books(Title, ISBN) VALUES (?, ?)";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, title);
            ps.setString(2, isbn);

            ps.executeUpdate();

            System.out.println("Book added successfully.");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void viewLoans() {

        String sql = "SELECT * FROM Loans";

        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                System.out.println(
                        rs.getInt("LoanID") + " | " +
                                rs.getInt("MemberID") + " | " +
                                rs.getInt("BookID") + " | " +
                                rs.getDate("LoanDate")
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
