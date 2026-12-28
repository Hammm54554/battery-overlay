import com.hammm54554.batteryfloat.art.Character;
import com.hammm54554.batteryfloat.art.FloatArt;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.GradientPaint;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;

/** Renders preview PNGs of the floating icon from the same artwork the app draws. */
public class Preview {

    static final int[][] BG = {
            {0x0B0A20, 0x05050F},
            {0x2A1D0C, 0x0E0903},
            {0xFFF3FA, 0xE8F4FF},
            {0x14181D, 0x0A0C0F},
            {0x120C30, 0x04030C},
            {0xFBF6EA, 0xEFE7D6},
            {0xF7F4EC, 0xE7E2D6},
    };

    public static void main(String[] args) throws Exception {
        String out = args.length > 0 ? args[0] : "out";
        new File(out).mkdirs();

        for (int i = 0; i < Character.COUNT; i++) {
            render(new File(out, "char-" + i + ".png"), 420, 470, i, i, 5.0f, 63, false, 0);
        }
        for (int i = 0; i < FloatArt.THEME_COUNT; i++) {
            render(new File(out, "theme-" + i + ".png"), 420, 470, 0, i, 5.0f, 74, false, 0);
        }
        render(new File(out, "charging.png"), 420, 470, 1, 1, 5.0f, 46, true, 0);
        render(new File(out, "low.png"), 420, 470, 4, 3, 5.0f, 9, false, 0);
        render(new File(out, "night.png"), 420, 470, 2, 4, 5.0f, 80, false, 1);
        phone(new File(out, "phone.png"), 3, 0);
        System.out.println("rendered into " + new File(out).getAbsolutePath());
    }

    static void render(File f, int w, int h, int character, int theme, float scale,
                       int level, boolean charging, int night) throws Exception {
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int[] bg = BG[theme];
        g.setPaint(new GradientPaint(0, 0, new Color(bg[0]), 0, h, new Color(bg[1])));
        g.fillRect(0, 0, w, h);

        // soft halo behind the icon
        g.setPaint(new java.awt.RadialGradientPaint(
                new java.awt.geom.Point2D.Float(w / 2f, h / 2f - 20), 190,
                new float[]{0f, 1f},
                new Color[]{new Color(255, 255, 255, 26), new Color(255, 255, 255, 0)}));
        g.fillRect(0, 0, w, h);

        g.translate(w / 2f, h / 2f - 10);
        g.scale(scale, scale);
        g.translate(-FloatArt.W / 2f, -FloatArt.H / 2f + 6);

        AwtPainter p = new AwtPainter(g);
        FloatArt.draw(p, level, charging, character, theme, 1400L, night == 1, 0, 0);

        g.dispose();
        ImageIO.write(img, "png", f);
    }

    /** What it actually looks like on a phone: 360x740, icon at 1x in the corner. */
    static void phone(File f, int character, int theme) throws Exception {
        int w = 360, h = 740;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // a plain app screen behind, so the icon reads as an overlay
        g.setPaint(new GradientPaint(0, 0, new Color(0xF4F6FB), 0, h, new Color(0xDCE3F2)));
        g.fillRect(0, 0, w, h);
        g.setColor(new Color(0x1A1F2B));
        g.fillRect(0, 0, w, 26); // status bar
        g.setColor(new Color(0xFFFFFF));
        g.fillOval(14, 8, 10, 10);
        g.setColor(new Color(0x2B3242));
        g.fillOval(26, 6, 4, 4);
        g.fillOval(34, 6, 4, 4);
        g.fillOval(42, 6, 4, 4);

        // some content blocks
        g.setColor(new Color(0xFFFFFF));
        for (int i = 0; i < 4; i++) {
            g.fillRoundRect(20, 90 + i * 120, w - 40, 96, 18, 18);
        }

        g.translate(w - 62, 28);
        AwtPainter p = new AwtPainter(g);
        FloatArt.draw(p, 63, false, character, theme, 900L, false, 0, 0);

        g.dispose();
        ImageIO.write(img, "png", f);
    }
}
