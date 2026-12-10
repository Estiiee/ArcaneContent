package com.estie.arcanecontent.world.skylandsahh.gen;

import com.estie.arcanecontent.world.skylandsahh.IslandRules;
import com.estie.arcanecontent.world.skylandsahh.field.MaskMath;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;

/**
 * Decides which columns are sky-island columns.
 * <p>
 * Raw input: the generator's biome source, asked for the "surface" biome of each quart (4x4 blocks) at a high
 * quart Y. That blocky yes/no grid is then smoothed (see {@link MaskMath}) into a per-block weight:
 * weight >= 0.5 means island column, and the weight also drives how islands taper off near the border.
 * A second, wider blur ("shore weights") drives the sloping shore of the ocean region.
 */
public final class BiomeColumnMask implements MaskMath.RawMask {
    private final BiomeSource source;
    private final Climate.Sampler sampler;
    private final IslandRules rules;
    private final MaskCache cache;
    
    public BiomeColumnMask(BiomeSource source, Climate.Sampler sampler, IslandRules rules, MaskCache cache) {
        this.source = source;
        this.sampler = sampler;
        this.rules = rules;
        this.cache = cache;
    }
    
    /** Raw, cached per-quart test. */
    @Override
    public boolean test(int quartX, int quartZ) {
        long key = ((long) quartX << 32) ^ (quartZ & 0xFFFFFFFFL);
        Boolean cached = cache.get(key);
        if (cached != null) return cached;
        Holder<Biome> biome = source.getNoiseBiome(quartX, rules.maskQuartY, quartZ, sampler);
        boolean result = biome != null && rules.matches(biome);
        cache.put(key, result);
        return result;
    }
    
    /** Smooth weights for a block rectangle (index = (x-minX)*sizeZ + (z-minZ)), or null if nothing is masked there. */
    public float[] weights(int minX, int minZ, int sizeX, int sizeZ) {
        return MaskMath.weights(this, rules.blurRadius, minX, minZ, sizeX, sizeZ);
    }
    
    /** Same, with the wider blur used for the shore slope. */
    public float[] shoreWeights(int minX, int minZ, int sizeX, int sizeZ) {
        return MaskMath.weights(this, rules.shoreRadius, minX, minZ, sizeX, sizeZ);
    }
    
    public float weightAt(int x, int z) {
        float[] w = weights(x, z, 1, 1);
        return w == null ? 0f : w[0];
    }
    
    public float shoreWeightAt(int x, int z) {
        float[] w = shoreWeights(x, z, 1, 1);
        return w == null ? 0f : w[0];
    }
    
    public boolean isIslandColumn(int x, int z) {
        return weightAt(x, z) >= 0.5f;
    }
}