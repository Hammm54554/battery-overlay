package com.hammm54554.batteryfloat.art;

/** Tiny drawing surface shared by the Android view and the desktop preview renderer. */
public interface Painter {
    void save();

    void restore();

    void translate(float x, float y);

    void rotate(float deg);

    void scale(float sx, float sy);

    void circle(float cx, float cy, float r, int fill, int stroke, float sw);

    void rrect(float l, float t, float r, float b, float rad, int fill, int stroke, float sw);

    /** Straight-line path through x,y pairs. */
    void poly(float[] pts, boolean close, int fill, int stroke, float sw);

    void line(float x1, float y1, float x2, float y2, float w, int color);

    void text(String s, float x, float y, float size, int color, boolean bold);

    void grad(float l, float t, float r, float b, float rad, int c1, int c2, boolean vertical);

    void arc(float cx, float cy, float r, float startDeg, float sweepDeg, float w, int color);
}
