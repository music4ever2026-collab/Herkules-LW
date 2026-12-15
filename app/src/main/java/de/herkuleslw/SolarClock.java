package de.herkuleslw;

import java.time.ZoneId;
import java.time.ZonedDateTime;

/** Offline solar-position approximation for the fixed Herkules scene in Kassel. */
final class SolarClock {
    private static final double LATITUDE = 51.3156;
    private static final double LONGITUDE = 9.3920;
    private static final ZoneId SCENE_ZONE = ZoneId.of("Europe/Berlin");

    private SolarClock() {}

    /** Returns the artwork phase for Kassel local time. */
    static String sceneName(long epochMillis) {
        ZonedDateTime local = ZonedDateTime.ofInstant(
                java.time.Instant.ofEpochMilli(epochMillis), SCENE_ZONE);
        int hour = local.getHour();
        if (hour >= 4 && hour < 6) return "morning";
        if (hour >= 6 && hour < 8) return "sunrise";
        if (hour >= 8 && hour < 17) return "day";
        if (hour >= 17 && hour < 19) return "dusk";
        if (hour >= 19 && hour < 21) return "evening";
        return "night";
    }

    /** Returns a continuous daylight factor using the sun's elevation and civil twilight. */
    static float daylightLevel(long epochMillis) {
        ZonedDateTime local = ZonedDateTime.ofInstant(
                java.time.Instant.ofEpochMilli(epochMillis), SCENE_ZONE);
        int day = local.getDayOfYear();
        double hour = local.getHour() + local.getMinute() / 60.0
                + local.getSecond() / 3600.0;

        double gamma = 2.0 * Math.PI / 365.0 * (day - 1 + (hour - 12.0) / 24.0);
        double equationOfTime = 229.18 * (0.000075 + 0.001868 * Math.cos(gamma)
                - 0.032077 * Math.sin(gamma) - 0.014615 * Math.cos(2 * gamma)
                - 0.040849 * Math.sin(2 * gamma));
        double declination = 0.006918 - 0.399912 * Math.cos(gamma)
                + 0.070257 * Math.sin(gamma) - 0.006758 * Math.cos(2 * gamma)
                + 0.000907 * Math.sin(2 * gamma) - 0.002697 * Math.cos(3 * gamma)
                + 0.00148 * Math.sin(3 * gamma);

        double zoneHours = local.getOffset().getTotalSeconds() / 3600.0;
        double solarMinutes = hour * 60.0 + equationOfTime
                + 4.0 * LONGITUDE - 60.0 * zoneHours;
        double hourAngle = Math.toRadians(solarMinutes / 4.0 - 180.0);
        double latitude = Math.toRadians(LATITUDE);
        double sinElevation = Math.sin(latitude) * Math.sin(declination)
                + Math.cos(latitude) * Math.cos(declination) * Math.cos(hourAngle);
        double elevation = Math.toDegrees(Math.asin(
                Math.max(-1.0, Math.min(1.0, sinElevation))));

        double t = Math.max(0.0, Math.min(1.0, (elevation + 10.0) / 22.0));
        double smooth = t * t * (3.0 - 2.0 * t);
        return (float) (0.06 + 0.94 * smooth);
    }
}
