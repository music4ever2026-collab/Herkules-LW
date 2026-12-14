# Herkules-LW — Handoff

_Last updated: 2026-12-14_

## Repository

- GitHub: https://github.com/music4ever2026-collab/Herkules-LW
- Active branch: `development`
- `main` remains untouched.
- Main baseline: `5c9ac804f9f6271cd99887f922c9b38057ff0bcb`
- Current development head before this handoff update: `ccb8b8295ab990836fabb263e73407e74b9fd424`
- No build, workflow, or test has been started.

## Confirmed product requirements

- Native Android live wallpaper showing the Herkules monument and cascades in Kassel.
- Photorealistic artwork with balanced trees left/right and clearly visible waterfall.
- Weather location is selected by a German postal code entered by the user in Settings; no GPS permission.
- Weather effects have an explicit On/Off switch.
- Weather OFF means no weather polling and no weather-driven effects; the time-of-day scene continues independently.
- User may change postal code; changing it invalidates cached weather.
- Day cycle: dawn, daylight, sunset and night.
- Battery-conscious rendering and refresh behavior.
- All UI strings resource-based and translatable from the beginning.

## Implemented so far

- Native Android Gradle project skeleton.
- Launcher settings activity and WallpaperService declaration.
- Settings screen persists weather On/Off and a five-digit postal code.
- Postal-code input is disabled when weather is switched off.
- German and English string resources.
- Internet permission added for weather retrieval.
- `WeatherClient`: resolves the entered postal code using Open-Meteo geocoding and requests current temperature + WMO weather code.
- `WeatherRepository`: background executor, 30-minute cache/refresh interval, cached fallback, and a hard preference gate before requesting weather.
- Wallpaper service checks the weather switch, refreshes periodically while visible, and clears its in-memory weather state when weather is off.
- Postal-code changes clear the stored weather cache.
- Handoff and architecture documents created.

## Known limitations / not yet complete

- Current wallpaper rendering is still a placeholder gradient and text; no Herkules image has been integrated.
- Weather is currently represented only by a temperature/WMO-code text line; rain, snow, fog, cloud, lightning and other visual effects are not implemented.
- Daylight timing is currently a simple hour-based approximation, not a proper solar calculation for Kassel.
- Weather refresh lifecycle and cache behavior need further review, especially immediate refresh after toggling weather back on.
- Postal-code geocoding uses a place-name search query and must be validated against real German postal codes; a dedicated postal-code dataset/provider may be more reliable.
- Provider attribution, terms and privacy disclosure need to be reviewed before release.
- Source has not been compile-verified; no build or tests have been run.

## Non-negotiable behavior

1. Weather OFF must stop future weather requests and remove weather-driven overlays.
2. Day/night transitions must continue when weather is disabled or unavailable.
3. Postal-code changes invalidate prior location/weather cache.
4. Network failures must never break wallpaper rendering.
5. Cached weather is usable only while weather is enabled.
6. No device location permission for the postal-code workflow.
7. Do not claim tests/builds passed unless actually verified.

## Project rules

- Work only on `development`.
- Never change `main` unless explicitly instructed.
- Fetch current state and SHA before editing existing files.
- Do not start GitHub Actions or builds without explicit approval; user runs builds to conserve build minutes.
- Keep this handoff current.

## Next steps

1. Review and improve postal-code resolution accuracy.
2. Implement proper solar sunrise/sunset/twilight calculations for Kassel.
3. Add a scene-state model mapping WMO conditions to weather visuals.
4. Integrate the final Herkules artwork and animate waterfall/clouds/weather overlays.
5. Refine Settings UI and add status/last-update feedback.
6. Review performance, lifecycle, localization and privacy.
7. Ask before any build/test run.

## Verification log

- 2026-12-14: Repository inspected; main head verified as `5c9ac804f9f6271cd99887f922c9b38057ff0bcb`.
- 2026-12-14: `development` created from the verified main head.
- 2026-12-14: Initial Android project, settings, weather client/repository and service integration committed to `development`.
- 2026-12-14: No build or test run; source remains unverified by compilation.
