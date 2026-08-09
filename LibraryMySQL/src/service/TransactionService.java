package service;

import connection.ConnectionManager;

import java.sql.*;

public class TransactionService {

    public static void processLoan(int memberId, int bookId) {

        String checkBook = "SELECT Available FROM Books WHERE BookID=?";
        String updateBook = "UPDATE Books SET Available=FALSE WHERE BookID=?";
        String insertLoan = "INSERT INTO Loans(MemberID, BookID, LoanDate) VALUES (?, ?, CURRENT_DATE)";
        String updateMember = "UPDATE Members SET ActiveLoans = ActiveLoans + 1 WHERE MemberID=?";

        try (Connection conn = ConnectionManager.getConnection()) {

            conn.setAutoCommit(false);

            Savepoint savepoint = null;

            try (
                    PreparedStatement ps1 = conn.prepareStatement(checkBook);
                    PreparedStatement ps2 = conn.prepareStatement(updateBook);
                    PreparedStatement ps3 = conn.prepareStatement(insertLoan);
                    PreparedStatement ps4 = conn.prepareStatement(updateMember)
            ) {

                ps1.setInt(1, bookId);
                ResultSet rs = ps1.executeQuery();

                if (rs.next() && rs.getBoolean("Available")) {

                    ps2.setInt(1, bookId);
                    ps2.executeUpdate();

                    savepoint = conn.setSavepoint();

                    ps3.setInt(1, memberId);
                    ps3.setInt(2, bookId);
                    ps3.executeUpdate();

                    ps4.setInt(1, memberId);
                    ps4.executeUpdate();

                    conn.commit();
                    System.out.println("Loan processed successfully.");

                } else {
                    System.out.println("Book not available.");
                }

            } catch (SQLException e) {

                if (savepoint != null) {
                    conn.rollback(savepoint);
                } else {
                    conn.rollback();
                }

                System.out.println("Transaction rolled back.");
                e.printStackTrace();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
