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
            // Water shimmer and solar grading run independently of weather.
            // Rendering is paused whenever Android reports the wallpaper hidden.
            return 100L;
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
            ensureBaseSceneLoaded();
            SurfaceHolder holder = getSurfaceHolder();
            Canvas canvas = null;
            try {
                canvas = holder.lockCanvas();
                if (canvas == null) return;
                long now = System.currentTimeMillis();
                boolean weatherEnabled = prefs.getBoolean(MainActivity.KEY_WEATHER_ENABLED, true);
                SceneState scene = SceneState.create(now, weatherEnabled, weather);
                if (baseScene != null && !baseScene.isRecycled()) {
                    drawCover(canvas, baseScene);
                    // A restrained global grade keeps the photograph legible while
                    // allowing the solar cycle to move naturally from day to night.
                    int nightAlpha = Math.round((1f - scene.daylight) * 112f);
                    if (nightAlpha > 0) {
                        paint.setColor(Color.argb(nightAlpha, 8, 14, 38));
                        canvas.drawRect(0, 0, canvas.getWidth(), canvas.getHeight(), paint);
                    }
                    int duskAlpha = Math.round((1f - Math.abs(scene.daylight - 0.5f) * 2f) * 22f);
                    if (duskAlpha > 0) {
                        paint.setColor(Color.argb(duskAlpha, 255, 112, 48));
                        canvas.drawRect(0, 0, canvas.getWidth(), canvas.getHeight(), paint);
                    }
                } else {
                    int top = blend(Color.rgb(8, 15, 42), Color.rgb(80, 165, 235), scene.daylight);
                    int bottom = blend(Color.rgb(12, 20, 42), Color.rgb(205, 220, 230), scene.daylight);
                    paint.setShader(new android.graphics.LinearGradient(
                            0, 0, 0, canvas.getHeight(), top, bottom,
                            android.graphics.Shader.TileMode.CLAMP));
                    canvas.drawRect(0, 0, canvas.getWidth(), canvas.getHeight(), paint);
                    paint.setShader(null);
                }

                // Subtle water highlights move only inside the cascade mask.
                if (baseScene != null && !baseScene.isRecycled()) {
                    sceneRenderer.drawCascadeWater(canvas, sourceRect, destinationRect, now);
                }
                // Weather remains a separate transparent layer above the fixed scene.
                sceneRenderer.drawWeather(canvas, scene, now);
            } finally {
                if (canvas != null) holder.unlockCanvasAndPost(canvas);
            }
        }

        private void ensureBaseSceneLoaded() {
            if (baseScene != null) return;
            int resourceId = HerkulesWallpaperService.this.getResources().getIdentifier(
                    "herkules_wallpaper", "drawable", HerkulesWallpaperService.this.getPackageName());
            if (resourceId == 0) return;
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inPreferredConfig = Bitmap.Config.RGB_565;
            options.inScaled = false;
            try {
                baseScene = BitmapFactory.decodeResource(HerkulesWallpaperService.this.getResources(), resourceId, options);
            } catch (RuntimeException ignored) {
                baseScene = null;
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
