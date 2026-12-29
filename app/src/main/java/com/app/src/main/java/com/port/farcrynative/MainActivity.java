package com.port.farcrynative;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    static {
        System.loadLibrary("farcry_native");
    }

    private static final int PICK_FOLDER_CODE = 101;
    private TextView statusText;

    public native void initEngine(String gamePath, Object surface);
    public native boolean isVulkanSupported();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);

        Button pickBtn = new Button(this);
        pickBtn.setText("اختر مجلد لعبة Far Cry 1");

        statusText = new TextView(this);
        statusText.setText("الحالة: في انتظار اختيار مجلد اللعبة... (ARMv7)");

        SurfaceView gameSurface = new SurfaceView(this);

        layout.addView(pickBtn);
        layout.addView(statusText);
        layout.addView(gameSurface);
        setContentView(layout);

        pickBtn.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);
            startActivityForResult(intent, PICK_FOLDER_CODE);
        });

        gameSurface.getHolder().addCallback(new SurfaceHolder.Callback() {
            @Override
            public void surfaceCreated(SurfaceHolder holder) {
                String backend = isVulkanSupported() ? "Vulkan" : "OpenGL ES 3.0";
                statusText.setText("المحرك جاهز | الرسوميات: " + backend + " | المعمارية: ARMv7");
                initEngine("", holder.getSurface());
            }
            @Override public void surfaceChanged(SurfaceHolder h, int f, int w, int ht) {}
            @Override public void surfaceDestroyed(SurfaceHolder h) {}
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode == PICK_FOLDER_CODE && resultCode == RESULT_OK && data != null) {
            Uri treeUri = data.getData();
            if (treeUri != null) {
                statusText.setText("تم تحديد المسار: " + treeUri.getPath());
            }
        }
    }
}
