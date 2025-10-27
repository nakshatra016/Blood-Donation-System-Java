package com.bloodapp.observer;

public interface DonorObserver {
    long getDonorId();
    void onAlert(String message);
}