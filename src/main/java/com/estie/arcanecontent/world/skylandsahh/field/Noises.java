package com.estie.arcanecontent.world.skylandsahh.field;

/**
 * Small deterministic hash + value-noise toolkit. No Minecraft dependencies so the whole
 * island field can be unit-tested / previewed outside the game.
 */
public final class Noises {
    private Noises() {}

    private static long mix64(long z) {
        z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
        z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
        return z ^ (z >>> 31);
    }

    public static long hash(long seed, int x, int z) {
        long h = mix64(seed + x * 0x9E3779B97F4A7C15L);
        return mix64(h + z * 0xD1B54A32D192ED03L);
    }

    public static long hash(long seed, long salt) {
        return mix64(seed ^ mix64(salt * 0x9E3779B97F4A7C15L + 0x632BE59BD9B4E019L));
    }

    /** Uniform [0,1). */
    public static double unit(long h) {
        return (h >>> 11) * 0x1.0p-53;
    }

    /** Uniform in [lo, hi). Salted so one seed yields many independent values. */
    public static double range(long seed, int salt, double lo, double hi) {
        return lo + (hi - lo) * unit(hash(seed, salt));
    }

    public static int rangeInt(long seed, int salt, int lo, int hiInclusive) {
        if (hiInclusive <= lo) return lo;
        return lo + (int) Math.floor(unit(hash(seed, salt)) * (hiInclusive - lo + 1));
    }

    private static double lattice(long seed, int x, int z) {
        return unit(hash(seed, x, z)) * 2.0 - 1.0;
    }

    private static double fade(double t) {
        return t * t * t * (t * (t * 6.0 - 15.0) + 10.0);
    }

    private static double lerp(double t, double a, double b) {
        return a + (b - a) * t;
    }

    /** Value noise in [-1, 1]. */
    public static double value2(long seed, double x, double z) {
        int x0 = (int) Math.floor(x), z0 = (int) Math.floor(z);
        double tx = fade(x - x0), tz = fade(z - z0);
        double a = lerp(tx, lattice(seed, x0, z0), lattice(seed, x0 + 1, z0));
        double b = lerp(tx, lattice(seed, x0, z0 + 1), lattice(seed, x0 + 1, z0 + 1));
        return lerp(tz, a, b);
    }

    /** Fractal value noise, normalised to roughly [-1, 1]. */
    public static double fbm2(long seed, double x, double z, int octaves, double gain) {
        double sum = 0, amp = 1, norm = 0, freq = 1;
        for (int i = 0; i < octaves; i++) {
            sum += value2(seed + i * 7919L, x * freq, z * freq) * amp;
            norm += amp;
            amp *= gain;
            freq *= 2.0;
        }
        return sum / norm;
    }

    public static double clamp01(double v) {
        return v < 0 ? 0 : (v > 1 ? 1 : v);
    }

    public static double smooth(double t) {
        t = clamp01(t);
        return t * t * (3.0 - 2.0 * t);
    }
}
