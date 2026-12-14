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

        String encoded = URLEncoder.encode(postalCode + ", Germany", StandardCharsets.UTF_8.name());
        JSONObject location = getJson("https://geocoding-api.open-meteo.com/v1/search?name="
                + encoded + "&count=1&language=de&format=json");
        JSONArray results = location.optJSONArray("results");
        if (results == null || results.length() == 0) {
            throw new IllegalStateException("Postal code could not be resolved");
        }

        JSONObject first = results.getJSONObject(0);
        double latitude = first.getDouble("latitude");
        double longitude = first.getDouble("longitude");
        String weatherUrl = "https://api.open-meteo.com/v1/forecast?latitude=" + latitude
                + "&longitude=" + longitude + "&current=temperature_2m,weather_code"
                + "&timezone=auto";
        JSONObject forecast = getJson(weatherUrl);
        JSONObject current = forecast.getJSONObject("current");
        return new Weather(current.getDouble("temperature_2m"),
                current.getInt("weather_code"));
    }

    private static JSONObject getJson(String address) throws Exception {
        HttpURLConnection connection = (HttpURLConnection) new URL(address).openConnection();
        connection.setRequestMethod("GET");
        connection.setConnectTimeout(8000);
        connection.setReadTimeout(8000);
        connection.setRequestProperty("Accept", "application/json");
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
                return new JSONObject(body.toString());
            }
        } finally {
            connection.disconnect();
        }
    }
}
