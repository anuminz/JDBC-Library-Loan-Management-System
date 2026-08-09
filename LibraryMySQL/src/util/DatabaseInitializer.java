package util;

import connection.ConnectionManager;
import java.sql.Connection;
import java.sql.Statement;

public class DatabaseInitializer {

    public static void initializeDatabase() {

        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement()) {

            

            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS Members (" +
                    "MemberID INT PRIMARY KEY AUTO_INCREMENT, " +
                    "Name VARCHAR(100), " +
                    "Email VARCHAR(100) UNIQUE, " +
                    "ActiveLoans INT DEFAULT 0)");

            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS Books (" +
                    "BookID INT PRIMARY KEY AUTO_INCREMENT, " +
                    "Title VARCHAR(200), " +
                    "ISBN VARCHAR(30) UNIQUE, " +
                    "Available BOOLEAN DEFAULT TRUE)");

            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS Loans (" +
                    "LoanID INT PRIMARY KEY AUTO_INCREMENT, " +
                    "MemberID INT, " +
                    "BookID INT, " +
                    "LoanDate DATE, " +
                    "ReturnDate DATE, " +
                    "FOREIGN KEY (MemberID) REFERENCES Members(MemberID), " +
                    "FOREIGN KEY (BookID) REFERENCES Books(BookID))");

            
            createIndexIfMissing(stmt, "idx_isbn", "Books", "ISBN");
            createIndexIfMissing(stmt, "idx_member", "Loans", "MemberID");
            createIndexIfMissing(stmt, "idx_return", "Loans", "ReturnDate");

            
            java.sql.ResultSet rs = stmt.executeQuery("SELECT COUNT(*) AS cnt FROM Members");
            rs.next();
            int memberCount = rs.getInt("cnt");
            rs.close();

            if (memberCount == 0) {
                stmt.executeUpdate("INSERT INTO Members(Name, Email, ActiveLoans) VALUES" +
                        "('Alice', 'alice@gmail.com', 0)," +
                        "('Bob', 'bob@gmail.com', 0)");

                stmt.executeUpdate("INSERT INTO Books(Title, ISBN, Available) VALUES" +
                        "('Java Fundamentals', 'ISBN101', TRUE)," +
                        "('Database Systems', 'ISBN102', TRUE)");
            }

            System.out.println("Database initialized successfully.");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    
    private static void createIndexIfMissing(Statement stmt, String indexName,
                                               String table, String column) throws Exception {
        String checkSql = "SELECT COUNT(*) AS cnt FROM information_schema.statistics " +
                "WHERE table_schema = DATABASE() AND table_name = '" + table +
                "' AND index_name = '" + indexName + "'";

        java.sql.ResultSet rs = stmt.executeQuery(checkSql);
        rs.next();
        int exists = rs.getInt("cnt");
        rs.close();

        if (exists == 0) {
            stmt.executeUpdate("CREATE INDEX " + indexName + " ON " + table + "(" + column + ")");
        }
    }
}
