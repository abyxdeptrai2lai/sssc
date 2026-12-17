package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;

/**
 * Defensive client-side checks for clearly malformed particle and explosion
 * packets. This is not a general packet filter and leaves normal game packets
 * untouched.
 */
public final class AntiCrashV2 extends Module {
    private static volatile boolean active;

    private static final double MAX_COORDINATE = 30_000_000.0;
    private static final float MAX_PARTICLE_SPEED = 1_000_000.0f;
    private static final float MAX_PARTICLE_OFFSET = 1_000_000.0f;
    private static final int MAX_PARTICLE_COUNT = 10_000;
    private static final float MAX_EXPLOSION_RADIUS = 256.0f;
    private static final int MAX_EXPLOSION_BLOCK_COUNT = 32_768;

    public AntiCrashV2() {
        super("AntiCrash V2", "Blocks clearly malformed particle and explosion packets.", Category.MISC);
    }

    @Override
    protected void onEnable() {
        active = true;
    }

    @Override
    protected void onDisable() {
        active = false;
    }

    public static boolean isActive() {
        return active;
    }

    public static boolean isInvalidParticle(double x, double y, double z,
            float offsetX, float offsetY, float offsetZ, float speed, int count) {
        return !isFiniteCoordinate(x) || !isFiniteCoordinate(y) || !isFiniteCoordinate(z)
            || !Float.isFinite(offsetX) || !Float.isFinite(offsetY) || !Float.isFinite(offsetZ)
            || !Float.isFinite(speed)
            || Math.abs(offsetX) > MAX_PARTICLE_OFFSET
            || Math.abs(offsetY) > MAX_PARTICLE_OFFSET
            || Math.abs(offsetZ) > MAX_PARTICLE_OFFSET
            || Math.abs(speed) > MAX_PARTICLE_SPEED
            || count < 0 || count > MAX_PARTICLE_COUNT;
    }

    public static boolean isInvalidExplosion(double x, double y, double z,
            float radius, int blockCount) {
        return !isFiniteCoordinate(x) || !isFiniteCoordinate(y) || !isFiniteCoordinate(z)
            || !Float.isFinite(radius) || radius < 0.0f || radius > MAX_EXPLOSION_RADIUS
            || blockCount < 0 || blockCount > MAX_EXPLOSION_BLOCK_COUNT;
    }

    private static boolean isFiniteCoordinate(double value) {
        return Double.isFinite(value) && Math.abs(value) <= MAX_COORDINATE;
    }
}
