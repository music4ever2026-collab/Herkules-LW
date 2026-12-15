package de.herkuleslw;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.os.Handler;
import android.os.Looper;
import android.service.wallpaper.WallpaperService;
import android.view.SurfaceHolder;

/** Battery-conscious live wallpaper that switches the complete artwork by local time. */
public class HerkulesWallpaperService extends WallpaperService {
    @Override public Engine onCreateEngine() { return new HerkulesEngine(); }

    private final class HerkulesEngine extends Engine {
        private static final long REDRAW_INTERVAL_MS = 60_000L;
        private final Handler handler = new Handler(Looper.getMainLooper());
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Rect sourceRect = new Rect();
        private final Rect destinationRect = new Rect();
        private Bitmap baseScene;
        private String currentSceneName;
        private boolean visible;

        private final Runnable redraw = new Runnable() {
            @Override public void run() {
                if (visible) {
                    drawFrame();
                    handler.postDelayed(this, REDRAW_INTERVAL_MS);
                }
            }
        };

        @Override public void onVisibilityChanged(boolean isVisible) {
            visible = isVisible;
            if (visible) startRedrawLoop();
            else handler.removeCallbacks(redraw);
        }

        private void startRedrawLoop() {
            if (!visible) return;
            handler.removeCallbacks(redraw);
            handler.post(redraw);
        }

        @Override public void onSurfaceChanged(SurfaceHolder holder, int format, int width, int height) {
            super.onSurfaceChanged(holder, format, width, height);
            drawFrame();
            if (visible) startRedrawLoop();
        }

        @Override public void onSurfaceDestroyed(SurfaceHolder holder) {
            visible = false;
            handler.removeCallbacks(redraw);
            super.onSurfaceDestroyed(holder);
        }

        private void drawFrame() {
            ensureSceneLoaded(System.currentTimeMillis());
            SurfaceHolder holder = getSurfaceHolder();
            Canvas canvas = null;
            try {
                canvas = holder.lockCanvas();
                if (canvas == null) return;
                if (baseScene != null && !baseScene.isRecycled()) {
                    drawCover(canvas, baseScene);
                } else {
                    canvas.drawColor(Color.rgb(8, 15, 42));
                }
            } finally {
                if (canvas != null) holder.unlockCanvasAndPost(canvas);
            }
        }

        private void ensureSceneLoaded(long nowMillis) {
            String sceneName = SolarClock.sceneName(nowMillis);
            if (baseScene != null && sceneName.equals(currentSceneName)) return;

            int resourceId = getResources().getIdentifier(
                    "herkules_" + sceneName, "drawable", getPackageName());
            if (resourceId == 0) {
                resourceId = getResources().getIdentifier("herkules_day", "drawable", getPackageName());
            }
            if (resourceId == 0) {
                resourceId = getResources().getIdentifier("herkules_wallpaper", "drawable", getPackageName());
            }
            if (resourceId == 0) return;

            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inPreferredConfig = Bitmap.Config.RGB_565;
            options.inScaled = false;
            Bitmap nextScene;
            try {
                nextScene = BitmapFactory.decodeResource(getResources(), resourceId, options);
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
            int sourceWidth = Math.min(bitmap.getWidth(), Math.round(canvas.getWidth() / scale));
            int sourceHeight = Math.min(bitmap.getHeight(), Math.round(canvas.getHeight() / scale));
            int centeredLeft = (bitmap.getWidth() - sourceWidth) / 2;
            // Apply one identical 3% leftward composition offset to every time-of-day scene.
            // Moving the source crop right makes the visible artwork shift left on screen.
            int horizontalOffset = Math.round(sourceWidth * 0.03f);
            int maxLeft = bitmap.getWidth() - sourceWidth;
            int left = Math.min(maxLeft, centeredLeft + horizontalOffset);
            int top = (bitmap.getHeight() - sourceHeight) / 2;
            sourceRect.set(left, top, left + sourceWidth, top + sourceHeight);
            destinationRect.set(0, 0, canvas.getWidth(), canvas.getHeight());
            paint.setColor(Color.WHITE);
            paint.setAlpha(255);
            paint.setShader(null);
            canvas.drawBitmap(bitmap, sourceRect, destinationRect, paint);
        }
    }
}
