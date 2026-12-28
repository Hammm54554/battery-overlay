package com.hammm54554.batteryfloat;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

/** One tappable style option: a live mini preview of the icon plus its Arabic name. */
final class StyleChip extends LinearLayout {

    private final BatteryFloatView icon;
    private final TextView label;
    private final float d;

    StyleChip(Context c, int character, int theme, String name) {
        super(c);
        d = getResources().getDisplayMetrics().density;
        setOrientation(VERTICAL);
        setGravity(Gravity.CENTER);
        setPadding(Math.round(d * 5f), Math.round(d * 6f), Math.round(d * 5f), Math.round(d * 5f));
        setLayoutParams(new LinearLayout.LayoutParams(
                LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT));

        icon = new BatteryFloatView(c);
        icon.setScale(0.62f);
        icon.setStyle(character, theme);
        icon.setBattery(72, false);
        addView(icon);

        label = new TextView(c);
        label.setText(name);
        label.setTextSize(11f);
        label.setGravity(Gravity.CENTER);
        label.setPadding(0, Math.round(d * 2f), 0, 0);
        addView(label);

        paint(false);
    }

    void setSelectedStyle(boolean sel) {
        paint(sel);
    }

    private void paint(boolean sel) {
        GradientDrawable g = new GradientDrawable();
        g.setCornerRadius(d * 14f);
        g.setColor(sel ? 0xFF17243C : 0xFF11162B);
        g.setStroke(Math.round(d * (sel ? 1.7f : 1f)), sel ? 0xFF4EE3FF : 0x2EFFFFFF);
        setBackground(g);
        label.setTextColor(sel ? 0xFFEFF5FF : 0xFF93A7C4);
    }
}
