package de.koipond.watch;

/** Map pond coordinates into the dial and draw small highlights on water and scales. */
final class PaintedPond {
    private static final float SPAN = 6.1f;

    private PaintedPond() {}

    static float project(float world) { return 240 + world * (480 / SPAN); }

    static void glint(Ink g, float x, float y, float r) {
        g.dot(x,y,r*1.65f,0x0cffe085);
        g.dot(x,y,r*1.23f,0x16ffe085);
        g.dot(x,y,r*.84f,0x2dffde80);
        g.begin();
        g.move(x,y-r*1.55f); g.quad(x,y,x+r,y); g.quad(x,y,x,y+r*1.55f);
        g.quad(x,y,x-r,y); g.quad(x,y,x,y-r*1.55f);
        g.fill(0xfffffbd0);
    }
}
