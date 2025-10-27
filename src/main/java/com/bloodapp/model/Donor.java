package com.bloodapp.model;

public class Donor {
    private long id;
    private String name;
    private String bloodType;
    private String phone;
    private String email;
    private double latitude;
    private double longitude;
    private String donorType; // VOLUNTEER or EMERGENCY
    private boolean available;

    public Donor() {}

    public Donor(String name, String bloodType, String phone, String email, double latitude, double longitude, String donorType, boolean available) {
        this.name = name;
        this.bloodType = bloodType;
        this.phone = phone;
        this.email = email;
        this.latitude = latitude;
        this.longitude = longitude;
        this.donorType = donorType;
        this.available = available;
    }

    // getters and setters
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getBloodType() { return bloodType; }
    public void setBloodType(String bloodType) { this.bloodType = bloodType; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }
    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }
    public String getDonorType() { return donorType; }
    public void setDonorType(String donorType) { this.donorType = donorType; }
    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }
}