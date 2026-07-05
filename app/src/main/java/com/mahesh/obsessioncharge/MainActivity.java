package com.mahesh.obsessioncharge;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {

    private TextView statusText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setBackgroundColor(Color.parseColor("#111111"));
        layout.setPadding(60, 100, 60, 60);

        TextView title = new TextView(this);
        title.setText("Obsession Charging Animation");
        title.setTextColor(Color.parseColor("#FFF2E1"));
        title.setTextSize(22);
        title.setGravity(Gravity.CENTER);

        statusText = new TextView(this);
        statusText.setTextColor(Color.parseColor("#EDEDED"));
        statusText.setTextSize(15);
        statusText.setGravity(Gravity.CENTER);
        statusText.setPadding(0, 30, 0, 50);

        Button permBtn = new Button(this);
        permBtn.setText("1. Allow \"Display over other apps\"");
        permBtn.setOnClickListener(v -> {
            Intent intent = new Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName()));
            startActivity(intent);
        });

        Button previewBtn = new Button(this);
        previewBtn.setText("2. Preview animation now");
        previewBtn.setOnClickListener(v -> {
            if (Settings.canDrawOverlays(this)) {
                ChargingOverlay.show(getApplicationContext());
            } else {
                statusText.setText("Grant the overlay permission first (step 1 above).");
            }
        });

        TextView note = new TextView(this);
        note.setText("\nOnce permission is granted, this plays automatically every "
                + "time you plug in the charger.\n\nOn Realme, also open Settings > "
                + "Battery > this app > and turn off battery optimization, so the "
                + "phone doesn't block it from running in the background.");
        note.setTextColor(Color.parseColor("#7A1E1E"));
        note.setTextSize(13);
        note.setGravity(Gravity.CENTER);
        note.setPadding(0, 60, 0, 0);

        layout.addView(title);
        layout.addView(statusText);
        layout.addView(permBtn);
        layout.addView(previewBtn);
        layout.addView(note);
        setContentView(layout);
    }

    @Override
    protected void onResume() {
        super.onResume();
        boolean granted = Settings.canDrawOverlays(this);
        statusText.setText(granted
                ? "Overlay permission: ON"
                : "Overlay permission: OFF (tap step 1 below)");
    }
}
