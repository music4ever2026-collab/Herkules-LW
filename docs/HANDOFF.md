# Herkules-LW — Handoff

_Last updated: 2026-12-14_

## Repository

- GitHub: https://github.com/music4ever2026-collab/Herkules-LW
- Active branch: `development`
- Protected-by-convention branch: `main` — do not modify without explicit user instruction.
- Initial main/development base commit: `5c9ac804f9f6271cd99887f922c9b38057ff0bcb`
- Development branch was created from that exact main commit.
- Initial repository contained only `readme.md`.
- No build or test has been started.

## Product definition

A native Android live wallpaper featuring the Herkules monument and cascades in Kassel. The scene changes smoothly with local time and optionally with real weather fetched for a user-entered postal code.

### Confirmed user requirements

- Weather location comes from a postal code entered by the user in app settings.
- Weather effects can be switched on or off in Settings.
- When weather is off, the wallpaper remains time-of-day dependent (dawn/day/sunset/night) but has no weather effects.
- User chooses whether to use weather effects.
- The Herkules artwork should have a balanced tree line left/right and a clearly visible waterfall.
- Photorealistic look is preferred.
- Battery use must be kept low.
- UI text should be localizable from the beginning.

## Non-negotiable behavior

1. Weather OFF must stop weather refreshes and remove weather-driven overlays.
2. Day/night transitions must continue independently of weather availability.
3. Postal code changes must invalidate the previous location/weather cache.
4. Network failure must not break wallpaper rendering.
5. Cached weather may be shown only while weather is enabled; otherwise show no weather effect.
6. No permission for device location is required for the postal-code workflow.
7. Do not claim tests/builds passed unless actually verified.

## Project rules

- Only work on `development`.
- Never change `main` without explicit approval.
- Fetch current state/SHA before editing existing files.
- Do not start GitHub Actions or builds without the user's explicit approval.
- Keep this handoff current as work progresses.

## Next implementation stages

1. Add native Android project skeleton and wallpaper service declaration.
2. Implement settings UI and persistent weather on/off + postal-code preferences.
3. Implement postal-code resolution and weather provider with caching, throttling and offline handling.
4. Implement time-of-day scene controller independent of weather.
5. Integrate the final Herkules artwork and animate water/clouds/weather overlays.
6. Add translations, accessibility and battery/performance safeguards.
7. Review source, then ask before any build/test run.

## Verification log

- 2026-12-14: Repository inspected; main head verified as `5c9ac804f9f6271cd99887f922c9b38057ff0bcb`.
- 2026-12-14: `development` created from the verified main head.
- 2026-12-14: No source implementation, build, or test verified yet.
