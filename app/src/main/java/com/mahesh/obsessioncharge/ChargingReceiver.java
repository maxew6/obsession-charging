package com.mahesh.obsessioncharge;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.provider.Settings;

public class ChargingReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();
        if (action == null) return;

        Context appContext = context.getApplicationContext();

        if (Intent.ACTION_POWER_CONNECTED.equals(action)) {
            if (Settings.canDrawOverlays(appContext)) {
                ChargingOverlay.show(appContext);
            }
        } else if (Intent.ACTION_POWER_DISCONNECTED.equals(action)) {
            ChargingOverlay.hide();
        }
    }
}
