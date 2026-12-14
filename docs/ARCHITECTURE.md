# Architecture — Herkules Live Wallpaper

## Separation of concerns

### 1. Scene clock
Owns dawn/day/sunset/night phase calculation. It uses device-local date/time and the fixed Kassel scene location. It works offline and independently of weather.

### 2. Weather preference gate
A persisted boolean controls weather behavior:
- `weather_enabled = false`: do not schedule/fetch weather; remove weather overlays; render time-of-day only.
- `weather_enabled = true`: allow postal-code lookup and weather refresh; pass weather state to renderer.
The gate is checked by the refresh lifecycle, scene-state creation and renderer. Hiding an icon is not sufficient.

### 3. Postal-code location
The user enters a German postal code. Resolve it to coordinates/city using a replaceable geocoding provider. Do not request device GPS permission. A postal-code change invalidates cached weather.

### 4. Weather provider
Keep provider work outside the drawing loop. Cache responses, throttle requests, handle HTTP errors/offline mode and respect provider terms, attribution and rate limits.

### 5. Scene-state model
`SceneState` is an immutable snapshot between weather/time inputs and rendering. It contains:
- daylight blend from the Kassel solar clock
- weather category (none, clouds, fog, drizzle, rain, snow, freezing precipitation or thunderstorm)
- normalized weather intensity
- whether weather is enabled

Open-Meteo WMO codes are translated in one place. Disabled weather or missing observation yields a neutral weather state while preserving daylight.

### 6. Renderer
`SceneRenderer` currently draws lightweight preliminary atmospheric overlays for clouds, fog, drizzle/rain, snow, freezing precipitation and thunderstorms. It does not create landscape geometry or synthetic waterfall effects. The wallpaper service:
- composes the current sky gradient and weather layer;
- animates active weather at one frame per second;
- returns to one redraw per minute when no active weather effect is present;
- pauses its scheduled redraw when the wallpaper is not visible.

These overlays are a temporary implementation layer, not the final visual treatment. Review appearance, performance and battery impact on a real device before release. Avoid network, disk I/O and bitmap decoding in the draw loop.

## Scene behavior matrix

| Weather setting | Time | Weather data | Result |
|---|---|---|---|
| Off | Any | Ignored | Day/night scene only |
| On | Dawn/day/sunset/night | Available | Time scene plus matching weather |
| On | Any | Temporarily unavailable | Time scene plus neutral/no-weather fallback; retain cache only within freshness policy |

## Final visual layers

1. Authentic portrait base artwork: monument-dominant Herkules/Oktogon, balanced trees, visible cascades.
2. Sky/time color grading and lighting transitions.
3. Distant atmospheric haze and clouds.
4. Masked water animation on the real cascade paths and pools.
5. Optional weather overlays: rain, snow, fog, cloud cover and restrained lightning.
6. Night lighting and stars, independent of weather.

The authentic monument, architecture, paths, rocks and trees remain stable. Animate only appropriate natural elements. Water movement must use precise masks derived from the selected photograph; do not draw generic blue streaks over the scene.

The recovered design reference is generated artwork, not a verified original photograph or production asset. Confirm source, rights and resolution before selecting the final base plate.

## Settings
- Weather effects switch.
- Postal code editor, enabled only when weather is on.
- Current resolved place and last update status.
- Refresh policy with battery-conscious defaults.
- Language-ready string resources.

## Privacy
Postal code is used only to resolve weather coordinates. Do not collect or transmit device GPS. Explain geocoding/weather providers and their data handling in the app before release.
