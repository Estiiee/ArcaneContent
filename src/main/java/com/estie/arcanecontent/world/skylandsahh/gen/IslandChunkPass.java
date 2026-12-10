package com.estie.arcanecontent.world.skylandsahh.gen;

import java.util.ArrayList;
import java.util.List;
import com.estie.arcanecontent.world.skylandsahh.IslandRules;
import com.estie.arcanecontent.world.skylandsahh.field.Island;
import com.estie.arcanecontent.world.skylandsahh.field.IslandField;
import com.estie.arcanecontent.world.skylandsahh.field.MaskMath;
import com.estie.arcanecontent.world.skylandsahh.field.ShoreMath;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * Rewrites the masked columns of a chunk: wipes whatever vanilla generated, writes the ground (a sloping shore
 * that blends from the vanilla surface at the region border down to the ocean floor), the water, and then the
 * sky islands on top.
 * <p>
 * Runs at the end of the AIR carving step (see NoiseBasedChunkGeneratorMixin), so carvers/aquifers have
 * already finished. Everything goes through ChunkAccess#setBlockState so the ProtoChunk keeps its worldgen
 * heightmaps in sync (features rely on them).
 */
public final class IslandChunkPass {
    private IslandChunkPass() {}
    
    /**
     * Island list for a rectangle, keeping only islands whose centre sits comfortably inside the island region.
     * The decision is cached on the island itself.
     */
    public static List<Island> activeIslands(IslandField field, BiomeColumnMask mask, int minX, int minZ, int maxX, int maxZ) {
        List<Island> all = field.islandsIn(minX, minZ, maxX, maxZ);
        List<Island> out = new ArrayList<>(all.size());
        for (Island i : all) {
            byte state = i.maskState;
            if (state == 0) {
                state = mask.weightAt(i.cx, i.cz) >= 0.55f ? (byte) 1 : (byte) 2;
                i.maskState = state;
            }
            if (state == 1) out.add(i);
        }
        return out;
    }
    
    /** Ocean floor Y of a column deep inside the region. */
    public static int oceanFloorY(IslandField field, IslandRules rules, int x, int z, int minY, int seaLevel) {
        int floor = rules.oceanFloorY + (int) Math.round(field.floorNoise(x, z) * rules.oceanFloorNoise);
        return Math.max(minY + 2, Math.min(seaLevel - 2, floor));
    }
    
    /**
     * Top solid block of the ground in an island column: blends from the vanilla surface (shoreWeight 0.5, the region
     * border) to the ocean floor (shoreWeight 1). Shared by chunk generation and height queries so they agree.
     */
    public static int groundHeight(IslandField field, IslandRules rules, int x, int z, int vanillaTop,
                                   float shoreWeight, int minY, int maxY, int seaLevel) {
        int floor = oceanFloorY(field, rules, x, z, minY, seaLevel);
        double t = ShoreMath.t(shoreWeight, field.shoreNoise(x, z), 0.25);
        int g = ShoreMath.groundHeight(vanillaTop, floor, t);
        return Math.max(minY + 1, Math.min(maxY - 2, g));
    }
    
    public static void apply(ChunkAccess chunk, IslandField field, BiomeColumnMask mask, IslandRules rules, int seaLevel) {
        ChunkPos cp = chunk.getPos();
        int minX = cp.getMinBlockX();
        int minZ = cp.getMinBlockZ();
        
        float[] weights = mask.weights(minX, minZ, 16, 16);
        if (weights == null) return;
        boolean any = false;
        for (float w : weights) {
            if (w >= 0.5f) {
                any = true;
                break;
            }
        }
        if (!any) return;
        
        float[] shore = rules.oceanEnabled ? mask.shoreWeights(minX, minZ, 16, 16) : null;
        List<Island> islands = activeIslands(field, mask, minX, minZ, minX + 15, minZ + 15);
        
        int minY = chunk.getMinBuildHeight();
        int maxY = chunk.getMaxBuildHeight();
        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState bedrock = Blocks.BEDROCK.defaultBlockState();
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        
        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                float weight = weights[lx * 16 + lz];
                if (weight < 0.5f) continue;
                double edge = MaskMath.edge(weight);
                int wx = minX + lx;
                int wz = minZ + lz;
                
                // read the vanilla surface BEFORE clearing (clearing updates the heightmaps)
                int vanillaTop = chunk.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, lx, lz);
                BlockState vanillaSurface = chunk.getBlockState(pos.set(wx, vanillaTop, wz));
                BlockState vanillaFiller = chunk.getBlockState(pos.set(wx, vanillaTop - 1, wz));
                
                clearColumn(chunk, lx, lz, wx, wz, air, pos);
                
                if (rules.bedrockFloor) {
                    chunk.setBlockState(pos.set(wx, minY, wz), bedrock, false);
                }
                
                if (rules.oceanEnabled) {
                    float sw = shore == null ? 0f : shore[lx * 16 + lz];
                    int g = groundHeight(field, rules, wx, wz, vanillaTop, sw, minY, maxY, seaLevel);
                    boolean land = g >= seaLevel;
                    // near the border keep the vanilla surface blocks (sand, snow, ...) so the biome transition is seamless
                    boolean useVanilla = land && g >= vanillaTop - 2 && !vanillaSurface.isAir();
                    for (int y = minY + 1; y <= g; y++) {
                        int depth = g - y;
                        BlockState state;
                        if (land) {
                            if (depth == 0) state = useVanilla ? vanillaSurface : rules.top;
                            else if (depth <= 3) state = useVanilla && !vanillaFiller.isAir() ? vanillaFiller : rules.filler;
                            else state = y < 0 ? rules.deepslate : rules.stone;
                        } else {
                            state = depth < 3 ? rules.oceanFloorBlock : (y < 0 ? rules.deepslate : rules.stone);
                        }
                        chunk.setBlockState(pos.set(wx, y, wz), state, false);
                    }
                    for (int y = g + 1; y <= Math.min(seaLevel, maxY - 1); y++) {
                        chunk.setBlockState(pos.set(wx, y, wz), water, false);
                    }
                }
                
                // triples: [bottom, top, bareTop]
                int[] segs = field.columnSegments(islands, wx, wz, edge);
                for (int k = 0; k < segs.length; k += 3) {
                    int segTop = segs[k + 1];
                    boolean bare = segs[k + 2] == 1;
                    int bottom = Math.max(minY + 1, segs[k]);
                    int top = Math.min(maxY - 1, segTop);
                    for (int y = top; y >= bottom; y--) {
                        int depth = segTop - y;
                        BlockState state;
                        if (!bare && depth == 0) state = rules.top;
                        else if (!bare && depth <= 3) state = rules.filler;
                        else state = y < 0 ? rules.deepslate : rules.stone;
                        chunk.setBlockState(pos.set(wx, y, wz), state, false);
                    }
                }
            }
        }
    }
    
    private static void clearColumn(ChunkAccess chunk, int lx, int lz, int wx, int wz, BlockState air, BlockPos.MutableBlockPos pos) {
        for (int index = chunk.getSectionsCount() - 1; index >= 0; index--) {
            LevelChunkSection section = chunk.getSection(index);
            if (section.hasOnlyAir()) continue;
            int baseY = chunk.getSectionYFromSectionIndex(index) << 4;
            for (int ly = 15; ly >= 0; ly--) {
                if (!section.getBlockState(lx, ly, lz).isAir()) {
                    chunk.setBlockState(pos.set(wx, baseY + ly, wz), air, false);
                }
            }
        }
    }
}