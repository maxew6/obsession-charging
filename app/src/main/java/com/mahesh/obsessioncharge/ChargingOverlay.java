package com.mahesh.obsessioncharge;

import android.content.Context;
import android.graphics.PixelFormat;
import android.os.BatteryManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.WindowManager;

public class ChargingOverlay {

    private static ChargingAnimationView currentView;
    private static WindowManager currentWindowManager;
    private static final Handler handler = new Handler(Looper.getMainLooper());
    private static Runnable dismissRunnable;

    public static void show(Context context) {
        // Avoid stacking multiple overlays if triggered twice quickly
        hide();

        WindowManager wm = (WindowManager) context.getSystemService(Context.WINDOW_SERVICE);

        int overlayType = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                : WindowManager.LayoutParams.TYPE_PHONE;

        WindowManager.LayoutParams params = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT,
                overlayType,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT);
        params.gravity = Gravity.CENTER;

        int batteryPct = getBatteryPercentage(context);

        ChargingAnimationView view = new ChargingAnimationView(context, batteryPct);
        view.setOnClickListener(v -> hide());

        try {
            wm.addView(view, params);
            currentView = view;
            currentWindowManager = wm;
            view.startAnimating();

            dismissRunnable = ChargingOverlay::hide;
            handler.postDelayed(dismissRunnable, 6000);
        } catch (Exception ignored) {
            // A small number of OEM configurations restrict overlay windows;
            // fail silently rather than crash the receiver.
        }
    }

    public static void hide() {
        if (dismissRunnable != null) {
            handler.removeCallbacks(dismissRunnable);
            dismissRunnable = null;
        }
        if (currentView != null && currentWindowManager != null) {
            try {
                currentView.stopAnimating();
                currentWindowManager.removeView(currentView);
            } catch (Exception ignored) {
            }
            currentView = null;
            currentWindowManager = null;
        }
    }

    private static int getBatteryPercentage(Context context) {
        BatteryManager bm = (BatteryManager) context.getSystemService(Context.BATTERY_SERVICE);
        if (bm != null) {
            return bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY);
        }
        return -1;
    }
}
