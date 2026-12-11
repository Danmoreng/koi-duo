package de.koipond.watch;

import static de.koipond.watch.SwimMath.clamp;
import static de.koipond.watch.SwimMath.smoothstep;

/**
 * An arc-length spine in dial units. Distances run backwards from the mouth, with
 * positive offsets on the fish's right. Only the tangent changes as the fish bends.
 */
final class KoiSpine {
    private static final int STEP = 5, COUNT = 61;
    private final float[] x = new float[COUNT], y = new float[COUNT];
    private final float[] nx = new float[COUNT], ny = new float[COUNT];

    /** Each pose is determined entirely by its position in the swim cycle. */
    void orbit(KoiPose fish, float radius) {
        x[0] = PaintedPond.project(fish.mouthX());
        y[0] = PaintedPond.project(fish.mouthZ());
        nx[0] = -(float) Math.sin(fish.heading);
        ny[0] = (float) Math.cos(fish.heading);
        float amplitude = fish.swimAmplitude * 2.35f;
        for (int i = 1; i < COUNT; i++) {
            float s = i * STEP;
            // The first 19 units form the snout. The body then follows the orbit.
            float direction = fish.heading - Math.max(0, s - 19) / radius;
            float wave = amplitude * smoothstep(28, 223, s) * (float) Math.sin(fish.swimPhase - .029f * s);
            nx[i] = -(float) Math.sin(direction + wave);
            ny[i] = (float) Math.cos(direction + wave);
            float dx = -(ny[i-1] + ny[i]), dy = nx[i-1] + nx[i];
            float step = STEP / (float) Math.hypot(dx, dy);
            x[i] = x[i-1] + step * dx;
            y[i] = y[i-1] + step * dy;
        }
    }

    private float sample(float[] axis, float[] normal, float distance, float offset) {
        float u = clamp(distance / STEP, 0, COUNT - 1);
        int i = Math.min((int) u, COUNT - 2);
        float a = axis[i] + offset * normal[i];
        float b = axis[i+1] + offset * normal[i+1];
        return a + (b - a) * (u - i);
    }
    float x(float distance, float offset) { return sample(x, nx, distance, offset); }
    float y(float distance, float offset) { return sample(y, ny, distance, offset); }
}
