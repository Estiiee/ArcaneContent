package com.estie.arcanecontent.world.skylandsahh.field;

/**
 * Height profile of the shore between vanilla terrain and the island-region ocean.
 * Pure maths (no Minecraft types) so it can be previewed outside the game.
 * <p>
 * shoreWeight comes from a wide blur of the island mask: 0.5 on the border, 1.0 about `shoreRadius` quarts inside.
 * The ground height blends from the vanilla surface (at the border) to the ocean floor (deep inside) along an
 * S-curve, with a noise wobble that is strongest mid-slope and vanishes at both ends (so it stays continuous).
 */
public final class ShoreMath {
    private ShoreMath() {}
    
    /** 0 = vanilla ground, 1 = ocean floor. */
    public static double t(double shoreWeight, double noise, double wobble) {
        double s = Noises.clamp01((shoreWeight - 0.5) * 2.0);
        s = Noises.clamp01(s + wobble * noise * 4.0 * s * (1.0 - s));
        //half linear, half S-curve: a long cone-like slope that still rounds off at both ends
        return 0.5 * s + 0.5 * Noises.smooth(s);
    }
    
    public static int groundHeight(int vanillaTop, int floorY, double t) {
        return (int) Math.round(vanillaTop + (floorY - vanillaTop) * t);
    }
}