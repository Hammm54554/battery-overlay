package com.hammm54554.batteryfloat;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;

/**
 * The floating icon: a small battery pill with the level inside, and a little
 * character hanging from its bottom edge. Its pose follows the level and the
 * charging state; it swings gently while idle.
 */
public class BatteryFloatView extends View {

    private int level = -1;
    private boolean charging = false;
    private boolean paused = false;

    private final Paint bg = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint line = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint body = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint eye = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint bolt = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final Path path = new Path();

    private float d = 2f;
    private int shaderKey = -1;

    public BatteryFloatView(Context c) {
        this(c, null);
    }

    public BatteryFloatView(Context c, AttributeSet a) {
        super(c, a);
        d = getResources().getDisplayMetrics().density;

        bg.setColor(0xE60A0A1E);
        stroke.setStyle(Paint.Style.STROKE);
        stroke.setStrokeWidth(d * 1.2f);
        stroke.setColor(0x66FFFFFF);

        text.setColor(Color.WHITE);
        text.setTextAlign(Paint.Align.CENTER);
        text.setFakeBoldText(true);
        text.setTextSize(d * 9.5f);

        line.setStyle(Paint.Style.STROKE);
        line.setStrokeWidth(d * 2.0f);
        line.setStrokeCap(Paint.Cap.ROUND);
        line.setStrokeJoin(Paint.Join.ROUND);
        line.setColor(0xFF6FE9FF);

        body.setStyle(Paint.Style.FILL);
        body.setColor(0xFF10142C);
        eye.setColor(0xFF9BF4FF);
        bolt.setColor(0xFFFFFFFF);
        bolt.setStyle(Paint.Style.FILL);
    }

    public void setBattery(int lvl, boolean ch) {
        if (lvl == level && ch == charging) return;
        level = lvl;
        charging = ch;
        shaderKey = -1;
        invalidate();
    }

    public void setPaused(boolean p) {
        paused = p;
        if (!p) invalidate();
    }

    @Override
    protected void onMeasure(int wSpec, int hSpec) {
        setMeasuredDimension(Math.round(d * 58f), Math.round(d * 68f));
    }

    @Override
    protected void onDraw(Canvas c) {
        float pillL = d * 4f;
        float pillT = d * 2f;
        float pillR = getWidth() - d * 4f;
        float pillB = d * 24f;
        float radius = d * 7f;

        int pct = level < 0 ? 0 : Math.max(0, Math.min(100, level));
        boolean low = pct < 15;

        // pill
        rect.set(pillL, pillT, pillR, pillB);
        c.drawRoundRect(rect, radius, radius, bg);

        // fill
        float innerL = pillL + d * 2f;
        float innerR = pillR - d * 2f;
        float innerT = pillT + d * 2f;
        float innerB = pillB - d * 2f;
        int key = (pct / 5) * 10 + (charging ? 1 : 0) + (low ? 100 : 0);
        if (key != shaderKey) {
            int c1 = low ? 0xFFFF6B5A : 0xFF3CE2FF;
            int c2 = low ? 0xFFFFB347 : 0xFF8B5CF6;
            fill.setShader(new LinearGradient(innerL, innerB, innerR, innerT, c1, c2, Shader.TileMode.CLAMP));
            shaderKey = key;
        }
        if (pct > 0) {
            float fw = (innerR - innerL) * pct / 100f;
            float right = Math.min(innerR, innerL + Math.max(fw, d * 2f));
            rect.set(innerL, innerT, right, innerB);
            c.drawRoundRect(rect, d * 4f, d * 4f, fill);
        }

        // rim
        rect.set(pillL, pillT, pillR, pillB);
        c.drawRoundRect(rect, radius, radius, stroke);

        // percentage
        text.setTextSize(d * 9.5f);
        String label = level < 0 ? "--" : (pct + "%");
        float tw = text.measureText(label);
        float maxW = innerR - innerL - d * 2f;
        if (tw > maxW) text.setTextSize(d * 9.5f * (maxW / tw));
        c.drawText(label, (innerL + innerR) / 2f, (innerT + innerB) / 2f + d * 3.4f, text);

        // charging bolt, tucked at the left inside the pill
        if (charging) {
            float bx = innerL + d * 5.5f;
            float by = (innerT + innerB) / 2f;
            path.reset();
            path.moveTo(bx + d * 1.6f, by - d * 5f);
            path.lineTo(bx - d * 1.6f, by + d * 0.6f);
            path.lineTo(bx + d * 0.2f, by + d * 0.6f);
            path.lineTo(bx - d * 1.2f, by + d * 5f);
            path.lineTo(bx + d * 2.2f, by - d * 1.2f);
            path.lineTo(bx + d * 0.3f, by - d * 1.2f);
            path.close();
            c.drawPath(path, bolt);
        }

        drawCharacter(c, pillR, pillB, low);
    }

    private void drawCharacter(Canvas c, float pillR, float pillB, boolean low) {
        float gx = pillR - d * 9f;
        float gy = pillB - d * 1f;

        double t = System.currentTimeMillis() / 1000.0;
        float swing;
        if (paused) {
            swing = 0f;
        } else if (charging) {
            swing = (float) Math.sin(t * 3.4) * 4f;
        } else if (low) {
            swing = 8f + (float) Math.sin(t * 0.9) * 1.5f;
        } else {
            swing = (float) Math.sin(t * 1.6) * 7f;
        }

        c.save();
        c.rotate(swing, gx, gy);

        // arms gripping the pill edge
        path.reset();
        path.moveTo(gx - d * 2.4f, gy);
        path.quadTo(gx - d * 4.2f, gy + d * 3.4f, gx - d * 2.6f, gy + d * 6.2f);
        c.drawPath(path, line);

        path.reset();
        path.moveTo(gx + d * 2.4f, gy);
        path.quadTo(gx + d * 4.2f, gy + d * 3.4f, gx + d * 2.6f, gy + d * 6.2f);
        c.drawPath(path, line);

        // head
        float hy = gy + d * 9.6f;
        c.drawCircle(gx, hy, d * 4.1f, body);
        c.drawCircle(gx, hy, d * 4.1f, line);
        c.drawCircle(gx - d * 1.3f, hy - d * 0.2f, d * 0.85f, eye);
        c.drawCircle(gx + d * 1.3f, hy - d * 0.2f, d * 0.85f, eye);

        // torso
        rect.set(gx - d * 3f, gy + d * 13.6f, gx + d * 3f, gy + d * 21.4f);
        c.drawRoundRect(rect, d * 1.6f, d * 1.6f, body);
        c.drawRoundRect(rect, d * 1.6f, d * 1.6f, line);

        // legs, lagging behind the body
        c.save();
        c.rotate(-swing * 1.5f, gx, gy + d * 21.4f);
        path.reset();
        path.moveTo(gx - d * 1.5f, gy + d * 21.4f);
        path.lineTo(gx - d * 2.2f, gy + d * 29.5f);
        c.drawPath(path, line);
        path.reset();
        path.moveTo(gx + d * 1.5f, gy + d * 21.4f);
        path.lineTo(gx + d * 2.2f, gy + d * 29.5f);
        c.drawPath(path, line);
        c.drawCircle(gx - d * 2.3f, gy + d * 30.2f, d * 1.3f, body);
        c.drawCircle(gx + d * 2.3f, gy + d * 30.2f, d * 1.3f, body);
        c.restore();

        c.restore();

        if (!paused) postInvalidateDelayed(40);
    }
}
