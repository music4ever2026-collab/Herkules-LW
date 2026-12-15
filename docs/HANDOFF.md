# Herkules-LW — Handoff

_Last updated: 2026-12-15_

## Repository
- GitHub: https://github.com/music4ever2026-collab/Herkules-LW
- Active branch: `development`
- `main` remains untouched.
- Main baseline: `5c9ac804f9f6271cd99887f922c9b38057ff0bcb`
- Latest work includes postal-code weather, solar grading, the approved artwork base, preliminary weather overlays and separated cascade-water masks.
- GitHub Actions now has a workflow entry point on the default branch and the matching build workflow on `development`. It runs automatically on every push to `development` and can also be started manually. It publishes the APK as a direct GitHub Release asset (not an Actions ZIP artifact).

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
- The centered AI artwork supplied by the user is the approved visual master for personal use and is integrated as the app's wallpaper base. It is generated concept art, not a documentary photograph or historically verified reconstruction. Preserve the approved composition; do not replace or redesign it without the user's request.
- Statue and Oktogon should be noticeably larger and more imposing than in cascade-dominant compositions.
- Cascades remain visible but subordinate; balanced trees frame the scene.
- Keep the real statue, architecture, rocks, paths and trees stable. Animate only water, subtle spray/mist, clouds and weather.
- Same photographic base must support day, sunset, night and weather grading.
- User decision (2026-12-15): abandon waterfall animation; preserve the cascade as static original artwork and focus on realistic day/night lighting and subtle sky effects.

## Implemented
- Six artwork phases are now selected by Kassel local time: morning 04:00–06:00, sunrise 06:00–08:00, day 08:00–17:00, dusk 17:00–19:00, evening 19:00–21:00, night 21:00–04:00. Dusk intentionally precedes the darker, warmly lit evening image. Wallpaper service reloads the matching `herkules_<phase>` drawable when the phase changes, with legacy/day fallback if an asset is missing.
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
- `SceneRenderer`: preliminary weather overlays for clouds, fog, drizzle/rain, snow, freezing precipitation and thunderstorms. Waterfall animation has been retired; the cascade remains static.
- `HerkulesWallpaperService`: consumes `SceneState`, loads the resource-backed base scene with center crop, applies layered night/dusk grading and weather overlays. It redraws every 15 seconds for solar progression or at the weather phase cadence when animated weather is active; it pauses when hidden.
- `docs/ASSET_RESEARCH.md`: records candidate photographs, resolution, author, license, visual suitability and reasons for acceptance/rejection. The user-approved generated personal-use artwork is now integrated as the wallpaper base resource; it is not a documentary photograph.

## Photo research result
- User-approved centered concept direction now exists as a generated preview: central monument/cascade axis, balanced left/right trees and strong Herkules prominence. It is a composition reference only; do not describe it as a retouched original photograph.
- Dirk Schmidt 2006: 1,200 × 1,600 px; running cascades, no visible scaffolding, but too low-resolution and monument too small. Provisional study only.
- W. Bulach 2010: 2,133 × 3,200 px; restoration scaffolding and dry cascades; rejected.
- Baummapper 2020 and New York-air 2022: high-resolution portrait candidates but restoration structures and/or dry cascades; rejected.
- Dguendel 2024: 3,024 × 4,032 px, CC BY 4.0; modern, high-resolution image, but view is from Herkules down toward cascades rather than the desired front view with monument dominant. Optional water-detail reference only.
- Jens Haines 2012 Aqueduct: 3,456 × 5,184 px, but metadata explicitly says no use without written permission despite Commons license metadata; do not use unless clarified in writing.
- Einsamer Schütze 2018 files 069/070: visually inspected; both show the Great Fountain plume and distant hillside/monument, with visitors and foreground garden. They do not show the desired close front view of Herkules/Oktogon and cascades; rejected as production base. CC BY-SA 4.0.
- No documentary photograph was selected as the production base. The approved generated artwork is the personal-use production base; `docs/ASSET_RESEARCH.md` retains the separate documentary-photo research.

## Provider / licensing notes
- Nominatim public service requires an identifying User-Agent/Referer, visible attribution, caching, no autocomplete and a maximum request rate of one request per second for the application. Reassess suitability before public release.
- Open-Meteo free API is for non-commercial use; weather data attribution under CC BY 4.0 must link to the provider/license. Commercial or advertising-supported distribution needs suitable plan/permission.
- Provider policies and licenses must be rechecked before release.
- CC BY-SA derivatives require compatible share-alike licensing if distributed. The app is currently intended for personal use only; retain attribution and revisit obligations before sharing the APK or artwork.

## Known limitations
- First on-device feedback (2026-12-15): the approved artwork displays on both Samsung home and lock screens, but the user could not perceive animation in a screen recording. Diagnosis: the prior shimmer/spray opacity and stroke size were likely too subtle at device scale; additionally, the redraw loop depended on visibility callback ordering. A robustness/visibility pass and stronger (still restrained) water highlights are now included; a new APK and on-device confirmation are still required.
- The approved artwork is present in `app/src/main/res/drawable-nodpi/herkules_wallpaper.webp` on `development` (GitHub reports 3,854,648 bytes); the uploaded source is 1024 × 1536 px. The service loads the matching drawable resource. Device rendering and crop behavior still need user verification.
- Wallpaper engine loads `R.drawable.herkules_wallpaper` by resource name from `drawable-nodpi`, center-crops symmetrically around the agreed centerline, and applies a restrained solar day/night grade. The previous gradient is only a fallback if the resource cannot be loaded.
- Weather overlays are preliminary and need device review. The first Samsung screenshot showed dark circular blotches in the sky; these were traced to the synthetic oval/circle cloud renderer and replaced with a subtle soft sky veil.
- Waterfall animation was deliberately removed on 2026-12-15 after device tests showed artificial rain-like lines and texture artifacts. The full cascade remains static. Do not reintroduce animation unless requested.
- Solar timing is an offline approximation.
- Postal-code resolution needs validation across representative German postal codes.
- Build verification: GitHub Actions Run #3 succeeded after commit `a6826087607d38cbf0dd34ae0310743fe7b516d9`; this verified APK compilation and the release-publish step at that commit, not device animation behavior.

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
- GitHub Actions is authorized to run automatically on every push to `development`; avoid unrelated commits because each push consumes build minutes. No automatic builds on `main`.
- `.github/workflows/android-apk.yml` exists on both the default branch and `development`; it triggers on `push` to `development` and on `workflow_dispatch`, builds the debug APK with Java 17 / Gradle 8.13 / Android SDK 36, and uploads the `.apk` directly to a prerelease GitHub Release asset (no Actions artifact ZIP). No Gradle wrapper is present, so the workflow installs Gradle 8.13 on the runner.
- The former GitHub-generated placeholder `.github/workflows/blank.yml` was removed from `main`; no application source or project code on `main` was changed.
- Keep this handoff current.

## Next steps
0. Verify the six image transitions on the device across the configured time windows; confirm image brightness and crop. No build/device verification has been performed for the new selector yet.
1. Refine day/night appearance with convincing sky, monument and foreground lighting while preserving the approved master composition.
2. Design tasteful night-sky details such as restrained stars and moon glow, plus optional subtle sky motion.
3. Review sunrise/sunset transitions and weather grading on the Samsung device.
4. Validate postal-code resolution and localization; keep redraw cadence battery-conscious.

## Verification log
- 2026-12-14: Repository inspected; main head verified as `5c9ac804f9f6271cd99887f922c9b38057ff0bcb`; `development` created from that baseline.
- 2026-12-14: Initial Android project, settings, weather client/repository and service integration committed.
- 2026-12-14: Structured German postal-code lookup and continuous Kassel solar-light calculation committed.
- 2026-12-14: Added immutable WMO-to-scene-state mapping and preliminary weather renderer.
- 2026-12-14: Split geocoding from weather retrieval; cache coordinates by postal code; bound fallback cache to six hours; guard async callbacks against stale preferences.
- 2026-12-14: Added German/English provider disclosure and visible OSM/Open-Meteo attribution.
- 2026-12-14: Expanded Commons research: documented 2024 Dguendel candidate, 2012 Aqueduct rights warning and 2018 unresolved leads.
- 2026-12-14: User confirmed personal-use-only intent.
- 2026-12-14: User approved the supplied centered 1024 × 1536 AI artwork as the definitive personal-use visual master; it is not a documentary photograph. The WebP is now committed at the expected drawable-nodpi path and the service loads it by resource name.
- 2026-12-14: Visually inspected Einsamer Schütze 2018 069/070; both show the Great Fountain and distant hillside rather than the desired cascade/monument composition; rejected.
- 2026-12-14: Added photo-base loading, symmetric center crop and subtle day/night color grading to the wallpaper service.
- 2026-12-14: Added first-pass cascade polygon mask and subtle moving specular glints; animation runs at 125 ms only while the wallpaper is visible. This is a prototype mask requiring visual/device refinement.
- 2026-12-14: Created `app/src/main/res/drawable-nodpi/` on `development` with `.gitkeep`.
- 2026-12-14: Verified that `herkules_wallpaper.webp` is present at the expected resource path on `development` (3,854,648 bytes); uploaded source image is 1024 × 1536 px. Repository binary decoding and on-device rendering remain unverified. No build, tests or GitHub Actions run; compilation remains unverified.
- 2026-12-15: Replaced the single broad cascade corridor with five separate waterfall-run masks and subtle downward-moving highlights; committed on `development`. No build, tests or GitHub Actions run.
- 2026-12-15: Added subtle radial-gradient spray puffs below each of the five cascade drops, with slow lateral drift; updated renderer documentation.\n
- 2026-12-15: Varied cascade streak speeds, subtle lateral sway and low-amplitude brightness pulses; moved per-frame band constants out of the render loop to reduce allocations. No build, tests or GitHub Actions run.
- 2026-12-15: Cached the five immutable cascade Paths and spray/drop coordinate arrays instead of rebuilding geometry on each frame; kept pool/stone terraces untouched pending device inspection. No build, tests or GitHub Actions run.
- 2026-12-15: Added `.github/workflows/android-apk.yml` on `development`: manual debug-APK build using Java 17, Gradle 8.13 and Android SDK 36; publishes the APK as a direct prerelease asset rather than an Actions ZIP artifact. Workflow was not started. Manual `workflow_dispatch` availability may require the workflow file on the repository's default branch; `main` was intentionally left unchanged.
- 2026-12-15: User explicitly authorized a minimal workflow-only change on `main` and automatic Actions runs for commits to `development`. Added `.github/workflows/android-apk.yml` on `main` so GitHub recognizes the manual workflow; removed the placeholder `blank.yml`. No app source/project files on `main` were changed. Mirrored workflow configuration on `development` is being enabled for push-triggered direct APK publishing.

- 2026-12-15: User confirmed the wallpaper is displayed on both Samsung home and lock screens, but the screen recording showed no perceptible motion. Reviewed current service and renderer at development HEAD `a6826087607d38cbf0dd34ae0310743fe7b516d9`. Strengthened the visible-only loop startup to handle visibility/surface callback ordering, increased water highlight visibility and adjusted cadence to 100 ms. New build/device verification pending.

- 2026-12-15: Second Samsung screenshot showed dark circular marks in the sky. Traced them to `drawClouds()`, which painted four clusters of dark ovals/circles over the existing cloud artwork. Replaced the artificial shapes with a restrained vertical sky veil; no circles are drawn for cloudy weather anymore. User still reports no perceptible water animation, so actual motion remains unverified and requires another diagnostic pass after this visual correction.

- 2026-12-15: Follow-up animation diagnosis: the original highlight X positions spanned x=300–730 for every waterfall tier, while the upper cascade masks were only about 120–170 px wide. Most streaks were clipped outside the water. Changed streak and glint placement to use per-tier waterfall bounds, increased highlight length/width/opacity for a clear device-scale test, and kept elapsed-time calculations in double precision until conversion to canvas coordinates. New build and device verification pending.

- 2026-12-15: User clarified the desired look using a low-quality GIF reference: densely and evenly spaced water lines can work, provided they cover the water surface continuously instead of appearing as isolated strokes. Replaced the sparse streaks with two staggered dense layers of short fine threads moving faster at varied speeds, with sparse tiny cross-glints. Removed separate radial spray puffs for this experiment to avoid detached circular marks. Build/device verification pending.

- 2026-12-15: User decided to abandon waterfall animation after iterative prototypes looked artificial. Removed cascade masks/renderer and the service invocation; kept the waterfall static in the original artwork. Added a layered vertical night grade (strongest in sky, softer over monument and foreground) and subtle warm dusk gradient. Redraw cadence is 15 seconds for solar progression and 900 ms for animated weather. Build/device verification pending.

- 2026-12-15: Added Kassel-local six-phase artwork schedule and dynamic drawable loading on `development`: morning 04–06, sunrise 06–08, day 08–17, dusk 17–19, evening 19–21, night 21–04. Dusk now precedes the darker evening image. Legacy wallpaper/day fallback retained. Build and device verification pending; no build was started.
