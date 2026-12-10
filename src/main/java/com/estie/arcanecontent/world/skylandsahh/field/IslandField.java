package com.estie.arcanecontent.world.skylandsahh.field;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Deterministic floating-island layout: a jittered grid of clusters, each with an anchor island,
 * a few satellites and optional spires. Everything is a pure function of (seed, x, z), so chunks
 * can be generated in any order on any thread.
 * <p>
 * Column sampling returns merged solid intervals [bottom, top] (inclusive), ascending.
 */
public final class IslandField {
    private static final int CACHE_LIMIT = 8192;

    private final long seed;
    private final IslandSettings s;
    private final int cellRadius;
    private final ConcurrentHashMap<Long, Island[]> clusterCache = new ConcurrentHashMap<>();

    public IslandField(long seed, IslandSettings settings) {
        this.seed = seed;
        this.s = settings;
        // cluster centres are jittered by up to cellSize*0.3 and islands reach clusterReach() from there
        int cellReach = s.clusterReach() + (int) Math.ceil(s.cellSize * 0.3);
        this.cellRadius = (int) Math.ceil(cellReach / (double) s.cellSize);
    }

    public IslandSettings settings() {
        return s;
    }

    // ------------------------------------------------------------------ layout

    /** All islands whose horizontal bounds intersect the given block rectangle (inclusive). */
    public List<Island> islandsIn(int minX, int minZ, int maxX, int maxZ) {
        int cellMinX = Math.floorDiv(minX, s.cellSize) - cellRadius;
        int cellMaxX = Math.floorDiv(maxX, s.cellSize) + cellRadius;
        int cellMinZ = Math.floorDiv(minZ, s.cellSize) - cellRadius;
        int cellMaxZ = Math.floorDiv(maxZ, s.cellSize) + cellRadius;
        List<Island> out = new ArrayList<>();
        for (int cx = cellMinX; cx <= cellMaxX; cx++) {
            for (int cz = cellMinZ; cz <= cellMaxZ; cz++) {
                for (Island isl : cluster(cx, cz)) {
                    if (isl.cx + isl.reach < minX || isl.cx - isl.reach > maxX) continue;
                    if (isl.cz + isl.reach < minZ || isl.cz - isl.reach > maxZ) continue;
                    out.add(isl);
                }
            }
        }
        return out;
    }

    private Island[] cluster(int cellX, int cellZ) {
        long key = ((long) cellX << 32) ^ (cellZ & 0xFFFFFFFFL);
        Island[] cached = clusterCache.get(key);
        if (cached != null) return cached;
        if (clusterCache.size() > CACHE_LIMIT) clusterCache.clear();
        Island[] built = buildCluster(cellX, cellZ);
        clusterCache.put(key, built);
        return built;
    }

    private Island[] buildCluster(int cellX, int cellZ) {
        long cs = Noises.hash(seed ^ 0x5A17D0C1L, cellX, cellZ);
        if (Noises.unit(Noises.hash(cs, 1)) >= s.clusterChance) return new Island[0];

        int jitter = (int) (s.cellSize * 0.3);
        int ccx = cellX * s.cellSize + s.cellSize / 2 + Noises.rangeInt(cs, 2, -jitter, jitter);
        int ccz = cellZ * s.cellSize + s.cellSize / 2 + Noises.rangeInt(cs, 3, -jitter, jitter);

        // centre height: triangular distribution so mid heights are most common
        double u = (Noises.unit(Noises.hash(cs, 4)) + Noises.unit(Noises.hash(cs, 5))) * 0.5;
        int ccy = (int) Math.round(s.minY + (s.maxY - s.minY) * u);

        // size tier: 0 tiny, 1 small, 2 medium, 3 large, 4 massive
        double t = Noises.unit(Noises.hash(cs, 6));
        double c1 = s.tinyChance;
        double c2 = c1 + s.smallChance;
        double c4 = Math.max(c2, 1.0 - s.massiveChance);
        double c3 = Math.max(c2, c4 - s.largeChance);
        int tier = t < c1 ? 0 : t < c2 ? 1 : t < c3 ? 2 : t < c4 ? 3 : 4;
        double tierScale = IslandSettings.TIER_SCALE[tier];
        boolean tiny = tier == 0, small = tier == 1, large = tier == 3, massive = tier == 4;

        Island.Archetype arch = pickArchetype(Noises.unit(Noises.hash(cs, 7)));
        if (tiny) arch = Island.Archetype.CLASSIC;
        double baseRot = Noises.range(cs, 8, 0, Math.PI * 2);

        List<Island> list = new ArrayList<>();

        // ---- anchor
        int arx = Math.max(8, (int) Math.round(Noises.range(cs, 10, s.minRadius, s.maxRadius) * tierScale));
        int arz = Math.max(8, (int) Math.round(arx * Noises.range(cs, 11, 0.72, 1.15)));
        if (arch == Island.Archetype.CRESCENT) {
            int longest = Math.max(arx, arz);
            arx = Math.max(12, (int) Math.round(longest * 1.05));
            arz = Math.max(12, (int) Math.round(longest * 0.82));
        }
        list.add(makeIsland(Island.Kind.ANCHOR, arch, ccx, ccy, ccz, arx, arz,
                baseRot + Noises.range(cs, 12, -0.45, 0.45), cs ^ 0xA11C0DEL));

        // ---- satellites
        int satMin, satMax;
        if (tiny) { satMin = 0; satMax = 1; }
        else if (small) { satMin = 1; satMax = 2; }
        else if (massive) { satMin = Math.max(2, s.minSatellites); satMax = Math.max(satMin, s.maxSatellites); }
        else { satMin = s.minSatellites; satMax = Math.max(satMin, s.maxSatellites); }
        int satCount = Noises.rangeInt(cs, 20, satMin, satMax);
        double satScale = tiny ? 0.6 : (small ? 0.8 : 1.0);
        int anchorR = Math.max(arx, arz);
        for (int i = 0; i < satCount; i++) {
            long ss = Noises.hash(cs, 100 + i);
            double angle = baseRot + (i + Noises.range(ss, 1, -0.3, 0.3)) / satCount * Math.PI * 2;
            int srx = Math.max(8, (int) Math.round(Noises.range(ss, 2, s.minRadius * 0.55, s.maxRadius * 0.7) * satScale));
            int srz = Math.max(8, (int) Math.round(srx * Noises.range(ss, 3, 0.7, 1.15)));
            double orbit = anchorR * Noises.range(ss, 4, 1.25, 1.8) + Math.max(srx, srz);
            int sx = ccx + (int) Math.round(Math.cos(angle) * orbit);
            int sz = ccz + (int) Math.round(Math.sin(angle) * orbit);
            int sy = clampY(ccy + Noises.rangeInt(ss, 5, -26, 16));
            list.add(makeIsland(Island.Kind.SATELLITE, arch, sx, sy, sz, srx, srz,
                    Noises.range(ss, 6, 0, Math.PI * 2), ss));
        }

        // ---- hanging spires (not on the small tiers)
        int spireCount = (tiny || small) ? 0 : Noises.rangeInt(cs, 30, 0, s.maxSpires);
        for (int i = 0; i < spireCount; i++) {
            long ss = Noises.hash(cs, 200 + i);
            double angle = baseRot + Noises.range(ss, 1, 0, Math.PI * 2);
            double orbit = anchorR * Noises.range(ss, 2, 1.1, 2.0);
            int srx = Noises.rangeInt(ss, 3, 7, 12);
            int srz = Noises.rangeInt(ss, 4, 7, 13);
            int sx = ccx + (int) Math.round(Math.cos(angle) * orbit);
            int sz = ccz + (int) Math.round(Math.sin(angle) * orbit);
            int sy = clampY(ccy + Noises.rangeInt(ss, 5, -10, 34));
            list.add(makeSpire(arch, sx, sy, sz, srx, srz, Noises.range(ss, 6, 0, Math.PI * 2), ss));
        }

        // ---- rising pinnacles (medium and up, on anchors with a flat-ish top)
        if (tier >= 2 && (arch == Island.Archetype.CLASSIC || arch == Island.Archetype.TERRACE)) {
            Island anchor = list.get(0);
            int maxPin = s.maxPinnacles + (large ? 1 : 0) + (massive ? 2 : 0);
            int pinCount = maxPin <= 0 ? 0 : Noises.rangeInt(cs, 40, massive ? 1 : 0, maxPin);
            double hScale = massive ? 1.6 : (large ? 1.25 : 1.0);
            int rMax = massive ? 24 : (large ? 17 : 12);
            for (int i = 0; i < pinCount; i++) {
                long ss = Noises.hash(cs, 300 + i);
                double a = Noises.range(ss, 1, 0, Math.PI * 2);
                double frac = Noises.range(ss, 2, 0.0, 0.45);
                int px = ccx + (int) Math.round(Math.cos(a) * frac * Math.min(arx, arz));
                int pz = ccz + (int) Math.round(Math.sin(a) * frac * Math.min(arx, arz));
                int pr = Noises.rangeInt(ss, 3, 6, rMax);
                int ph = (int) Math.round(Noises.range(ss, 4, Math.min(26, s.pinnacleMaxHeight), s.pinnacleMaxHeight) * hScale);
                list.add(new Island(Island.Kind.PINNACLE, arch, px, anchor.cy, pz, pr,
                        Math.max(5, (int) Math.round(pr * Noises.range(ss, 5, 0.8, 1.2))),
                        Noises.range(ss, 6, 0, Math.PI * 2), ph, 0, 0, 0, 0, pr, pr, ss));
            }
        }

        // ---- floating rubble
        int dMin = tiny ? 1 : (small ? 2 : s.minDebris);
        int dMax = tiny ? 3 : (small ? 5 : (massive ? (int) Math.round(s.maxDebris * 1.5) : s.maxDebris));
        int debris = dMax <= 0 ? 0 : Noises.rangeInt(cs, 50, Math.min(dMin, dMax), Math.max(dMin, dMax));
        for (int i = 0; i < debris; i++) {
            long ss = Noises.hash(cs, 400 + i);
            double a = Noises.range(ss, 1, 0, Math.PI * 2);
            double dist = anchorR * Noises.range(ss, 2, 0.9, 2.6);
            int dx = ccx + (int) Math.round(Math.cos(a) * dist);
            int dz = ccz + (int) Math.round(Math.sin(a) * dist);
            int dy = Math.max(s.minY - 30, Math.min(s.maxY + 50, ccy + Noises.rangeInt(ss, 3, -45, 55)));
            int dr = Noises.rangeInt(ss, 4, 3, 9);
            int half = Noises.rangeInt(ss, 5, 2, 6);
            list.add(new Island(Island.Kind.DEBRIS, Island.Archetype.CLASSIC, dx, dy, dz, dr,
                    Math.max(3, (int) Math.round(dr * Noises.range(ss, 6, 0.55, 1.2))),
                    Noises.range(ss, 7, 0, Math.PI * 2), half, 0, 0, 0, 0, dr, dr, ss));
        }
        return list.toArray(new Island[0]);
    }

    private int clampY(int y) {
        return Math.max(s.minY, Math.min(s.maxY, y));
    }

    private Island.Archetype pickArchetype(double roll) {
        double total = s.classicWeight + s.bowlWeight + s.crescentWeight + s.terraceWeight;
        if (total <= 0) return Island.Archetype.CLASSIC;
        double r = roll * total;
        if ((r -= s.classicWeight) < 0) return Island.Archetype.CLASSIC;
        if ((r -= s.bowlWeight) < 0) return Island.Archetype.BOWL;
        if ((r -= s.crescentWeight) < 0) return Island.Archetype.CRESCENT;
        return Island.Archetype.TERRACE;
    }

    private Island makeIsland(Island.Kind kind, Island.Archetype arch, int x, int y, int z, int rx, int rz,
                              double rot, long seed) {
        double avg = (rx + rz) * 0.5;
        int plateau = (int) Math.round(Math.max(5, avg * 0.12 + Noises.range(seed, 40, 3, 8)));
        int cliff = (int) Math.round(Math.max(8, avg * 0.16 + Noises.range(seed, 41, 5, 13)));
        int hang = (int) Math.round(Math.max(12, Math.max(rx, rz) * 0.7 + Noises.range(seed, 42, 8, 28)));
        if (kind == Island.Kind.SATELLITE) {
            plateau = (int) Math.round(Noises.range(seed, 40, 6, 11));
            cliff = (int) Math.round(Noises.range(seed, 41, 12, 20));
            hang = (int) Math.round(Math.max(18, Math.max(rx, rz) * Noises.range(seed, 42, 0.7, 1.05)));
        }
        if (arch == Island.Archetype.CRESCENT) {
            plateau = Math.max(6, (int) Math.round(plateau * 0.4));
            cliff = Math.max(12, (int) Math.round(cliff * 0.6));
            hang = Math.max(16, (int) Math.round(hang * 0.55));
        }
        int[] capped = capThickness(plateau, cliff, hang, s.maxThickness);
        int offX = Noises.rangeInt(seed, 43, -rx / 4, rx / 4);
        int offZ = Noises.rangeInt(seed, 44, -rz / 4, rz / 4);
        int tailRx = (int) Math.round(rx * Noises.range(seed, 45, 0.34, 0.58));
        int tailRz = (int) Math.round(rz * Noises.range(seed, 46, 0.34, 0.58));
        return new Island(kind, arch, x, y, z, rx, rz, rot, capped[0], capped[1], capped[2],
                offX, offZ, tailRx, tailRz, seed);
    }

    private Island makeSpire(Island.Archetype arch, int x, int y, int z, int rx, int rz, double rot, long seed) {
        int plateau = Noises.rangeInt(seed, 40, 3, 6);
        int cliff = Noises.rangeInt(seed, 41, 10, 16);
        int hang = Noises.rangeInt(seed, 42, 30, 60);
        int[] capped = capThickness(plateau, cliff, hang, s.maxThickness);
        return new Island(Island.Kind.SPIRE, Island.Archetype.CLASSIC, x, y, z, rx, rz, rot,
                capped[0], capped[1], capped[2], 0, 0, Math.max(6, rx / 2), Math.max(6, rz / 2), seed);
    }

    private static int[] capThickness(int plateau, int cliff, int hang, int cap) {
        int total = plateau + cliff + hang;
        if (total <= cap) return new int[]{plateau, cliff, hang};
        double k = (double) cap / total;
        return new int[]{
                Math.max(3, (int) Math.floor(plateau * k)),
                Math.max(6, (int) Math.floor(cliff * k)),
                Math.max(8, (int) Math.floor(hang * k))};
    }

    // ------------------------------------------------------------------ column sampling

    /**
     * Solid interval of one island at (x, z). Returns false if the island does not cover the column.
     * out[0] = bottom (inclusive), out[1] = top (inclusive), out[2] = 1 if the top is bare rock (no grass).
     */
    public boolean sampleIsland(Island i, int x, int z, double edge, int[] out) {
        double dx0 = x - i.cx, dz0 = z - i.cz;
        if (dx0 * dx0 + dz0 * dz0 > i.reach2) return false;
        out[2] = i.bare() ? 1 : 0;
        if (i.kind == Island.Kind.DEBRIS) return sampleDebris(i, x, z, out);
        if (i.kind == Island.Kind.PINNACLE) return samplePinnacle(i, x, z, out);

        // domain warp: pushes the outline around at a scale much larger than the edge wobble
        double warp = 0.22 * Math.min(i.rx, i.rz);
        double wx = x + warp * Noises.fbm2(i.seed + 11, x * 0.018, z * 0.018, 3, 0.5);
        double wz = z + warp * Noises.fbm2(i.seed + 12, x * 0.018 + 50, z * 0.018 + 50, 3, 0.5);
        double dx = wx - i.cx, dz = wz - i.cz;

        double lx = dx * i.cos + dz * i.sin;
        double lz = dz * i.cos - dx * i.sin;
        double nx = lx / i.rx, nz = lz / i.rz;
        double r = Math.sqrt(nx * nx + nz * nz);
        double ux = r < 1e-6 ? 1 : nx / r, uz = r < 1e-6 ? 0 : nz / r;

        // lobes (low freq by direction) + scallops (higher freq) + a little world-space wear
        double wob = 1.0
                + 0.20 * Noises.fbm2(i.seed + 1, ux * 2.4 + 7, uz * 2.4 + 3, 2, 0.5)
                + 0.08 * Noises.fbm2(i.seed + 5, ux * 6.0 + 1, uz * 6.0 + 9, 2, 0.5)
                + 0.05 * Noises.fbm2(i.seed + 2, x * 0.045, z * 0.045, 2, 0.5);
        double q = r / wob;
        double cov = 1.0 - q * q;

        double crater = 0;
        switch (i.archetype) {
            case BOWL -> crater = Math.max(0, 1.0 - (r / (0.5 * wob)) * (r / (0.5 * wob)));
            case CRESCENT -> {
                double bx = (nx - 0.5) / 0.62, bz = nz / 0.62;
                double bite = 1.0 - (bx * bx + bz * bz);
                if (bite > 0) cov -= bite * 1.5;
            }
            default -> {}
        }
        // taper towards the edge of the island mask: 1 = well inside, 0 = on the border
        cov -= (1.0 - edge) * 1.1;
        if (cov <= 0.02) return false;

        // the top rounds off gradually towards the rim (dome-like), while the middle stays flat
        double fall = Noises.smooth(cov / i.topWidth);
        double surf = Noises.fbm2(i.seed + 3, x * 0.03, z * 0.03, 3, 0.5) * 2.2 * Noises.smooth(cov / 0.4);

        double top = i.plateau * fall + surf;
        switch (i.archetype) {
            case BOWL -> {
                double rim = Math.max(0, 1.0 - Math.abs(r / wob - 0.55) / 0.22);
                top += rim * i.plateau * 0.35 - crater * i.plateau * 0.9;
            }
            case TERRACE -> {
                double step = Math.floor(cov * 3.0) / 3.0;
                top = i.plateau * (0.35 + 0.65 * Noises.smooth(step + 0.2)) * fall + surf * 0.5;
            }
            default -> {}
        }
        int topY = i.cy + (int) Math.round(top);

        // underbelly: thickness narrows continuously towards the rim (V for exp 1.0, round U for exp 0.5),
        // plus an offset conical tail. No vertical rim wall.
        double body = i.cliff * 2.0 * Math.pow(cov, i.profileExp);
        double tx = (lx - i.hangOffX) / i.tailRx, tz = (lz - i.hangOffZ) / i.tailRz;
        double tcov = 1.0 - tx * tx - tz * tz;
        double hangDepth = 0;
        if (tcov > 0) {
            double n = Noises.fbm2(i.seed + 4, x * 0.06, z * 0.06, 2, 0.5) * 0.5 + 0.5;
            hangDepth = i.hang * Math.pow(tcov, 1.3) * (0.82 + 0.36 * n);
        }
        int thickness = Math.min(s.maxThickness, Math.max(3, (int) Math.round(body + hangDepth + 3)));
        out[0] = topY - thickness + 1;
        out[1] = topY;
        return true;
    }

    /** Jagged rock needle rising from an island's plateau. plateau = height, rx/rz = base radii. */
    private boolean samplePinnacle(Island i, int x, int z, int[] out) {
        double dx = x - i.cx, dz = z - i.cz;
        double lx = dx * i.cos + dz * i.sin, lz = dz * i.cos - dx * i.sin;
        double nx = lx / i.rx, nz = lz / i.rz;
        double r = Math.sqrt(nx * nx + nz * nz);
        double ux = r < 1e-6 ? 1 : nx / r, uz = r < 1e-6 ? 0 : nz / r;
        double wob = 1.0 + 0.18 * Noises.fbm2(i.seed + 1, ux * 3.0 + 7, uz * 3.0 + 3, 2, 0.5);
        double cov = 1.0 - (r / wob) * (r / wob);
        if (cov <= 0.03) return false;
        double jag = Noises.fbm2(i.seed + 5, x * 0.22, z * 0.22, 2, 0.5) * 2.5 * cov;
        double h = i.plateau * Math.pow(cov, 0.85) + jag;
        out[0] = i.cy - 2; // sinks into the host plateau so the union is one solid piece
        out[1] = i.cy + (int) Math.round(h);
        return out[1] >= out[0];
    }

    /** Small irregular floating rock. plateau = half height. */
    private boolean sampleDebris(Island i, int x, int z, int[] out) {
        double dx = x - i.cx, dz = z - i.cz;
        double lx = dx * i.cos + dz * i.sin, lz = dz * i.cos - dx * i.sin;
        double nx = lx / i.rx, nz = lz / i.rz;
        double r = Math.sqrt(nx * nx + nz * nz);
        double ux = r < 1e-6 ? 1 : nx / r, uz = r < 1e-6 ? 0 : nz / r;
        double wob = 1.0 + 0.3 * Noises.fbm2(i.seed + 1, ux * 2.0 + 7, uz * 2.0 + 3, 2, 0.5);
        double cov = 1.0 - (r / wob) * (r / wob);
        if (cov <= 0.06) return false;
        double half = i.plateau * Math.sqrt(cov);
        double chip = Noises.fbm2(i.seed + 3, x * 0.15, z * 0.15, 2, 0.5) * 1.5;
        out[1] = i.cy + (int) Math.round(half * 0.6 + chip);
        out[0] = i.cy - (int) Math.round(half * 1.3 + 1 + Math.abs(chip));
        return out[1] >= out[0];
    }

    /**
     * Merged solid intervals for a column, from a pre-filtered island list.
     * Result is a flat array of triples [bottom, top, bareTop(0/1), ...] ascending, or an empty array.
     * bareTop = 1 when the island that provides the segment's top is bare rock (no grass).
     */
    public int[] columnSegments(List<Island> islands, int x, int z) {
        return columnSegments(islands, x, z, 1.0);
    }

    /** edge in [0,1]: 1 well inside the island region, 0 on its border (islands shrink away towards 0). */
    public int[] columnSegments(List<Island> islands, int x, int z, double edge) {
        int[] tmp = new int[3];
        int[] buf = null;
        int n = 0;
        for (Island isl : islands) {
            if (!sampleIsland(isl, x, z, edge, tmp)) continue;
            if (buf == null) buf = new int[18];
            if (n + 3 > buf.length) buf = java.util.Arrays.copyOf(buf, buf.length * 2);
            buf[n++] = tmp[0];
            buf[n++] = tmp[1];
            buf[n++] = tmp[2];
        }
        if (n == 0) return EMPTY;
        // insertion sort by bottom (n is tiny)
        for (int a = 3; a < n; a += 3) {
            int b0 = buf[a], t0 = buf[a + 1], f0 = buf[a + 2], k = a - 3;
            while (k >= 0 && buf[k] > b0) {
                buf[k + 3] = buf[k];
                buf[k + 4] = buf[k + 1];
                buf[k + 5] = buf[k + 2];
                k -= 3;
            }
            buf[k + 3] = b0;
            buf[k + 4] = t0;
            buf[k + 5] = f0;
        }
        int w = 0;
        for (int a = 0; a < n; a += 3) {
            if (w > 0 && buf[a] <= buf[w - 2] + 1) {
                if (buf[a + 1] > buf[w - 2]) {
                    buf[w - 2] = buf[a + 1];
                    buf[w - 1] = buf[a + 2];
                }
            } else {
                buf[w++] = buf[a];
                buf[w++] = buf[a + 1];
                buf[w++] = buf[a + 2];
            }
        }
        return java.util.Arrays.copyOf(buf, w);
    }

    /** Smooth [-1,1] noise that wobbles the shoreline slope, shared by chunk generation and height queries. */
    public double shoreNoise(int x, int z) {
        return Noises.fbm2(seed ^ 0x5408E5L, x * 0.035, z * 0.035, 3, 0.5);
    }

    /** Smooth [-1,1] noise for the ocean floor, shared by chunk generation and height queries. */
    public double floorNoise(int x, int z) {
        return Noises.fbm2(seed ^ 0x0CEA4F100L, x * 0.015, z * 0.015, 3, 0.5);
    }

    private static final int[] EMPTY = new int[0];
}
