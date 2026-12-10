package com.estie.arcanecontent.world.skylandsahh.field;

/** One floating island (anchor, satellite or spire). Pure data + precomputed trig. */
public final class Island {
    public enum Kind { ANCHOR, SATELLITE, SPIRE, PINNACLE, DEBRIS }

    public enum Archetype { CLASSIC, BOWL, CRESCENT, TERRACE }

    public final Kind kind;
    public final Archetype archetype;
    public final int cx, cy, cz;
    public final int rx, rz;
    public final double cos, sin;
    public final int plateau, cliff, hang;
    public final int hangOffX, hangOffZ, tailRx, tailRz;
    public final long seed;
    /** Conservative horizontal bounding radius (blocks). */
    public final double reach;
    public final double reach2;
    /** Side profile: thickness ~ coverage^profileExp (0.5 = round U, 1.0 = V) and how wide the top rounds off towards the rim. */
    public final double profileExp;
    public final double topWidth;
    /** Cached result of the centre-column mask test: 0 = unknown, 1 = accepted, 2 = rejected. */
    public volatile byte maskState;

    public Island(Kind kind, Archetype archetype, int cx, int cy, int cz, int rx, int rz, double rotation,
                  int plateau, int cliff, int hang, int hangOffX, int hangOffZ, int tailRx, int tailRz, long seed) {
        this.kind = kind;
        this.archetype = archetype;
        this.cx = cx;
        this.cy = cy;
        this.cz = cz;
        this.rx = rx;
        this.rz = rz;
        this.cos = Math.cos(rotation);
        this.sin = Math.sin(rotation);
        this.plateau = plateau;
        this.cliff = cliff;
        this.hang = hang;
        this.hangOffX = hangOffX;
        this.hangOffZ = hangOffZ;
        this.tailRx = Math.max(4, tailRx);
        this.tailRz = Math.max(4, tailRz);
        this.seed = seed;
        this.reach = Math.max(rx, rz) * 1.65 + 2;
        this.reach2 = reach * reach;
        this.profileExp = 0.5 + 0.5 * Noises.unit(Noises.hash(seed, 77));
        this.topWidth = 0.28 + 0.20 * Noises.unit(Noises.hash(seed, 78));
    }

    /** Rubble and pinnacles are bare rock: no grass on top. */
    public boolean bare() {
        return kind == Kind.DEBRIS || kind == Kind.PINNACLE;
    }
}
