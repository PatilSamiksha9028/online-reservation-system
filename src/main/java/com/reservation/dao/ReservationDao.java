package com.reservation.dao;

import com.reservation.db.Database;
import com.reservation.model.Reservation;

import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ReservationDao {

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final int MAX_PNR_ATTEMPTS = 10;

    /**
     * Saves the reservation and returns it with a newly generated, unique 10-digit PNR.
     * Uniqueness is guaranteed by the PRIMARY KEY on pnr; on the (very rare) collision
     * a new number is generated and the insert retried.
     */
    public Reservation save(Reservation r, String bookedBy) throws SQLException {
        String sql = "INSERT INTO reservations(pnr, passenger_name, train_no, train_name, class_type,"
                + " journey_date, source, destination, booked_by) VALUES (?,?,?,?,?,?,?,?,?)";

        try (Connection c = Database.getConnection()) {
            for (int attempt = 0; attempt < MAX_PNR_ATTEMPTS; attempt++) {
                String pnr = generatePnr();
                try (PreparedStatement ps = c.prepareStatement(sql)) {
                    ps.setString(1, pnr);
                    ps.setString(2, r.getPassengerName());
                    ps.setInt(3, r.getTrainNo());
                    ps.setString(4, r.getTrainName());
                    ps.setString(5, r.getClassType());
                    ps.setString(6, r.getJourneyDate());
                    ps.setString(7, r.getSource());
                    ps.setString(8, r.getDestination());
                    ps.setString(9, bookedBy);
                    ps.executeUpdate();
                    r.setPnr(pnr);
                    break;
                } catch (SQLException e) {
                    boolean duplicate = e.getMessage() != null
                            && e.getMessage().toUpperCase().contains("UNIQUE");
                    if (!duplicate || attempt == MAX_PNR_ATTEMPTS - 1) {
                        throw e;
                    }
                }
            }
        }
        return findByPnr(r.getPnr());
    }

    /** Looks up a booking by PNR (parameterised query - safe against SQL injection). */
    public Reservation findByPnr(String pnr) throws SQLException {
        String sql = "SELECT pnr, passenger_name, train_no, train_name, class_type, journey_date,"
                + " source, destination, booked_at FROM reservations WHERE pnr = ?";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, pnr);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                Reservation r = new Reservation();
                r.setPnr(rs.getString("pnr"));
                r.setPassengerName(rs.getString("passenger_name"));
                r.setTrainNo(rs.getInt("train_no"));
                r.setTrainName(rs.getString("train_name"));
                r.setClassType(rs.getString("class_type"));
                r.setJourneyDate(rs.getString("journey_date"));
                r.setSource(rs.getString("source"));
                r.setDestination(rs.getString("destination"));
                r.setBookedAt(rs.getString("booked_at"));
                return r;
            }
        }
    }

    /** Deletes the booking. Returns true if a row was removed. */
    public boolean deleteByPnr(String pnr) throws SQLException {
        String sql = "DELETE FROM reservations WHERE pnr = ?";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, pnr);
            return ps.executeUpdate() > 0;
        }
    }

    /** Random 10-digit number that never starts with 0. */
    private static String generatePnr() {
        long n = 1_000_000_000L + (long) (RANDOM.nextDouble() * 9_000_000_000L);
        return Long.toString(n);
    }
}
