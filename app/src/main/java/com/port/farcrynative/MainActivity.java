package com.port.farcrynative;

import android.app.Activity;
import android.os.Bundle;
import android.view.Surface;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.widget.Toast;

public class MainActivity extends Activity implements SurfaceHolder.Callback {

    // 1. تصحيح اسم المكتبة ليطابق CMakeLists.txt
    static {
        System.loadLibrary("farcry_native");
    }

    // 2. تعريف الدوال القادمة من ملف engine_core.cpp
    public native boolean isVulkanSupported();
    public native void initEngine(String gamePath, Surface surface);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // إنشاء شاشة عرض للمحرك وربطها بالكود
        SurfaceView surfaceView = new SurfaceView(this);
        surfaceView.getHolder().addCallback(this);
        setContentView(surfaceView);

        // فحص دعم Vulkan وعرض رسالة سريعة على الشاشة
        boolean vulkanReady = isVulkanSupported();
        Toast.makeText(this, "Vulkan Supported: " + vulkanReady, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void surfaceCreated(SurfaceHolder holder) {
        // بمجرد جاهزية الشاشة، نمررها مع مسار ملفات التطبيق إلى كود C++
        String gamePath = getExternalFilesDir(null) != null 
                ? getExternalFilesDir(null).getAbsolutePath() 
                : getFilesDir().getAbsolutePath();
                
        initEngine(gamePath, holder.getSurface());
    }

    @Override
    public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {
        // يُستدعى عند تغيير أبعاد الشاشة أو تدوير الهاتف
    }

    @Override
    public void surfaceDestroyed(SurfaceHolder holder) {
        // يُستدعى عند إغلاق الشاشة
    }
}

