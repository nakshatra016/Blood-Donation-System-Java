package com.bloodapp.util;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.net.URLEncoder;
import java.net.URL;
import java.util.Properties;

/**
 * Fetches Google Static Maps image and returns BufferedImage for display in Swing.
 * Requires google.maps.key in config.properties.
 */
public class MapUtil {
    private static final Properties cfg = new Properties();
    static {
        try (InputStream in = MapUtil.class.getClassLoader().getResourceAsStream("config.properties")) {
            cfg.load(in);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static BufferedImage fetchStaticMap(double lat, double lon, String markerLabel) {
        try {
            String key = cfg.getProperty("google.maps.key", "");
            String marker = "color:red%7Clabel:" + URLEncoder.encode(markerLabel == null ? "X" : markerLabel, "UTF-8")
                    + "%7C" + lat + "," + lon;
            String url = "https://maps.googleapis.com/maps/api/staticmap?center=" + lat + "," + lon +
                    "&zoom=14&size=600x400&markers=" + marker;
            if (!key.isBlank()) url += "&key=" + URLEncoder.encode(key, "UTF-8");
            URL u = new URL(url);
            try (InputStream in = u.openStream()) {
                return ImageIO.read(in);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}