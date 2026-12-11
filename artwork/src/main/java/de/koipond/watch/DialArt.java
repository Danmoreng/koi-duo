package de.koipond.watch;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import javax.imageio.ImageIO;

/** Desktop-only renderer for the two swim cycles, dial furniture and picker artwork. */
public final class DialArt {
    private static final double TAU = Math.PI * 2;
    private static final int SIZE = 480, SCALE = 2, FPS = 30;
    private static final int LEFT = 84, TOP = 14, W = 308, H = 176;
    private static final Color INK = new Color(0x041d2b);
    private static final Color IVORY = new Color(0xfffae9);
    private static final Color GOLD = new Color(0xffdb94);
    private static final String[] NAMES = {"kohaku","utsuri"};
    private final Path output, work;
    private final BufferedImage[][] fish = {new BufferedImage[4*FPS],new BufferedImage[5*FPS]};
    private BufferedImage pond, markers, hour, minute, pin, ripple;

    private DialArt(Path output, Path work) throws IOException {
        this.output = Files.createDirectories(output.resolve("drawable-nodpi"));
        this.work = Files.createDirectories(work);
    }

    private static BufferedImage image(int width, int height) {
        return new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB_PRE);
    }

    private static Graphics2D graphics(BufferedImage b) {
        Graphics2D g = b.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        return g;
    }

    private static BufferedImage resize(BufferedImage b, int w, int h) {
        BufferedImage result = image(w,h);
        Graphics2D g = graphics(result);
        // Bilinear at an exact 2:1 reduction averages all four subpixels, including alpha.
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.drawImage(b,0,0,w,h,null);
        g.dispose();
        return result;
    }

    private static void write(BufferedImage b, Path dir, String name) throws IOException {
        ImageIO.write(b, "png", dir.resolve(name + ".png").toFile());
    }

    private static String frameName(int index, int frame) {
        return String.format(Locale.ROOT,"%s%03d",NAMES[index],frame);
    }

    private void writeDial(Path template) throws IOException {
        String xml = Files.readString(template);
        if (!xml.contains("<!-- slots -->")) throw new IOException("Missing complication slots");
        xml = xml.replace("<!-- slots -->", DialSlots.render(template.getParent()));
        for (int index=0; index<fish.length; index++) {
            String marker = "<!-- sequence:" + NAMES[index] + " -->";
            if (!xml.contains(marker)) throw new IOException("Missing " + marker);
            StringBuilder sequence = new StringBuilder("<SequenceImages frameRate=\"" + FPS + "\">");
            for (int frame=0; frame<fish[index].length; frame++) {
                sequence.append("\n                        <Image resource=\"")
                        .append(frameName(index,frame)).append("\" />");
            }
            sequence.append("\n                    </SequenceImages>");
            xml = xml.replace(marker, sequence);
        }
        Path raw = Files.createDirectories(output.resolveSibling("raw"));
        Files.writeString(raw.resolve("watchface.xml"),xml);
    }

    private void cycles(int index) throws IOException {
        boolean gold = index == 1;
        PaintedKoi koi = new PaintedKoi(gold);
        KoiPose pose = new KoiPose();
        BufferedImage[] frames = fish[index];
        for (int i = 0; i < frames.length; i++) {
            double phase = TAU * i / frames.length + (gold ? 1.8 : 0);
            float radius = (float) ((gold ? 148 : 153) + 2.5*Math.sin(phase));
            // WFF supplies all forward motion. A small nod keeps each head steady in its lane.
            pose.heading = (float) ((gold ? .70 : .77) + .014*Math.cos(phase));
            // Set the tangent at the snout. The orbit itself is a live WFF transform.
            float scale = gold ? .93f : 1;
            double offset = 19 * scale - KoiPose.MOUTH_OFFSET * 480/6.1;
            pose.x = (float) ((radius*Math.sin(pose.heading) + offset*Math.cos(pose.heading)) * 6.1/480);
            pose.z = (float) ((-radius*Math.cos(pose.heading) + offset*Math.sin(pose.heading)) * 6.1/480);
            pose.swimPhase = (float) ((gold ? 3 : 2)*phase + .23*Math.sin(phase) + (gold ? .9 : 0));
            pose.swimAmplitude = (float) (.138 + .025*Math.cos(phase));
            pose.effort = (float) (.46 + .12*Math.cos(phase));
            pose.speed = (float) (.36 + .05*Math.sin(phase));
            BufferedImage large = image(SIZE*SCALE, SIZE*SCALE);
            PaintedPreview drawing = new PaintedPreview(large);
            float x = PaintedPond.project(pose.mouthX()), y = PaintedPond.project(pose.mouthZ());
            drawing.translate(x,y);
            drawing.scale(scale,scale);
            drawing.translate(-x,-y);
            koi.drawOrbit(drawing, pose, (float)phase, radius/scale);
            drawing.dispose();
            BufferedImage frame = resize(large.getSubimage(LEFT*SCALE,TOP*SCALE,W*SCALE,H*SCALE),W,H);
            for (int n=0; n<W; n++) {
                if ((frame.getRGB(n,0)>>>24) > 5 || (frame.getRGB(n,H-1)>>>24) > 5)
                    throw new IllegalStateException("Vertical crop at " + index + "/" + i + " x=" + n);
            }
            for (int n=0; n<H; n++) {
                if ((frame.getRGB(0,n)>>>24) > 5 || (frame.getRGB(W-1,n)>>>24) > 5)
                    throw new IllegalStateException("Horizontal crop at " + index + "/" + i + " y=" + n);
            }
            frames[i] = frame;
            write(frame, output, frameName(index,i));
        }
    }

    private static BufferedImage water() {
        BufferedImage large = image(SIZE*SCALE, SIZE*SCALE);
        PaintedPreview ink = new PaintedPreview(large);
        ink.save();
        ink.translate(-21.6f,-21.6f);
        ink.scale(1.09f,1.09f);
        PaintedGarden.draw(ink);
        ink.restore();
        ink.begin();
        ink.move(0,0); ink.line(480,0); ink.line(480,480); ink.line(0,480); ink.close();
        ink.glow(240,240,172,0xfa031729,0x00031729);
        ink.glow(240,240,149,0xc9031927,0x00031927);
        PaintedPond.glint(ink,82,123,4.6f);
        PaintedPond.glint(ink,407,310,5.4f);
        PaintedPond.glint(ink,240,433,3.8f);
        ink.dispose();
        return resize(large,SIZE,SIZE);
    }

    private static BufferedImage indices() {
        BufferedImage large = image(SIZE*SCALE,SIZE*SCALE);
        Graphics2D g = graphics(large);
        g.scale(SCALE,SCALE);
        g.translate(240,240);
        for (int i=0; i<60; i++) {
            boolean hour = i%5==0, cardinal = i%15==0;
            int edge = cardinal ? -213 : hour ? -218 : -225;
            g.setStroke(new BasicStroke(cardinal ? 7 : hour ? 5 : 3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(new Color(0x9102192b,true)); g.drawLine(0,-229,0,edge);
            g.setStroke(new BasicStroke(cardinal ? 4 : hour ? 2.8f : 1.35f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(hour ? GOLD : IVORY); g.drawLine(0,-229,0,edge);
            if (i==0) g.fillOval(-3,-207,6,6);
            g.rotate(TAU/60);
        }
        g.dispose();
        return resize(large,SIZE,SIZE);
    }

    private static BufferedImage hand(boolean minutes) {
        int w=minutes ? 28 : 32, h=minutes ? 230 : 160;
        int pivot=minutes ? 207 : 132;
        float half=minutes ? 4.3f : 7.2f;
        BufferedImage large = image(w*SCALE,h*SCALE);
        Graphics2D g = graphics(large);
        g.scale(SCALE,SCALE);
        g.translate(w/2, pivot);
        Path2D.Float p = new Path2D.Float();
        p.moveTo(0, -pivot+4); p.lineTo(half, -pivot+25);
        p.lineTo(half*.78, 13); p.lineTo(0, 19); p.lineTo(-half*.78,13);
        p.lineTo(-half, -pivot+25); p.closePath();
        g.setColor(INK);
        g.setStroke(new BasicStroke(5, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(p);
        g.setPaint(new GradientPaint(-half,0,IVORY,half,0,minutes ? new Color(0xffb637) : GOLD));
        g.fill(p);
        g.setColor(minutes ? new Color(0xb86521) : new Color(0x164254));
        g.setStroke(new BasicStroke(minutes ? 1.2f : 2.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawLine(0,-pivot+26,0,-18);
        g.dispose();
        return resize(large,w,h);
    }

    private static BufferedImage hub() {
        BufferedImage result = image(26,26);
        Graphics2D g = graphics(result);
        g.setColor(INK); g.fillOval(0,0,26,26);
        g.setColor(GOLD); g.fillOval(3,3,20,20);
        g.setColor(INK); g.fillOval(7,7,12,12);
        g.setColor(IVORY); g.fillOval(10,10,6,6);
        g.dispose();
        return result;
    }

    // A translucent pool and two fine reflected arcs keep pale scales out of the text.
    private static BufferedImage ripple() {
        BufferedImage large = image(88*SCALE,88*SCALE);
        Graphics2D g = graphics(large);
        g.scale(SCALE,SCALE);
        g.translate(2,2);
        g.scale(84.0/88,84.0/88);
        g.setPaint(new GradientPaint(22,4,new Color(0xe5104752,true),62,84,new Color(0xe2021829,true)));
        g.fill(new Ellipse2D.Float(3,3,82,82));
        g.setColor(new Color(0x628ee1d8,true));
        g.setStroke(new BasicStroke(1.2f));
        g.draw(new Ellipse2D.Float(3,3,82,82));
        g.setStroke(new BasicStroke(1.5f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
        g.setColor(new Color(0xb8ffdc9c,true));
        g.draw(new Arc2D.Float(3,3,82,82,91,55,Arc2D.OPEN));
        g.setColor(new Color(0x6da6e8df,true));
        g.draw(new Arc2D.Float(6,6,76,76,291,39,Arc2D.OPEN));
        g.dispose();
        return resize(large,88,88);
    }

    private static void rotate(Graphics2D g, BufferedImage b, int x, int y, double degrees) {
        Graphics2D layer = (Graphics2D) g.create();
        layer.rotate(Math.toRadians(degrees),240,240);
        layer.drawImage(b,x,y,null);
        layer.dispose();
    }

    private static void centered(Graphics2D g, String text, float size, int x, int y, Color color) {
        g.setColor(color);
        g.setFont(new Font("SansSerif",Font.PLAIN,1).deriveFont(size));
        var fm = g.getFontMetrics();
        g.drawString(text,x-fm.stringWidth(text)/2,y+(fm.getAscent()-fm.getDescent())/2);
    }

    // Interpolate across the unwrapped angles, including at the end of each lap.
    private static double angle(int index, int second) {
        return second*12 + (index==0 ? 5*Math.sin(TAU*second/10) : 180-6*Math.sin(TAU*second/15));
    }

    // Preview only. Wear OS supplies the real time, locale, font and clock hands.
    private BufferedImage render(int frame, boolean analog, boolean ambient) {
        BufferedImage result = image(SIZE,SIZE);
        Graphics2D g = graphics(result);
        g.setColor(Color.BLACK);
        g.fillRect(0,0,SIZE,SIZE);
        double t = (double)frame / FPS;
        if (!ambient) {
            g.drawImage(pond,0,0,null);
            for (int i=0; i<2; i++) {
                int second = frame / FPS;
                double start = angle(i,second);
                double degrees = start + (t-second)*(angle(i,second+1)-start);
                rotate(g,fish[i][frame%fish[i].length],LEFT,TOP,degrees);
            }
        }
        DialSample.draw(g,ripple,analog,ambient);
        if (analog) {
            if (ambient) g.setComposite(java.awt.AlphaComposite.SrcOver.derive(120/255f));
            g.drawImage(markers,0,0,null);
            g.setComposite(java.awt.AlphaComposite.SrcOver);
            rotate(g,hour,224,108,305+t/120);
            rotate(g,minute,226,33,60+t/10);
            g.drawImage(pin,227,227,null);
        } else {
            centered(g,"10:10",88.4f,240,223,IVORY);
            centered(g,"Sat  ·  Dec 12",23,240,287,GOLD);
        }
        g.setComposite(java.awt.AlphaComposite.DstIn);
        BufferedImage mask = image(SIZE,SIZE);
        Graphics2D cut = graphics(mask);
        cut.fill(new Ellipse2D.Float(0,0,SIZE,SIZE));
        cut.dispose();
        g.drawImage(mask,0,0,null);
        g.dispose();
        return result;
    }

    private void generate(boolean loop) throws IOException {
        pond=water(); markers=indices(); hour=hand(false); minute=hand(true); pin=hub(); ripple=ripple();
        write(ripple,output,"ripple");
        write(pond,output,"water"); write(markers,output,"indices"); write(hour,output,"hours");
        write(minute,output,"minutes"); write(pin,output,"pin");
        cycles(0); cycles(1);
        for (boolean analog : new boolean[]{false,true}) {
            String name=analog ? "analog" : "digital";
            BufferedImage still = render(0,analog,false);
            if (!analog) write(still,output,"preview");
            write(resize(still,200,200),output,name+"_icon");
            write(still,work,name);
            write(render(0,analog,true),work,name+"_ambient");
            write(render(120,analog,false),work,name+"_passing");
        }
        if (loop) {
            // Both the 4 s and 5 s swim cycles line up with the 30 s orbit at 60 s.
            for (int frame=0; frame<60*FPS; frame+=2) {
                write(render(frame,false,false),work,String.format(Locale.ROOT,"frame%03d",frame/2));
            }
        }
    }

    public static void main(String[] args) throws IOException {
        boolean loop = "--loop".equals(args[0]);
        Path work = Path.of(args[1]);
        DialArt dial = new DialArt(loop ? work.resolve("resources") : Path.of(args[0]), work);
        dial.generate(loop);
        if (!loop) dial.writeDial(Path.of(args[2]));
    }
}
