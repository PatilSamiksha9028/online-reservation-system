package com.reservation.db;

import com.reservation.util.PasswordUtil;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Handles the SQLite connection and first-run schema/seed data.
 * The database file (reservation.db) is created automatically in the working directory.
 */
public final class Database {

    private static String url = "jdbc:sqlite:reservation.db";

    private Database() {}

    /** Overrides the JDBC URL (used by tests to point at a temporary file). */
    public static void setUrl(String jdbcUrl) {
        url = jdbcUrl;
    }

    public static Connection getConnection() throws SQLException {
        Connection c = DriverManager.getConnection(url);
        try (Statement st = c.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON");
        }
        return c;
    }

    /** Creates tables if missing and seeds demo users/trains on first run. */
    public static void init() throws SQLException {
        try (Connection c = getConnection(); Statement st = c.createStatement()) {
            st.executeUpdate("CREATE TABLE IF NOT EXISTS users ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + "username TEXT NOT NULL UNIQUE,"
                    + "password_hash TEXT NOT NULL)");

            st.executeUpdate("CREATE TABLE IF NOT EXISTS trains ("
                    + "train_no INTEGER PRIMARY KEY,"
                    + "train_name TEXT NOT NULL)");

            st.executeUpdate("CREATE TABLE IF NOT EXISTS reservations ("
                    + "pnr TEXT PRIMARY KEY,"
                    + "passenger_name TEXT NOT NULL,"
                    + "train_no INTEGER NOT NULL,"
                    + "train_name TEXT NOT NULL,"
                    + "class_type TEXT NOT NULL,"
                    + "journey_date TEXT NOT NULL,"
                    + "source TEXT NOT NULL,"
                    + "destination TEXT NOT NULL,"
                    + "booked_by TEXT,"
                    + "booked_at TEXT NOT NULL DEFAULT (datetime('now','localtime')))");

            seedUsers(c);
            seedTrains(c);
        }
    }

    private static void seedUsers(Connection c) throws SQLException {
        String sql = "INSERT OR IGNORE INTO users(username, password_hash) VALUES (?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            addUser(ps, "admin", "admin123");
            addUser(ps, "user", "user123");
        }
    }

    private static void addUser(PreparedStatement ps, String user, String pass) throws SQLException {
        ps.setString(1, user);
        ps.setString(2, PasswordUtil.hash(pass));
        ps.executeUpdate();
    }

    private static void seedTrains(Connection c) throws SQLException {
        Object[][] trains = {
                {12951, "Mumbai Rajdhani Express"},
                {12301, "Howrah Rajdhani Express"},
                {12002, "Bhopal Shatabdi Express"},
                {12627, "Karnataka Express"},
                {12009, "Mumbai Shatabdi Express"},
                {11301, "Udyan Express"},
                {12423, "Dibrugarh Rajdhani Express"},
                {12615, "Grand Trunk Express"},
                {22691, "Bengaluru Rajdhani Express"},
                {12137, "Punjab Mail"},
                {11029, "Koyna Express"},
                {17411, "Mahalaxmi Express"}
        };
        String sql = "INSERT OR IGNORE INTO trains(train_no, train_name) VALUES (?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            for (Object[] t : trains) {
                ps.setInt(1, (Integer) t[0]);
                ps.setString(2, (String) t[1]);
                ps.executeUpdate();
            }
        }
    }
}
