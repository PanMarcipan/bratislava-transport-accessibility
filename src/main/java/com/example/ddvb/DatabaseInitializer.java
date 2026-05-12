package com.example.ddvb;

import java.io.*;
import java.net.URL;
import java.sql.*;
import java.util.*;
import java.net.HttpURLConnection;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DatabaseInitializer {
    private static final Logger logger =
            LoggerFactory.getLogger(DatabaseInitializer.class);

    private static final String API_KEY =
            System.getenv("GOOGLE_MAPS_API_KEY");
    private static final String DB_URL = "jdbc:sqlite:transportdatabase.db";

    public static void main(String[] args) {
    }

    public static void initializeDatabase() {
        File dbFile = new File("transportdatabase.db");

        if (!dbFile.exists()) {
            logger.info("Database not found, creating from resources.");

            try (InputStream is = DatabaseInitializer.class
                    .getResourceAsStream("/db/transportdatabase.db");
                 FileOutputStream os = new FileOutputStream(dbFile)) {

                if (is == null) {
                    logger.error("Database resource not found: /db/transportdatabase.db");
                    throw new RuntimeException("Database resource not found!");
                }

                byte[] buffer = new byte[1024];
                int length;
                while ((length = is.read(buffer)) > 0) {
                    os.write(buffer, 0, length);
                }

                logger.info("Database created successfully");

            } catch (IOException e) {
                throw new RuntimeException("Failed to initialize database", e);
            }
        }
    }

    /**
     * Used only for one-time database initialization.
     * Not used in runtime.
     */
    public static void seedLocationsTable(List<Transport.Area> areas) {
        String sql = "INSERT INTO locations (id, area_name, location) VALUES (?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            for (Transport.Area area : areas) {

                pstmt.setInt(1, area.id);
                pstmt.setString(2, area.area_name);
                pstmt.setString(3, area.location);


                pstmt.executeUpdate();
            }
            logger.info("Areas inserted into database successfully");
        } catch (SQLException e) {
            logger.error("Failed to initialize database", e);
        }
    }



}




