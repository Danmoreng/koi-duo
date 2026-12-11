package de.koipond.watch;

/** Position in pond units, orientation in radians and swim parameters for one frame. */
final class KoiPose {
    static final float MOUTH_OFFSET = .837f * .86f;

    float x, z, heading;
    float swimPhase, swimAmplitude, effort, speed;

    float mouthX() { return x + (float) Math.cos(heading) * MOUTH_OFFSET; }
    float mouthZ() { return z + (float) Math.sin(heading) * MOUTH_OFFSET; }
}
