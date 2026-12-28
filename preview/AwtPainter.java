import com.hammm54554.batteryfloat.art.Painter;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayDeque;
import java.util.Deque;

/** Desktop backend used only to render preview images from the same artwork. */
public class AwtPainter implements Painter {

    private final Graphics2D g;
    private final Deque<AffineTransform> stack = new ArrayDeque<>();

    public AwtPainter(Graphics2D g) {
        this.g = g;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    }

    private static Color col(int argb) {
        return new Color(argb, true);
    }

    @Override
    public void save() {
        stack.push(g.getTransform());
    }

    @Override
    public void restore() {
        if (!stack.isEmpty()) g.setTransform(stack.pop());
    }

    @Override
    public void translate(float x, float y) {
        g.translate(x, y);
    }

    @Override
    public void rotate(float deg) {
        g.rotate(Math.toRadians(deg));
    }

    @Override
    public void scale(float sx, float sy) {
        g.scale(sx, sy);
    }

    @Override
    public void circle(float cx, float cy, float r, int fill, int stroke, float sw) {
        Ellipse2D e = new Ellipse2D.Float(cx - r, cy - r, r * 2, r * 2);
        if ((fill >>> 24) != 0) {
            g.setPaint(col(fill));
            g.fill(e);
        }
        if (stroke != 0 && sw > 0) {
            g.setPaint(col(stroke));
            g.setStroke(new BasicStroke(sw, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(e);
        }
    }

    @Override
    public void rrect(float l, float t, float r, float b, float rad, int fill, int stroke, float sw) {
        RoundRectangle2D rr = new RoundRectangle2D.Float(l, t, r - l, b - t, rad * 2, rad * 2);
        if ((fill >>> 24) != 0) {
            g.setPaint(col(fill));
            g.fill(rr);
        }
        if (stroke != 0 && sw > 0) {
            g.setPaint(col(stroke));
            g.setStroke(new BasicStroke(sw, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(rr);
        }
    }

    @Override
    public void poly(float[] pts, boolean close, int fill, int stroke, float sw) {
        Path2D.Float p = new Path2D.Float();
        p.moveTo(pts[0], pts[1]);
        for (int i = 2; i + 1 < pts.length; i += 2) p.lineTo(pts[i], pts[i + 1]);
        if (close) p.closePath();
        if ((fill >>> 24) != 0) {
            g.setPaint(col(fill));
            g.fill(p);
        }
        if (stroke != 0 && sw > 0) {
            g.setPaint(col(stroke));
            g.setStroke(new BasicStroke(sw, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(p);
        }
    }

    @Override
    public void line(float x1, float y1, float x2, float y2, float w, int color) {
        g.setPaint(col(color));
        g.setStroke(new BasicStroke(w, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new java.awt.geom.Line2D.Float(x1, y1, x2, y2));
    }

    @Override
    public void text(String s, float x, float y, float size, int color, boolean bold) {
        g.setPaint(col(color));
        g.setFont(new Font("SansSerif", bold ? Font.BOLD : Font.PLAIN, Math.max(1, Math.round(size))));
        int w = g.getFontMetrics().stringWidth(s);
        g.drawString(s, Math.round(x - w / 2f), Math.round(y));
    }

    @Override
    public void grad(float l, float t, float r, float b, float rad, int c1, int c2, boolean vertical) {
        RoundRectangle2D rr = new RoundRectangle2D.Float(l, t, r - l, b - t, rad * 2, rad * 2);
        g.setPaint(new GradientPaint(l, b, col(c1), r, t, col(c2)));
        g.fill(rr);
    }

    @Override
    public void arc(float cx, float cy, float r, float startDeg, float sweepDeg, float w, int color) {
        g.setPaint(col(color));
        g.setStroke(new BasicStroke(w, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Arc2D.Float(cx - r, cy - r, r * 2, r * 2, startDeg, sweepDeg, Arc2D.OPEN));
    }
}
