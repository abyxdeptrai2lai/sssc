package abyss.client.module.pack;

import abyss.client.Category;
import abyss.client.module.Module;

/**
 * Standalone FOV module ported from the imported ThunderHack source.
 * Kept separate from Zoom to avoid replacing the existing module.
 */
public final class FOVV2 extends Module {
    private static FOVV2 instance;
    private double fov = 120.0;

    public FOVV2() {
        super("FOV V2", "Overrides the game field of view while enabled.", Category.MISC);
        instance = this;
    }

    public static FOVV2 getInstance() {
        return instance;
    }

    public double getFov() {
        return Math.max(30.0, Math.min(170.0, fov));
    }

    public void setFov(double fov) {
        this.fov = Math.max(30.0, Math.min(170.0, fov));
    }
}
