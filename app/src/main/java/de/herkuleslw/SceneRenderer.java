package de.herkuleslw;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;

/** Lightweight atmospheric and cascade animation layers over the approved scene. */
final class SceneRenderer {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    /** Weather-only atmospheric effects; cascades remain part of the static master artwork. */
    void drawWeather(Canvas canvas, SceneState scene, long nowMillis) {
        if (canvas == null || scene == null || !scene.weatherEnabled
                || scene.weatherEffect == SceneState.WeatherEffect.NONE) {
            return;
        }

        float intensity = scene.weatherIntensity;
        float width = canvas.getWidth();
        float height = canvas.getHeight();
        long phase = nowMillis / 900L;
        float nightDim = 0.58f + 0.42f * scene.daylight;

        switch (scene.weatherEffect) {
            case CLOUDS:
                drawClouds(canvas, width, height, intensity, phase, nightDim);
                break;
            case FOG:
                drawFog(canvas, width, height, intensity, phase);
                break;
            case DRIZZLE:
            case RAIN:
                drawRain(canvas, width, height, intensity, phase, nightDim,
                        scene.weatherEffect == SceneState.WeatherEffect.DRIZZLE);
                break;
            case SNOW:
                drawSnow(canvas, width, height, intensity, phase, nightDim);
                break;
            case FREEZING_PRECIPITATION:
                drawRain(canvas, width, height, intensity, phase, nightDim, false);
                drawSnow(canvas, width, height, intensity * 0.45f, phase, nightDim);
                break;
            case THUNDERSTORM:
                drawRain(canvas, width, height, intensity, phase, nightDim, false);
                if (Math.floorMod(phase, 19L) == 0L) {
                    paint.setColor(Color.argb(34, 220, 230, 255));
                    canvas.drawRect(0f, 0f, width, height, paint);
                }
                break;
            default:
                break;
        }
    }

    private void drawClouds(Canvas canvas, float w, float h, float amount,
                            long phase, float brightness) {
        // The approved artwork already contains natural clouds. Do not draw
        // synthetic overlapping circles over them: they appear as dark spots.
        // Cloud cover is represented by a restrained, soft sky veil instead.
        int alpha = Math.round((8f + 18f * amount) * brightness);
        paint.setShader(new android.graphics.LinearGradient(
                0f, 0f, 0f, h * 0.46f,
                new int[] {
                        Color.argb(alpha, 42, 55, 72),
                        Color.argb(alpha / 2, 55, 68, 84),
                        Color.TRANSPARENT
                },
                new float[] {0f, 0.58f, 1f},
                android.graphics.Shader.TileMode.CLAMP));
        canvas.drawRect(0f, 0f, w, h * 0.46f, paint);
        paint.setShader(null);
    }

    private void drawFog(Canvas canvas, float w, float h, float amount, long phase) {
        int alpha = (int) (22 + 48 * amount);
        for (int i = 0; i < 5; i++) {
            float y = h * (0.38f + i * 0.105f);
            float drift = (phase * (i % 2 == 0 ? 1L : -1L) % 120L) / 120f * w * 0.12f;
            paint.setColor(Color.argb(alpha - i * 2, 220, 228, 232));
            canvas.drawRect(-w * 0.1f + drift, y, w * 1.1f + drift,
                    y + h * 0.045f, paint);
        }
    }

    private void drawRain(Canvas canvas, float w, float h, float amount,
                          long phase, float brightness, boolean light) {
        int count = (int) (28 + 92 * amount);
        paint.setColor(Color.argb((int) ((light ? 70 : 105) * brightness),
                205, 220, 235));
        paint.setStrokeWidth(Math.max(1.2f, w * 0.0018f));
        for (int i = 0; i < count; i++) {
            float x = positiveMod(i * 83.17f + phase * (light ? 1.7f : 3.2f), w);
            float y = positiveMod(i * 47.31f + phase * (light ? 5.5f : 10.5f), h);
            float length = h * (light ? 0.009f : 0.018f);
            canvas.drawLine(x, y, x - length * 0.28f, y + length, paint);
        }
    }

    private void drawSnow(Canvas canvas, float w, float h, float amount,
                          long phase, float brightness) {
        int count = (int) (22 + 58 * amount);
        paint.setColor(Color.argb((int) (175 * brightness), 245, 248, 255));
        for (int i = 0; i < count; i++) {
            float x = positiveMod(i * 71.9f + phase * (0.65f + (i % 4) * 0.12f), w);
            float y = positiveMod(i * 43.7f + phase * (1.7f + (i % 3) * 0.25f), h);
            float radius = Math.max(1.4f, w * (0.0015f + (i % 3) * 0.0007f));
            canvas.drawCircle(x, y, radius, paint);
        }
    }

    private double positiveMod(double value, double modulus) {
        return ((value % modulus) + modulus) % modulus;
    }

    private float positiveMod(float value, float modulus) {
        return ((value % modulus) + modulus) % modulus;
    }
}
