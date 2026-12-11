package de.koipond.watch;

/** Static lily pond in 480-unit dial coordinates. */
final class PaintedGarden {
    private PaintedGarden() {}

    static void draw(Ink g) {
        water(g);
        pad(g, 317, 34, .76f, 130);
        pad(g, 425, 157, .80f, 82);
        pad(g, 404, 96, 1.13f, 118);
        pad(g, 350, 50, .98f, 165);
        bloom(g, 367, 94);

        pad(g, 137, 439, .81f, -106);
        pad(g, 34, 336, .92f, -52);
        pad(g, 102, 410, 1.06f, -8);
        pad(g, 56, 382, .73f, -84);
        bud(g, 90, 366);
    }

    private static void water(Ink g) {
        g.begin();
        g.move(0, 0); g.line(480, 0); g.line(480, 480); g.line(0, 480); g.close();
        g.wash(160, 0, 305, 480, 0xff195872, 0xff031d36);
        g.glow(88, 123, 360, 0xcf139b8c, 0x00139b8c);
        g.glow(305, 344, 220, 0x52148a8a, 0x00148a8a);

        // Broad washes and finer threads share a current, with a different
        // bend for each band. Extend past the square to hide the stroke caps.
        for (int i = 0; i < 9; i++) {
            float y = 33 + i * 58;
            float bend = 44 * (float) Math.cos(i * 1.6);
            g.begin();
            g.move(-20, y);
            g.cubic(163, y + bend, 251, y - 93 - bend, 500, y - 109);
            g.cubic(286, y - 85 - bend, 131, y + bend + 35, -20, y + 22);
            g.close();
            g.wash(30, y, 460, y - 100, 0x124ce9db, 0x091b92af);
            for (int j = 0; j < 5; j++) {
                float t = y + 25 + j * 4;
                g.begin();
                g.move(-20, t);
                g.cubic(165, t + bend + 16, 288, t - 90 - bend, 496, t - 107);
                g.stroke(i % 3 == 1 ? 0x1b8cfff3 : 0x17001830, 2.8f - j * .48f);
            }
        }
        // Fixed flecks of reflected light, reproducible on resize.
        for (int i = 1; i < 115; i++) {
            float x = 240 + 238 * (float) Math.sin(i * 1.23);
            float y = 240 + 221 * (float) Math.cos(i * 3.91);
            g.dot(x, y, .48f + i % 4 * .2f, i % 3 == 0 ? 0x71fff8d5 : 0x5ca5f6e1);
        }
    }

    /** A notched lily pad. The same radial samples define the scallops and veins. */
    private static void pad(Ink g, float x, float y, float size, float angle) {
        g.save();
        g.translate(x, y); g.rotate(angle); g.scale(size, size * .89f);
        g.dot(-3, 5, 48, 0x53001828);
        g.begin();
        g.move(0, 0);
        for (int i = 0; i <= 18; i++) {
            double a = .19 + i * (2 * Math.PI - .38) / 18;
            float r = 47 + 2 * (float) Math.sin(i * 2.3 + angle);
            float px = r * (float) Math.cos(a), py = r * (float) Math.sin(a);
            if (i == 0) g.line(px, py);
            else g.quad(54 * (float) Math.cos(a - .16), 54 * (float) Math.sin(a - .16), px, py);
        }
        g.close();
        g.wash(-40, -25, 30, 40, 0xff043846, 0xff28937c);
        g.stroke(0x9eadf9bc, .85f);
        for (int i = 1; i < 18; i++) {
            double a = .19 + i * (2 * Math.PI - .38) / 18;
            g.begin();
            g.move(0, 0);
            g.quad(24 * (float) Math.cos(a + .1), 24 * (float) Math.sin(a + .1),
                    45 * (float) Math.cos(a), 45 * (float) Math.sin(a));
            g.stroke(0x5494e6ab, i % 3 == 0 ? .9f : .52f);
        }
        dew(g, -28, 12, 3.4f);
        dew(g, -21, 14, 1.5f);
        dew(g, 8, -31, 2.3f);
        g.restore();
    }

    private static void dew(Ink g, float x, float y, float r) {
        g.dot(x, y + r * .27f, r, 0x9f002d39);
        g.dot(x, y, r, 0x6bb2ffe5);
        g.dot(x - r * .24f, y - r * .32f, r * .35f, 0xeefffff6);
    }

    private static void bloom(Ink g, float x, float y) {
        g.save();
        g.translate(x, y);
        g.dot(-2, 4, 30, 0x6b002233);
        for (int row = 0; row < 3; row++) {
            int count = 9 - row;
            for (int i = 0; i < count; i++) {
                g.save();
                g.rotate(360f * i / count + row * 17);
                float length = 35 - row * 8 + 2 * (float) Math.sin(i * 2.7);
                g.scale(1 - row * .18f, length / 35);
                petal(g, row == 0 ? 0xffcb4263 : 0xfff45373);
                g.restore();
            }
        }
        g.dot(0, 0, 6, 0xffff8826);
        for (int i = 0; i < 26; i++) {
            float r = 1.3f * (float) Math.sqrt(i);
            g.dot(r * (float) Math.cos(i * 2.4), r * (float) Math.sin(i * 2.4),
                    1.05f, i % 3 == 0 ? 0xfffff8ad : 0xffffd551);
        }
        g.restore();
    }

    private static void petal(Ink g, int color) {
        g.begin();
        g.move(0, 0);
        g.cubic(-10, -5, -12, -18, 1, -35);
        g.cubic(13, -16, 9, -6, 0, 0);
        g.close();
        g.wash(-4, -4, 2, -34, color, 0xffffe2cf);
        g.stroke(0xfafff3d9, .92f);
        g.begin();
        g.move(0, -2); g.quad(-3, -15, 1, -33);
        g.stroke(0x8cfff0cc, .8f);
    }

    private static void bud(Ink g, float x, float y) {
        g.save();
        g.translate(x, y); g.rotate(29);
        g.begin();
        g.move(-5, 37); g.quad(3, 18, 0, 0);
        g.stroke(0xff70ba84, 2.5f);
        g.scale(.75f, .65f);
        petal(g, 0xffe84768);
        for (int side : new int[]{-1, 1}) {
            g.save();
            g.rotate(21 * side); g.scale(.76f, .8f);
            petal(g, 0xffc42c54);
            g.restore();
        }
        g.restore();
    }
}
