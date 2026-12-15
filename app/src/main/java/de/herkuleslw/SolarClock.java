package de.herkuleslw;

import java.time.ZoneId;
import java.time.ZonedDateTime;

/** Selects one of the six approved Herkules artworks using Kassel local time. */
final class SolarClock {
    private static final ZoneId SCENE_ZONE = ZoneId.of("Europe/Berlin");

    private SolarClock() {}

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
}
