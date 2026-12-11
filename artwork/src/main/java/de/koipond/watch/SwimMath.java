package de.koipond.watch;

/** Scalar interpolation used by the body curve and the painted markings. */
final class SwimMath {
    private SwimMath() {}

    static float clamp(float value, float lo, float hi) {
        return Math.max(lo, Math.min(hi, value));
    }

    static float smoothstep(float lo, float hi, float value) {
        float t = clamp((value - lo) / (hi - lo), 0, 1);
        return t * t * (3 - 2 * t);
    }
}
