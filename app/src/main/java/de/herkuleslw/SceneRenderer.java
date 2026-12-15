package de.herkuleslw;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RadialGradient;

/** Lightweight atmospheric and cascade animation layers over the approved scene. */
final class SceneRenderer {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final float[] FALL_TOP = {773f, 916f, 1022f, 1177f, 1330f};
    private static final float[] FALL_HEIGHT = {122f, 112f, 136f, 138f, 130f};
    private static final int[] FALL_STREAKS = {16, 18, 22, 26, 30};
    // Horizontal bounds of the actual white-water curtains in artwork pixels.
    // Keeping streaks inside these bounds prevents most highlights being clipped away.
    private static final float[] FALL_LEFT = {452f, 450f, 430f, 365f, 330f};
    private static final float[] FALL_RIGHT = {572f, 574f, 600f, 660f, 694f};
    private static final float[] DROP_Y = {895f, 1004f, 1158f, 1315f, 1460f};
    private static final float[] DROP_CENTER_X = {513f, 513f, 513f, 515f, 512f};
    private static final float[] DROP_HALF_WIDTH = {38f, 42f, 54f, 118f, 142f};

    // Immutable artwork-space masks are built once, not on every animation frame.
    private static final Path[] FALL_MASKS = createFallMasks();


    /**
     * Low-cost water motion confined to five individual waterfall runs.
     * All coordinates refer to the approved 1024x1536 master artwork.
     * The stone terraces and pools between the falls are deliberately excluded.
     */
    void drawCascadeWater(Canvas canvas, Rect source, Rect destination, long nowMillis) {
        if (canvas == null || source == null || destination == null
                || source.isEmpty() || destination.isEmpty()) return;

        int save = canvas.save();
        float sx = destination.width() / (float) source.width();
        float sy = destination.height() / (float) source.height();
        canvas.translate(destination.left, destination.top);
        canvas.scale(sx, sy);
        canvas.translate(-source.left, -source.top);

        // Cached masks follow the five visible white-water curtains, not the stone lips.
        Path[] falls = FALL_MASKS;
        // Keep elapsed-time arithmetic in double precision. Casting epoch time
        // to float first loses sub-second movement on modern devices.
        double seconds = nowMillis / 1000.0;
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);

        for (int band = 0; band < falls.length; band++) {
            int bandSave = canvas.save();
            canvas.clipPath(falls[band]);

            float top = FALL_TOP[band];
            float height = FALL_HEIGHT[band];
            int streaks = FALL_STREAKS[band];

            // Fine, broken vertical reflections drift down with the water.
            for (int i = 0; i < streaks; i++) {
                double speed = 25.0 + (i % 5) * 6.5 + band * 1.8;
                float usableWidth = FALL_RIGHT[band] - FALL_LEFT[band];
                float baseX = FALL_LEFT[band]
                        + (float) positiveMod(i * 37.9 + band * 17.3, usableWidth);
                float sway = (float) Math.sin(seconds * (0.7 + (i % 4) * 0.13) + i * 1.9)
                        * (2.0f + band * 0.45f);
                float x = baseX + sway;
                float y = top + (float) positiveMod(i * 31.9 + seconds * speed, height);
                float length = 15f + (i % 4) * 4.5f;
                float pulse = 0.72f + 0.28f * (float) Math.sin(seconds * (1.1 + (i % 3) * 0.2) + i);
                int alpha = Math.round((72 + (i % 4) * 12) * pulse);
                paint.setColor(Color.argb(alpha, 255, 255, 252));
                paint.setStrokeWidth(2.2f + (i % 3) * 0.7f);
                canvas.drawLine(x, y, x + ((i % 3) - 1) * 0.8f + sway * 0.08f,
                        y + length, paint);
            }

            // A few very faint horizontal glints suggest broken water edges.
            for (int i = 0; i < 5; i++) {
                float x = FALL_LEFT[band] + (float) positiveMod(
                        i * 23.7 + band * 13.0 + seconds * (3.0 + i * 0.4),
                        FALL_RIGHT[band] - FALL_LEFT[band]);
                float y = top + (float) positiveMod(i * 23.0 + seconds * (8.0 + i * 1.3), height);
                int glintAlpha = 48 + (i % 3) * 9
                        + Math.round(8f * (float) Math.sin(seconds * 1.4 + i));
                paint.setColor(Color.argb(glintAlpha, 255, 255, 255));
                paint.setStrokeWidth(2.0f);
                canvas.drawLine(x, y, x + 8f + (i % 3) * 3f, y + 0.5f, paint);
            }
            canvas.restoreToCount(bandSave);
        }

        paint.setStyle(Paint.Style.FILL);

        // Soft, restrained spray sits just below each falling-water curtain.
        // Radial gradients avoid hard-edged circles and remain confined to the cascade axis.
        for (int tier = 0; tier < DROP_Y.length; tier++) {
            for (int puff = 0; puff < 3; puff++) {
                float drift = (float) Math.sin(seconds * (0.65 + tier * 0.08) + tier * 1.7 + puff) * 5.5f;
                float spread = (puff - 1) * DROP_HALF_WIDTH[tier] * 0.48f;
                float cx = DROP_CENTER_X[tier] + spread + drift;
                float cy = DROP_Y[tier] + 4f + (float) Math.sin(seconds * 1.1 + puff) * 2f;
                float radius = 15f + (puff % 2) * 6f + (tier > 2 ? 4f : 0f);
                int alpha = 18 + ((tier + puff) % 3) * 4;
                paint.setShader(new RadialGradient(cx, cy, radius,
                        Color.argb(alpha, 238, 246, 250),
                        Color.TRANSPARENT, android.graphics.Shader.TileMode.CLAMP));
                canvas.drawCircle(cx, cy, radius, paint);
            }
        }
        paint.setShader(null);
        canvas.restoreToCount(save);
    }

    private static Path[] createFallMasks() {
        return new Path[] {
            polygon(new float[] {434,773, 590,773, 584,803, 575,833, 565,866,
                    552,895, 474,895, 460,866, 448,833, 439,803}),
            polygon(new float[] {437,916, 590,916, 583,944, 572,974, 559,1004,
                    472,1004, 458,974, 446,944}),
            polygon(new float[] {405,1022, 626,1022, 616,1055, 600,1090,
                    582,1127, 565,1158, 460,1158, 442,1127, 425,1090, 413,1055}),
            polygon(new float[] {303,1177, 727,1177, 713,1210, 691,1248,
                    666,1286, 641,1315, 383,1315, 357,1286, 334,1248, 316,1210}),
            polygon(new float[] {274,1330, 750,1330, 738,1362, 716,1400,
                    690,1437, 665,1460, 360,1460, 334,1437, 308,1400, 286,1362})
        };
    }

    private static Path polygon(float[] points) {
        Path path = new Path();
        if (points.length < 6) return path;
        path.moveTo(points[0], points[1]);
        for (int i = 2; i + 1 < points.length; i += 2) {
            path.lineTo(points[i], points[i + 1]);
        }
        path.close();
        return path;
    }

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
