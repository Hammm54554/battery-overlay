import com.hammm54554.batteryfloat.art.Character;
import com.hammm54554.batteryfloat.art.FloatArt;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.GradientPaint;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;

/** Contact sheets: every character over every theme, and real-size samples. */
public class Sheet {

    static final int[][] BG = {
            {0x0B0A20, 0x05050F}, {0x2A1D0C, 0x0E0903}, {0xFFF3FA, 0xE8F4FF},
            {0x14181D, 0x0A0C0F}, {0x120C30, 0x04030C}, {0xFBF6EA, 0xEFE7D6},
            {0xF7F4EC, 0xE7E2D6},
    };

    public static void main(String[] a) throws Exception {
        String out = a.length > 0 ? a[0] : "out";
        new File(out).mkdirs();
        grid(new File(out, "sheet.png"));
        sizes(new File(out, "sizes.png"));
        phones(new File(out, "phones.png"));
        System.out.println("sheets in " + out);
    }

    static void icon(Graphics2D g, float cx, float cy, float scale, int ch, int theme, int level,
                     boolean charging, boolean night) {
        Graphics2D gg = (Graphics2D) g.create();
        gg.translate(cx, cy);
        gg.scale(scale, scale);
        gg.translate(-FloatArt.W / 2f, -FloatArt.H / 2f);
        FloatArt.draw(new AwtPainter(gg), level, charging, ch, theme, 1400L, night, 0, 0);
        gg.dispose();
    }

    static void grid(File f) throws Exception {
        int cols = FloatArt.THEME_COUNT, rows = Character.COUNT;
        int tw = 168, th = 196;
        BufferedImage img = new BufferedImage(cols * tw, rows * th, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                int[] bg = BG[c];
                g.setPaint(new GradientPaint(c * tw, r * th, new Color(bg[0]),
                        c * tw, (r + 1) * th, new Color(bg[1])));
                g.fillRect(c * tw, r * th, tw, th);
                g.setColor(new Color(255, 255, 255, 16));
                g.drawRect(c * tw, r * th, tw - 1, th - 1);
                icon(g, c * tw + tw / 2f, r * th + th / 2f, 1.9f, r, c, 63, false, false);
            }
        }
        g.dispose();
        ImageIO.write(img, "png", f);
    }

    static void sizes(File f) throws Exception {
        int w = 720, h = 380;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setPaint(new GradientPaint(0, 0, new Color(0xF2F4FA), 0, h / 2f, new Color(0xE2E8F4)));
        g.fillRect(0, 0, w, h / 2);
        g.setPaint(new GradientPaint(0, h / 2f, new Color(0x14152A), 0, h, new Color(0x07070F)));
        g.fillRect(0, h / 2, w, h / 2);
        float[] sc = {1f, 1.25f, 1.5f, 2f};
        for (int i = 0; i < sc.length; i++) {
            float x = 90 + i * 175;
            icon(g, x, h / 4f, sc[i], 0, 0, 63, false, false);
            icon(g, x, h * 3 / 4f, sc[i], 2, 2, 41, true, false);
        }
        g.dispose();
        ImageIO.write(img, "png", f);
    }

    static void phones(File f) throws Exception {
        int pw = 300, ph = 600, gap = 22;
        int n = 3;
        BufferedImage img = new BufferedImage(n * pw + (n + 1) * gap, ph + 2 * gap, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(new Color(0x0D0E14));
        g.fillRect(0, 0, img.getWidth(), img.getHeight());
        int[] ch = {2, 4, 1}, th = {2, 4, 1};
        int[] lvl = {63, 12, 100};
        boolean[] chg = {false, false, true};
        for (int i = 0; i < n; i++) {
            int ox = gap + i * (pw + gap), oy = gap;
            Graphics2D gg = (Graphics2D) g.create();
            gg.translate(ox, oy);
            gg.setPaint(new GradientPaint(0, 0, new Color(0x1B2140), 0, ph, new Color(0x0A0C18)));
            gg.fillRoundRect(0, 0, pw, ph, 34, 34);
            gg.setColor(new Color(255, 255, 255, 22));
            for (int k = 0; k < 4; k++) gg.fillRoundRect(18, 300 + k * 74, pw - 36, 58, 16, 16);
            gg.setColor(new Color(255, 255, 255, 24));
            gg.fillRoundRect(0, 0, pw, 22, 34, 34);
            Graphics2D ic = (Graphics2D) gg.create();
            ic.translate(pw - 44, 22);
            FloatArt.draw(new AwtPainter(ic), lvl[i], chg[i], ch[i], th[i], 1400L, false, 0, 0);
            ic.dispose();
            gg.dispose();
        }
        g.dispose();
        ImageIO.write(img, "png", f);
    }
}
