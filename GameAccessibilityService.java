package com.nexora.gameauto;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.graphics.Path;
import android.graphics.Point;
import android.view.Display;
import android.view.WindowManager;
import android.os.Build;
import android.util.Log;
import android.view.accessibility.AccessibilityEvent;

public class GameAccessibilityService extends AccessibilityService {

    private static final String TAG = "GameAuto";
    private static final String GAME_PACKAGE =
            "com.brawea.chickgoddessos";

    public static volatile GameAccessibilityService instance;
    private volatile boolean destroyed = false;

    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();
        instance = this;
        Log.d(TAG, "ACCESSIBILITY SERVICE CONNECTED");
    }

    public boolean tapAt(float x, float y) {
        if (destroyed) return false;
        try {
            WindowManager wm = (WindowManager) getSystemService(WINDOW_SERVICE);
            if (wm != null) {
                Display display = wm.getDefaultDisplay();
                Point size = new Point();
                display.getRealSize(size);

                int width = size.x;
                int height = size.y;
                int rotation = display.getRotation();

                Log.i(TAG, String.format(java.util.Locale.US,
                        "TAP DIAGNOSTIC | X=%.2f Y=%.2f | DISPLAY=%dx%d | ROTATION=%d | NORMALIZED_X=%.2f%% NORMALIZED_Y=%.2f%%",
                        x, y, width, height, rotation,
                        width > 0 ? x * 100f / width : 0f,
                        height > 0 ? y * 100f / height : 0f));
            }
        } catch (Exception e) {
            Log.e(TAG, "TAP DIAGNOSTIC failed", e);
        }


        
        Path path = new Path();
        path.moveTo(x, y);

        GestureDescription.StrokeDescription stroke =
                new GestureDescription.StrokeDescription(
                        path, 0, 100
                );

        GestureDescription gesture =
                new GestureDescription.Builder()
                        .addStroke(stroke)
                        .build();

        return dispatchGesture(
                gesture,
                new GestureResultCallback() {
                    @Override
                    public void onCompleted(GestureDescription gesture) {
                        Log.d(TAG, "TAP COMPLETED: X=" + x + " Y=" + y);
                    }

                    @Override
                    public void onCancelled(GestureDescription gesture) {
                        Log.e(TAG, "TAP CANCELLED");
                    }
                },
                null
        );
    }

    public boolean isGameForeground() {
        if (destroyed) return false;
        android.view.accessibility.AccessibilityNodeInfo root =
                getRootInActiveWindow();

        if (root == null) return false;

        CharSequence packageName = root.getPackageName();
        boolean isGame = packageName != null &&
                GAME_PACKAGE.contentEquals(packageName);

        root.recycle();
        return isGame;
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {

        if (event == null || event.getPackageName() == null) {
            return;
        }

        String packageName = event.getPackageName().toString();

        if (!GAME_PACKAGE.equals(packageName)) {
            return;
        }

        Log.d(TAG, "LUST GODDESS DETECTED");
        Log.d(TAG, "Event Type: " + event.getEventType());
        Log.d(TAG, "Class: " + event.getClassName());
        Log.d(TAG, "Text: " + event.getText());
    }

    @Override
    public void onInterrupt() {
        Log.d(TAG, "SERVICE INTERRUPTED");
    }

    @Override
    public void onDestroy() {
        destroyed = true;
        if (instance == this) {
            instance = null;
        }

        Log.d(TAG, "ACCESSIBILITY SERVICE DESTROYED");
        super.onDestroy();
    }
}
