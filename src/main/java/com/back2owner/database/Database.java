package com.back2owner.database;

import java.nio.file.*;
import java.sql.*;

public final class Database {
    private static final String URL;
    static {
        try {
            Path dir = Path.of(System.getProperty("user.home"), ".back2owner"); Files.createDirectories(dir);
            URL = "jdbc:sqlite:" + dir.resolve("back2owner.db").toAbsolutePath();
        } catch (Exception e) { throw new ExceptionInInitializerError(e); }
    }
    private Database() {}
    public static Connection open() throws SQLException {
        Connection c = DriverManager.getConnection(URL);
        try (Statement s = c.createStatement()) { s.execute("PRAGMA foreign_keys=ON"); s.execute("PRAGMA busy_timeout=5000"); }
        return c;
    }
    public static void initialize() {
        String[] sql = {
            "CREATE TABLE IF NOT EXISTS users(id INTEGER PRIMARY KEY, name TEXT NOT NULL, email TEXT UNIQUE COLLATE NOCASE NOT NULL, password_hash TEXT NOT NULL, role TEXT NOT NULL DEFAULT 'USER')",
            "CREATE TABLE IF NOT EXISTS lost_reports(id INTEGER PRIMARY KEY, reporter_id INTEGER NOT NULL REFERENCES users(id), category TEXT NOT NULL, name TEXT NOT NULL, description TEXT NOT NULL, lost_date TEXT NOT NULL, location TEXT NOT NULL, status TEXT NOT NULL DEFAULT 'Open', image_path TEXT)",
            "CREATE TABLE IF NOT EXISTS found_reports(id INTEGER PRIMARY KEY, finder_id INTEGER NOT NULL REFERENCES users(id), category TEXT NOT NULL, name TEXT NOT NULL, description TEXT NOT NULL, found_date TEXT NOT NULL, location TEXT NOT NULL, storage_location TEXT NOT NULL, status TEXT NOT NULL DEFAULT 'Open', image_path TEXT)",
            "CREATE TABLE IF NOT EXISTS claims(id INTEGER PRIMARY KEY, found_id INTEGER NOT NULL REFERENCES found_reports(id), claimant_id INTEGER NOT NULL REFERENCES users(id), private_evidence TEXT NOT NULL, status TEXT NOT NULL DEFAULT 'Pending Review', reviewer_id INTEGER REFERENCES users(id), review_note TEXT DEFAULT '', claimant_response TEXT NOT NULL DEFAULT '', created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP)",
            "CREATE TABLE IF NOT EXISTS matches(id INTEGER PRIMARY KEY, lost_id INTEGER NOT NULL REFERENCES lost_reports(id), found_id INTEGER NOT NULL REFERENCES found_reports(id), score INTEGER NOT NULL, reasons TEXT NOT NULL, staff_status TEXT NOT NULL DEFAULT 'Pending Review', UNIQUE(lost_id,found_id))",
            "CREATE TABLE IF NOT EXISTS handovers(id INTEGER PRIMARY KEY, claim_id INTEGER NOT NULL UNIQUE REFERENCES claims(id), staff_id INTEGER NOT NULL REFERENCES users(id), collected_at TEXT NOT NULL, confirmation TEXT NOT NULL)",
            "CREATE INDEX IF NOT EXISTS idx_found_status ON found_reports(status)", "CREATE INDEX IF NOT EXISTS idx_lost_status ON lost_reports(status)", "CREATE INDEX IF NOT EXISTS idx_claim_status ON claims(status)"
        };
        try (Connection c = open(); Statement s = c.createStatement()) { for (String statement : sql) s.execute(statement); }
        catch (SQLException e) { throw new IllegalStateException("Could not initialize local database", e); }
        try (Connection c = open(); Statement s = c.createStatement()) {
            s.execute("ALTER TABLE claims ADD COLUMN claimant_response TEXT NOT NULL DEFAULT ''");
        } catch (SQLException e) {
            if (e.getMessage() == null || !e.getMessage().toLowerCase().contains("duplicate column"))
                throw new IllegalStateException("Could not update local database schema", e);
        }
    }
}
