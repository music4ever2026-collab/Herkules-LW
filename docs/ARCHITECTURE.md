# Architecture — Herkules Live Wallpaper

## Separation of concerns

### 1. Scene clock
Owns dawn/day/sunset/night phase calculation. It uses device-local date/time and a defined Kassel scene location for solar timing. It must continue to work when offline and when weather is disabled.

### 2. Weather preference gate
A single persisted boolean controls weather behavior:
- `weather_enabled = false`: do not schedule/fetch weather; clear weather overlays; render time-of-day scene only.
- `weather_enabled = true`: allow postal-code lookup and weather refresh; pass weather state to renderer.

The gate must be checked by the worker/scheduler and by the renderer. Hiding an icon alone is not sufficient.

### 3. Postal-code location
The user enters a German postal code. Validate format and resolve it to coordinates/city using a replaceable geocoding provider. Do not request device GPS permission. Persist the postal code and resolved coordinates. A postal-code change invalidates cached weather for the old location.

### 4. Weather provider
Use a provider interface so the source can be changed without touching rendering. Cache responses, throttle requests, handle HTTP errors and offline mode. Never fetch on every wallpaper frame. Respect provider terms, attribution and rate limits before release.

### 5. Renderer
Consumes a compact scene model:
- time phase and blend progress
- weather condition and intensity (only if enabled)
- ambient light / sky tint
- animation toggles

Rendering should be frame-rate-aware and pause/reduce work when the wallpaper is not visible. Avoid network, disk I/O and expensive bitmap decoding in the draw loop.

## Scene behavior matrix

| Weather setting | Time | Weather data | Result |
|---|---|---|---|
| Off | Any | Ignored | Day/night scene only |
| On | Dawn/day/sunset/night | Available | Time scene plus matching weather |
| On | Any | Temporarily unavailable | Time scene plus neutral/no-weather fallback; retain cache only within freshness policy |

## Initial visual layers

1. Base portrait artwork: centered Herkules/Oktogon, balanced trees, visible cascades.
2. Sky/time color grading and lighting transitions.
3. Distant atmospheric haze and clouds.
4. Water animation, kept subtle and efficient.
5. Optional weather overlays: rain, snow, fog, cloud cover, lightning (only where appropriate).
6. Night lighting and stars, independent of weather.

## Settings

- Weather effects switch.
- Postal code editor, enabled only when weather is on.
- Current resolved place and last update status.
- Refresh policy with battery-conscious defaults.
- Language-ready string resources.

## Privacy

Postal code is used only to resolve weather coordinates. Do not collect or transmit device GPS. Explain the selected weather provider and its data handling in the app before release.
