package de.koipond.watch;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.util.ArrayDeque;

/** Java2D artwork renderer for the desktop build. */
final class PaintedPreview implements Ink {
    private final Path2D.Float path = new Path2D.Float();
    private final ArrayDeque<Graphics2D> stack = new ArrayDeque<>();
    private Graphics2D g;

    PaintedPreview(BufferedImage image) {
        g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        double scale = image.getWidth() / 480.0;
        g.scale(scale, scale);
    }

    public void begin() { path.reset(); }
    public void move(float x, float y) { path.moveTo(x, y); }
    public void line(float x, float y) { path.lineTo(x, y); }
    public void quad(float cx, float cy, float x, float y) { path.quadTo(cx, cy, x, y); }
    public void cubic(float ax, float ay, float bx, float by, float x, float y) {
        path.curveTo(ax, ay, bx, by, x, y);
    }
    public void close() { path.closePath(); }
    public void fill(int argb) { g.setColor(new Color(argb, true)); g.fill(path); }
    public void stroke(int argb, float width) {
        g.setColor(new Color(argb, true));
        g.setStroke(new BasicStroke(width, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(path);
    }
    public void wash(float x0, float y0, float x1, float y1, int from, int to) {
        g.setPaint(new GradientPaint(x0, y0, new Color(from, true), x1, y1, new Color(to, true)));
        g.fill(path);
    }
    public void glow(float x, float y, float radius, int from, int to) {
        g.setPaint(new RadialGradientPaint(x, y, radius, new float[]{0, 1},
                new Color[]{new Color(from, true), new Color(to, true)}));
        g.fill(path);
    }
    public void dot(float x, float y, float radius, int argb) {
        g.setColor(new Color(argb, true));
        g.fill(new Ellipse2D.Float(x - radius, y - radius, 2 * radius, 2 * radius));
    }
    public void save() { stack.push(g); g = (Graphics2D) g.create(); }
    public void restore() { g.dispose(); g = stack.pop(); }
    public void translate(float x, float y) { g.translate(x, y); }
    public void rotate(float degrees) { g.rotate(Math.toRadians(degrees)); }
    public void scale(float sx, float sy) { g.scale(sx, sy); }
    public void clip() { g.clip(path); }
    void dispose() { g.dispose(); }
}
