# Herkules-LW — Handoff

_Last updated: 2026-12-14_

## Repository

- GitHub: https://github.com/music4ever2026-collab/Herkules-LW
- Active branch: `development`
- `main` remains untouched.
- Main baseline: `5c9ac804f9f6271cd99887f922c9b38057ff0bcb`
- Development head before this handoff update: `f1828cbfa304843def8b11725405502d0d4132a3`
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

## Visual direction — agreed

- The user-approved visual reference is the supplied portrait image showing the Herkules monument, Oktogon, rocky foreground, cascades and surrounding landscape.
- The monument must be the dominant focal point: Herkules statue and upper architectural structure should appear noticeably larger and more imposing than in the later cascade-dominant reference.
- Keep the cascades clearly recognizable and animated, but visually subordinate; do not let the waterfall occupy most of the composition.
- Combine the strong monument emphasis of the first reference with the natural landscape framing and balanced left/right trees of the second reference.
- Preserve a photorealistic, authentic Bergpark Wilhelmshöhe appearance; avoid game-like, cartoonish or obviously synthetic scenery.
- Keep the statue, architecture, rocks, paths and trees visually stable. Animate only appropriate elements such as water, subtle spray/mist, clouds and weather overlays.
- Daylight, sunset, night lighting and weather should grade the same base scene without changing its recognizable structure.
- The supplied reference image is currently a design reference, not yet a checked/licensed production asset integrated into the repository. Verify source, rights and usable resolution before final asset integration.

## Implemented so far

- Native Android Gradle project skeleton.
- Launcher settings activity and WallpaperService declaration.
- Settings screen persists weather On/Off and a five-digit postal code.
- Postal-code input is disabled when weather is switched off.
- German and English string resources.
- Internet permission added for weather retrieval.
- `WeatherClient`: resolves a German postal code through Nominatim's structured `postalcode` search restricted to Germany, then requests current temperature + WMO weather code from Open-Meteo.
- Nominatim requests identify the app with a User-Agent. Lookup occurs only as part of the throttled weather refresh, not as autocomplete.
- `WeatherRepository`: background executor, 30-minute cache/refresh interval, cached fallback, and a hard preference gate before requesting weather.
- Wallpaper service checks the weather switch, refreshes periodically while visible, and clears its in-memory weather state when weather is off.
- `SolarClock`: offline solar-elevation approximation for the fixed Herkules scene coordinates in Kassel, using Europe/Berlin local time and a smooth daylight/twilight blend. It is independent of the entered weather postal code.
- Wallpaper sky gradient now uses the continuous solar daylight factor instead of fixed clock-hour bands.
- `SceneState`: immutable renderer-facing scene snapshot. It maps Open-Meteo WMO codes to clear/cloud, fog, drizzle, rain, snow, freezing precipitation and thunderstorm categories, with normalized intensity. Weather OFF or missing weather data yields no weather effect while preserving daylight.
- Postal-code changes clear the stored weather cache.
- Handoff and architecture documents created and updated.

## Known limitations / not yet complete

- Current wallpaper rendering is still a placeholder gradient and text; no Herkules image has been integrated.
- `SceneState` is currently a foundation model; the wallpaper renderer does not yet draw its weather effects.
- Weather is currently represented only by a temperature/WMO-code text line; rain, snow, fog, cloud, lightning and other visual effects are not implemented.
- Solar timing is an offline NOAA-style solar-position approximation, not a high-precision astronomical ephemeris; it is intended for smooth scene lighting.
- Postal-code lookup and representative coordinates still need validation against a range of real German postal codes.
- Public Nominatim usage requires visible OpenStreetMap attribution and strict compliance with its usage policy; attribution and privacy disclosure are not yet present in the app UI.
- Weather refresh lifecycle and cache behavior need further review, especially immediate refresh after toggling weather back on.
- Open-Meteo attribution and provider terms/privacy disclosure need review before release.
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

1. Validate postal-code resolution against representative German postal codes and decide how to cache resolved coordinates separately from weather.
2. Integrate `SceneState` into the renderer and implement weather visuals with a hard weather-enabled gate.
3. Prepare the final artwork based on the agreed monument-dominant composition; verify source, rights and resolution before integration.
4. Integrate the artwork and animate waterfall/clouds/weather overlays with restrained, photorealistic effects.
5. Add required Nominatim/OpenStreetMap and Open-Meteo attribution plus clear privacy/provider disclosure.
6. Refine Settings UI and add status/last-update feedback.
7. Review weather-toggle lifecycle, performance, localization and privacy.
8. Ask before any build/test run.

## Verification log

- 2026-12-14: Repository inspected; main head verified as `5c9ac804f9f6271cd99887f922c9b38057ff0bcb`.
- 2026-12-14: `development` created from the verified main head.
- 2026-12-14: Initial Android project, settings, weather client/repository and service integration committed to `development`.
- 2026-12-14: Structured German postal-code lookup and continuous Kassel solar-light calculation committed to `development`.
- 2026-12-14: User confirmed monument-dominant visual composition; cascades remain visible but secondary. Handoff updated to record this decision.
- 2026-12-14: Added immutable WMO-to-scene-state mapping for renderer integration.
- 2026-12-14: No build or test run; source remains unverified by compilation.
