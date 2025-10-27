package com.bloodapp.service;

import com.bloodapp.model.Donor;

import javax.mail.*;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import java.util.Properties;

import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;

import java.io.InputStream;
import java.util.Optional;
import java.util.Properties;

public class NotificationService {
    private static final Properties cfg = new Properties();

    static {
        try (InputStream in = NotificationService.class.getClassLoader().getResourceAsStream("config.properties")) {
            cfg.load(in);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Email
    public static void sendEmail(String to, String subject, String body) {
        String host = cfg.getProperty("smtp.host");
        String port = cfg.getProperty("smtp.port");
        String user = cfg.getProperty("smtp.user");
        String pass = cfg.getProperty("smtp.pass");
        String from = cfg.getProperty("mail.from", user);

        if (host == null || host.isEmpty()) {
            System.err.println("SMTP not configured. Skipping email.");
            return;
        }

        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", host);
        props.put("mail.smtp.port", port);

        Session session = Session.getInstance(props, new javax.mail.Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(user, pass);
            }
        });

        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(from));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to));
            message.setSubject(subject);
            message.setText(body);
            Transport.send(message);
            System.out.println("Sent email to " + to);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // SMS via Twilio
    public static void sendSMS(String to, String body) {
        String sid = cfg.getProperty("twilio.sid");
        String token = cfg.getProperty("twilio.token");
        String from = cfg.getProperty("twilio.from");
        if (sid == null || sid.isEmpty() || token == null || token.isEmpty()) {
            System.err.println("Twilio not configured. Skipping SMS.");
            return;
        }
        try {
            Twilio.init(sid, token);
            Message.creator(new com.twilio.type.PhoneNumber(to),
                    new com.twilio.type.PhoneNumber(from),
                    body).create();
            System.out.println("Sent SMS to " + to);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void notifyDonor(Donor donor, String message) {
        // Email
        if (donor.getEmail() != null && !donor.getEmail().isBlank()) {
            sendEmail(donor.getEmail(), "Blood Donation Request", message);
        }
        // SMS
        if (donor.getPhone() != null && !donor.getPhone().isBlank()) {
            sendSMS(donor.getPhone(), message);
        }
    }
}