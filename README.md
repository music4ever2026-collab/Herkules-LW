# Herkules Live Wallpaper

A native Android live wallpaper centered on the Herkules monument in Bergpark Wilhelmshöhe, Kassel.

## Product goals

- Photorealistic portrait scene based on the selected Herkules reference composition.
- Continuous day cycle: dawn, daylight, sunset and night, driven by local device time and solar position.
- Optional live weather effects for a user-entered German postal code.
- A Settings switch lets the user disable weather completely. When disabled, the scene remains time-of-day driven and does not request weather updates.
- Weather location is independent from the monument: the wallpaper always depicts the Herkules in Kassel, while weather is fetched for the saved postal code.
- Efficient rendering, conservative network refresh, cached last-known weather and graceful offline behavior.
- German and English initially; all user-facing strings must be resource-based so further translations can be added without code changes.

## User-controlled behavior

1. **Weather effects: On/Off** — explicit setting; Off means no weather polling and no weather overlays.
2. **Postal code** — editable German postal code, validated before saving.
3. **Weather refresh** — controlled, battery-conscious interval; refresh only while weather is enabled.
4. **Preview/demo** — eventually allow previewing weather and time states without changing the device clock.

## Engineering constraints

- Work only on `development`.
- Never modify `main` unless the user explicitly asks to overwrite it.
- Read current branch state and file SHA before editing existing files.
- Do not start GitHub Actions or builds without explicit approval. The user runs builds to conserve build minutes.
- Never report a build or test as successful unless it was actually run and verified.

## Planned architecture

- Native Android `WallpaperService` for the live wallpaper.
- Separate settings screen backed by persistent preferences.
- Weather provider abstraction; postal-code lookup and weather retrieval are isolated from rendering.
- Renderer receives immutable scene state (time phase, weather state, animation progress).
- Static artwork and lightweight overlays are preferred over expensive full-screen real-time 3D rendering.
- Weather disabled is a hard gate: no weather network calls, no weather particles, no weather-driven scene changes.

## Status

Initial repository and development branch established. Implementation is in progress; no build or device test has been run.
