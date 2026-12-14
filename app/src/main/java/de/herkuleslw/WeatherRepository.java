package de.herkuleslw;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Weather refresh is explicitly gated by the user's setting. */
final class WeatherRepository {
    interface Callback { void onResult(WeatherClient.Weather weather, boolean success); }

    private static final String KEY_CACHED_AT = "weather_cached_at";
    private static final String KEY_CACHED_CODE = "weather_code";
    private static final String KEY_CACHED_TEMP = "weather_temperature";
    private static final long REFRESH_INTERVAL_MS = 30L * 60L * 1000L;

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
            callback.onResult(readCache(prefs), false);
            return;
        }

        long cachedAt = prefs.getLong(KEY_CACHED_AT, 0L);
        if (System.currentTimeMillis() - cachedAt < REFRESH_INTERVAL_MS) {
            callback.onResult(readCache(prefs), true);
            return;
        }

        executor.execute(() -> {
            try {
                WeatherClient.Weather weather = WeatherClient.fetchForGermanPostalCode(postalCode);
                SharedPreferences latest = context.getSharedPreferences(MainActivity.PREFS, Context.MODE_PRIVATE);
                // Do not write a result if the user disabled weather or changed the postal code mid-request.
                if (latest.getBoolean(MainActivity.KEY_WEATHER_ENABLED, true)
                        && postalCode.equals(latest.getString(MainActivity.KEY_POSTAL_CODE, ""))) {
                    latest.edit().putLong(KEY_CACHED_AT, System.currentTimeMillis())
                            .putInt(KEY_CACHED_CODE, weather.weatherCode)
                            .putFloat(KEY_CACHED_TEMP, (float) weather.temperatureC).apply();
                    callback.onResult(weather, true);
                } else {
                    callback.onResult(null, false);
                }
            } catch (Exception ignored) {
                callback.onResult(readCache(prefs), false);
            }
        });
    }

    static void clearCache(SharedPreferences prefs) {
        prefs.edit().remove(KEY_CACHED_AT).remove(KEY_CACHED_CODE).remove(KEY_CACHED_TEMP).apply();
    }

    private WeatherClient.Weather readCache(SharedPreferences prefs) {
        if (!prefs.contains(KEY_CACHED_CODE) || !prefs.contains(KEY_CACHED_TEMP)) return null;
        return new WeatherClient.Weather(prefs.getFloat(KEY_CACHED_TEMP, 0f),
                prefs.getInt(KEY_CACHED_CODE, 0));
    }
}
