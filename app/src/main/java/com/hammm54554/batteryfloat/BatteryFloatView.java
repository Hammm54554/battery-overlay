package com.hammm54554.batteryfloat;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;

import com.hammm54554.batteryfloat.art.FloatArt;

/**
 * The floating icon. All the artwork lives in {@link FloatArt} so the same code
 * draws the app and the preview renders.
 */
public class BatteryFloatView extends View {

    private int level = -1;
    private boolean charging = false;
    private boolean paused = false;
    private boolean night = false;
    private int character = 0;
    private int theme = 0;
    private float scale = 1f;
    private long tapAt = 0L;
    private long fullAt = 0L;
    private boolean wasFull = false;

    private final AndroidPainter painter;
    private float d = 2f;

    public BatteryFloatView(Context c) {
        this(c, null);
    }

    public BatteryFloatView(Context c, AttributeSet a) {
        super(c, a);
        d = getResources().getDisplayMetrics().density;
        painter = new AndroidPainter();
    }

    public void setBattery(int lvl, boolean ch) {
        boolean full = lvl >= 100 && ch;
        if (full && !wasFull) fullAt = System.currentTimeMillis();
        wasFull = full;
        if (lvl == level && ch == charging) return;
        level = lvl;
        charging = ch;
        invalidate();
    }

    public void setStyle(int character, int theme) {
        boolean sizeChanged = Mascot3D.isMascot(character) != Mascot3D.isMascot(this.character);
        this.character = character;
        this.theme = theme;
        if (sizeChanged) requestLayout();
        invalidate();
    }

    public void setNight(boolean night) {
        this.night = night;
        invalidate();
    }

    public void setScale(float s) {
        if (s <= 0) return;
        scale = s;
        requestLayout();
        invalidate();
    }

    public void setPaused(boolean p) {
        paused = p;
        if (!p) invalidate();
    }

    public void react() {
        tapAt = System.currentTimeMillis();
        invalidate();
    }

    @Override
    protected void onMeasure(int wSpec, int hSpec) {
        if (Mascot3D.isMascot(character)) {
            setMeasuredDimension(Math.round(d * Mascot3D.W * scale), Math.round(d * Mascot3D.H * scale));
        } else {
            setMeasuredDimension(Math.round(d * FloatArt.W * scale), Math.round(d * FloatArt.H * scale));
        }
    }

    @Override
    protected void onDraw(android.graphics.Canvas c) {
        if (Mascot3D.isMascot(character)) {
            c.save();
            c.scale(d * scale, d * scale);
            Mascot3D.draw(c, getContext(), character, level, charging, night, System.currentTimeMillis());
            c.restore();
            if (!paused) postInvalidateDelayed(66);
            return;
        }
        c.save();
        c.scale(d * scale, d * scale);
        painter.attach(c);
        FloatArt.draw(painter, level, charging, character, theme,
                System.currentTimeMillis(), night, tapAt, fullAt);
        painter.attach(null);
        c.restore();
        if (!paused) postInvalidateDelayed(66);
    }
}
