package com.bloodapp.dao;

import com.bloodapp.model.Donor;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DonorDAO {
    public static List<Donor> findAll() {
        List<Donor> list = new ArrayList<>();
        try (Connection c = Database.getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT * FROM donors")) {
            while (rs.next()) {
                Donor d = new Donor();
                d.setId(rs.getLong("id"));
                d.setName(rs.getString("name"));
                d.setBloodType(rs.getString("blood_type"));
                d.setPhone(rs.getString("phone"));
                d.setEmail(rs.getString("email"));
                d.setLatitude(rs.getDouble("latitude"));
                d.setLongitude(rs.getDouble("longitude"));
                d.setDonorType(rs.getString("donor_type"));
                d.setAvailable(rs.getBoolean("available"));
                list.add(d);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public static Donor insert(Donor donor) {
        String sql = "INSERT INTO donors (name,blood_type,phone,email,latitude,longitude,donor_type,available) VALUES (?,?,?,?,?,?,?,?)";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, donor.getName());
            ps.setString(2, donor.getBloodType());
            ps.setString(3, donor.getPhone());
            ps.setString(4, donor.getEmail());
            ps.setDouble(5, donor.getLatitude());
            ps.setDouble(6, donor.getLongitude());
            ps.setString(7, donor.getDonorType());
            ps.setBoolean(8, donor.isAvailable());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) donor.setId(rs.getLong(1));
            }
        } catch (Exception e) { e.printStackTrace(); }
        return donor;
    }
}