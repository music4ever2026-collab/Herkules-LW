# Architecture — Herkules Live Wallpaper

## Separation of concerns

### 1. Scene clock
Owns dawn/day/sunset/night phase calculation. It uses device-local date/time and the fixed Kassel scene location. It works offline and independently of weather.

### 2. Weather preference gate
A persisted boolean controls weather behavior:
- `weather_enabled = false`: do not schedule/fetch weather; remove weather overlays; render time-of-day only.
- `weather_enabled = true`: allow postal-code lookup and weather refresh; pass weather state to renderer.
The gate is checked by the refresh lifecycle, scene-state creation and renderer.

### 3. Postal-code location
The user enters a German postal code. Resolve it to coordinates using a replaceable geocoding provider. Do not request device GPS permission. Resolved coordinates are cached against the postal code; changing the postal code invalidates both location and weather cache. Do not repeatedly geocode an unchanged postal code.

### 4. Weather provider
Keep provider work outside the drawing loop. Weather refresh is throttled to 30 minutes. Cached weather is used as fallback only while no older than six hours. Recheck preference and postal code after asynchronous work before saving or returning a result. Handle HTTP errors/offline mode and respect provider terms, attribution and rate limits.

### 5. Scene-state model
`SceneState` is an immutable snapshot between weather/time inputs and rendering. It contains daylight blend, weather category, normalized weather intensity and whether weather is enabled. Open-Meteo WMO codes are translated in one place. Disabled weather or missing observation yields a neutral weather state while preserving daylight.

### 6. Renderer
`SceneRenderer` currently draws lightweight preliminary atmospheric overlays for clouds, fog, drizzle/rain, snow, freezing precipitation and thunderstorms. It does not create landscape geometry or synthetic waterfall effects. The wallpaper service animates active weather at one frame per second, otherwise redraws once per minute, and pauses scheduled redraw when not visible. These overlays are temporary; review appearance, performance and battery impact on a real device.

## Scene behavior matrix

| Weather setting | Time | Weather data | Result |
|---|---|---|---|
| Off | Any | Ignored | Day/night scene only |
| On | Dawn/day/sunset/night | Available | Time scene plus matching weather |
| On | Any | Temporarily unavailable | Time scene plus recent cached observation only within six-hour freshness limit; otherwise neutral |

## Final visual layers
1. Authentic portrait base artwork: monument-dominant Herkules/Oktogon, balanced trees, visible cascades.
2. Sky/time color grading and lighting transitions.
3. Distant atmospheric haze and clouds.
4. Masked water animation on the real cascade paths and pools.
5. Optional weather overlays: rain, snow, fog, cloud cover and restrained lightning.
6. Night lighting and stars, independent of weather.

The authentic monument, architecture, paths, rocks and trees remain stable. Animate only appropriate natural elements. Water movement must use precise masks derived from the selected photograph; do not draw generic blue streaks over the scene.

The recovered design reference is generated artwork, not a verified original photograph or production asset. Confirm source, rights and resolution before selecting the final base plate.

## Settings and transparency
- Weather effects switch and postal code editor, enabled only when weather is on.
- Explain that the entered postal code is sent to the geocoding provider and resolved coordinates are used for weather retrieval; no GPS is collected.
- Show visible attribution links for OpenStreetMap contributors and Open-Meteo in the settings UI.
- Open-Meteo free API is non-commercial; CC BY 4.0 weather data attribution must link to the provider/license. Commercial or ad-supported use requires an appropriate plan/permission.
- Public Nominatim requires identifying User-Agent/Referer, attribution, caching, no autocomplete and max one request/second for the application. Reassess its suitability before broad public release.

## Privacy
Do not collect or transmit device GPS. Clearly disclose the postal-code and coordinate requests and providers before release.
