package com.estie.arcanecontent.world.skylandsahh.gen;

import com.mojang.logging.LogUtils;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import com.estie.arcanecontent.world.skylandsahh.IslandRules;
import com.estie.arcanecontent.world.skylandsahh.field.Island;
import com.estie.arcanecontent.world.skylandsahh.field.IslandField;
import com.estie.arcanecontent.world.skylandsahh.field.MaskMath;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import org.slf4j.Logger;

/** Single entry point the mixins call into. Keeps all the logic out of mixin classes. */
public final class IslandHooks {
    private static final ResourceLocation LAYOUT_ID = new ResourceLocation("skyislands", "layout");
    private static final Map<RandomState, IslandField> FIELDS = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<RandomState, MaskCache> CACHES = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Logger LOGGER = LogUtils.getLogger();

    private IslandHooks() {}

    private static IslandField field(RandomState rs, IslandRules rules) {
        synchronized (FIELDS) {
            IslandField f = FIELDS.get(rs);
            if (f == null) {
                long seed = rs.getOrCreateRandomFactory(LAYOUT_ID).at(0, 0, 0).nextLong();
                f = new IslandField(seed, rules.settings);
                FIELDS.put(rs, f);
            }
            return f;
        }
    }

    private static BiomeColumnMask mask(NoiseBasedChunkGenerator gen, RandomState rs, IslandRules rules) {
        MaskCache cache;
        synchronized (CACHES) {
            cache = CACHES.computeIfAbsent(rs, k -> new MaskCache());
        }
        return new BiomeColumnMask(gen.getBiomeSource(), rs.sampler(), rules, cache);
    }

    // ---------------------------------------------------------------- biome source helpers

    /** For DistrictBiomeSource: true if this (surface) biome is a sky-island biome. */
    public static boolean isMaskBiome(Holder<Biome> biome) {
        IslandRules rules = IslandRules.get();
        return rules.enabled && rules.matches(biome);
    }

    /** Quart Y a biome source should sample to find the "surface" biome of a column. */
    public static int maskQuartY() {
        return IslandRules.get().maskQuartY;
    }

    /** Biome to store below the islands (the ocean), or null if disabled. */
    public static ResourceKey<Biome> underBiomeKey() {
        return IslandRules.get().underBiome;
    }

    /** Quart Y below which {@link #underBiomeKey()} applies. */
    public static int underBiomeBelowQuartY() {
        return IslandRules.get().underBiomeBelowY >> 2;
    }

    // ---------------------------------------------------------------- generation

    public static void applyToChunk(NoiseBasedChunkGenerator gen, RandomState rs, ChunkAccess chunk) {
        IslandRules rules = IslandRules.get();
        if (!rules.enabled) return;
        IslandChunkPass.apply(chunk, field(rs, rules), mask(gen, rs, rules), rules, gen.getSeaLevel());
    }

    /**
     * First free Y above the ground of an island column (honouring heightmap type: ocean-floor maps ignore water).
     * Null if the column is not an island column.
     */
    public static Integer baseHeight(NoiseBasedChunkGenerator gen, RandomState rs, int x, int z,
                                     Heightmap.Types type, LevelHeightAccessor level) {
        IslandRules rules = IslandRules.get();
        if (!rules.enabled) return null;
        BiomeColumnMask mask = mask(gen, rs, rules);
        float w = mask.weightAt(x, z);
        if (w < 0.5f) return null;
        IslandField field = field(rs, rules);
        int[] segs = field.columnSegments(IslandChunkPass.activeIslands(field, mask, x, z, x, z), x, z, MaskMath.edge(w));
        int minY = level.getMinBuildHeight();
        int maxY = level.getMaxBuildHeight();
        int h = minY;
        if (segs.length > 0) h = segs[segs.length - 2] + 1; // top of the highest segment, +1
        if (rules.oceanEnabled) {
            int sea = gen.getSeaLevel();
            h = Math.max(h, IslandChunkPass.oceanFloorY(field, rules, x, z, minY, sea) + 1);
            boolean solidOnly = type == Heightmap.Types.OCEAN_FLOOR_WG || type == Heightmap.Types.OCEAN_FLOOR;
            if (!solidOnly) h = Math.max(h, sea + 1);
        }
        return Math.min(maxY, Math.max(minY, h));
    }

    /** Block column (air / stone / water) for an island column. Null if not an island column. */
    public static NoiseColumn baseColumn(NoiseBasedChunkGenerator gen, RandomState rs, int x, int z, LevelHeightAccessor level) {
        IslandRules rules = IslandRules.get();
        if (!rules.enabled) return null;
        BiomeColumnMask mask = mask(gen, rs, rules);
        float w = mask.weightAt(x, z);
        if (w < 0.5f) return null;
        IslandField field = field(rs, rules);
        int[] segs = field.columnSegments(IslandChunkPass.activeIslands(field, mask, x, z, x, z), x, z, MaskMath.edge(w));
        int minY = level.getMinBuildHeight();
        int maxY = level.getMaxBuildHeight();
        BlockState[] states = new BlockState[maxY - minY];
        java.util.Arrays.fill(states, Blocks.AIR.defaultBlockState());
        if (rules.oceanEnabled) {
            int sea = gen.getSeaLevel();
            int floor = IslandChunkPass.oceanFloorY(field, rules, x, z, minY, sea);
            for (int y = minY + 1; y <= floor; y++) states[y - minY] = rules.stone;
            for (int y = floor + 1; y <= Math.min(sea, maxY - 1); y++) states[y - minY] = Blocks.WATER.defaultBlockState();
        }
        for (int k = 0; k < segs.length; k += 3) {
            for (int y = Math.max(minY, segs[k]); y <= Math.min(maxY - 1, segs[k + 1]); y++) {
                states[y - minY] = rules.stone;
            }
        }
        return new NoiseColumn(minY, states);
    }

    // ---------------------------------------------------------------- structures

    /**
     * True if a structure start in this chunk must be cancelled.
     * Only affects chunks whose centre is an island column. Policy:
     *  - ids in structures.blocked are always cancelled
     *  - ids in structures.skipFootprint are always allowed
     *  - everything else needs solid ground of similar height on a 5x5 grid of samples around the chunk centre,
     *    so buildings don't end up half over the void/ocean.
     */
    public static boolean suppressStructure(NoiseBasedChunkGenerator gen, RandomState rs, ChunkPos pos, ResourceLocation id) {
        IslandRules rules = IslandRules.get();
        if (!rules.enabled) return false;
        BiomeColumnMask mask = mask(gen, rs, rules);
        int cx = pos.getMinBlockX() + 8;
        int cz = pos.getMinBlockZ() + 8;
        if (mask.weightAt(cx, cz) < 0.5f) return false;

        String reason = footprintVerdict(rs, rules, mask, cx, cz, id);
        if (rules.debugStructures) {
            LOGGER.info("[skyislands] structure {} at chunk {} ({}, {}): {}", id, pos, cx, cz,
                    reason == null ? "ALLOWED" : "cancelled - " + reason);
        }
        return reason != null;
    }

    /** Null = allowed, otherwise the reason it is cancelled. */
    private static String footprintVerdict(RandomState rs, IslandRules rules, BiomeColumnMask mask, int cx, int cz, ResourceLocation id) {
        if (rules.structureBlocked(id)) return "in structures.blocked";
        if (rules.structureSkipsFootprint(id) || !rules.footprintCheck) return null;

        IslandField field = field(rs, rules);
        int r = rules.footprintRadius;
        List<Island> islands = IslandChunkPass.activeIslands(field, mask, cx - r, cz - r, cx + r, cz + r);
        float cw = mask.weightAt(cx, cz);
        int[] center = field.columnSegments(islands, cx, cz, MaskMath.edge(cw));
        if (center.length == 0) return "no ground at the start column";
        int ref = center[center.length - 2];
        int step = Math.max(1, r / 2);
        for (int dx = -r; dx <= r; dx += step) {
            for (int dz = -r; dz <= r; dz += step) {
                int px = cx + dx, pz = cz + dz;
                float pw = mask.weightAt(px, pz);
                if (pw < 0.5f) return "footprint leaves the island region at (" + dx + "," + dz + ")";
                int[] s = field.columnSegments(islands, px, pz, MaskMath.edge(pw));
                boolean ok = false;
                for (int k = 0; k < s.length; k += 3) {
                    if (Math.abs(s[k + 1] - ref) <= rules.footprintMaxDelta) {
                        ok = true;
                        break;
                    }
                }
                if (!ok) return "no level ground at footprint offset (" + dx + "," + dz + ")";
            }
        }
        return null;
    }
}
