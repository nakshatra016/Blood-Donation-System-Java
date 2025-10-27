package com.bloodapp.ui;

import com.bloodapp.dao.DonorDAO;
import com.bloodapp.model.Donor;
import com.bloodapp.observer.AlertService;
import com.bloodapp.strategy.MatchingContext;
import com.bloodapp.strategy.NearestMatchingStrategy;
import com.bloodapp.strategy.RareBloodMatchingStrategy;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class EmergencyRequestDialog extends JDialog {
    private boolean submitted = false;

    public EmergencyRequestDialog(JFrame parent) {
        super(parent, "Emergency Request", true);
        init();
        setSize(500, 350);
        setLocationRelativeTo(parent);
    }

    private void init() {
        JPanel p = new JPanel(new GridLayout(0,2,5,5));
        p.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        JTextField name = new JTextField();
        JTextField phone = new JTextField();
        JTextField email = new JTextField();
        JComboBox<String> blood = new JComboBox<>(new String[]{"A+","A-","B+","B-","AB+","AB-","O+","O-"});
        JTextField units = new JTextField("1");
        JTextField lat = new JTextField("37.7749");
        JTextField lon = new JTextField("-122.4194");
        JComboBox<String> strategy = new JComboBox<>(new String[]{"Nearest","RareFirst"});

        p.add(new JLabel("Requester Name:")); p.add(name);
        p.add(new JLabel("Phone:")); p.add(phone);
        p.add(new JLabel("Email:")); p.add(email);
        p.add(new JLabel("Blood Type:")); p.add(blood);
        p.add(new JLabel("Units:")); p.add(units);
        p.add(new JLabel("Latitude:")); p.add(lat);
        p.add(new JLabel("Longitude:")); p.add(lon);
        p.add(new JLabel("Matching Strategy:")); p.add(strategy);

        add(p, BorderLayout.CENTER);

        JPanel bottom = new JPanel();
        JButton submit = new JButton("Submit");
        JButton cancel = new JButton("Cancel");
        bottom.add(submit);
        bottom.add(cancel);
        add(bottom, BorderLayout.SOUTH);

        submit.addActionListener(e -> {
            // perform matching and alert donors
            double latitude = Double.parseDouble(lat.getText());
            double longitude = Double.parseDouble(lon.getText());
            String b = (String) blood.getSelectedItem();
            String s = (String) strategy.getSelectedItem();
            MatchingContext ctx = new MatchingContext(s.equals("Nearest") ? new NearestMatchingStrategy() : new RareBloodMatchingStrategy());
            List<Donor> donors = DonorDAO.findAll();
            var matches = ctx.match(donors, latitude, longitude, b);

            // pick top N based on units (approx)
            int unitsNeeded = 1;
            try { unitsNeeded = Integer.parseInt(units.getText()); } catch (Exception ex) {}

            int toAlert = Math.max(1, unitsNeeded);
            List<Donor> willAlert = matches.stream().limit(toAlert * 3).toList(); // alert a few

            String message = "Emergency: " + name.getText() + " needs " + unitsNeeded + " units of " + b + ". Contact: " + phone.getText();
            AlertService.alertDonors(willAlert, message);

            JOptionPane.showMessageDialog(this, "Alerts sent to " + willAlert.size() + " donors (via configured channels).");
            submitted = true;
            setVisible(false);
        });

        cancel.addActionListener(e -> {
            submitted = false;
            setVisible(false);
        });
    }

    public boolean isSubmitted() { return submitted; }
}