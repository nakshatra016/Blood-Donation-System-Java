# Blood Donation & Emergency Matching System

A ready-to-run Java Swing application using JDBC (H2), Jakarta Mail for email, and Twilio for SMS (optional). The app demonstrates OOP patterns: Factory (donor creation), Observer (alert donors), Strategy (matching algorithms). It shows a map using Google Static Maps API inside Swing, sends email/SMS alerts, and stores data in an H2 database.

This repository contains:
- A Maven project that runs in IntelliJ IDEA.
- Java Swing GUI (MainFrame, donor list, filters, emergency request dialog).
- JDBC (H2) storage for donors, hospitals, and request history.
- NotificationService using SMTP (JavaMail) and Twilio (optional).
- Map display using Google Static Maps (fetched as an image and shown in Swing).
- Implementations of Factory, Observer, Strategy patterns.
- Simple DAOs and sample data insertion.

Requirements
- Java 17 (or 11+) JDK installed.
- IntelliJ IDEA (Community or Ultimate).
- Maven (bundled with IntelliJ or installed separately).
- Internet access for map images and Twilio/SMTP usage.
- Accounts & credentials (optional but required for email/SMS/maps):
  - SMTP server credentials (for email alerts); e.g., Gmail SMTP (requires app password or OAuth).
  - Twilio Account SID, Auth Token, and a Twilio phone number (for SMS).
  - Google Maps Static API Key (for maps).

Important: keep your credentials safe. Use the provided `src/main/resources/config.properties` to configure connections.

How to open & run in IntelliJ
1. Clone or create the project folder locally (instructions below).
2. Open IntelliJ -> Open -> select the project's `pom.xml` (Maven project). IntelliJ will import dependencies automatically.
3. Edit `src/main/resources/config.properties`:
   - Set `db.file` (default ./data/blooddb)
   - Set SMTP settings (smtp.host, smtp.port, smtp.user, smtp.pass, mail.from)
   - Optional: Twilio settings (twilio.sid, twilio.token, twilio.from)
   - Optional: google.maps.key
4. In IntelliJ, run the `com.bloodapp.Main` class (Run -> Run 'Main').

How to build & run from command line
- mvn clean package
- Run:
  - java -cp target/bloodapp-1.0-SNAPSHOT-jar-with-dependencies.jar com.bloodapp.Main
  (The Maven assembly plugin is already configured to build a fat jar.)

How to push to GitHub (create repo and push)
1. Create a new repo on GitHub (e.g., blood-donation-system).
2. Initialize local git and push:
   - git init
   - git add .
   - git commit -m "Initial commit: Blood Donation & Emergency Matching System"
   - git branch -M main
   - git remote add origin https://github.com/<your-username>/blood-donation-system.git
   - git push -u origin main

What I included
- Full minimal working code for GUI, DB, matching, notifications, and map display.
- DB schema and sample data insertion on first run.
- Explanation of where to put API keys and credentials.

Notes and next steps
- Configure SMTP/Twilio/google maps keys in config.properties.
- You can switch to a production database (Postgres/MySQL) by updating JDBC URL in Database.java or config file.
- Improve security: do not check-in real secrets into GitHub. Use environment variables or secret management for production.