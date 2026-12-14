# Herkules-LW — Handoff

_Last updated: 2026-12-14_

## Repository
- GitHub: https://github.com/music4ever2026-collab/Herkules-LW
- Active branch: `development`
- `main` remains untouched.
- Main baseline: `5c9ac804f9f6271cd99887f922c9b38057ff0bcb`
- Latest verified work in this session: weather overlay renderer and service integration committed on `development`.
- No build, workflow, or test has been started.

## Confirmed product requirements
- Native Android live wallpaper showing the Herkules monument and cascades in Kassel.
- Photorealistic artwork; Herkules statue and Oktogon dominate, cascades remain clearly visible but subordinate; balanced trees left/right.
- Weather location is a German postal code entered by the user; no GPS permission.
- Weather has an explicit On/Off switch. OFF means no weather polling and no weather-driven effects; day/night continues independently.
- Postal-code changes invalidate cached weather.
- Smooth dawn/day/sunset/night cycle, battery-conscious rendering.
- All UI strings resource-based and translatable from the beginning.

## Visual direction — agreed
- The recovered portrait reference shows Herkules/Oktogon above the rocky cascade landscape.
- The statue and upper architecture must be noticeably larger and more imposing than in the cascade-dominant reference.
- Cascades remain visible and animated, but do not dominate the composition.
- Preserve authentic Bergpark appearance; avoid game-like, cartoonish or synthetic scenery.
- Keep statue, architecture, rocks, paths and trees stable. Animate water, subtle spray/mist, clouds and weather only.
- Daylight, sunset, night and weather grade the same base scene.
- The recovered reference is a generated design reference, not a verified original photograph or production asset. It is not integrated into the repository. Verify asset source, rights and resolution before production use.

## Implemented
- Native Android Gradle project skeleton, launcher settings activity and WallpaperService.
- Settings persist weather On/Off and a five-digit German postal code; postal-code input is disabled when weather is off.
- German and English string resources; Internet permission for weather retrieval.
- `WeatherClient`: structured German postal-code lookup through Nominatim, followed by current temperature and WMO code from Open-Meteo. Requests identify the app with a User-Agent.
- `WeatherRepository`: background executor, 30-minute cache/refresh, cached fallback, preference gate and protection against writing a response after weather was disabled or the postal code changed.
- `SolarClock`: offline solar-elevation approximation for Kassel coordinates, using Europe/Berlin local time; independent of the weather postal code.
- Wallpaper sky gradient uses the continuous solar daylight factor.
- `SceneState`: immutable renderer-facing snapshot mapping WMO codes to clear/cloud, fog, drizzle, rain, snow, freezing precipitation and thunderstorm with normalized intensity.
- `SceneRenderer`: lightweight weather overlays for clouds, fog, drizzle/rain, snow, freezing precipitation and thunderstorms. It draws no synthetic waterfall or landscape.
- `HerkulesWallpaperService`: consumes `SceneState`, draws weather overlays only while weather is enabled, animates active weather at a restrained one-frame-per-second cadence, and returns to a one-minute cadence when no weather effect is active.
- Weather toggle transition is detected by the service; switching weather back on resets the refresh timer so a fresh request can start immediately.
- Handoff and architecture documents maintained.

## Known limitations
- Wallpaper background is still a placeholder gradient and text; no Herkules image is integrated.
- Weather overlays are preliminary generic atmosphere layers, not yet composited against the real photograph; their visual quality/performance needs device review.
- No real cascade masks or water animation exist yet. Do not fake these with blue streaks.
- Solar timing is an offline approximation, not a high-precision ephemeris.
- Postal-code lookup and representative coordinates need validation across German postal codes.
- Public Nominatim use requires visible OpenStreetMap attribution and strict policy compliance; attribution/privacy disclosure are not yet in the app.
- Open-Meteo attribution, terms and privacy disclosure need review.
- Source has not been compile-verified; no build or tests have been run.

## Non-negotiable behavior
1. Weather OFF stops future weather requests and removes weather overlays.
2. Day/night continues when weather is disabled or unavailable.
3. Postal-code changes invalidate prior location/weather cache.
4. Network failures never break wallpaper rendering.
5. Cached weather is usable only while weather is enabled.
6. No device location permission for the postal-code workflow.
7. Never claim build/test success without verification.

## Project rules
- Work only on `development`; never change `main` unless explicitly instructed.
- Fetch current state and SHA before editing existing files.
- Do not start GitHub Actions, builds or tests without explicit approval; user runs builds to conserve build minutes.
- Keep this handoff current.

## Next steps
1. Validate postal-code resolution against representative German postal codes; consider caching resolved coordinates separately from weather.
2. Obtain/confirm a high-resolution authentic Herkules/Bergpark base photo and its usage rights.
3. Prepare the monument-dominant composition and balanced landscape framing.
4. Integrate the photo and create precise masks for the actual cascade water paths and pools.
5. Composite subtle masked water movement, spray/mist, weather and day/night grading while keeping architecture and trees stable.
6. Add OpenStreetMap/Nominatim and Open-Meteo attribution plus privacy/provider disclosure.
7. Review weather-toggle lifecycle, overlays, battery use, localization and Settings feedback on device.
8. Ask before any build/test run.

## Verification log
- 2026-12-14: Repository inspected; main head verified as `5c9ac804f9f6271cd99887f922c9b38057ff0bcb`; `development` created from that baseline.
- 2026-12-14: Initial Android project, settings, weather client/repository and service integration committed.
- 2026-12-14: Structured German postal-code lookup and continuous Kassel solar-light calculation committed.
- 2026-12-14: Monument-dominant visual composition confirmed.
- 2026-12-14: Added immutable WMO-to-scene-state mapping.
- 2026-12-14: Added lightweight weather overlay renderer and connected it to the wallpaper service; refresh cadence is one second only while an active weather effect is rendered, otherwise one minute.
- 2026-12-14: No build, tests or GitHub Actions run. Compilation remains unverified.
