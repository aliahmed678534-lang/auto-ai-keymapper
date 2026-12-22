package com.anees.keymapper;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.core.app.NotificationCompat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PencilOverlayService extends Service {
    public static final String ACTION_STOP = "com.anees.keymapper.STOP";
    public static final List<float[]> joysticks = new ArrayList<>();
    public static final Map<Integer, float[]> mappedKeys = new HashMap<>();
    public static boolean autoAiEnabled = false;

    private WindowManager wm;
    private TextView pencilView;
    private WindowManager.LayoutParams pencilParams;
    private LinearLayout panelView;
    private WindowManager.LayoutParams panelParams;
    private final List<View> widgets = new ArrayList<>();
    private final Handler handler = new Handler();
    private boolean panelOpen = false;

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && ACTION_STOP.equals(intent.getAction())) {
            autoAiEnabled = false;
            stopForeground(true);
            stopSelf();
            return START_NOT_STICKY;
        }
        startForeground(202, buildNotification());
        if (pencilView == null) setupOverlay();
        return START_STICKY;
    }

    private Notification buildNotification() {
        String chId = "pencil_ch";
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel ch = new NotificationChannel(chId, "Pencil Mapper", NotificationManager.IMPORTANCE_LOW);
            getSystemService(NotificationManager.class).createNotificationChannel(ch);
        }
        return new NotificationCompat.Builder(this, chId)
                .setContentTitle("Keymapper Pencil Active")
                .setContentText("App band hone par bhi chal raha hai.")
                .setSmallIcon(android.R.drawable.ic_menu_edit)
                .setOngoing(true)
                .build();
    }

    private int overlayType() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                : WindowManager.LayoutParams.TYPE_PHONE;
    }

    private void setupOverlay() {
        wm = (WindowManager) getSystemService(WINDOW_SERVICE);
        pencilView = new TextView(this);
        pencilView.setText("✏️");
        pencilView.setTextSize(22);
        pencilView.setGravity(Gravity.CENTER);
        pencilView.setTextColor(Color.WHITE);
        pencilView.setBackgroundColor(Color.parseColor("#111827"));

        pencilParams = new WindowManager.LayoutParams(130, 130, overlayType(),
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.TRANSLUCENT);
        pencilParams.gravity = Gravity.TOP | Gravity.START;
        pencilParams.x = 120;
        pencilParams.y = 80;

        panelView = new LinearLayout(this);
        panelView.setOrientation(LinearLayout.VERTICAL);
        panelView.setBackgroundColor(Color.parseColor("#111827"));
        panelView.setPadding(16, 16, 16, 16);
        panelView.setVisibility(View.GONE);

        Button btnStick = new Button(this);
        btnStick.setText("+ Stick");
        btnStick.setOnClickListener(v -> addStick(300 + joysticks.size() * 90, 600));

        Button btnKey = new Button(this);
        btnKey.setText("+ Key");
        btnKey.setOnClickListener(v -> addKey(KeyEvent.KEYCODE_SPACE, 900, 700));

        Button btnAutoMap = new Button(this);
        btnAutoMap.setText("Auto Key Map Set");
        btnAutoMap.setOnClickListener(v -> applySmartAutoMap());

        Button btnAi = new Button(this);
        btnAi.setText("Auto AI: OFF");
        btnAi.setOnClickListener(v -> {
            autoAiEnabled = !autoAiEnabled;
            btnAi.setText(autoAiEnabled ? "Auto AI: ON" : "Auto AI: OFF");
            if (autoAiEnabled) startAiGestures();
        });

        Button btnDone = new Button(this);
        btnDone.setText("✓ Done");
        btnDone.setBackgroundColor(Color.parseColor("#7C3AED"));
        btnDone.setTextColor(Color.WHITE);
        btnDone.setOnClickListener(v -> togglePanel(false));

        panelView.addView(btnStick);
        panelView.addView(btnKey);
        panelView.addView(btnAutoMap);
        panelView.addView(btnAi);
        panelView.addView(btnDone);

        panelParams = new WindowManager.LayoutParams(WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT, overlayType(),
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.TRANSLUCENT);
        panelParams.gravity = Gravity.TOP | Gravity.START;
        panelParams.x = pencilParams.x;
        panelParams.y = pencilParams.y + 145;

        attachDragAndTap();
        wm.addView(pencilView, pencilParams);
        wm.addView(panelView, panelParams);
    }

    private void attachDragAndTap() {
        pencilView.setOnTouchListener(new View.OnTouchListener() {
            int sx, sy; float dx0, dy0; boolean moved;
            @Override public boolean onTouch(View v, MotionEvent e) {
                if (e.getAction() == MotionEvent.ACTION_DOWN) {
                    sx = pencilParams.x; sy = pencilParams.y; dx0 = e.getRawX(); dy0 = e.getRawY(); moved = false; return true;
                }
                if (e.getAction() == MotionEvent.ACTION_MOVE) {
                    int dx = (int) (e.getRawX() - dx0), dy = (int) (e.getRawY() - dy0);
                    if (Math.hypot(dx, dy) > 10) moved = true;
                    pencilParams.x = Math.max(0, sx + dx); pencilParams.y = Math.max(0, sy + dy);
                    wm.updateViewLayout(pencilView, pencilParams);
                    panelParams.x = pencilParams.x; panelParams.y = pencilParams.y + 145;
                    wm.updateViewLayout(panelView, panelParams);
                    return true;
                }
                if (e.getAction() == MotionEvent.ACTION_UP) { if (!moved) togglePanel(!panelOpen); return true; }
                return false;
            }
        });
    }

    private void togglePanel(boolean open) {
        panelOpen = open;
        panelView.setVisibility(open ? View.VISIBLE : View.GONE);
        pencilView.setText(open ? "✖" : "✏️");
        int vis = open ? View.VISIBLE : View.GONE;
        for (View w : widgets) w.setVisibility(vis);
    }

    private void addStick(int x, int y) {
        TextView stick = new TextView(this);
        stick.setText("STICK"); stick.setTextColor(Color.WHITE); stick.setGravity(Gravity.CENTER);
        stick.setBackgroundColor(0xAA7C3AED);
        WindowManager.LayoutParams p = new WindowManager.LayoutParams(180, 180, overlayType(),
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.TRANSLUCENT);
        p.gravity = Gravity.TOP | Gravity.START; p.x = x; p.y = y;
        float[] coords = new float[]{x + 90f, y + 90f};
        joysticks.add(coords);
        makeDraggable(stick, p, coords, 90f);
        widgets.add(stick); wm.addView(stick, p);
    }

    private void addKey(int code, int x, int y) {
        TextView k = new TextView(this);
        k.setText(KeyEvent.keyCodeToString(code).replace("KEYCODE_", ""));
        k.setTextColor(Color.WHITE); k.setGravity(Gravity.CENTER); k.setBackgroundColor(0xCC2563EB);
        WindowManager.LayoutParams p = new WindowManager.LayoutParams(110, 110, overlayType(),
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.TRANSLUCENT);
        p.gravity = Gravity.TOP | Gravity.START; p.x = x; p.y = y;
        float[] coords = new float[]{x + 55f, y + 55f};
        mappedKeys.put(code, coords);
        makeDraggable(k, p, coords, 55f);
        widgets.add(k); wm.addView(k, p);
    }

    private void applySmartAutoMap() {
        clearWidgets();
        addStick(220, 720); addStick(1200, 720);
        addKey(KeyEvent.KEYCODE_SPACE, 1520, 820);
        addKey(KeyEvent.KEYCODE_R, 1400, 680);
        addKey(KeyEvent.KEYCODE_E, 1520, 640);
        Toast.makeText(this, "Auto Key Map Set applied", Toast.LENGTH_SHORT).show();
    }

    private void clearWidgets() {
        for (View w : widgets) wm.removeView(w);
        widgets.clear(); joysticks.clear(); mappedKeys.clear();
    }

    private void makeDraggable(View v, WindowManager.LayoutParams p, float[] coords, float half) {
        v.setOnTouchListener(new View.OnTouchListener() {
            int sx, sy; float dx0, dy0;
            @Override public boolean onTouch(View view, MotionEvent e) {
                if (!panelOpen) return false;
                if (e.getAction() == MotionEvent.ACTION_DOWN) { sx = p.x; sy = p.y; dx0 = e.getRawX(); dy0 = e.getRawY(); return true; }
                if (e.getAction() == MotionEvent.ACTION_MOVE) {
                    p.x = Math.max(0, sx + (int) (e.getRawX() - dx0));
                    p.y = Math.max(0, sy + (int) (e.getRawY() - dy0));
                    wm.updateViewLayout(v, p); coords[0] = p.x + half; coords[1] = p.y + half; return true;
                }
                return false;
            }
        });
    }

    private void startAiGestures() {
        handler.postDelayed(new Runnable() {
            @Override public void run() {
                if (!autoAiEnabled) return;
                KeyMapperAccessibilityService svc = KeyMapperAccessibilityService.instance;
                if (svc != null && !joysticks.isEmpty()) {
                    float[] j = joysticks.get(0);
                    svc.swipe(j[0], j[1], j[0] + 75f, j[1] - 40f, 220);
                }
                handler.postDelayed(this, 650);
            }
        }, 650);
    }

    @Override
    public void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        clearWidgets();
        if (pencilView != null) wm.removeView(pencilView);
        if (panelView != null) wm.removeView(panelView);
        super.onDestroy();
    }

    @Override public IBinder onBind(Intent intent) { return null; }
}
