package com.bloodapp.dao;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.util.Properties;

public class Database {
    private static final Properties cfg = new Properties();

    static {
        try (InputStream in = Database.class.getClassLoader().getResourceAsStream("config.properties")) {
            cfg.load(in);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static final String URL = cfg.getProperty("db.url", "jdbc:h2:./data/blooddb");
    private static final String USER = cfg.getProperty("db.user", "sa");
    private static final String PASS = cfg.getProperty("db.pass", "");

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }

    public static void init() {
        // Create schema and sample data if not present
        try (Connection c = getConnection()) {
            InputStream schema = Database.class.getClassLoader().getResourceAsStream("db/schema.sql");
            if (schema == null) {
                System.err.println("Schema not found!");
                return;
            }
            String sql = new String(schema.readAllBytes(), StandardCharsets.UTF_8);
            try (Statement s = c.createStatement()) {
                for (String stmt : sql.split(";")) {
                    String t = stmt.trim();
                    if (!t.isEmpty()) {
                        s.execute(t);
                    }
                }
            }

            // Insert sample hospital if none
            try (PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM hospitals")) {
                var rs = ps.executeQuery();
                if (rs.next() && rs.getInt(1) == 0) {
                    try (PreparedStatement ins = c.prepareStatement(
                            "INSERT INTO hospitals (name, address, latitude, longitude) VALUES (?,?,?,?)")) {
                        ins.setString(1, "City General Hospital");
                        ins.setString(2, "123 Main St");
                        ins.setDouble(3, 37.7749);
                        ins.setDouble(4, -122.4194);
                        ins.executeUpdate();
                    }
                }
            }
            // Insert sample donors if none
            try (PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM donors")) {
                var rs = ps.executeQuery();
                if (rs.next() && rs.getInt(1) == 0) {
                    try (PreparedStatement ins = c.prepareStatement(
                            "INSERT INTO donors (name,blood_type,phone,email,latitude,longitude,donor_type,available) VALUES (?,?,?,?,?,?,?,?)")) {
                        ins.setString(1, "Alice Volunteer");
                        ins.setString(2, "A+");
                        ins.setString(3, "+15550001111");
                        ins.setString(4, "alice@example.com");
                        ins.setDouble(5, 37.7790);
                        ins.setDouble(6, -122.4180);
                        ins.setString(7, "VOLUNTEER");
                        ins.setBoolean(8, true);
                        ins.executeUpdate();

                        ins.setString(1, "Bob Emergency Donor");
                        ins.setString(2, "O-");
                        ins.setString(3, "+15550002222");
                        ins.setString(4, "bob@example.com");
                        ins.setDouble(5, 37.7800);
                        ins.setDouble(6, -122.4200);
                        ins.setString(7, "EMERGENCY");
                        ins.setBoolean(8, true);
                        ins.executeUpdate();
                    }
                }
            }

            System.out.println("Database initialized at: " + URL);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}