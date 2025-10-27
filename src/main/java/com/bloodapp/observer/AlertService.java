package com.bloodapp.observer;

import com.bloodapp.model.Donor;
import com.bloodapp.service.NotificationService;

import java.util.ArrayList;
import java.util.List;

/**
 * Subject that alerts registered observers (donors)
 */
public class AlertService {
    private static final List<DonorObserver> observers = new ArrayList<>();

    public static void register(DonorObserver o) {
        observers.add(o);
    }

    public static void unregister(DonorObserver o) {
        observers.remove(o);
    }

    public static void alertDonor(Donor donor, String message) {
        for (DonorObserver o : observers) {
            if (o.getDonorId() == donor.getId()) {
                o.onAlert(message);
            }
        }

        // Also send notifications via email/SMS
        NotificationService.notifyDonor(donor, message);
    }

    public static void alertDonors(List<Donor> donors, String message) {
        for (Donor d : donors) {
            alertDonor(d, message);
        }
    }
}