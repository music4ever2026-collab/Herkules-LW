package de.herkuleslw;

/**
 * Immutable, renderer-facing snapshot of the scene.
 *
 * Weather is deliberately optional: when the user disables weather or no
 * fresh observation is available, the time-of-day scene remains independent.
 */
final class SceneState {
    enum WeatherEffect {
        NONE,
        CLOUDS,
        FOG,
        DRIZZLE,
        RAIN,
        SNOW,
        FREEZING_PRECIPITATION,
        THUNDERSTORM
    }

    final float daylight;
    final WeatherEffect weatherEffect;
    final float weatherIntensity;
    final boolean weatherEnabled;

    private SceneState(float daylight, WeatherEffect effect,
                       float intensity, boolean weatherEnabled) {
        this.daylight = clamp(daylight);
        this.weatherEffect = effect;
        this.weatherIntensity = clamp(intensity);
        this.weatherEnabled = weatherEnabled;
    }

    static SceneState create(long timestampMillis, boolean weatherEnabled,
                             WeatherClient.Weather weather) {
        float daylight = SolarClock.daylightLevel(timestampMillis);
        if (!weatherEnabled || weather == null) {
            return new SceneState(daylight, WeatherEffect.NONE, 0f, weatherEnabled);
        }

        WeatherEffect effect = effectForCode(weather.weatherCode);
        return new SceneState(daylight, effect, intensityForCode(weather.weatherCode),
                true);
    }

    static WeatherEffect effectForCode(int code) {
        if (code == 0 || code == 1) return WeatherEffect.NONE;
        if (code == 2 || code == 3) return WeatherEffect.CLOUDS;
        if (code == 45 || code == 48) return WeatherEffect.FOG;
        if (code >= 51 && code <= 57) return WeatherEffect.DRIZZLE;
        if (code >= 61 && code <= 67) return WeatherEffect.RAIN;
        if (code >= 71 && code <= 77) return WeatherEffect.SNOW;
        if (code >= 80 && code <= 82) return WeatherEffect.RAIN;
        if (code == 85 || code == 86) return WeatherEffect.SNOW;
        if (code == 95 || code == 96 || code == 99) return WeatherEffect.THUNDERSTORM;
        return WeatherEffect.NONE;
    }

    private static float intensityForCode(int code) {
        switch (code) {
            case 3:
            case 55:
            case 57:
            case 63:
            case 67:
            case 73:
            case 77:
            case 81:
            case 86:
            case 96:
                return 0.72f;
            case 65:
            case 75:
            case 82:
            case 99:
                return 1f;
            case 2:
            case 48:
            case 53:
            case 61:
            case 66:
            case 71:
            case 80:
            case 85:
            case 95:
                return 0.48f;
            default:
                return 0.22f;
        }
    }

    private static float clamp(float value) {
        return Math.max(0f, Math.min(1f, value));
    }
}
