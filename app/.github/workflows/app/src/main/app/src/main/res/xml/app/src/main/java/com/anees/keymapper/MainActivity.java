package com.anees.keymapper;

import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFFFFFFFF);
        root.setPadding(40, 40, 40, 40);

        Button btnOverlay = new Button(this);
        btnOverlay.setText("1. Overlay Permission");
        btnOverlay.setOnClickListener(v -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
                startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:" + getPackageName())));
            } else {
                Toast.makeText(this, "Overlay ON", Toast.LENGTH_SHORT).show();
            }
        });

        Button btnAccess = new Button(this);
        btnAccess.setText("2. Accessibility Permission");
        btnAccess.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));

        Button btnStart = new Button(this);
        btnStart.setText("Start (Pencil Bahar)");
        btnStart.setBackgroundColor(0xFF111827);
        btnStart.setTextColor(0xFFFFFFFF);
        btnStart.setOnClickListener(v -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
                Toast.makeText(this, "Pehle Overlay dein", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent svc = new Intent(this, PencilOverlayService.class);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(svc);
            else startService(svc);
            finish();
        });

        Button btnStop = new Button(this);
        btnStop.setText("Stop Pencil");
        btnStop.setBackgroundColor(0xFFDC2626);
        btnStop.setTextColor(0xFFFFFFFF);
        btnStop.setOnClickListener(v -> {
            Intent stop = new Intent(this, PencilOverlayService.class);
            stop.setAction(PencilOverlayService.ACTION_STOP);
            startService(stop);
        });

        root.addView(btnOverlay);
        root.addView(btnAccess);
        root.addView(btnStart);
        root.addView(btnStop);
        setContentView(root);
    }
}
