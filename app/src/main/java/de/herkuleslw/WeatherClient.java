package de.herkuleslw;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/** Network-only weather client. Call from a worker thread, never from the wallpaper draw loop. */
final class WeatherClient {
    static final class Weather {
        final double temperatureC;
        final int weatherCode;
        Weather(double temperatureC, int weatherCode) {
            this.temperatureC = temperatureC;
            this.weatherCode = weatherCode;
        }
    }

    private WeatherClient() {}

    static Weather fetchForGermanPostalCode(String postalCode) throws Exception {
        if (postalCode == null || !postalCode.matches("\\d{5}")) {
            throw new IllegalArgumentException("Invalid German postal code");
        }

        // Structured postal-code lookup avoids treating a numeric postcode as a place name.
        String encoded = URLEncoder.encode(postalCode, StandardCharsets.UTF_8.name());
        JSONArray locations = getJsonArray("https://nominatim.openstreetmap.org/search?postalcode="
                + encoded + "&country=Germany&countrycodes=de&format=jsonv2&limit=1");
        if (locations.length() == 0) {
            throw new IllegalStateException("Postal code could not be resolved");
        }

        JSONObject location = locations.getJSONObject(0);
        double latitude = Double.parseDouble(location.getString("lat"));
        double longitude = Double.parseDouble(location.getString("lon"));
        String weatherUrl = "https://api.open-meteo.com/v1/forecast?latitude=" + latitude
                + "&longitude=" + longitude + "&current=temperature_2m,weather_code"
                + "&timezone=auto";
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
