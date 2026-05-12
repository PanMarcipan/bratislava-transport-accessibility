package com.example.ddvb.repository;

import com.example.ddvb.Transport;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.HashMap;
import java.util.Map;

public class TravelRepository {
    private static final Logger logger =
            LoggerFactory.getLogger(TravelRepository.class);

    private static final String DB_URL = "jdbc:sqlite:transportdatabase.db";

    public void insertTravelDuration(Transport.Area starting_area,
                                     Transport.Area destination_area,
                                     int duration_foot,
                                     int duration_driving,
                                     int duration_transit) {

        String sql = "INSERT INTO travel_durations (from_location_id, to_location_id, duration_foot," +
                "duration_car, duration_public_transport) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, starting_area.id);
            pstmt.setInt(2, destination_area.id);
            pstmt.setInt(3, duration_foot);
            pstmt.setInt(4, duration_driving);
            pstmt.setInt(5, duration_transit);

            pstmt.executeUpdate();

        } catch (SQLException e) {
            logger.error("Failed to insert travel duration", e);
        }
    }

    public void updateTravelDistance(Transport.Area starting_area,
                                     Transport.Area destination_area,
                                     int driving_distance) {

        String sql = "UPDATE travel_durations SET distance = ? " +
                "WHERE from_location_id = ? AND to_location_id = ?";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, driving_distance);
            pstmt.setInt(2, starting_area.id);
            pstmt.setInt(3, destination_area.id);

            pstmt.executeUpdate();

        } catch (SQLException e) {
            logger.error("Failed to update travel distance", e);
        }
    }

    public Map<Integer, int[]> getTravelDurations(int originId) {

        String sql = "SELECT * FROM travel_durations WHERE from_location_id=" + originId;

        Map<Integer, int[]> result = new HashMap<>();

        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                int destinationId = rs.getInt("to_location_id");

                int durationFoot = rs.getInt("duration_foot");
                int durationCar = rs.getInt("duration_car");
                int durationTransit = rs.getInt("duration_public_transport");

                int distance = rs.getInt("distance");

                result.put(destinationId,
                        new int[]{durationFoot, durationCar, durationTransit, distance});
            }

        } catch (SQLException e) {
            logger.error("Failed to fetch travel durations", e);
        }

        return result;
    }
}