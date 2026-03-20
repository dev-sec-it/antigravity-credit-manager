package com.antigravity.creditmanager;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import java.io.File;
import java.nio.file.Files;

public class DatabaseHelper {
    private static final String DB_DIR = System.getenv("APPDATA") + File.separator + "AntigravityCreditManager";
    private static final String DB_PATH = DB_DIR + File.separator + "credits.db";
    private static final String URL = "jdbc:sqlite:" + DB_PATH;
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    static {
        try {
            File dir = new File(DB_DIR);
            if (!dir.exists()) dir.mkdirs();
            
            // Migration: Move local credits.db to AppData if it exists
            File localDB = new File("credits.db");
            File targetDB = new File(DB_PATH);
            if (localDB.exists() && !targetDB.exists()) {
                Files.copy(localDB.toPath(), targetDB.toPath());
            }

            try (Connection conn = DriverManager.getConnection(URL)) {
                if (conn != null) {
                    String sql = "CREATE TABLE IF NOT EXISTS credits (" +
                                 "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                                 "email TEXT NOT NULL," +
                                 "timestamp TEXT NOT NULL," +
                                 "renew_timestamp TEXT" +
                                 ");";
                    Statement stmt = conn.createStatement();
                    stmt.execute(sql);
                    
                    // Migration: add column if it doesn't exist
                    try {
                        stmt.execute("ALTER TABLE credits ADD COLUMN renew_timestamp TEXT;");
                    } catch (SQLException ignore) {}
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void addCredit(CreditRecord record) {
        String sql = "INSERT INTO credits(email, timestamp, renew_timestamp) VALUES(?, ?, ?)";
        try (Connection conn = DriverManager.getConnection(URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, record.getEmail());
            pstmt.setString(2, record.getDateTime().format(FORMATTER));
            pstmt.setString(3, record.getRenewDateTime() != null ? record.getRenewDateTime().format(FORMATTER) : null);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void updateCredit(CreditRecord record) {
        String sql = "UPDATE credits SET email = ?, renew_timestamp = ? WHERE id = ?";
        try (Connection conn = DriverManager.getConnection(URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, record.getEmail());
            pstmt.setString(2, record.getRenewDateTime() != null ? record.getRenewDateTime().format(FORMATTER) : null);
            pstmt.setInt(3, record.getId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void deleteCredit(int id) {
        String sql = "DELETE FROM credits WHERE id = ?";
        try (Connection conn = DriverManager.getConnection(URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static List<CreditRecord> getAllCredits() {
        return getCreditsByDate(null);
    }

    public static List<CreditRecord> getCreditsByDate(String dateStr) {
        List<CreditRecord> credits = new ArrayList<>();
        String sql = "SELECT * FROM credits";
        if (dateStr != null && !dateStr.isEmpty()) {
            sql += " WHERE timestamp LIKE ?";
        }
        sql += " ORDER BY timestamp DESC";

        try (Connection conn = DriverManager.getConnection(URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            if (dateStr != null && !dateStr.isEmpty()) {
                pstmt.setString(1, dateStr + "%");
            }
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                String renewTs = rs.getString("renew_timestamp");
                credits.add(new CreditRecord(
                    rs.getInt("id"),
                    rs.getString("email"),
                    LocalDateTime.parse(rs.getString("timestamp"), FORMATTER),
                    renewTs != null ? LocalDateTime.parse(renewTs, FORMATTER) : null
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return credits;
    }
}
