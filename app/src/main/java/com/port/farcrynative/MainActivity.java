package com.port.farcrynative;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.view.Choreographer;
import android.view.Gravity;
import android.view.Surface;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.view.View;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.TextView;

public class MainActivity extends Activity implements SurfaceHolder.Callback, Choreographer.FrameCallback {

    static {
        System.loadLibrary("farcry_native");
    }

    public native boolean isVulkanSupported();
    public native void initEngine(String gamePath, Surface surface);

    private TextView hudText;
    private long lastFrameTimeNanos = 0;
    private int frameCount = 0;
    private boolean isEngineRunning = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 1. تفعيل وضع الشاشة الكاملة العريضة (Wide Screen) وإخفاء أزرار النظام
        enableFullWidescreen();

        // 2. إنشاء حاوية تجمع بين شاشة المحرك وواجهة المعلومات (HUD)
        FrameLayout rootLayout = new FrameLayout(this);

        SurfaceView surfaceView = new SurfaceView(this);
        surfaceView.getHolder().addCallback(this);
        rootLayout.addView(surfaceView);

        // 3. إعداد نص اسم اللعبة وعداد الفريمات (FPS) في الزاوية العلوية
        hudText = new TextView(this);
        hudText.setText("FAR CRY 1 | FPS: --");
        hudText.setTextColor(Color.parseColor("#00FF66")); // أخضر تقني واضح
        hudText.setTextSize(14f);
        hudText.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        hudText.setShadowLayer(4f, 2f, 2f, Color.BLACK); // ظل أسود لوضوح القراءة
        hudText.setPadding(32, 24, 32, 24);

        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.TOP | Gravity.START
        );
        rootLayout.addView(hudText, params);

        setContentView(rootLayout);
    }

    private void enableFullWidescreen() {
        // تمديد العرض ليشمل منطقة الكاميرا الأمامية (Notch)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            getWindow().getAttributes().layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
        }

        // إخفاء شريط الحالة وأزرار التنقل السفلية بالكامل
        View decorView = getWindow().getDecorView();
        decorView.setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_FULLSCREEN
        );
    }

    @Override
    public void surfaceCreated(SurfaceHolder holder) {
        String gamePath = getExternalFilesDir(null) != null
                ? getExternalFilesDir(null).getAbsolutePath()
                : getFilesDir().getAbsolutePath();

        // تشغيل المحرك دون إظهار أي رسالة Toast
        initEngine(gamePath, holder.getSurface());

        // بدء حساب الفريمات
        isEngineRunning = true;
        lastFrameTimeNanos = System.nanoTime();
        Choreographer.getInstance().postFrameCallback(this);
    }

    @Override
    public void doFrame(long frameTimeNanos) {
        if (!isEngineRunning) return;

        frameCount++;
        long elapsedNanos = frameTimeNanos - lastFrameTimeNanos;

        // تحديث عداد الفريمات كل نصف ثانية
        if (elapsedNanos >= 500_000_000L) {
            int fps = (int) ((frameCount * 1_000_000_000L) / elapsedNanos);
            hudText.setText("FAR CRY 1 | FPS: " + fps);
            frameCount = 0;
            lastFrameTimeNanos = frameTimeNanos;
        }

        Choreographer.getInstance().postFrameCallback(this);
    }

    @Override
    public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {}

    @Override
    public void surfaceDestroyed(SurfaceHolder holder) {
        isEngineRunning = false;
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            enableFullWidescreen();
        }
    }
}
