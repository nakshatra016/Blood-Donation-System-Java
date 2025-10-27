package com.bloodapp.ui;

import com.bloodapp.dao.DonorDAO;
import com.bloodapp.model.Donor;
import com.bloodapp.strategy.MatchingContext;
import com.bloodapp.strategy.NearestMatchingStrategy;
import com.bloodapp.strategy.RareBloodMatchingStrategy;
import com.bloodapp.util.MapUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.List;

/**
 * Simple Swing main frame with donor list, filters, map panel, and emergency request button.
 */
public class MainFrame extends JFrame {
    private JTable table;
    private DefaultTableModel tableModel;
    private JLabel mapLabel;

    public MainFrame() {
        setTitle("Blood Donation & Emergency Matching System");
        setSize(1000, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        initUI();
        loadDonors();
    }

    private void initUI() {
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Blood Type:"));
        JComboBox<String> bloodBox = new JComboBox<>(new String[]{"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"});
        top.add(bloodBox);

        JComboBox<String> strat = new JComboBox<>(new String[]{"Nearest", "RareFirst"});
        top.add(new JLabel("Strategy:"));
        top.add(strat);

        JButton findBtn = new JButton("Find Matches");
        top.add(findBtn);

        JButton refreshBtn = new JButton("Refresh");
        top.add(refreshBtn);

        JButton emergencyBtn = new JButton("Emergency Request");
        top.add(emergencyBtn);

        add(top, BorderLayout.NORTH);

        // Table
        tableModel = new DefaultTableModel(new Object[]{"ID", "Name", "Blood", "Phone", "Email", "Type", "Available"}, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(tableModel);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // Map on right
        JPanel right = new JPanel(new BorderLayout());
        right.setPreferredSize(new Dimension(620, 0));
        mapLabel = new JLabel();
        mapLabel.setHorizontalAlignment(SwingConstants.CENTER);
        right.add(mapLabel, BorderLayout.CENTER);
        add(right, BorderLayout.EAST);

        // Listeners
        findBtn.addActionListener(e -> {
            String blood = (String) bloodBox.getSelectedItem();
            String s = (String) strat.getSelectedItem();
            MatchingContext ctx = new MatchingContext(s.equals("Nearest") ? new NearestMatchingStrategy() : new RareBloodMatchingStrategy());
            List<Donor> all = DonorDAO.findAll();
            // using a sample location (the hospital); in real app you'd capture request location
            double hospitalLat = 37.7749;
            double hospitalLon = -122.4194;
            var matches = ctx.match(all, hospitalLat, hospitalLon, blood);
            loadDonors(matches);
            if (!matches.isEmpty()) {
                Donor top = matches.get(0);
                showMap(top.getLatitude(), top.getLongitude(), top.getName());
            }
        });

        refreshBtn.addActionListener(e -> loadDonors());

        emergencyBtn.addActionListener(e -> {
            EmergencyRequestDialog dlg = new EmergencyRequestDialog(this);
            dlg.setVisible(true);
            if (dlg.isSubmitted()) {
                // after submission, display results automatically
                loadDonors();
            }
        });

        // click row -> show map for donor
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int r = table.getSelectedRow();
                if (r >= 0) {
                    double lat = (double) table.getValueAt(r, 0); // we didn't store lat in table - workaround: reload donors by id
                    // simpler: map by donor in list - so reload donors and find by id
                    long id = (long) table.getValueAt(r, 0);
                    List<Donor> all = DonorDAO.findAll();
                    for (Donor d : all) if (d.getId() == id) {
                        showMap(d.getLatitude(), d.getLongitude(), d.getName());
                        break;
                    }
                }
            }
        });
    }

    private void loadDonors() {
        List<Donor> donors = DonorDAO.findAll();
        loadDonors(donors);
    }

    private void loadDonors(List<Donor> donors) {
        tableModel.setRowCount(0);
        for (Donor d : donors) {
            tableModel.addRow(new Object[]{d.getId(), d.getName(), d.getBloodType(), d.getPhone(), d.getEmail(), d.getDonorType(), d.isAvailable()});
        }
    }

    private void showMap(double lat, double lon, String label) {
        SwingWorker<BufferedImage, Void> worker = new SwingWorker<>() {
            @Override
            protected BufferedImage doInBackground() {
                return MapUtil.fetchStaticMap(lat, lon, label);
            }

            @Override
            protected void done() {
                try {
                    BufferedImage img = get();
                    if (img != null) {
                        mapLabel.setIcon(new ImageIcon(img));
                    } else {
                        mapLabel.setText("Map not available (set google.maps.key in config.properties)");
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        };
        worker.execute();
    }
}