package de.herkuleslw;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Weather refresh is gated by preferences; postal-code geocoding is cached separately. */
final class WeatherRepository {
    interface Callback { void onResult(WeatherClient.Weather weather, boolean success); }

    private static final String KEY_CACHED_AT = "weather_cached_at";
    private static final String KEY_CACHED_CODE = "weather_code";
    private static final String KEY_CACHED_TEMP = "weather_temperature";
    private static final String KEY_LOCATION_POSTAL = "weather_location_postal";
    private static final String KEY_LOCATION_LAT = "weather_location_lat";
    private static final String KEY_LOCATION_LON = "weather_location_lon";
    private static final long REFRESH_INTERVAL_MS = 30L * 60L * 1000L;
    private static final long MAX_WEATHER_CACHE_AGE_MS = 6L * 60L * 60L * 1000L;

    private final Context context;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    WeatherRepository(Context context) {
        this.context = context.getApplicationContext();
    }

    void refreshIfEnabled(Callback callback) {
        SharedPreferences prefs = context.getSharedPreferences(MainActivity.PREFS, Context.MODE_PRIVATE);
        if (!prefs.getBoolean(MainActivity.KEY_WEATHER_ENABLED, true)) {
            callback.onResult(null, false);
            return;
        }

        String postalCode = prefs.getString(MainActivity.KEY_POSTAL_CODE, "");
        if (!postalCode.matches("\\d{5}")) {
            callback.onResult(readFreshCache(prefs), false);
            return;
        }

        long cachedAt = prefs.getLong(KEY_CACHED_AT, 0L);
        if (System.currentTimeMillis() - cachedAt < REFRESH_INTERVAL_MS) {
            callback.onResult(readFreshCache(prefs), true);
            return;
        }

        executor.execute(() -> {
            try {
                SharedPreferences latest = context.getSharedPreferences(MainActivity.PREFS, Context.MODE_PRIVATE);
                if (!isStillRequested(latest, postalCode)) {
                    callback.onResult(null, false);
                    return;
                }

                WeatherClient.Location location = readCachedLocation(latest, postalCode);
                if (location == null) {
                    location = WeatherClient.resolveGermanPostalCode(postalCode);
                    latest = context.getSharedPreferences(MainActivity.PREFS, Context.MODE_PRIVATE);
                    if (!isStillRequested(latest, postalCode)) {
                        callback.onResult(null, false);
                        return;
                    }
                    latest.edit().putString(KEY_LOCATION_POSTAL, postalCode)
                            .putString(KEY_LOCATION_LAT, Double.toString(location.latitude))
                            .putString(KEY_LOCATION_LON, Double.toString(location.longitude))
                            .apply();
                }

                WeatherClient.Weather weather = WeatherClient.fetchForCoordinates(location);
                latest = context.getSharedPreferences(MainActivity.PREFS, Context.MODE_PRIVATE);
                if (isStillRequested(latest, postalCode)) {
                    latest.edit().putLong(KEY_CACHED_AT, System.currentTimeMillis())
                            .putInt(KEY_CACHED_CODE, weather.weatherCode)
                            .putFloat(KEY_CACHED_TEMP, (float) weather.temperatureC).apply();
                    callback.onResult(weather, true);
                } else {
                    callback.onResult(null, false);
                }
            } catch (Exception ignored) {
                SharedPreferences latest = context.getSharedPreferences(MainActivity.PREFS, Context.MODE_PRIVATE);
                callback.onResult(isStillRequested(latest, postalCode)
                        ? readFreshCache(latest) : null, false);
            }
        });
    }

    static void clearCache(SharedPreferences prefs) {
        prefs.edit().remove(KEY_CACHED_AT).remove(KEY_CACHED_CODE).remove(KEY_CACHED_TEMP)
                .remove(KEY_LOCATION_POSTAL).remove(KEY_LOCATION_LAT).remove(KEY_LOCATION_LON).apply();
    }

    private boolean isStillRequested(SharedPreferences prefs, String postalCode) {
        return prefs.getBoolean(MainActivity.KEY_WEATHER_ENABLED, true)
                && postalCode.equals(prefs.getString(MainActivity.KEY_POSTAL_CODE, ""));
    }

    private WeatherClient.Location readCachedLocation(SharedPreferences prefs, String postalCode) {
        if (!postalCode.equals(prefs.getString(KEY_LOCATION_POSTAL, ""))
                || !prefs.contains(KEY_LOCATION_LAT) || !prefs.contains(KEY_LOCATION_LON)) return null;
        try {
            return new WeatherClient.Location(
                    Double.parseDouble(prefs.getString(KEY_LOCATION_LAT, "")),
                    Double.parseDouble(prefs.getString(KEY_LOCATION_LON, "")));
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    private WeatherClient.Weather readFreshCache(SharedPreferences prefs) {
        long cachedAt = prefs.getLong(KEY_CACHED_AT, 0L);
        if (cachedAt <= 0L || System.currentTimeMillis() - cachedAt > MAX_WEATHER_CACHE_AGE_MS
                || !prefs.contains(KEY_CACHED_CODE) || !prefs.contains(KEY_CACHED_TEMP)) return null;
        return new WeatherClient.Weather(prefs.getFloat(KEY_CACHED_TEMP, 0f),
                prefs.getInt(KEY_CACHED_CODE, 0));
    }
}
