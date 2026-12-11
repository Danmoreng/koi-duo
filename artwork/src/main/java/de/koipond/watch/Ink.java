package de.koipond.watch;

/** Drawing operations used by the fish and pond artwork. Colors are ARGB. */
interface Ink {
    void begin();
    void move(float x, float y);
    void line(float x, float y);
    void quad(float cx, float cy, float x, float y);
    void cubic(float ax, float ay, float bx, float by, float x, float y);
    void close();
    void fill(int argb);
    void stroke(int argb, float width);
    void wash(float x0, float y0, float x1, float y1, int from, int to);
    void glow(float x, float y, float radius, int from, int to);
    void dot(float x, float y, float radius, int argb);
    void clip();
    void save();
    void restore();
    void translate(float x, float y);
    void rotate(float degrees);
    void scale(float sx, float sy);
}
