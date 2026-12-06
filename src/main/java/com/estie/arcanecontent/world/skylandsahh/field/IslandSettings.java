package com.estie.arcanecontent.world.skylandsahh.field;

/** Plain tunables for the island field. Immutable-ish; build via {@link #defaults()} then tweak. */
public final class IslandSettings {
    /** Size of one cluster cell in blocks. */
    public int cellSize = 128;
    /** Chance that a cell contains a cluster at all (0..1). */
    public double clusterChance = 0.65;

    /** Radius range of a "standard" island before tier scaling. */
    public int minRadius = 22;
    public int maxRadius = 56;

    /** Absolute Y range for island plateaus (cluster centre Y is picked inside this range). */
    public int minY = 80;
    public int maxY = 200;
    /** Hard cap for total island thickness (plateau + cliff + hang). */
    public int maxThickness = 110;

    public int minSatellites = 2;
    public int maxSatellites = 4;
    public int maxSpires = 2;

    /** Cluster size tiers: tiny / small / medium (remainder) / large / massive. */
    public double tinyChance = 0.14;
    public double smallChance = 0.26;
    public double largeChance = 0.18;
    public double massiveChance = 0.06;
    public static final double[] TIER_SCALE = {0.5, 0.75, 1.1, 1.55, 2.3};
    public static final double MAX_TIER_SCALE = 2.3;

    /** Rising rock pinnacles on top of classic/terrace anchors. */
    public int maxPinnacles = 3;
    public int pinnacleMaxHeight = 60;
    /** Small floating rubble scattered around each cluster. */
    public int minDebris = 4;
    public int maxDebris = 10;

    public double classicWeight = 1.0;
    public double bowlWeight = 0.6;
    public double crescentWeight = 0.5;
    public double terraceWeight = 0.6;

    public static IslandSettings defaults() {
        return new IslandSettings();
    }

    /** Upper bound of how far (blocks) any island of a cluster can reach from the cluster centre. */
    public int clusterReach() {
        double anchor = maxRadius * MAX_TIER_SCALE * 1.2;
        double sat = maxRadius * 0.7;
        double orbit = anchor * 1.8 + sat;
        return (int) Math.ceil(orbit + sat * 1.5 + maxRadius * 0.4 + 24);
    }
}
