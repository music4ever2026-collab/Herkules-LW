package de.herkuleslw;

import android.content.SharedPreferences;
import android.graphics.Canvas;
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
            handler.removeCallbacks(redraw);
            if (visible) handler.post(redraw);
        }

        @Override public void onSurfaceChanged(SurfaceHolder holder, int format, int width, int height) {
            super.onSurfaceChanged(holder, format, width, height);
            drawFrame();
        }

        @Override public void onSurfaceDestroyed(SurfaceHolder holder) {
            visible = false;
            handler.removeCallbacks(redraw);
            super.onSurfaceDestroyed(holder);
        }

        private long nextFrameDelay() {
            boolean enabled = prefs.getBoolean(MainActivity.KEY_WEATHER_ENABLED, true);
            SceneState scene = SceneState.create(System.currentTimeMillis(), enabled, weather);
            return enabled && scene.weatherEffect != SceneState.WeatherEffect.NONE
                    ? 1_000L : 60_000L;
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
            SurfaceHolder holder = getSurfaceHolder();
            Canvas canvas = null;
            try {
                canvas = holder.lockCanvas();
                if (canvas == null) return;
                long now = System.currentTimeMillis();
                boolean weatherEnabled = prefs.getBoolean(MainActivity.KEY_WEATHER_ENABLED, true);
                SceneState scene = SceneState.create(now, weatherEnabled, weather);
                int top = blend(Color.rgb(8, 15, 42), Color.rgb(80, 165, 235), scene.daylight);
                int bottom = blend(Color.rgb(12, 20, 42), Color.rgb(205, 220, 230), scene.daylight);
                paint.setShader(new android.graphics.LinearGradient(
                        0, 0, 0, canvas.getHeight(), top, bottom,
                        android.graphics.Shader.TileMode.CLAMP));
                canvas.drawRect(0, 0, canvas.getWidth(), canvas.getHeight(), paint);
                paint.setShader(null);

                // Temporary atmosphere layer only. The final photographic scene and
                // masked cascade animation will replace this placeholder background.
                sceneRenderer.drawWeather(canvas, scene, now);

                paint.setColor(Color.WHITE);
                paint.setTextSize(42f);
                canvas.drawText("Herkules – Kassel", 36f, canvas.getHeight() * 0.52f, paint);
                paint.setTextSize(22f);
                String state = weatherEnabled
                        ? (weather == null ? "Wetter wird geladen …"
                        : Math.round(weather.temperatureC) + " °C · WMO " + weather.weatherCode)
                        : "Tageszeitmodus";
                canvas.drawText(state, 36f, canvas.getHeight() * 0.52f + 38f, paint);
            } finally {
                if (canvas != null) holder.unlockCanvasAndPost(canvas);
            }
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
