package com.hammm54554.batteryfloat;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;

import java.util.HashMap;

/**
 * The 3D mascot set: rendered frame sequences drawn as bitmaps, peeking over the
 * battery pill. Kept apart from the vector art.FloatArt path so the light option
 * stays exactly as it was.
 */
public final class Mascot3D {

    /** Character ids at or above this are mascots; below it they are vector figures. */
    public static final int BASE = 100;
    public static final int COUNT = 2;

    public static final String[] NAMES = {"\u0627\u0644\u0623\u0631\u0646\u0628 3D", "\u0627\u0644\u0642\u0637\u0629 3D"};

    public static final float PILL_W = 72f, PILL_H = 24f;
    public static final float SPRITE_H = 44f, SPRITE_W = 32f, OVERLAP = 3f;
    public static final float W = PILL_W;
    public static final float H = SPRITE_H + PILL_H - OVERLAP;

    private static final int FRAMES = 12;
    private static final long FRAME_MS = 83L;

    private static final int[][] IDS = {
        {
            R.drawable.m3_rabbit_00,
            R.drawable.m3_rabbit_01,
            R.drawable.m3_rabbit_02,
            R.drawable.m3_rabbit_03,
            R.drawable.m3_rabbit_04,
            R.drawable.m3_rabbit_05,
            R.drawable.m3_rabbit_06,
            R.drawable.m3_rabbit_07,
            R.drawable.m3_rabbit_08,
            R.drawable.m3_rabbit_09,
            R.drawable.m3_rabbit_10,
            R.drawable.m3_rabbit_11
        },
        {
            R.drawable.m3_cat_00,
            R.drawable.m3_cat_01,
            R.drawable.m3_cat_02,
            R.drawable.m3_cat_03,
            R.drawable.m3_cat_04,
            R.drawable.m3_cat_05,
            R.drawable.m3_cat_06,
            R.drawable.m3_cat_07,
            R.drawable.m3_cat_08,
            R.drawable.m3_cat_09,
            R.drawable.m3_cat_10,
            R.drawable.m3_cat_11
        }
    };

    private static final HashMap<Integer, Bitmap> CACHE = new HashMap<>();

    private Mascot3D() {
    }

    public static boolean isMascot(int character) {
        return character >= BASE && character - BASE < COUNT;
    }

    private static Bitmap frame(Context c, int mascot, int idx) {
        if (mascot < 0 || mascot >= COUNT) mascot = 0;
        int i = idx % FRAMES;
        int key = (mascot << 8) | i;
        Bitmap b = CACHE.get(key);
        if (b == null) {
            try {
                b = BitmapFactory.decodeResource(c.getResources(), IDS[mascot][i]);
            } catch (Throwable ignored) {
                b = null;
            }
            if (b != null) CACHE.put(key, b);
        }
        return b;
    }

    /** Draws the whole widget in dp units: mascot on top, battery pill under it. */
    public static void draw(Canvas c, Context ctx, int character, int level, boolean charging,
                            boolean night, long nowMs) {
        int mascot = character - BASE;
        int pct = level < 0 ? 0 : Math.max(0, Math.min(100, level));
        long step = charging ? FRAME_MS - 20L : (night ? FRAME_MS + 90L : FRAME_MS);
        int idx = (int) ((nowMs / step) % FRAMES);

        Bitmap bm = frame(ctx, mascot, idx);
        if (bm != null) {
            float sx = (PILL_W - SPRITE_W) / 2f;
            RectF dst = new RectF(sx, 0f, sx + SPRITE_W, SPRITE_H);
            c.drawBitmap(bm, null, dst, new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG));
        }

        float top = SPRITE_H - OVERLAP;
        RectF pill = new RectF(0f, top, PILL_W, top + PILL_H);
        float r = PILL_H * 0.30f;

        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(0xEB0B0B1F);
        c.drawRoundRect(pill, r, r, p);

        float pad = PILL_H * 0.14f;
        float fw = Math.max(PILL_H * 0.25f, (PILL_W - 2 * pad) * pct / 100f);
        RectF fill = new RectF(pad, top + pad, pad + fw, top + PILL_H - pad);
        p.setShader(new LinearGradient(fill.left, 0f, fill.right, 0f,
                charging ? 0xFF6BFFB0 : 0xFF46E0FF, charging ? 0xFF20C97A : 0xFF3C8CFF, Shader.TileMode.CLAMP));
        float fr2 = PILL_H * 0.24f;
        c.drawRoundRect(fill, fr2, fr2, p);
        p.setShader(null);

        Paint bd = new Paint(Paint.ANTI_ALIAS_FLAG);
        bd.setStyle(Paint.Style.STROKE);
        bd.setStrokeWidth(1.4f);
        bd.setColor(0x96FFFFFF);
        c.drawRoundRect(pill, r, r, bd);

        Paint tp = new Paint(Paint.ANTI_ALIAS_FLAG);
        tp.setColor(0xFFFFFFFF);
        tp.setTextSize(PILL_H * 0.52f);
        tp.setFakeBoldText(true);
        tp.setTextAlign(Paint.Align.CENTER);
        String txt = level < 0 ? "--" : (pct + "%");
        c.drawText(txt, PILL_W / 2f, top + PILL_H * 0.5f + PILL_H * 0.185f, tp);
    }
}
