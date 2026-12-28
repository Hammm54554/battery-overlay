package com.hammm54554.batteryfloat.art;

/** The seven little figures that hang off the battery. All drawn in dp units,
 *  origin at the grip point (the top of the character, where it holds on). */
public final class Character {

    public static final int CARTOON = 0;
    public static final int PHARAOH = 1;
    public static final int CAT = 2;
    public static final int BIRD = 3;
    public static final int ROBOT = 4;
    public static final int SCARAB = 5;
    public static final int POTATO = 6;
    public static final int COUNT = 7;

    public static final String[] NAMES = {
            "كرتون", "فرعون", "قطة", "عصفور", "روبوت", "جعران", "بطاطس"
    };

    public static final class Pose {
        public float lean;       // degrees around the grip
        public float lift;       // 0..1, pulls itself up while charging
        public float droop;      // 0..1, hangs lower and sadder
        public float kick;       // degrees for the legs
        public float blink;      // 0..1, 1 = eyes shut
        public boolean sleep;
        public float warn;       // 0..1, critical level
        public float celebrate;  // 0..1, just hit 100
    }

    private Character() {
    }

    public static void draw(Painter p, int id, float gx, float gy, Pose pose, Palette pal) {
        float lean = pose.lean + pose.droop * 9f;
        p.save();
        p.translate(gx, gy);
        p.rotate(lean);
        float lift = -pose.lift * 2.2f;
        p.translate(0, lift);
        switch (id) {
            case PHARAOH:
                pharaoh(p, pose, pal);
                break;
            case CAT:
                cat(p, pose, pal);
                break;
            case BIRD:
                bird(p, pose, pal);
                break;
            case ROBOT:
                robot(p, pose, pal);
                break;
            case SCARAB:
                scarab(p, pose, pal);
                break;
            case POTATO:
                potato(p, pose, pal);
                break;
            default:
                cartoon(p, pose, pal);
                break;
        }
        p.restore();
    }

    // ---------- shared bits ----------

    private static void limb(Painter p, float x1, float y1, float x2, float y2, float w, int color) {
        p.line(x1, y1, x2, y2, w, color);
    }

    private static void eyes(Painter p, float y, float dx, float r, Palette pal, Pose pose) {
        if (pose.sleep || pose.blink > 0.5f) {
            p.line(-dx - r, y, -dx + r, y, 0.7f, pal.accent);
            p.line(dx - r, y, dx + r, y, 0.7f, pal.accent);
        } else {
            p.circle(-dx, y, r, pal.accent, 0, 0);
            p.circle(dx, y, r, pal.accent, 0, 0);
        }
    }

    private static void legs(Painter p, Pose pose, Palette pal, float hipY, float footY, float spread) {
        p.save();
        p.translate(0, hipY);
        p.rotate(-pose.kick);
        p.translate(0, -hipY);
        limb(p, -1.5f, hipY, -spread, footY, 2f, pal.ink2);
        limb(p, 1.5f, hipY, spread, footY, 2f, pal.ink2);
        p.circle(-spread, footY + 0.7f, 1.3f, pal.ink, 0, 0);
        p.circle(spread, footY + 0.7f, 1.3f, pal.ink, 0, 0);
        p.restore();
    }

    private static void arms(Painter p, Palette pal, float bow) {
        p.poly(new float[]{-2.3f, 0f, -3.4f, 3.2f, -2.9f, 6.6f}, false, 0, pal.ink2, 1.9f);
        p.poly(new float[]{2.3f, 0f, 3.4f, 3.2f, 2.9f, 6.6f}, false, 0, pal.ink2, 1.9f);
        p.circle(-2.3f, 0f, 1f, pal.ink, pal.ink2, 0.6f);
        p.circle(2.3f, 0f, 1f, pal.ink, pal.ink2, 0.6f);
    }

    // ---------- the figures ----------

    private static void cartoon(Painter p, Pose pose, Palette pal) {
        arms(p, pal, 0);
        legs(p, pose, pal, 21.4f, 29.5f, 2.3f);
        p.rrect(-3f, 13.4f, 3f, 21.6f, 1.7f, pal.ink, pal.ink2, 1.1f);
        p.circle(0, 9.4f, 4.2f, pal.ink, pal.ink2, 1.1f);
        p.poly(new float[]{-4.1f, 9f, -3.4f, 5.2f, 0f, 4.2f, 3.4f, 5.2f, 4.1f, 9f}, false, 0, pal.ink2, 2.4f);
        eyes(p, 9.4f, 1.4f, 0.8f, pal, pose);
        if (pose.warn > 0.4f) {
            p.line(-1.2f, 12.2f, 1.2f, 12.2f, 0.7f, pal.accent);
        } else {
            p.line(-1.1f, 11.9f, 1.1f, 11.9f, 0.7f, pal.accent);
        }
    }

    private static void pharaoh(Painter p, Pose pose, Palette pal) {
        arms(p, pal, 0);
        legs(p, pose, pal, 21.6f, 29.5f, 2.2f);
        // wrapped body
        p.rrect(-3.2f, 13.2f, 3.2f, 22f, 1.4f, pal.ink, pal.ink2, 1.1f);
        p.line(-3f, 16.4f, 3f, 15.6f, 0.8f, pal.accent);
        p.line(-3f, 19.2f, 3f, 18.4f, 0.8f, pal.accent);
        // collar
        p.poly(new float[]{-3.6f, 13f, 0f, 15.2f, 3.6f, 13f}, false, 0, pal.accent, 1.2f);
        // nemes headdress sits behind the face
        p.poly(new float[]{-5.2f, 12.8f, -4.9f, 6.2f, -2.8f, 4.2f, 2.8f, 4.2f, 4.9f, 6.2f, 5.2f, 12.8f}, true,
                pal.ink2, pal.accent, 0.9f);
        // head
        p.circle(0, 9.2f, 3.9f, pal.ink, pal.ink2, 1.1f);
        // nemes side stripes
        p.line(-4.6f, 8.4f, -3.4f, 8.4f, 0.8f, pal.accent);
        p.line(3.4f, 8.4f, 4.6f, 8.4f, 0.8f, pal.accent);
        p.line(-4.7f, 10.6f, -3.5f, 10.6f, 0.8f, pal.accent);
        p.line(3.5f, 10.6f, 4.7f, 10.6f, 0.8f, pal.accent);
        // uraeus on the brow
        p.circle(0f, 5.1f, 0.9f, pal.accent, 0, 0);
        // face
        eyes(p, 9.4f, 1.3f, 0.75f, pal, pose);
        // false beard
        p.poly(new float[]{-1.1f, 12.6f, 1.1f, 12.6f, 0f, 14.8f}, true, pal.accent, 0, 0);
    }

    private static void cat(Painter p, Pose pose, Palette pal) {
        // tail
        p.poly(new float[]{3f, 19f, 6.2f, 17.4f, 6.6f, 13.6f}, false, 0, pal.ink2, 1.6f);
        arms(p, pal, 0);
        legs(p, pose, pal, 20.6f, 28.4f, 2.2f);
        // body
        p.rrect(-3.2f, 12.8f, 3.2f, 21.2f, 3f, pal.ink, pal.ink2, 1.1f);
        // head + ears
        p.poly(new float[]{-3.6f, 6.6f, -3.9f, 2.6f, -1.2f, 4.6f}, true, pal.ink, pal.ink2, 1f);
        p.poly(new float[]{3.6f, 6.6f, 3.9f, 2.6f, 1.2f, 4.6f}, true, pal.ink, pal.ink2, 1f);
        p.circle(0, 8.2f, 4f, pal.ink, pal.ink2, 1.1f);
        eyes(p, 8.2f, 1.4f, 0.85f, pal, pose);
        // muzzle + whiskers
        p.circle(0, 10.1f, 0.7f, pal.accent, 0, 0);
        p.line(-1.6f, 10.6f, -3.8f, 10.1f, 0.5f, pal.accent);
        p.line(1.6f, 10.6f, 3.8f, 10.1f, 0.5f, pal.accent);
    }

    private static void bird(Painter p, Pose pose, Palette pal) {
        float flap = pose.kick * 0.6f;
        // tail
        p.poly(new float[]{3f, 16f, 6.4f, 13.8f, 6f, 18f}, true, pal.ink2, 0, 0);
        // feet gripping the battery edge
        limb(p, -2.7f, 0.5f, 2.7f, 0.5f, 1.3f, pal.ink2);
        limb(p, -1.5f, 0.5f, -1.6f, 3.4f, 2.1f, pal.ink2);
        limb(p, 1.5f, 0.5f, 1.6f, 3.4f, 2.1f, pal.ink2);
        // body
        p.circle(0, 12.4f, 5.2f, pal.ink, pal.ink2, 1.1f);
        // wing
        p.save();
        p.translate(2.4f, 12f);
        p.rotate(-flap);
        p.poly(new float[]{0f, -2.6f, 3.6f, 0f, 0f, 3.4f}, true, pal.ink2, 0, 0);
        p.restore();
        // head
        p.circle(-0.6f, 6.4f, 3.4f, pal.ink, pal.ink2, 1.1f);
        // beak
        p.poly(new float[]{-3.4f, 5.8f, -6.6f, 7.2f, -3.2f, 8.4f}, true, pal.accent, 0, 0);
        p.circle(-1.6f, 5.6f, 0.75f, pal.accent, 0, 0);
    }

    private static void robot(Painter p, Pose pose, Palette pal) {
        // antenna
        limb(p, 0f, 4.4f, 0f, 1.6f, 1f, pal.ink2);
        p.circle(0f, 1.2f, 1f, pal.accent, 0, 0);
        // arms with clamps
        p.poly(new float[]{-2.6f, 0f, -5f, 2.4f, -4.4f, 6.4f}, false, 0, pal.ink2, 1.8f);
        p.poly(new float[]{2.6f, 0f, 5f, 2.4f, 4.4f, 6.4f}, false, 0, pal.ink2, 1.8f);
        p.circle(-2.6f, 0f, 1f, pal.accent, 0, 0);
        p.circle(2.6f, 0f, 1f, pal.accent, 0, 0);
        legs(p, pose, pal, 21.4f, 29f, 2.2f);
        // torso
        p.rrect(-3.4f, 12.8f, 3.4f, 21.6f, 1.2f, pal.ink, pal.ink2, 1.1f);
        p.circle(0f, 17f, 1.4f, pal.accent, 0, 0);
        // head
        p.rrect(-3.8f, 4.4f, 3.8f, 12.2f, 1.6f, pal.ink, pal.ink2, 1.1f);
        p.circle(-1.6f, 8.2f, 0.9f, pal.accent, 0, 0);
        p.circle(1.6f, 8.2f, 0.9f, pal.accent, 0, 0);
        p.line(-2.2f, 10.6f, 2.2f, 10.6f, 0.7f, pal.accent);
    }

    private static void scarab(Painter p, Pose pose, Palette pal) {
        // legs
        for (int i = -1; i <= 1; i++) {
            float y = 11f + i * 3.4f;
            p.line(-4.2f, y, -6.4f, y + 2.6f, 1.2f, pal.ink2);
            p.line(4.2f, y, 6.4f, y + 2.6f, 1.2f, pal.ink2);
        }
        // wings open when charging
        if (pose.lift > 0.2f) {
            p.poly(new float[]{-4.2f, 10.4f, -8.4f, 6.4f, -6.2f, 16.4f}, true, pal.accent, 0, 0);
            p.poly(new float[]{4.2f, 10.4f, 8.4f, 6.4f, 6.2f, 16.4f}, true, pal.accent, 0, 0);
        }
        // shell
        p.rrect(-4.4f, 8.4f, 4.4f, 22.6f, 4.2f, pal.ink, pal.ink2, 1.1f);
        p.line(0f, 9.6f, 0f, 21.4f, 0.8f, pal.ink2);
        p.line(-3f, 12f, 3f, 12f, 0.6f, pal.ink2);
        // head
        p.circle(0f, 6.6f, 2.6f, pal.ink, pal.ink2, 1f);
        eyes(p, 6.4f, 1f, 0.6f, pal, pose);
        // antennae
        p.line(-0.8f, 4.4f, -2.2f, 2.2f, 0.7f, pal.accent);
        p.line(0.8f, 4.4f, 2.2f, 2.2f, 0.7f, pal.accent);
    }

    private static void potato(Painter p, Pose pose, Palette pal) {
        // sprout
        p.poly(new float[]{0f, 5.2f, -1.8f, 2.4f, 0.4f, 3.4f}, true, pal.accent, 0, 0);
        p.poly(new float[]{0.2f, 5.2f, 2.4f, 2.6f, 1f, 4.6f}, true, pal.accent, 0, 0);
        arms(p, pal, 0);
        legs(p, pose, pal, 20.4f, 28.6f, 2.4f);
        // lumpy body
        p.poly(new float[]{
                -4.4f, 10f, -3.2f, 6.4f, -0.6f, 5.4f, 2.6f, 6f, 4.6f, 9.6f,
                4.2f, 15.4f, 2.2f, 20.4f, -1.8f, 20.8f, -4.2f, 16.6f
        }, true, pal.ink, pal.ink2, 1.2f);
        eyes(p, 11.6f, 1.5f, 0.8f, pal, pose);
        // lazy smile
        p.line(-1.4f, 14.8f, 1.4f, 14.6f, 0.8f, pal.accent);
        // spots
        p.circle(-2.6f, 17.4f, 0.5f, pal.ink2, 0, 0);
        p.circle(2.4f, 15.8f, 0.45f, pal.ink2, 0, 0);
    }
}
