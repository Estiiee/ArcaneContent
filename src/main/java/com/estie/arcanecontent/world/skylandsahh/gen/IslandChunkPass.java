package com.estie.arcanecontent.world.skylandsahh.gen;

import java.util.ArrayList;
import java.util.List;
import com.estie.arcanecontent.world.skylandsahh.IslandRules;
import com.estie.arcanecontent.world.skylandsahh.field.Island;
import com.estie.arcanecontent.world.skylandsahh.field.IslandField;
import com.estie.arcanecontent.world.skylandsahh.field.MaskMath;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;

/**
 * Rewrites the masked columns of a chunk: wipes whatever vanilla generated, writes an ocean (optional)
 * and then the sky islands on top.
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

    /** Ocean floor Y of a column (also used by height queries). */
    public static int oceanFloorY(IslandField field, IslandRules rules, int x, int z, int minY, int seaLevel) {
        int floor = rules.oceanFloorY + (int) Math.round(field.floorNoise(x, z) * rules.oceanFloorNoise);
        return Math.max(minY + 2, Math.min(seaLevel - 2, floor));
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

                clearColumn(chunk, lx, lz, wx, wz, air, pos);

                if (rules.oceanEnabled) {
                    int floor = oceanFloorY(field, rules, wx, wz, minY, seaLevel);
                    for (int y = minY + 1; y <= floor; y++) {
                        int depth = floor - y;
                        BlockState state = depth < 3 ? rules.oceanFloorBlock : (y < 0 ? rules.deepslate : rules.stone);
                        chunk.setBlockState(pos.set(wx, y, wz), state, false);
                    }
                    for (int y = floor + 1; y <= Math.min(seaLevel, maxY - 1); y++) {
                        chunk.setBlockState(pos.set(wx, y, wz), water, false);
                    }
                    if (rules.bedrockFloor) chunk.setBlockState(pos.set(wx, minY, wz), bedrock, false);
                } else if (rules.bedrockFloor) {
                    chunk.setBlockState(pos.set(wx, minY, wz), bedrock, false);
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
