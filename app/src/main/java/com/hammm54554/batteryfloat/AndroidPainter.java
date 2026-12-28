package com.hammm54554.batteryfloat;

import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;

import com.hammm54554.batteryfloat.art.Painter;

/** Android canvas backend for the shared artwork. Coordinates are dp. */
final class AndroidPainter implements Painter {

    private Canvas c;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final Path path = new Path();

    AndroidPainter() {
    }

    void attach(Canvas canvas) {
        this.c = canvas;
    }

    @Override
    public void save() {
        c.save();
    }

    @Override
    public void restore() {
        c.restore();
    }

    @Override
    public void translate(float x, float y) {
        c.translate(x, y);
    }

    @Override
    public void rotate(float deg) {
        c.rotate(deg);
    }

    @Override
    public void scale(float sx, float sy) {
        c.scale(sx, sy);
    }

    @Override
    public void circle(float cx, float cy, float r, int fill, int stroke, float sw) {
        if ((fill >>> 24) != 0) {
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(fill);
            paint.setShader(null);
            c.drawCircle(cx, cy, r, paint);
        }
        if (stroke != 0 && sw > 0) {
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(sw);
            paint.setColor(stroke);
            paint.setShader(null);
            c.drawCircle(cx, cy, r, paint);
        }
    }

    @Override
    public void rrect(float l, float t, float r, float b, float rad, int fill, int stroke, float sw) {
        rect.set(l, t, r, b);
        if ((fill >>> 24) != 0) {
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(fill);
            paint.setShader(null);
            c.drawRoundRect(rect, rad, rad, paint);
        }
        if (stroke != 0 && sw > 0) {
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(sw);
            paint.setColor(stroke);
            paint.setShader(null);
            c.drawRoundRect(rect, rad, rad, paint);
        }
    }

    @Override
    public void poly(float[] pts, boolean close, int fill, int stroke, float sw) {
        path.reset();
        path.moveTo(pts[0], pts[1]);
        for (int i = 2; i + 1 < pts.length; i += 2) {
            path.lineTo(pts[i], pts[i + 1]);
        }
        if (close) path.close();
        if ((fill >>> 24) != 0) {
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(fill);
            paint.setShader(null);
            c.drawPath(path, paint);
        }
        if (stroke != 0 && sw > 0) {
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(sw);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
            paint.setColor(stroke);
            paint.setShader(null);
            c.drawPath(path, paint);
        }
    }

    @Override
    public void line(float x1, float y1, float x2, float y2, float w, int color) {
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(w);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setColor(color);
        paint.setShader(null);
        c.drawLine(x1, y1, x2, y2, paint);
    }

    @Override
    public void text(String s, float x, float y, float size, int color, boolean bold) {
        paint.setStyle(Paint.Style.FILL);
        paint.setShader(null);
        paint.setColor(color);
        paint.setTextSize(size);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setFakeBoldText(bold);
        c.drawText(s, x, y, paint);
    }

    @Override
    public void grad(float l, float t, float r, float b, float rad, int c1, int c2, boolean vertical) {
        rect.set(l, t, r, b);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0xFFFFFFFF);
        paint.setShader(vertical
                ? new LinearGradient(l, b, r, t, c1, c2, Shader.TileMode.CLAMP)
                : new LinearGradient(l, b, r, t, c1, c2, Shader.TileMode.CLAMP));
        c.drawRoundRect(rect, rad, rad, paint);
        paint.setShader(null);
    }

    @Override
    public void arc(float cx, float cy, float r, float startDeg, float sweepDeg, float w, int color) {
        rect.set(cx - r, cy - r, cx + r, cy + r);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(w);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setColor(color);
        paint.setShader(null);
        c.drawArc(rect, startDeg, sweepDeg, false, paint);
    }
}
