package com.hammm54554.batteryfloat;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ServiceInfo;
import android.graphics.PixelFormat;
import android.os.Build;
import android.os.IBinder;
import android.provider.Settings;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;

public class OverlayService extends Service {

    public static final String ACTION_START = "com.hammm54554.batteryfloat.START";
    public static final String ACTION_STOP = "com.hammm54554.batteryfloat.STOP";
    public static final String ACTION_REFRESH = "com.hammm54554.batteryfloat.REFRESH";

    private static final String CHANNEL_ID = "battery_float";
    private static final int NOTIF_ID = 7;

    private WindowManager wm;
    private BatteryFloatView view;
    private WindowManager.LayoutParams lp;
    private int level = -1;
    private boolean charging = false;
    private float density = 2f;
    private final android.os.Handler handler = new android.os.Handler(android.os.Looper.getMainLooper());
    private final Runnable nightTick = new Runnable() {
        @Override
        public void run() {
            if (view != null) view.setNight(isNight());
            handler.postDelayed(this, 5 * 60 * 1000L);
        }
    };

    private final BroadcastReceiver batteryRx = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            readBattery(intent);
        }
    };

    private final BroadcastReceiver screenRx = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String a = intent.getAction();
            if (view == null || a == null) return;
            if (Intent.ACTION_SCREEN_OFF.equals(a)) view.setPaused(true);
            else if (Intent.ACTION_SCREEN_ON.equals(a)) view.setPaused(false);
        }
    };

    @Override
    public void onCreate() {
        super.onCreate();
        density = getResources().getDisplayMetrics().density;
        createChannel();
        startForegroundSafely();
        readBattery(registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED)));
        addOverlay();
        handler.post(nightTick);

        IntentFilter bf = new IntentFilter(Intent.ACTION_BATTERY_CHANGED);
        if (Build.VERSION.SDK_INT >= 33) registerReceiver(batteryRx, bf, Context.RECEIVER_NOT_EXPORTED);
        else registerReceiver(batteryRx, bf);

        IntentFilter sf = new IntentFilter();
        sf.addAction(Intent.ACTION_SCREEN_ON);
        sf.addAction(Intent.ACTION_SCREEN_OFF);
        if (Build.VERSION.SDK_INT >= 33) registerReceiver(screenRx, sf, Context.RECEIVER_NOT_EXPORTED);
        else registerReceiver(screenRx, sf);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && ACTION_STOP.equals(intent.getAction())) {
            Prefs.setEnabled(this, false);
            stopSelf();
            return START_NOT_STICKY;
        }
        Prefs.setEnabled(this, true);
        if (intent != null && ACTION_REFRESH.equals(intent.getAction())) {
            applyStyle();
            return START_STICKY;
        }
        if (view == null) addOverlay();
        else applyStyle();
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        handler.removeCallbacks(nightTick);
        try {
            unregisterReceiver(batteryRx);
        } catch (Exception ignored) {
        }
        try {
            unregisterReceiver(screenRx);
        } catch (Exception ignored) {
        }
        if (view != null && wm != null) {
            try {
                wm.removeView(view);
            } catch (Exception ignored) {
            }
            view = null;
        }
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    // ---------- overlay ----------

    private void addOverlay() {
        if (view != null) return;
        if (!Settings.canDrawOverlays(this)) {
            Prefs.setEnabled(this, false);
            stopSelf();
            return;
        }
        wm = (WindowManager) getSystemService(WINDOW_SERVICE);
        if (wm == null) return;

        view = new BatteryFloatView(this);
        view.setStyle(Prefs.character(this), Prefs.theme(this));
        view.setScale(Prefs.scale(this));
        view.setNight(isNight());
        view.setBattery(level, charging);

        int type = Build.VERSION.SDK_INT >= 26
                ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                : WindowManager.LayoutParams.TYPE_PHONE;

        lp = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                type,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
                        | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                PixelFormat.TRANSLUCENT);
        lp.gravity = Gravity.TOP | Gravity.LEFT;

        DisplayMetrics dm = getResources().getDisplayMetrics();
        int viewW = Math.round(density * 58f * Prefs.scale(this));
        int viewH = Math.round(density * 68f * Prefs.scale(this));
        int savedX = Prefs.x(this);
        int savedY = Prefs.y(this);
        lp.x = savedX == Integer.MIN_VALUE ? dm.widthPixels - viewW - Math.round(density * 2f) : savedX;
        lp.y = savedY == Integer.MIN_VALUE ? statusBarHeight() + Math.round(density * 2f) : savedY;

        view.setOnTouchListener(new DragListener(viewW, viewH, dm));

        try {
            wm.addView(view, lp);
        } catch (Exception e) {
            view = null;
            Prefs.setEnabled(this, false);
            stopSelf();
        }
    }

    /** Apply the character, background and night mode picked in the app. */
    private void applyStyle() {
        if (view == null) return;
        view.setStyle(Prefs.character(this), Prefs.theme(this));
        view.setScale(Prefs.scale(this));
        view.setNight(isNight());
        if (wm != null && lp != null) {
            try {
                wm.updateViewLayout(view, lp);
            } catch (Exception ignored) {
            }
        }
    }

    /** Sleepy face between 22:00 and 06:00, when it is not charging. */
    private static boolean isNight() {
        java.util.Calendar c = java.util.Calendar.getInstance();
        int h = c.get(java.util.Calendar.HOUR_OF_DAY);
        return h >= 22 || h < 6;
    }

    private int statusBarHeight() {
        int id = getResources().getIdentifier("status_bar_height", "dimen", "android");
        if (id > 0) return getResources().getDimensionPixelSize(id);
        return Math.round(density * 24f);
    }

    private final class DragListener implements View.OnTouchListener {
        private final int viewW;
        private final int viewH;
        private final DisplayMetrics dm;
        private float downX, downY;
        private int startX, startY;
        private boolean moved;

        DragListener(int viewW, int viewH, DisplayMetrics dm) {
            this.viewW = viewW;
            this.viewH = viewH;
            this.dm = dm;
        }

        @Override
        public boolean onTouch(View v, MotionEvent e) {
            if (lp == null || wm == null || view == null) return false;
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    downX = e.getRawX();
                    downY = e.getRawY();
                    startX = lp.x;
                    startY = lp.y;
                    moved = false;
                    return true;
                case MotionEvent.ACTION_MOVE: {
                    int dx = Math.round(e.getRawX() - downX);
                    int dy = Math.round(e.getRawY() - downY);
                    if (!moved && Math.abs(dx) < density * 4f && Math.abs(dy) < density * 4f) return true;
                    moved = true;
                    lp.x = clamp(startX + dx, 0, Math.max(0, dm.widthPixels - viewW));
                    lp.y = clamp(startY + dy, 0, Math.max(0, dm.heightPixels - viewH));
                    try {
                        wm.updateViewLayout(view, lp);
                    } catch (Exception ignored) {
                    }
                    return true;
                }
                case MotionEvent.ACTION_UP:
                    if (moved) Prefs.setPos(OverlayService.this, lp.x, lp.y);
                    else if (view != null) view.react();
                    return true;
                default:
                    return false;
            }
        }
    }

    private static int clamp(int v, int lo, int hi) {
        return v < lo ? lo : (v > hi ? hi : v);
    }

    // ---------- battery ----------

    private void readBattery(Intent intent) {
        if (intent == null) return;
        int lvl = intent.getIntExtra("level", -1);
        int scale = intent.getIntExtra("scale", 100);
        int pct = (lvl >= 0 && scale > 0) ? Math.round(lvl * 100f / scale) : -1;
        int status = intent.getIntExtra("status", -1);
        boolean ch = status == 2 || status == 5; // CHARGING or FULL
        if (pct == level && ch == charging) return;
        level = pct;
        charging = ch;
        if (view != null) view.setBattery(level, charging);
        updateNotification();
    }

    // ---------- notification ----------

    private void createChannel() {
        if (Build.VERSION.SDK_INT < 26) return;
        NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        if (nm == null) return;
        NotificationChannel ch = new NotificationChannel(CHANNEL_ID, getString(R.string.notif_channel), NotificationManager.IMPORTANCE_LOW);
        ch.setShowBadge(false);
        ch.setSound(null, null);
        ch.enableVibration(false);
        ch.setDescription(getString(R.string.notif_channel_desc));
        nm.createNotificationChannel(ch);
    }

    private Notification buildNotification() {
        Notification.Builder b;
        if (Build.VERSION.SDK_INT >= 26) b = new Notification.Builder(this, CHANNEL_ID);
        else {
            b = new Notification.Builder(this);
            b.setPriority(Notification.PRIORITY_LOW);
        }
        String text = level < 0
                ? getString(R.string.notif_text_unknown)
                : (level + "% · " + getString(charging ? R.string.notif_charging : R.string.notif_discharging));
        Intent open = new Intent(this, MainActivity.class);
        open.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pi = PendingIntent.getActivity(this, 0, open,
                Build.VERSION.SDK_INT >= 23 ? PendingIntent.FLAG_IMMUTABLE : 0);

        Intent stop = new Intent(this, OverlayService.class);
        stop.setAction(ACTION_STOP);
        PendingIntent ps = PendingIntent.getService(this, 1, stop,
                Build.VERSION.SDK_INT >= 23 ? PendingIntent.FLAG_IMMUTABLE : 0);

        b.setSmallIcon(R.drawable.ic_stat)
                .setContentTitle(getString(R.string.app_name))
                .setContentText(text)
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setShowWhen(false)
                .setContentIntent(pi)
                .addAction(0, getString(R.string.action_stop), ps);
        return b.build();
    }

    private void startForegroundSafely() {
        try {
            Notification n = buildNotification();
            if (Build.VERSION.SDK_INT >= 34) {
                startForeground(NOTIF_ID, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);
            } else {
                startForeground(NOTIF_ID, n);
            }
        } catch (Exception e) {
            // If the system refuses the foreground start, there is nothing to show.
            stopSelf();
        }
    }

    private void updateNotification() {
        try {
            NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
            if (nm != null) nm.notify(NOTIF_ID, buildNotification());
        } catch (Exception ignored) {
        }
    }
}
