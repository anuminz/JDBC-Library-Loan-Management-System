package service;

import connection.ConnectionManager;

import java.sql.Connection;
import java.sql.PreparedStatement;

public class PerformanceEvaluator {

    public static void benchmarkInsertStrategies(int recordCount) {

        individualInsert(recordCount);
        batchInsert(recordCount);
    }

    private static void individualInsert(int count) {

        String sql = "INSERT INTO Books(Title, ISBN) VALUES (?, ?)";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            long start = System.nanoTime();

            for (int i = 0; i < count; i++) {
                ps.setString(1, "Book" + i);
                ps.setString(2, "ISBN-IND-" + System.nanoTime() + i);
                ps.executeUpdate();
            }

            long end = System.nanoTime();

            double ms = (end - start) / 1_000_000.0;

            System.out.println("Individual Inserts: " + ms + " ms");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void batchInsert(int count) {

        String sql = "INSERT INTO Books(Title, ISBN) VALUES (?, ?)";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            long start = System.nanoTime();

            for (int i = 0; i < count; i++) {
                ps.setString(1, "BatchBook" + i);
                ps.setString(2, "ISBN-BATCH-" + System.nanoTime() + i);
                ps.addBatch();
            }

            ps.executeBatch();

            long end = System.nanoTime();

            double ms = (end - start) / 1_000_000.0;

            System.out.println("Batch Inserts: " + ms + " ms");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
