package de.herkuleslw;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/** Network-only geocoding and weather client. Always call from a worker thread. */
final class WeatherClient {
    static final class Location {
        final double latitude;
        final double longitude;
        Location(double latitude, double longitude) {
            this.latitude = latitude;
            this.longitude = longitude;
        }
    }

    static final class Weather {
        final double temperatureC;
        final int weatherCode;
        Weather(double temperatureC, int weatherCode) {
            this.temperatureC = temperatureC;
            this.weatherCode = weatherCode;
        }
    }

    private WeatherClient() {}

    static Location resolveGermanPostalCode(String postalCode) throws Exception {
        if (postalCode == null || !postalCode.matches("\\d{5}")) {
            throw new IllegalArgumentException("Invalid German postal code");
        }
        String encoded = URLEncoder.encode(postalCode, StandardCharsets.UTF_8.name());
        JSONArray locations = getJsonArray("https://nominatim.openstreetmap.org/search?postalcode="
                + encoded + "&country=Germany&countrycodes=de&format=jsonv2&limit=1");
        if (locations.length() == 0) {
            throw new IllegalStateException("Postal code could not be resolved");
        }
        JSONObject location = locations.getJSONObject(0);
        return new Location(Double.parseDouble(location.getString("lat")),
                Double.parseDouble(location.getString("lon")));
    }

    static Weather fetchForCoordinates(Location location) throws Exception {
        String weatherUrl = "https://api.open-meteo.com/v1/forecast?latitude="
                + location.latitude + "&longitude=" + location.longitude
                + "&current=temperature_2m,weather_code&timezone=auto";
        JSONObject forecast = getJsonObject(weatherUrl);
        JSONObject current = forecast.getJSONObject("current");
        return new Weather(current.getDouble("temperature_2m"),
                current.getInt("weather_code"));
    }

    private static JSONArray getJsonArray(String address) throws Exception {
        return new JSONArray(getResponse(address));
    }

    private static JSONObject getJsonObject(String address) throws Exception {
        return new JSONObject(getResponse(address));
    }

    private static String getResponse(String address) throws Exception {
        HttpURLConnection connection = (HttpURLConnection) new URL(address).openConnection();
        connection.setRequestMethod("GET");
        connection.setConnectTimeout(8000);
        connection.setReadTimeout(8000);
        connection.setRequestProperty("Accept", "application/json");
        connection.setRequestProperty("User-Agent", "Herkules-LW/0.1.0 (Android live wallpaper)");
        try {
            int status = connection.getResponseCode();
            if (status < 200 || status >= 300) {
                throw new IllegalStateException("Weather service returned HTTP " + status);
            }
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                    connection.getInputStream(), StandardCharsets.UTF_8))) {
                StringBuilder body = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) body.append(line);
                return body.toString();
            }
        } finally {
            connection.disconnect();
        }
    }
}
