# Herkules-LW — Handoff

_Last updated: 2026-12-14_

## Repository
- GitHub: https://github.com/music4ever2026-collab/Herkules-LW
- Active branch: `development`
- `main` remains untouched.
- Main baseline: `5c9ac804f9f6271cd99887f922c9b38057ff0bcb`
- Latest work includes weather renderer, geocoding cache, provider disclosure and expanded photo asset research.
- No build, workflow, or test has been started.

## Confirmed product requirements
- Native Android live wallpaper showing the Herkules monument and cascades in Kassel.
- Photorealistic artwork; Herkules statue and Oktogon dominate, cascades remain clearly visible but subordinate; balanced trees left/right.
- Weather location is a German postal code entered by the user; no GPS permission.
- Weather has an explicit On/Off switch. OFF means no weather polling and no weather-driven effects; day/night continues independently.
- Postal-code changes invalidate cached weather and resolved coordinates.
- Smooth dawn/day/sunset/night cycle, battery-conscious rendering.
- All UI strings resource-based and translatable from the beginning.
- User confirms the app is intended for personal use only, not public distribution. Still preserve source/license attribution and verify conditions before integrating any image; revisit licensing if the APK or artwork is ever shared.

## Visual direction — agreed
- On 2026-12-14 the user explicitly approved the centered portrait concept composition: Herkules statue, Oktogon/pyramid and cascade axis aligned on the visual centerline; balanced tree framing left/right; monument remains the dominant focal point.
- The latest centered AI concept is the approved art-direction target. It is generated concept art, not a photograph, not a historically verified reconstruction and not yet integrated into the app. Preserve the composition, but validate every architectural feature against real Bergpark references before production.
- The recovered portrait reference is generated concept art, not a verified original photo or production asset.
- Statue and Oktogon should be noticeably larger and more imposing than in cascade-dominant compositions.
- Cascades remain visible but subordinate; balanced trees frame the scene.
- Keep the real statue, architecture, rocks, paths and trees stable. Animate only water, subtle spray/mist, clouds and weather.
- Same photographic base must support day, sunset, night and weather grading.

## Implemented
- Native Android Gradle project skeleton, launcher settings activity and WallpaperService.
- Settings persist weather On/Off and a five-digit German postal code; postal-code input is disabled when weather is off.
- German and English string resources; Internet permission for weather retrieval.
- `WeatherClient`: separate Nominatim postal-code resolution and Open-Meteo weather retrieval.
- `WeatherRepository`: background executor, 30-minute weather refresh, separate cached coordinates per postal code, six-hour maximum age for fallback weather, preference/postal-code checks before persisting or returning asynchronous results.
- Changing postal code clears both cached weather and cached coordinates.
- Settings display provider/privacy information and visible attribution links for OpenStreetMap contributors (ODbL) and Open-Meteo (CC BY 4.0).
- `SolarClock`: offline solar-elevation approximation for Kassel coordinates, using Europe/Berlin local time; independent of the weather postal code.
- Wallpaper sky gradient uses the continuous solar daylight factor.
- `SceneState`: immutable renderer-facing snapshot mapping WMO codes to clear/cloud, fog, drizzle, rain, snow, freezing precipitation and thunderstorm with normalized intensity.
- `SceneRenderer`: preliminary weather overlays for clouds, fog, drizzle/rain, snow, freezing precipitation and thunderstorms. No synthetic waterfall or landscape.
- `HerkulesWallpaperService`: consumes `SceneState`, supports a resource-backed photographic base scene with center crop and solar grade, draws weather overlays only while weather is enabled, animates active weather at a one-second cadence and otherwise redraws once per minute; scheduled redraw pauses when wallpaper is not visible.
- `docs/ASSET_RESEARCH.md`: records candidate photographs, resolution, author, license, visual suitability and reasons for acceptance/rejection. No candidate image has been integrated.

## Photo research result
- User-approved centered concept direction now exists as a generated preview: central monument/cascade axis, balanced left/right trees and strong Herkules prominence. It is a composition reference only; do not describe it as a retouched original photograph.
- Dirk Schmidt 2006: 1,200 × 1,600 px; running cascades, no visible scaffolding, but too low-resolution and monument too small. Provisional study only.
- W. Bulach 2010: 2,133 × 3,200 px; restoration scaffolding and dry cascades; rejected.
- Baummapper 2020 and New York-air 2022: high-resolution portrait candidates but restoration structures and/or dry cascades; rejected.
- Dguendel 2024: 3,024 × 4,032 px, CC BY 4.0; modern, high-resolution image, but view is from Herkules down toward cascades rather than the desired front view with monument dominant. Optional water-detail reference only.
- Jens Haines 2012 Aqueduct: 3,456 × 5,184 px, but metadata explicitly says no use without written permission despite Commons license metadata; do not use unless clarified in writing.
- Einsamer Schütze 2018 files 069/070: visually inspected; both show the Great Fountain plume and distant hillside/monument, with visitors and foreground garden. They do not show the desired close front view of Herkules/Oktogon and cascades; rejected as production base. CC BY-SA 4.0.
- No production photo selected. Full details and links are in `docs/ASSET_RESEARCH.md`.

## Provider / licensing notes
- Nominatim public service requires an identifying User-Agent/Referer, visible attribution, caching, no autocomplete and a maximum request rate of one request per second for the application. Reassess suitability before public release.
- Open-Meteo free API is for non-commercial use; weather data attribution under CC BY 4.0 must link to the provider/license. Commercial or advertising-supported distribution needs suitable plan/permission.
- Provider policies and licenses must be rechecked before release.
- CC BY-SA derivatives require compatible share-alike licensing if distributed. The app is currently intended for personal use only; retain attribution and revisit obligations before sharing the APK or artwork.

## Known limitations
- The user-approved artwork is now present in `app/src/main/res/drawable-nodpi/herkules_wallpaper.webp` on `development` (GitHub reports 3,854,648 bytes). The wallpaper service already looks up the resource by the matching `herkules_wallpaper` drawable name. Binary image dimensions/visual integrity and on-device rendering still need verification.
- Wallpaper engine now supports an optional `drawable/herkules_wallpaper` base image, center-cropped around the agreed centerline, with a restrained solar day/night grade. If the drawable is absent, the previous gradient fallback remains. The approved artwork file itself has not yet been added to the Android resources.
- Weather overlays are preliminary generic layers and need device review.
- No real cascade masks or water animation exist yet.
- Solar timing is an offline approximation.
- Postal-code resolution needs validation across representative German postal codes.
- Source has not been compile-verified; no build or tests have been run.

## Non-negotiable behavior
1. Weather OFF stops future weather requests and removes weather overlays.
2. Day/night continues when weather is disabled or unavailable.
3. Postal-code changes invalidate prior location/weather cache.
4. Network failures never break wallpaper rendering.
5. Cached weather is usable only while weather is enabled and no older than six hours.
6. No device location permission for the postal-code workflow.
7. Never claim build/test success without verification.

## Project rules
- Work only on `development`; never change `main` unless explicitly instructed.
- Fetch current state and SHA before editing existing files.
- Do not start GitHub Actions, builds or tests without explicit approval; user runs builds to conserve build minutes.
- Keep this handoff current.

## Next steps
1. Verify the committed WebP image dimensions/visual integrity and confirm the center crop on tall phone displays; the image is now present at the expected resource path.
1. Continue targeted searches for a high-resolution Herkules front view with flowing cascades and no scaffolding; the 2018 069/070 pair has now been visually rejected.
2. Use the user-approved centered concept as the composition target; do not use generated architecture as a substitute for verified real details.
3. If no suitable Commons image exists, obtain an own photo or explicit personal-use permission; alternatively use a suitable real base photo and carefully retouch only removable obstructions.
4. Prepare a high-resolution portrait master and verify the actual Herkules/Oktogon/cascade geometry against reference photographs.
5. Create precise water masks for the actual cascade paths and pools, plus protection masks for fixed stone/architecture/trees.
6. Implement subtle masked water movement, spray/mist and separate day/night/weather grading.
7. Validate postal-code resolution, review renderer battery use and localization on device.
8. Ask before any build/test run.

## Verification log
- 2026-12-14: Repository inspected; main head verified as `5c9ac804f9f6271cd99887f922c9b38057ff0bcb`; `development` created from that baseline.
- 2026-12-14: Initial Android project, settings, weather client/repository and service integration committed.
- 2026-12-14: Structured German postal-code lookup and continuous Kassel solar-light calculation committed.
- 2026-12-14: Added immutable WMO-to-scene-state mapping and preliminary weather renderer.
- 2026-12-14: Split geocoding from weather retrieval; cache coordinates by postal code; bound fallback cache to six hours; guard async callbacks against stale preferences.
- 2026-12-14: Added German/English provider disclosure and visible OSM/Open-Meteo attribution.
- 2026-12-14: Expanded Commons research: documented 2024 Dguendel candidate, 2012 Aqueduct rights warning and 2018 unresolved leads.
- 2026-12-14: User confirmed personal-use-only intent.
- 2026-12-14: User approved the supplied centered 1024 × 1536 AI artwork as the definitive personal-use visual master; it is not a documentary photograph. Renderer support for the base image and day/night grading was added, but the binary asset still needs integration.
- 2026-12-14: Visually inspected Einsamer Schütze 2018 069/070; both show the Great Fountain and distant hillside rather than the desired cascade/monument composition; rejected.
- 2026-12-14: Added optional photo-base loading, symmetric center crop and subtle day/night color grading to the wallpaper service. No image binary integrated yet.
- 2026-12-14: Created `app/src/main/res/drawable-nodpi/` on `development` with `.gitkeep`.
- 2026-12-14: Verified that `herkules_wallpaper.webp` is now present at the expected resource path on `development` (3,854,648 bytes); service resource name matches. Image decode/dimensions and on-device rendering remain unverified. No build, tests or GitHub Actions run; compilation remains unverified.
