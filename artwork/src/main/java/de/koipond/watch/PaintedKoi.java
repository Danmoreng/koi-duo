package de.koipond.watch;

import static de.koipond.watch.SwimMath.smoothstep;

/** Butterfly koi. All markings, fin rays and whiskers live in spine coordinates. */
final class PaintedKoi {
    private final KoiSpine spine = new KoiSpine();
    private final boolean gold;
    private Ink g;
    private float beat;

    PaintedKoi(boolean gold) { this.gold = gold; }

    /** The wake and travelling reflection both finish exactly one cycle per loop. */
    void drawOrbit(Ink ink, KoiPose fish, float phase, float radius) {
        spine.orbit(fish, radius);
        g = ink;
        beat = fish.swimPhase;
        wake(fish, phase);

        // A slightly offset silhouette casts a soft shadow on the water.
        g.save();
        g.translate(9.5f, 12.5f);
        outline();
        g.stroke(0x16001a29, 13);
        g.stroke(0x2600172c, 6);
        g.fill(0x57001c2c);
        g.restore();
        for (int side = -1; side <= 1; side += 2) {
            tail(side);
            float scull = sin(beat + side * .72f) * (1.25f - fish.effort * .6f);
            fin(side, 36, 20, 59, 27 + scull * 6);
            fin(side, 99, 16, 40, 14 + sin(beat - 2) * 2);
            fin(side, 132, 9, 25, 7);
        }

        outline();
        if (gold) wash(61, -28, 61, 27, 0xffffdb6a, 0xffff8c18);
        else wash(61, -28, 61, 27, 0xfffff9da, 0xffffe7ce);
        g.save();
        g.clip();
        if (gold) inkMarkings();
        else markings();
        scales();
        // Pearly reflected light and the shaded flank, both clipped by the moving outline.
        g.begin();
        m(6,-6); c(25,-18,45,-23,76,-21); q(119,-16,144,-5);
        c(104,-9,50,-15,6,-6);
        g.fill(0x47fffde3);
        g.begin();
        m(2,5); c(32,22,61,23,89,17); c(113,12,134,9,161,3);
        l(175,25); l(86,45); l(0,37); g.close();
        g.fill(0x45392145);
        g.restore();
        outline();
        g.stroke(0xff773f37, 1.15f);
        g.stroke(0x98ffe8b1, .48f);
        dorsal();
        face();
        highlights(phase);
        g = null;
    }

    private void wake(KoiPose fish, float phase) {
        float speed = smoothstep(.05f, .43f, fish.speed);
        if (speed == 0) return;
        for (int side = -1; side <= 1; side += 2) {
            for (int lane = 0; lane < 2; lane++) {
                float start = 10 + 26 * lane + 6 * sin(phase + side);
                float t = (35 + 8 * lane) * side;
                float end = 115 + 53 * speed + 11 * sin(beat - 1);
                g.begin();
                m(start, t * .67f);
                c(start+20,t*1.23f,86,t*1.63f,end,t*1.26f);
                int alpha = (int) ((lane == 0 ? 95 : 60) * speed);
                g.stroke((alpha << 24) | (lane == 0 ? 0x00acfff2 : 0x00ffca7b), .82f);
            }
        }
    }

    private void highlights(float phase) {
        for (int i = 0; i < 6; i++) {
            float pulse = Math.max(0, sin(phase - i * .42f));
            pulse *= pulse;
            pulse *= pulse;
            float r = 5 * pulse * pulse * pulse;
            if (r > .5f) {
                float s = 28 + i * 18;
                PaintedPond.glint(g, spine.x(s,-10), spine.y(s,-10), r);
            }
        }
    }

    private void outline() {
        g.begin();
        m(0,0);
        c(0,-10,11,-14,22,-19); c(38,-26,49,-29,66,-28);
        c(85,-27,99,-23,115,-18); c(137,-10,144,-7,157,-6);
        q(170,-6,170,0); q(170,6,157,6);
        c(144,7,137,10,115,18); c(99,23,85,27,66,28);
        c(49,29,38,26,22,19); c(11,14,0,10,0,0);
        g.close();
    }

    private void markings() {
        // A red crown, asymmetric islands on the shoulder and two broken saddles.
        g.begin();
        m(4,-2); q(3,-9,10,-10); q(14,-15,21,-11);
        c(32,-14,35,-7,30,-3); q(34,2,27,6); q(27,12,19,10);
        c(14,14,1,7,4,-2);
        m(35,-32); l(79,-33); q(81,-22,74,-19);
        c(77,-10,69,-4,63,-7); q(59,0,54,-3); c(47,1,42,-7,44,-12);
        q(34,-14,37,-20); g.close();
        m(42,31); q(42,23,47,19); q(43,13,51,10);
        c(51,4,58,8,62,4); q(67,0,73,3); q(81,-1,83,7);
        c(94,8,87,20,80,20); q(81,27,71,31); g.close();
        m(90,-27); c(88,-20,96,-16,91,-12); q(86,-7,96,-3);
        q(90,4,99,7); c(98,17,110,15,113,24);
        l(126,19); q(125,12,119,10); q(124,4,117,1);
        c(113,-1,118,-9,111,-8); q(109,-18,114,-23); g.close();
        m(123,-17); q(120,-9,128,-7); q(129,-1,138,-3);
        q(148,2,149,-11); g.close();
        m(140,12); q(137,5,144,4); q(145,-2,151,1); q(160,-1,158,9); g.close();
        wash(65,-23,65,21,0xffff5a26,0xffbc1021);
        g.stroke(0xb9a92319,.7f);
        dot(86,-10,2.2f,0xffe83416);
        dot(117,-6,1.3f,0xffd53417);
        dot(132,5,2.4f,0xffda1b17);
        dot(42,9,1.6f,0xffef4120);
    }

    private void inkMarkings() {
        // A broken cheek mask and broad ink saddles alternating across a golden back.
        g.begin();
        m(6,13); q(9,8,15,9); c(19,5,21,11,26,8); q(34,8,34,14);
        q(40,18,38,27); l(9,21); g.close();
        m(15,-20); q(17,-12,24,-10); q(27,-5,32,-8);
        c(33,-2,42,-5,43,-11); q(50,-10,49,-18); q(55,-24,48,-31); g.close();
        m(50,32); c(44,23,52,22,47,15); q(41,8,49,6); q(48,-2,56,-3);
        c(60,-8,55,-16,64,-15); q(60,-23,67,-30); l(86,-31);
        q(89,-23,82,-20); q(85,-15,78,-11); c(83,-2,73,3,68,1);
        q(64,7,70,12); c(75,21,66,21,67,31); g.close();
        m(78,28); q(75,21,82,17); c(79,9,85,6,92,7);
        q(101,2,103,10); q(109,16,103,24); g.close();
        m(95,-27); c(90,-19,101,-17,95,-10); q(91,-4,100,-3);
        q(109,4,115,-1); c(125,1,125,-6,121,-10); q(125,-14,120,-21); g.close();
        m(116,20); c(108,11,119,5,125,7); q(131,1,134,7);
        q(138,9,136,15); g.close();
        m(138,-13); q(133,-6,140,-4); c(139,2,145,3,149,1);
        q(157,9,162,5); l(162,-2); q(152,1,151,-10); g.close();
        wash(66,-25,66,25,0xff34364c,0xff0a1225);
        g.stroke(0xd5191529,.8f);
        dot(39,1,1.8f,0xff292137);
        dot(74,7,2.1f,0xff17182e);
        dot(88,-9,1.6f,0xff222136);
        dot(111,5,1.2f,0xff242138);
        dot(131,-6,1.6f,0xff292137);
    }

    private void scales() {
        // Batch alternating rows. Only the leading edges of the scales catch light.
        for (int pass = 0; pass < 2; pass++) {
            g.begin();
            for (int row = 0; row < 17; row++) {
                float s = 45 + row * 6.5f;
                float width = 25 - Math.max(0, s - 74) * .265f;
                for (int j = -4; j <= 4; j++) {
                    if (((j + 3 * row) & 1) != pass) continue;
                    float t = (j + (row % 2) * .5f) * 8;
                    if (Math.abs(t) > width + 3) continue;
                    m(s,t - 4); q(s + 10,t,s,t + 4);
                }
            }
            g.stroke(pass == 0 ? 0x7affda78 : 0x89fff7ce, .7f);
        }
        for (int i = 0; i < 38; i++) {
            float s = 23 + (i * 43) % 119;
            float t = ((i * 31) % 41 - 20) * (1 - smoothstep(77, 165, s));
            dot(s,t,.45f + (i % 5) * .13f, i % 3 == 0 ? 0xfafff7dd : 0xd4f8ac3b);
        }
    }

    private void face() {
        for (int side = -1; side <= 1; side += 2) {
            g.begin();
            m(29,20*side); q(42,17*side,42,7*side);
            g.stroke(0xffaa6148,1.1f);
            g.begin();
            m(28,19*side); q(40,16*side,40,9*side);
            g.stroke(0xdffffff4,1.1f);

            dot(18,15*side,4.35f,0xff58282a);
            dot(18,15*side,3.55f,0xffffbe49);
            dot(17.5f,15*side,2.62f,0xff061b2b);
            dot(16.6f,15*side-1,1.03f,0xffffffff);
            dot(8,6*side,1,0xff8c341a);
            g.begin();
            m(4,8*side); q(3,18*side,25,(24 + sin(beat)*1.8f)*side);
            g.stroke(0xa3412826,1.55f); g.stroke(0xffffefbf,.95f);
        }
        g.begin();
        m(4,-8); q(-1,0,4,8); q(1,0,4,-8);
        g.fill(0xff752d2a); g.stroke(0xffa4563c,.85f);
    }

    private void fin(int side, float s, float base, float length, float span) {
        float t = side * base, w = side * span;
        g.begin();
        m(s,t);
        c(s + 5,t + .78f*w,s + .55f*length,t + 1.04f*w,s + length,t + w);
        q(s + .84f*length,t + .92f*w,s + .76f*length,t + .65f*w);
        q(s + .57f*length,t + .59f*w,s + .5f*length,t + .31f*w);
        q(s + .21f*length,t + .28f*w,s,t - side*5);
        g.close();
        if (gold) wash(s,t,s+length,t+w,0xeef4751b,0x77ffd267);
        else wash(s,t,s+length,t+w,0xe5ff9940,0x5987f1e8);
        g.stroke(0xd4fff1bb,.93f);
        g.begin();
        for (int i = 1; i < 8; i++) {
            float u = i * .12f;
            m(s + 4,t);
            q(s + length*.28f,t + w*(.76f-u*.56f),
                    s + length*(.96f-u*.52f),t + w*(1-u*.71f));
        }
        g.stroke(0xbffff6cd,.64f);
    }

    private void tail(int side) {
        g.begin();
        m(157,0);
        for (int i = 0; i <= 16; i++) plume(side,0,i/16f);
        for (int i = 1; i <= 36; i++) plume(side,i/36f,1);
        l(157,0); g.close();
        if (gold) wash(160,0,255,side*27,0xe5f97918,0x63ffbf54);
        else wash(160,0,255,side*27,0xd7ffb452,0x5790ece5);
        g.stroke(0xe4ffe9aa,.95f);
        for (int pass = 0; pass < 2; pass++) {
            g.begin();
            for (int i = 1; i < 12; i++) {
                if ((i % 3 == 0) != (pass == 0)) continue;
                m(158,0);
                for (int j = 0; j <= 12; j++) plume(side,i/12f,j/12f);
            }
            g.stroke(pass == 0 ? 0xd9ffbf54 : 0xaaffffdf,pass == 0 ? .98f : .63f);
        }
    }

    private void plume(int side, float across, float along) {
        float tip = 269 - 58*across + 4*sin(beat + side) + 2.4f*sin(21*across);
        float s = 157 + (tip - 157) * along;
        float width = 4 + 30*smoothstep(157,234,s) - 9*smoothstep(233,273,s);
        width += along * 3.8f * sin(beat - s*.038f + side);
        float offset = side * (1 - across) * width;
        float x = spine.x(s,offset) - 240, y = spine.y(s,offset) - 240;
        // Foreshorten only the free membrane near the curved edge of the glass.
        // A smooth radial falloff keeps the two trailing tips in view on a tight U-turn.
        float r2 = x*x + y*y;
        if (r2 > 190*190) {
            float r = (float) Math.sqrt(r2);
            float d = (r - 190) / 47;
            float projected = 190 + 47*d / (float) Math.sqrt(1 + d*d);
            float k = 1 + (projected/r - 1) * smoothstep(157,195,s);
            x *= k;
            y *= k;
        }
        g.line(240+x,240+y);
    }

    private void dorsal() {
        float lean = 6 + sin(beat - 1.25f)*2;
        g.begin();
        m(52,0); c(63,lean,81,lean,95,lean*.86f);
        q(115,lean*.55f,130,0); q(87,-2,52,0);
        if (gold) wash(58,0,123,lean,0xdaffb13a,0x78e46d13);
        else wash(58,0,123,lean,0xb6fff9cf,0x66ffb75a);
        g.stroke(0xb17b4337,.76f);
        g.begin();
        for (int i = 0; i < 9; i++) {
            float s = 58 + i*6.6f;
            m(s,0); q(s+6,1,s+10,lean*(.86f-.1f*Math.abs(i-3)));
        }
        g.stroke(0xe0fffad7,.8f);
    }

    private static float sin(float phase) { return (float) Math.sin(phase); }
    private void m(float s,float t) { g.move(spine.x(s,t),spine.y(s,t)); }
    private void l(float s,float t) { g.line(spine.x(s,t),spine.y(s,t)); }
    private void q(float a,float b,float s,float t) {
        g.quad(spine.x(a,b),spine.y(a,b),spine.x(s,t),spine.y(s,t));
    }
    private void c(float a,float b,float c,float d,float s,float t) {
        g.cubic(spine.x(a,b),spine.y(a,b),spine.x(c,d),spine.y(c,d),spine.x(s,t),spine.y(s,t));
    }
    private void dot(float s,float t,float radius,int color) {
        g.dot(spine.x(s,t),spine.y(s,t),radius,color);
    }
    private void wash(float a,float b,float c,float d,int from,int to) {
        g.wash(spine.x(a,b),spine.y(a,b),spine.x(c,d),spine.y(c,d),from,to);
    }
}
