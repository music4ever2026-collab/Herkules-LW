package de.herkuleslw;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.os.Handler;
import android.os.Looper;
import android.service.wallpaper.WallpaperService;
import android.view.SurfaceHolder;

import java.time.LocalTime;

public class HerkulesWallpaperService extends WallpaperService {
    @Override
    public Engine onCreateEngine() {
        return new HerkulesEngine();
    }

    private final class HerkulesEngine extends Engine {
        private final Handler handler = new Handler(Looper.getMainLooper());
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private boolean visible;
        private final Runnable redraw = new Runnable() {
            @Override public void run() {
                drawFrame();
                if (visible) handler.postDelayed(this, 60_000L);
            }
        };

        @Override
        public void onVisibilityChanged(boolean isVisible) {
            visible = isVisible;
            handler.removeCallbacks(redraw);
            if (visible) handler.post(redraw);
        }

        @Override
        public void onSurfaceChanged(SurfaceHolder holder, int format, int width, int height) {
            super.onSurfaceChanged(holder, format, width, height);
            drawFrame();
        }

        @Override
        public void onSurfaceDestroyed(SurfaceHolder holder) {
            visible = false;
            handler.removeCallbacks(redraw);
            super.onSurfaceDestroyed(holder);
        }

        private void drawFrame() {
            SurfaceHolder holder = getSurfaceHolder();
            Canvas canvas = null;
            try {
                canvas = holder.lockCanvas();
                if (canvas == null) return;
                int hour = LocalTime.now().getHour();
                float daylight = daylightLevel(hour);
                int top = blend(Color.rgb(8, 15, 42), Color.rgb(80, 165, 235), daylight);
                int bottom = blend(Color.rgb(12, 20, 42), Color.rgb(205, 220, 230), daylight);
                paint.setShader(new android.graphics.LinearGradient(
                        0, 0, 0, canvas.getHeight(), top, bottom,
                        android.graphics.Shader.TileMode.CLAMP));
                canvas.drawRect(new Rect(0, 0, canvas.getWidth(), canvas.getHeight()), paint);
                paint.setShader(null);
                paint.setColor(Color.WHITE);
                paint.setTextSize(42f);
                canvas.drawText("Herkules – Kassel", 36f, canvas.getHeight() * 0.52f, paint);
                paint.setTextSize(22f);
                canvas.drawText("Artwork integration in progress", 36f, canvas.getHeight() * 0.52f + 38f, paint);
            } finally {
                if (canvas != null) holder.unlockCanvasAndPost(canvas);
            }
        }

        private float daylightLevel(int hour) {
            if (hour < 5 || hour >= 22) return 0.08f;
            if (hour < 8) return 0.08f + (hour - 5) * 0.30f;
            if (hour < 18) return 0.98f;
            if (hour < 22) return 0.98f - (hour - 18) * 0.22f;
            return 0.08f;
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
