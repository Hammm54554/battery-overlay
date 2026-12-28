package com.hammm54554.batteryfloat.art;

/** Everything the floating icon draws, in dp units, shared by the app and the preview renderer. */
public final class FloatArt {

    public static final int NEON = 0;
    public static final int GOLD = 1;
    public static final int CANDY = 2;
    public static final int STEEL = 3;
    public static final int SPACE = 4;
    public static final int PAPER = 5;
    public static final int INK = 6;
    public static final int THEME_COUNT = 7;

    public static final String[] THEME_NAMES = {
            "نيون", "ذهب", "حبّة", "حديد", "فضاء", "ورق", "حبر"
    };

    public static final float W = 58f;
    public static final float H = 68f;

    private static final float L = 4f, T = 2f, R = 54f, B = 24f;

    private FloatArt() {
    }

    public static Palette palette(int theme, int level, boolean charging) {
        Palette p = new Palette();
        switch (theme) {
            case GOLD:
                p.frame = 0xE62A1D0C; p.edge = 0xB3E8C88A;
                p.fillA = 0xFFD9B06A; p.fillB = 0xFF8A5F1E;
                p.text = 0xFFFFF6E4; p.ink = 0xFF3A2A12; p.ink2 = 0xFFE8C88A;
                p.accent = 0xFFFFD98A; p.glow = 0x33E8C88A; p.dark = true;
                break;
            case CANDY:
                p.frame = 0xF2FFF6FB; p.edge = 0xFFFFFFFF;
                p.fillA = 0xFFFFC3E0; p.fillB = 0xFFA5E7FF;
                p.text = 0xFF3B2B3A; p.ink = 0xFF5A3B52; p.ink2 = 0xFFC2537F;
                p.accent = 0xFFFF7BA9; p.glow = 0x33FF9EC4; p.dark = false;
                break;
            case STEEL:
                p.frame = 0xF21A1E24; p.edge = 0x808A94A0;
                p.fillA = 0xFFFFB347; p.fillB = 0xFFFF6B35;
                p.text = 0xFFFFFFFF; p.ink = 0xFF2A3038; p.ink2 = 0xFFB8C2CC;
                p.accent = 0xFFFFB347; p.glow = 0x33FF9F45; p.dark = true;
                break;
            case SPACE:
                p.frame = 0xE60B0A24; p.edge = 0x66A78BFA;
                p.fillA = 0xFF8B5CF6; p.fillB = 0xFF22D3EE;
                p.text = 0xFFFFFFFF; p.ink = 0xFF201A45; p.ink2 = 0xFFC4B5FD;
                p.accent = 0xFFC4B5FD; p.glow = 0x33A78BFA; p.dark = true;
                break;
            case PAPER:
                p.frame = 0xFFFFFFFF; p.edge = 0xFF1A1A1A;
                p.fillA = 0xFF9BE7C4; p.fillB = 0xFFFFE08A;
                p.text = 0xFF1A1A1A; p.ink = 0xFFFFEFC9; p.ink2 = 0xFF1A1A1A;
                p.accent = 0xFFE4572E; p.glow = 0x221A1A1A; p.dark = false;
                break;
            case INK:
                p.frame = 0xF2F4F1EA; p.edge = 0xFF111111;
                p.fillA = 0xFF3B3B3B; p.fillB = 0xFF111111;
                p.text = 0xFF111111; p.ink = 0xFFF4F1EA; p.ink2 = 0xFF111111;
                p.accent = 0xFFC0392B; p.glow = 0x22111111; p.dark = false;
                break;
            default:
                p.frame = 0xE60A0A1E; p.edge = 0x66FFFFFF;
                p.fillA = 0xFF3CE2FF; p.fillB = 0xFF8B5CF6;
                p.text = 0xFFFFFFFF; p.ink = 0xFF1D2452; p.ink2 = 0xFF6FE9FF;
                p.accent = 0xFF9BF4FF; p.glow = 0x334EE3FF; p.dark = true;
                break;
        }
        if (theme == INK && pct2(level) >= 50) {
            p.text = 0xFFF4F1EA;
        }
        if (level >= 0 && level < 15) {
            p.fillA = 0xFFFF6B5A;
            p.fillB = 0xFFFFB347;
            p.accent = 0xFFFF8A7A;
        } else if (charging) {
            p.fillA = brighten(p.fillA, 0.18f);
            p.fillB = brighten(p.fillB, 0.10f);
        }
        return p;
    }

    private static int pct2(int level) {
        return level < 0 ? 0 : Math.min(100, level);
    }

    private static int brighten(int c, float f) {
        int a = (c >>> 24) & 0xFF, r = (c >> 16) & 0xFF, g = (c >> 8) & 0xFF, b = c & 0xFF;
        r = Math.min(255, (int) (r + (255 - r) * f));
        g = Math.min(255, (int) (g + (255 - g) * f));
        b = Math.min(255, (int) (b + (255 - b) * f));
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    public static void draw(Painter p, int level, boolean charging, int charId, int theme,
                            long nowMs, boolean night, long tapAtMs, long fullAtMs) {
        double t = nowMs / 1000.0;
        int pct = level < 0 ? 0 : Math.max(0, Math.min(100, level));
        boolean low = level >= 0 && pct < 15;
        Palette pal = palette(theme, pct, charging);

        long tapAge = tapAtMs <= 0 ? Long.MAX_VALUE : nowMs - tapAtMs;
        long fullAge = fullAtMs <= 0 ? Long.MAX_VALUE : nowMs - fullAtMs;
        boolean celebrating = fullAge >= 0 && fullAge < 3200;

        // frame, with a little shake when the battery is nearly dead
        float shake = low ? (float) Math.sin(t * 11.0) * 0.45f : 0f;
        p.save();
        p.translate(shake, 0);
        drawFrame(p, theme, pal, t, pct, charging, celebrating);
        drawLevel(p, theme, pal, pct);
        drawNumber(p, pal, level, pct, charging);
        p.restore();

        // character
        Character.Pose pose = new Character.Pose();
        if (night && !charging) {
            pose.sleep = true;
            pose.lean = (float) Math.sin(t * 0.5) * 1.2f;
            pose.kick = (float) Math.sin(t * 0.5) * 2f;
        } else if (charging) {
            pose.lean = (float) Math.sin(t * 3.4) * 4f;
            pose.lift = 0.6f + (float) Math.sin(t * 3.4) * 0.25f;
            pose.kick = (float) Math.sin(t * 6.8) * 9f;
        } else if (low) {
            pose.lean = 8f + (float) Math.sin(t * 0.9) * 1.5f;
            pose.kick = (float) Math.sin(t * 0.9) * 2f;
            pose.warn = 1f;
        } else if (celebrating) {
            pose.lean = (float) Math.sin(t * 7.0) * 7f;
            pose.lift = 0.5f + (float) Math.sin(t * 7.0) * 0.4f;
            pose.kick = (float) Math.sin(t * 7.0) * 12f;
            pose.celebrate = 1f;
        } else {
            pose.lean = (float) Math.sin(t * 1.6) * 6.5f;
            pose.kick = -pose.lean * 1.3f;
        }
        if (tapAge >= 0 && tapAge < 700) {
            float k = 1f - tapAge / 700f;
            pose.lift = Math.max(pose.lift, 0.8f * k);
            pose.lean += (float) Math.sin(tapAge / 70.0) * 10f * k;
        }

        float gx = R - 9f;
        float gy = B - 1f;
        Character.draw(p, charId, gx, gy, pose, pal);

        if (night && !charging) {
            p.text("z", gx + 7f, gy + 4f, 5f, withAlpha(pal.accent, 0.75f), true);
            p.text("z", gx + 10f, gy - 1f, 3.6f, withAlpha(pal.accent, 0.5f), true);
        }
        if (low) {
            p.circle(gx + 8.5f, gy + 6f, 3.4f, 0xFFFF4D4D, 0xFFFFFFFF, 0.7f);
            p.text("!", gx + 8.5f, gy + 7.6f, 4.6f, 0xFFFFFFFF, true);
        }
        if (celebrating) {
            float k = 1f - fullAge / 3200f;
            for (int i = 0; i < 6; i++) {
                double a = i * Math.PI / 3 + t * 2.0;
                float rx = (float) (Math.cos(a) * (10 + 6 * k));
                float ry = (float) (Math.sin(a) * (9 + 5 * k));
                p.circle(29f + rx, 3.5f + ry * 0.45f, 1.2f * k + 0.4f, withAlpha(0xFFFFE08A, 0.9f * k), 0, 0);
            }
        }
    }

    // ---------- frame ----------

    private static void drawFrame(Painter p, int theme, Palette pal, double t, int pct, boolean charging, boolean celebrating) {
        switch (theme) {
            case GOLD: {
                p.rrect(L - 0.6f, T - 0.6f, R + 0.6f, B + 0.6f, 7.6f, 0xFF6B4A16, 0xB3E8C88A, 1.6f);
                p.rrect(L, T, R, B, 7f, pal.frame, 0x66E8C88A, 0.8f);
                p.rrect(L - 1.4f, T + 5f, L + 0.4f, B - 5f, 1f, 0xFFE8C88A, 0, 0);
                p.rrect(R - 0.4f, T + 5f, R + 1.4f, B - 5f, 1f, 0xFFE8C88A, 0, 0);
                p.poly(new float[]{29f, T - 3.6f, 26.4f, T - 0.8f, 31.6f, T - 0.8f}, true, 0xFFE8C88A, 0, 0);
                break;
            }
            case CANDY: {
                p.rrect(L - 1.2f, T - 1.2f, R + 1.2f, B + 1.2f, 9f, 0xFFFFFFFF, 0xFFFFC3E0, 1f);
                p.rrect(L, T, R, B, 8f, pal.frame, 0xFFFF9EC4, 1f);
                p.circle(R - 3f, T + 2f, 0.9f, 0xFFFF7BA9, 0, 0);
                p.circle(L + 4f, B - 2.4f, 0.7f, 0xFFA5E7FF, 0, 0);
                break;
            }
            case STEEL: {
                p.poly(new float[]{
                        L + 2.4f, T, R - 2.4f, T, R, T + 2.6f, R, B - 2.6f, R - 2.4f, B, L + 2.4f, B,
                        L, B - 2.6f, L, T + 2.6f
                }, true, pal.frame, pal.edge, 1.1f);
                p.circle(L + 2.6f, T + 2.8f, 0.9f, 0xFF8A94A0, 0, 0);
                p.circle(R - 2.6f, T + 2.8f, 0.9f, 0xFF8A94A0, 0, 0);
                p.circle(L + 2.6f, B - 2.8f, 0.9f, 0xFF8A94A0, 0, 0);
                p.circle(R - 2.6f, B - 2.8f, 0.9f, 0xFF8A94A0, 0, 0);
                break;
            }
            case SPACE: {
                // planet ring around the battery
                p.save();
                p.translate(29f, 13f);
                p.rotate(-13f);
                p.scale(1.12f, 0.50f);
                p.arc(0f, 0f, 27.5f, 0f, 360f, 1.6f, 0x77C4B5FD);
                p.restore();
                p.rrect(L, T, R, B, 8f, pal.frame, pal.edge, 1f);
                p.circle(12f, 7f, 0.7f, 0xFFFFFFFF, 0, 0);
                p.circle(45f, 19f, 0.6f, 0xFFFFFFFF, 0, 0);
                p.circle(20f, 20f, 0.5f, 0xFFFFFFFF, 0, 0);
                break;
            }
            case PAPER: {
                p.save();
                p.translate(29f, 13f);
                p.rotate(-2.2f);
                p.translate(-29f, -13f);
                p.rrect(L + 0.8f, T + 1.4f, R + 0.8f, B + 1.4f, 5f, 0x33000000, 0, 0);
                p.rrect(L, T, R, B, 5f, pal.frame, pal.edge, 1.6f);
                p.restore();
                break;
            }
            case INK: {
                p.poly(new float[]{
                        L + 1.6f, T + 1.2f, R - 2f, T - 0.6f, R + 0.4f, B - 1.4f, L - 0.4f, B + 0.6f
                }, true, pal.frame, pal.edge, 1.6f);
                p.circle(R - 4f, B - 4f, 2.6f, 0x00FFFFFF, 0xFFC0392B, 0.9f);
                p.line(R - 5.2f, B - 5.2f, R - 2.8f, B - 2.8f, 0.6f, 0xFFC0392B);
                break;
            }
            default: {
                p.rrect(L, T, R, B, 7f, pal.frame, pal.edge, 1.1f);
                if (charging || celebrating) {
                    p.rrect(L, T, R, B, 7f, 0x00FFFFFF, withAlpha(pal.accent, 0.55f), 1.4f);
                }
                break;
            }
        }
    }

    private static void drawLevel(Painter p, int theme, Palette pal, int pct) {
        float innerL = 7f, innerT = 5f, innerR = 51f, innerB = 21f;
        if (pct <= 0) return;
        float w = (innerR - innerL) * pct / 100f;
        float right = Math.min(innerR, innerL + Math.max(w, 2.2f));
        p.grad(innerL, innerT, right, innerB, 4.4f, pal.fillA, pal.fillB, false);
        if (theme == CANDY || theme == PAPER) {
            p.rrect(innerL, innerT, right, innerT + 2.4f, 2f, 0x33FFFFFF, 0, 0);
        }
    }

    private static void drawNumber(Painter p, Palette pal, int level, int pct, boolean charging) {
        String label = level < 0 ? "--" : (pct + "%");
        float x = charging ? 32f : 29f;
        p.text(label, x, 16.4f, 9.6f, pal.text, true);
        if (charging) {
            p.poly(new float[]{
                    11.5f, 6.4f, 8.6f, 12.4f, 10.8f, 12.4f, 9.4f, 19.4f, 14.2f, 11.6f, 11.8f, 11.6f
            }, true, pal.accent, 0, 0);
        }
    }

    private static int withAlpha(int c, float a) {
        int alpha = (int) (((c >>> 24) & 0xFF) * a);
        return (alpha << 24) | (c & 0x00FFFFFF);
    }
}
