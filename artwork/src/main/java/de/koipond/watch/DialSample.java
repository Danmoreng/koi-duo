package de.koipond.watch;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.font.TextAttribute;
import java.awt.geom.Arc2D;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.util.Map;

/** Illustrative picker values only. Live complications get their data from Wear OS. */
final class DialSample {
    private static final Color GOLD = new Color(0xffdb94), IVORY = new Color(0xfffae9);
    private static final Font MEDIUM = new Font("SansSerif", Font.PLAIN, 25)
            .deriveFont(Map.of(TextAttribute.WEIGHT, TextAttribute.WEIGHT_MEDIUM));
    private static final int R = DialSlots.RADIUS;
    private enum Icon { STEPS, BATTERY, ROUTE, HEART }
    private static final String[] VALUES = {"8,246", "62", "6.12 km", "72"};
    private static final double[] LEVELS = {.82, .62, .76, .36};

    static void draw(Graphics2D parent, BufferedImage ripple, boolean analog, boolean ambient) {
        Graphics2D g = (Graphics2D) parent.create();
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        g.setFont(analog ? MEDIUM.deriveFont(24f) : MEDIUM);
        if (ambient) g.setComposite(AlphaComposite.SrcOver.derive(.7f));
        for (DialSlots.Slot s : DialSlots.SLOTS) {
            String value = VALUES[s.id()-1];
            Icon symbol = Icon.values()[s.id()-1];
            if (analog) {
                if (!ambient) g.drawImage(ripple, s.cardX()-44, s.cardY()-44, null);
                icon(g, symbol, s.cardX(), s.cardY()-16, 1);
                Graphics2D label = (Graphics2D) g.create();
                label.translate(s.cardX(), s.cardY()+11);
                var glyphs = g.getFont().createGlyphVector(g.getFontRenderContext(), value);
                var box = glyphs.getVisualBounds();
                double scale = Math.min(1,70/box.getWidth());
                label.scale(scale,scale);
                label.setColor(IVORY);
                label.drawGlyphVector(glyphs, (float)-box.getCenterX(), (float)-box.getCenterY());
                label.dispose();
            } else {
                if (!ambient) arc(g,s.start()+12,s.start()+78,38,new Color(0xcd031b2a,true));
                arc(g,s.trackFrom(),s.trackTo(),8,new Color(0x527684));
                double end = s.trackFrom() + (s.trackTo()-s.trackFrom()) * LEVELS[s.id()-1];
                arc(g,s.trackFrom(),end,8,GOLD);
                double a = Math.toRadians(s.icon());
                icon(g, symbol, 240 + R*Math.sin(a), 240 - R*Math.cos(a), 1);
                curved(g,value,s);
            }
        }
        g.dispose();
    }

    private static void arc(Graphics2D g, double from, double to, int width, Color color) {
        g.setStroke(new BasicStroke(width, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(color);
        g.draw(new Arc2D.Double(240-R,240-R,2*R,2*R,90-from,from-to,Arc2D.OPEN));
    }

    private static void curved(Graphics2D g, String value, DialSlots.Slot slot) {
        var glyphs = g.getFont().createGlyphVector(g.getFontRenderContext(), value);
        var box = glyphs.getVisualBounds();
        g.setColor(IVORY);
        for (int i = 0; i < glyphs.getNumGlyphs(); i++) {
            var glyph = glyphs.getGlyphOutline(i);
            double x = glyph.getBounds2D().getCenterX();
            double a = Math.toRadians(slot.labelAngle()) + (slot.bottom() ? -1 : 1)*(x-box.getCenterX()) / R;
            Graphics2D letter = (Graphics2D) g.create();
            letter.translate(240 + R*Math.sin(a), 240 - R*Math.cos(a));
            letter.rotate(slot.bottom() ? a-Math.PI : a);
            letter.translate(-x, -box.getCenterY());
            letter.fill(glyph);
            letter.dispose();
        }
    }

    private static void icon(Graphics2D parent, Icon icon, double x, double y, double scale) {
        Graphics2D g = (Graphics2D) parent.create();
        g.translate(x, y);
        g.scale(scale,scale);
        g.setColor(GOLD);
        g.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        switch (icon) {
            case STEPS -> {
                for (int side : new int[]{-1, 1}) {
                    Graphics2D foot = (Graphics2D) g.create();
                    foot.translate(side*5, side*3);
                    foot.rotate(side*.23);
                    foot.fillRoundRect(-3,-8,6,11,6,6);
                    foot.fillRoundRect(-3,4,6,5,4,4);
                    foot.dispose();
                }
            }
            case BATTERY -> {
                g.drawRoundRect(-10,-6,18,12,4,4);
                g.fillRoundRect(-8,-4,9,8,2,2);
                g.fillRoundRect(10,-3,2,6,2,2);
            }
            case ROUTE -> {
                Path2D.Float route = new Path2D.Float();
                route.moveTo(-5,7); route.lineTo(5,7);
                route.curveTo(10,7,10,0,5,0); route.lineTo(-5,0);
                route.curveTo(-10,0,-10,-7,-5,-7); route.lineTo(5,-7);
                g.draw(route);
                g.drawOval(-11,4,6,6); g.drawOval(5,-10,6,6);
            }
            case HEART -> {
                Path2D.Float heart = new Path2D.Float();
                heart.moveTo(0,10);
                heart.curveTo(-23,-5,-5,-15,0,-6);
                heart.curveTo(5,-15,23,-5,0,10);
                g.fill(heart);
            }
        }
        g.dispose();
    }
}
