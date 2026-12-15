package de.herkuleslw;

import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Rect;
import android.graphics.Color;
import android.graphics.Paint;
import android.os.Handler;
import android.os.Looper;
import android.service.wallpaper.WallpaperService;
import android.view.SurfaceHolder;

public class HerkulesWallpaperService extends WallpaperService {
    @Override public Engine onCreateEngine() { return new HerkulesEngine(); }

    private final class HerkulesEngine extends Engine {
        private final Handler handler = new Handler(Looper.getMainLooper());
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private Bitmap baseScene;
        private String currentSceneName;
        private final Rect sourceRect = new Rect();
        private final Rect destinationRect = new Rect();
        private final SceneRenderer sceneRenderer = new SceneRenderer();
        private final WeatherRepository weatherRepository = new WeatherRepository(HerkulesWallpaperService.this);
        private final SharedPreferences prefs = getSharedPreferences(MainActivity.PREFS, MODE_PRIVATE);
        private boolean visible;
        private Boolean lastWeatherEnabled;
        private WeatherClient.Weather weather;
        private long lastWeatherCheck;

        private final Runnable redraw = new Runnable() {
            @Override public void run() {
                if (visible) {
                    refreshWeatherIfDue();
                    drawFrame();
                    handler.postDelayed(this, nextFrameDelay());
                }
            }
        };

        @Override public void onVisibilityChanged(boolean isVisible) {
            visible = isVisible;
            if (visible) {
                startAnimationLoop();
            } else {
                handler.removeCallbacks(redraw);
            }
        }

        /**
         * Start (or safely restart) the visible-only animation loop.
         * Surface creation and visibility callbacks are not guaranteed to
         * arrive in the same order on every launcher/device combination.
         */
        private void startAnimationLoop() {
            if (!visible) return;
            handler.removeCallbacks(redraw);
            handler.post(redraw);
        }

        @Override public void onSurfaceChanged(SurfaceHolder holder, int format, int width, int height) {
            super.onSurfaceChanged(holder, format, width, height);
            drawFrame();
            if (visible) startAnimationLoop();
        }

        @Override public void onSurfaceDestroyed(SurfaceHolder holder) {
            visible = false;
            handler.removeCallbacks(redraw);
            super.onSurfaceDestroyed(holder);
        }

        private long nextFrameDelay() {
            // Solar lighting changes slowly; animated weather uses its 900 ms phase.
            if (weather != null && prefs.getBoolean(MainActivity.KEY_WEATHER_ENABLED, true)
                    && weather.weatherCode >= 45 && weather.weatherCode != 48) return 900L;
            return 15_000L;
        }

        private void refreshWeatherIfDue() {
            boolean enabled = prefs.getBoolean(MainActivity.KEY_WEATHER_ENABLED, true);
            if (lastWeatherEnabled == null || lastWeatherEnabled != enabled) {
                lastWeatherEnabled = enabled;
                lastWeatherCheck = enabled ? 0L : System.currentTimeMillis();
                if (!enabled) weather = null;
            }
            if (!enabled) {
                weather = null;
                return;
            }
            if (System.currentTimeMillis() - lastWeatherCheck < 30L * 60L * 1000L) return;
            lastWeatherCheck = System.currentTimeMillis();
            weatherRepository.refreshIfEnabled((result, success) -> handler.post(() -> {
                if (prefs.getBoolean(MainActivity.KEY_WEATHER_ENABLED, true)) weather = result;
                else weather = null;
                if (visible) drawFrame();
            }));
        }

        private void drawFrame() {
            long now = System.currentTimeMillis();
            ensureBaseSceneLoaded(now);
            SurfaceHolder holder = getSurfaceHolder();
            Canvas canvas = null;
            try {
                canvas = holder.lockCanvas();
                if (canvas == null) return;
                boolean weatherEnabled = prefs.getBoolean(MainActivity.KEY_WEATHER_ENABLED, true);
                SceneState scene = SceneState.create(now, weatherEnabled, weather);
                if (baseScene != null && !baseScene.isRecycled()) {
                    drawCover(canvas, baseScene);
                    drawAtmosphereGrade(canvas, scene.daylight);
                } else {
                    int top = blend(Color.rgb(8, 15, 42), Color.rgb(80, 165, 235), scene.daylight);
                    int bottom = blend(Color.rgb(12, 20, 42), Color.rgb(205, 220, 230), scene.daylight);
                    paint.setShader(new android.graphics.LinearGradient(
                            0, 0, 0, canvas.getHeight(), top, bottom,
                            android.graphics.Shader.TileMode.CLAMP));
                    canvas.drawRect(0, 0, canvas.getWidth(), canvas.getHeight(), paint);
                    paint.setShader(null);
                }

                // Weather remains a separate transparent layer above the fixed scene.
                sceneRenderer.drawWeather(canvas, scene, now);
            } finally {
                if (canvas != null) holder.unlockCanvasAndPost(canvas);
            }
        }

        private void drawAtmosphereGrade(Canvas canvas, float daylight) {
            float night = 1f - daylight;
            int width = canvas.getWidth();
            int height = canvas.getHeight();
            if (night > 0.001f) {
                paint.setShader(new android.graphics.LinearGradient(
                        0f, 0f, 0f, height,
                        new int[] {
                                Color.argb(Math.round(118f * night), 5, 13, 37),
                                Color.argb(Math.round(78f * night), 9, 17, 38),
                                Color.argb(Math.round(42f * night), 5, 12, 27)
                        },
                        new float[] {0f, 0.58f, 1f},
                        android.graphics.Shader.TileMode.CLAMP));
                canvas.drawRect(0, 0, width, height, paint);
                paint.setShader(null);
            }
            float dusk = Math.max(0f, 1f - Math.abs(daylight - 0.5f) * 2f);
            if (dusk > 0.001f) {
                paint.setShader(new android.graphics.LinearGradient(
                        0f, 0f, 0f, height * 0.72f,
                        new int[] {
                                Color.argb(Math.round(30f * dusk), 255, 126, 70),
                                Color.argb(Math.round(12f * dusk), 255, 170, 105),
                                Color.TRANSPARENT
                        },
                        new float[] {0f, 0.62f, 1f},
                        android.graphics.Shader.TileMode.CLAMP));
                canvas.drawRect(0, 0, width, height * 0.72f, paint);
                paint.setShader(null);
            }
        }

        private void ensureBaseSceneLoaded(long nowMillis) {
            String sceneName = SolarClock.sceneName(nowMillis);
            if (baseScene != null && sceneName.equals(currentSceneName)) return;

            int resourceId = HerkulesWallpaperService.this.getResources().getIdentifier(
                    "herkules_" + sceneName, "drawable", HerkulesWallpaperService.this.getPackageName());
            // Keep a safe fallback for installations that do not yet contain all six assets.
            if (resourceId == 0) {
                resourceId = HerkulesWallpaperService.this.getResources().getIdentifier(
                        "herkules_wallpaper", "drawable", HerkulesWallpaperService.this.getPackageName());
            }
            if (resourceId == 0) {
                resourceId = HerkulesWallpaperService.this.getResources().getIdentifier(
                        "herkules_day", "drawable", HerkulesWallpaperService.this.getPackageName());
            }
            if (resourceId == 0) return;

            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inPreferredConfig = Bitmap.Config.RGB_565;
            options.inScaled = false;
            Bitmap nextScene;
            try {
                nextScene = BitmapFactory.decodeResource(
                        HerkulesWallpaperService.this.getResources(), resourceId, options);
            } catch (RuntimeException ignored) {
                nextScene = null;
            }
            if (nextScene != null) {
                if (baseScene != null && !baseScene.isRecycled()) baseScene.recycle();
                baseScene = nextScene;
                currentSceneName = sceneName;
            }
        }

        private void drawCover(Canvas canvas, Bitmap bitmap) {
            float scale = Math.max(canvas.getWidth() / (float) bitmap.getWidth(),
                    canvas.getHeight() / (float) bitmap.getHeight());
            int sourceWidth = Math.min(bitmap.getWidth(),
                    Math.round(canvas.getWidth() / scale));
            int sourceHeight = Math.min(bitmap.getHeight(),
                    Math.round(canvas.getHeight() / scale));
            int left = (bitmap.getWidth() - sourceWidth) / 2;
            int top = (bitmap.getHeight() - sourceHeight) / 2;
            sourceRect.set(left, top, left + sourceWidth, top + sourceHeight);
            destinationRect.set(0, 0, canvas.getWidth(), canvas.getHeight());
            paint.setColor(Color.WHITE);
            paint.setAlpha(255);
            paint.setShader(null);
            canvas.drawBitmap(bitmap, sourceRect, destinationRect, paint);
        }

        private int blend(int night, int day, float amount) {
            int a = Math.max(0, Math.min(255, Math.round(amount * 255f)));
            return Color.argb(255,
                    Color.red(night) + (Color.red(day) - Color.red(night)) * a / 255,
                    Color.green(night) + (Color.green(day) - Color.green(night)) * a / 255,
                    Color.blue(night) + (Color.blue(day) - Color.blue(night)) * a / 255);
        }
    }
}
