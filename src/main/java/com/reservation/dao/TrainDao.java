package com.reservation.dao;

import com.reservation.db.Database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class TrainDao {

    /** Returns the train name for a train number, or null if the train does not exist. */
    public String findNameByNumber(int trainNo) throws SQLException {
        String sql = "SELECT train_name FROM trains WHERE train_no = ?";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, trainNo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : null;
            }
        }
    }
}
