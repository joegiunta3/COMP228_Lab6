package com.example.lab6;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.Statement;

public class LottoDao {

    private static final String DB_URL = "jdbc:sqlite:lotto.db";

    public static void initialize() {
        String sql = """
                CREATE TABLE IF NOT EXISTS lotto_results (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    run_group INTEGER NOT NULL,
                    run_index INTEGER NOT NULL,
                    generated_at TEXT NOT NULL,
                    min_value INTEGER NOT NULL,
                    max_value INTEGER NOT NULL,
                    quantity INTEGER NOT NULL,
                    numbers TEXT NOT NULL
                );
                """;

        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (Exception e) {
            throw new RuntimeException("DB init failed: " + e.getMessage(), e);
        }
    }

    public static void insertResult(int runGroup, int min, int max, int quantity, LottoResult result) {
        String sql = """
                INSERT INTO lotto_results
                (run_group, run_index, generated_at, min_value, max_value, quantity, numbers)
                VALUES (?, ?, ?, ?, ?, ?, ?);
                """;

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, runGroup);
            ps.setInt(2, result.getRunIndex());
            ps.setString(3, result.getGeneratedAt().toString());
            ps.setInt(4, min);
            ps.setInt(5, max);
            ps.setInt(6, quantity);
            ps.setString(7, result.numbersAsString());

            ps.executeUpdate();
        } catch (Exception e) {
            throw new RuntimeException("Insert failed: " + e.getMessage(), e);
        }
    }
}
