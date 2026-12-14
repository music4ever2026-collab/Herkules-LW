# Herkules-LW — Handoff

_Last updated: 2026-12-14_

## Repository
- GitHub: https://github.com/music4ever2026-collab/Herkules-LW
- Active branch: `development`
- `main` remains untouched.
- Main baseline: `5c9ac804f9f6271cd99887f922c9b38057ff0bcb`
- Weather renderer, geocoding cache and provider disclosure are committed on `development`.
- No build, workflow, or test has been started.

## Confirmed product requirements
- Native Android live wallpaper showing the Herkules monument and cascades in Kassel.
- Photorealistic artwork; Herkules statue and Oktogon dominate, cascades remain clearly visible but subordinate; balanced trees left/right.
- Weather location is a German postal code entered by the user; no GPS permission.
- Weather has an explicit On/Off switch. OFF means no weather polling and no weather-driven effects; day/night continues independently.
- Postal-code changes invalidate cached weather and resolved coordinates.
- Smooth dawn/day/sunset/night cycle, battery-conscious rendering.
- All UI strings resource-based and translatable from the beginning.

## Visual direction — agreed
- The recovered portrait reference shows Herkules/Oktogon above the rocky cascade landscape.
- The statue and upper architecture must be noticeably larger and more imposing than in the cascade-dominant reference.
- Cascades remain visible and animated, but do not dominate the composition.
- Preserve authentic Bergpark appearance; avoid game-like, cartoonish or synthetic scenery.
- Keep statue, architecture, rocks, paths and trees stable. Animate water, subtle spray/mist, clouds and weather only.
- Daylight, sunset, night and weather grade the same base scene.
- The recovered reference is generated design artwork, not a verified original photograph or production asset. It is not integrated into the repository. Verify asset source, rights and resolution before production use.

## Implemented
- Native Android Gradle project skeleton, launcher settings activity and WallpaperService.
- Settings persist weather On/Off and a five-digit German postal code; postal-code input is disabled when weather is off.
- German and English string resources; Internet permission for weather retrieval.
- `WeatherClient`: separate Nominatim postal-code resolution and Open-Meteo weather retrieval.
- `WeatherRepository`: background executor, 30-minute weather refresh, separate cached coordinates per postal code, six-hour maximum age for fallback weather, preference/postal-code checks before persisting or returning asynchronous results.
- Changing postal code clears both cached weather and cached coordinates.
- Nominatim is no longer queried every weather refresh; resolved coordinates are reused for the saved postal code.
- Settings now display provider/privacy information: entered postal code is sent for geocoding, resolved coordinates are used for weather, and no GPS location is collected.
- Visible links/attribution for OpenStreetMap contributors (ODbL) and Open-Meteo (CC BY 4.0) in German and English.
- `SolarClock`: offline solar-elevation approximation for Kassel coordinates, using Europe/Berlin local time; independent of the weather postal code.
- Wallpaper sky gradient uses the continuous solar daylight factor.
- `SceneState`: immutable renderer-facing snapshot mapping WMO codes to clear/cloud, fog, drizzle, rain, snow, freezing precipitation and thunderstorm with normalized intensity.
- `SceneRenderer`: lightweight preliminary weather overlays for clouds, fog, drizzle/rain, snow, freezing precipitation and thunderstorms. It draws no synthetic waterfall or landscape.
- `HerkulesWallpaperService`: consumes `SceneState`, draws weather overlays only while weather is enabled, animates active weather at a one-second cadence and otherwise redraws once per minute; scheduled redraw pauses when wallpaper is not visible.
- Handoff and architecture documents maintained.

## Provider / licensing notes
- Nominatim public service policy requires an identifying User-Agent/Referer, visible OpenStreetMap attribution, caching where possible, no autocomplete and a maximum request rate of one request per second for the application. Current code identifies the app and caches coordinates per postal code. Reassess the public Nominatim endpoint before any broad/public release; its shared service has limited capacity.
- Open-Meteo free API is for non-commercial use and weather data requires CC BY 4.0 attribution with a link. The app currently shows attribution. Any commercial, advertising-supported or subscription distribution requires a suitable Open-Meteo commercial plan/permission.
- Provider policies and licenses must be rechecked before release.

## Known limitations
- Wallpaper background is still a placeholder gradient and text; no Herkules image is integrated.
- Weather overlays are preliminary generic atmosphere layers, not yet composited against the real photograph; visual quality/performance needs device review.
- No real cascade masks or water animation exist yet. Do not fake these with blue streaks.
- Solar timing is an offline approximation, not a high-precision ephemeris.
- Postal-code resolution and representative coordinates still need validation across German postal codes.
- No compile verification; no build or tests have been run.

## Non-negotiable behavior
1. Weather OFF stops future weather requests and removes weather overlays.
2. Day/night continues when weather is disabled or unavailable.
3. Postal-code changes invalidate prior location/weather cache.
4. Network failures never break wallpaper rendering.
5. Cached weather is usable only while weather is enabled and no older than the freshness limit.
6. No device location permission for the postal-code workflow.
7. Never claim build/test success without verification.

## Project rules
- Work only on `development`; never change `main` unless explicitly instructed.
- Fetch current state and SHA before editing existing files.
- Do not start GitHub Actions, builds or tests without explicit approval; user runs builds to conserve build minutes.
- Keep this handoff current.

## Next steps
1. Obtain/confirm a high-resolution authentic Herkules/Bergpark base photo and its usage rights.
2. Prepare the monument-dominant composition and balanced landscape framing.
3. Integrate the photo and create precise masks for the actual cascade water paths and pools.
4. Composite subtle masked water movement, spray/mist, weather and day/night grading while keeping architecture and trees stable.
5. Validate postal-code resolution against representative German postal codes and review geocoding provider suitability.
6. Review weather-toggle lifecycle, overlays, battery use, localization and Settings feedback on device.
7. Ask before any build/test run.

## Verification log
- 2026-12-14: Repository inspected; main head verified as `5c9ac804f9f6271cd99887f922c9b38057ff0bcb`; `development` created from that baseline.
- 2026-12-14: Initial Android project, settings, weather client/repository and service integration committed.
- 2026-12-14: Structured German postal-code lookup and continuous Kassel solar-light calculation committed.
- 2026-12-14: Monument-dominant visual composition confirmed.
- 2026-12-14: Added immutable WMO-to-scene-state mapping.
- 2026-12-14: Added lightweight weather overlay renderer and connected it to the wallpaper service.
- 2026-12-14: Split postal-code geocoding from weather retrieval; cached resolved coordinates by postal code; bounded weather fallback cache to six hours; guarded asynchronous callbacks against stale postal code/disabled weather.
- 2026-12-14: Added German/English provider disclosure and visible OSM/Open-Meteo attribution links.
- 2026-12-14: No build, tests or GitHub Actions run. Compilation remains unverified.
