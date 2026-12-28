package com.hammm54554.batteryfloat;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.PowerManager;
import android.provider.Settings;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {

    private static final int REQ_NOTIF = 11;

    private Button overlayBtn;
    private Button optBtn;
    private Button notifBtn;
    private Button toggleBtn;
    private TextView statusLine;
    private BatteryFloatView preview;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        overlayBtn = findViewById(R.id.overlayBtn);
        optBtn = findViewById(R.id.optBtn);
        notifBtn = findViewById(R.id.notifBtn);
        toggleBtn = findViewById(R.id.toggleBtn);
        statusLine = findViewById(R.id.statusLine);
        preview = findViewById(R.id.preview);
        preview.setBattery(72, false);

        overlayBtn.setOnClickListener(v -> {
            if (Build.VERSION.SDK_INT < 23) return;
            try {
                startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:" + getPackageName())));
            } catch (Exception e) {
                try {
                    startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION));
                } catch (Exception ignored) {
                }
            }
        });

        optBtn.setOnClickListener(v -> {
            PowerManager pm = (PowerManager) getSystemService(POWER_SERVICE);
            boolean ignoring = pm != null && pm.isIgnoringBatteryOptimizations(getPackageName());
            try {
                if (!ignoring && Build.VERSION.SDK_INT >= 23) {
                    startActivity(new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                            Uri.parse("package:" + getPackageName())));
                } else {
                    startActivity(new Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS));
                }
            } catch (Exception e) {
                try {
                    startActivity(new Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS));
                } catch (Exception ignored) {
                }
            }
        });

        notifBtn.setOnClickListener(v -> {
            if (Build.VERSION.SDK_INT >= 33) {
                requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, REQ_NOTIF);
            }
        });

        toggleBtn.setOnClickListener(v -> {
            if (Prefs.enabled(this)) {
                stopService(new Intent(this, OverlayService.class));
                Prefs.setEnabled(this, false);
            } else {
                if (!canOverlay()) {
                    Toast.makeText(this, R.string.need_overlay_first, Toast.LENGTH_LONG).show();
                    overlayBtn.performClick();
                    return;
                }
                Prefs.setEnabled(this, true);
                Intent i = new Intent(this, OverlayService.class);
                i.setAction(OverlayService.ACTION_START);
                if (Build.VERSION.SDK_INT >= 26) startForegroundService(i);
                else startService(i);
            }
            refresh();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    private boolean canOverlay() {
        return Build.VERSION.SDK_INT < 23 || Settings.canDrawOverlays(this);
    }

    private boolean ignoringOptimisation() {
        PowerManager pm = (PowerManager) getSystemService(POWER_SERVICE);
        return pm != null && pm.isIgnoringBatteryOptimizations(getPackageName());
    }

    private boolean notificationsAllowed() {
        if (Build.VERSION.SDK_INT < 33) return true;
        return checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED;
    }

    private void refresh() {
        boolean overlay = canOverlay();
        boolean opt = ignoringOptimisation();
        boolean notif = notificationsAllowed();
        boolean running = Prefs.enabled(this);

        overlayBtn.setText(getString(R.string.perm_overlay) + (overlay ? "  ✓" : "  —"));
        optBtn.setText(getString(R.string.perm_battery) + (opt ? "  ✓" : "  —"));
        notifBtn.setText(getString(R.string.perm_notif) + (notif ? "  ✓" : "  —"));
        notifBtn.setVisibility(Build.VERSION.SDK_INT >= 33 ? android.view.View.VISIBLE : android.view.View.GONE);

        toggleBtn.setText(running ? R.string.btn_stop : R.string.btn_start);
        statusLine.setText(running ? R.string.state_on : R.string.state_off);
    }
}
