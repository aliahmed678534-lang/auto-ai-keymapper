package com.anees.keymapper;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.graphics.Path;
import android.view.KeyEvent;
import android.view.accessibility.AccessibilityEvent;

public class KeyMapperAccessibilityService extends AccessibilityService {
    public static KeyMapperAccessibilityService instance;
    @Override protected void onServiceConnected() { super.onServiceConnected(); instance = this; }
    @Override protected boolean onKeyEvent(KeyEvent event) {
        if (event.getAction() == KeyEvent.ACTION_DOWN) {
            int code = event.getKeyCode();
            if (!PencilOverlayService.joysticks.isEmpty()) {
                float[] j = PencilOverlayService.joysticks.get(0); float r = 90f;
                if (code == KeyEvent.KEYCODE_W) { swipe(j[0], j[1], j[0], j[1] - r, 180); return true; }
                if (code == KeyEvent.KEYCODE_S) { swipe(j[0], j[1], j[0], j[1] + r, 180); return true; }
                if (code == KeyEvent.KEYCODE_A) { swipe(j[0], j[1], j[0] - r, j[1], 180); return true; }
                if (code == KeyEvent.KEYCODE_D) { swipe(j[0], j[1], j[0] + r, j[1], 180); return true; }
            }
            float[] pos = PencilOverlayService.mappedKeys.get(code);
            if (pos != null) { tap(pos[0], pos[1]); return true; }
        }
        return super.onKeyEvent(event);
    }
    public void tap(float x, float y) {
        Path p = new Path(); p.moveTo(x, y);
        dispatchGesture(new GestureDescription.Builder().addStroke(new GestureDescription.StrokeDescription(p, 0, 50)).build(), null, null);
    }
    public void swipe(float x1, float y1, float x2, float y2, long dur) {
        Path p = new Path(); p.moveTo(x1, y1); p.lineTo(x2, y2);
        dispatchGesture(new GestureDescription.Builder().addStroke(new GestureDescription.StrokeDescription(p, 0, dur)).build(), null, null);
    }
    @Override public void onAccessibilityEvent(AccessibilityEvent event) {}
    @Override public void onInterrupt() {}
    @Override public void onDestroy() { instance = null; super.onDestroy(); }
}
