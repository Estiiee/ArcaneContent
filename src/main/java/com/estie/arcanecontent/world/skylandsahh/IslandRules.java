package com.estie.arcanecontent.world.skylandsahh;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import com.estie.arcanecontent.world.skylandsahh.field.IslandSettings;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.registries.ForgeRegistries;

/** Resolved, immutable snapshot of the config (biome predicates, block states, settings). */
public final class IslandRules {
    private static volatile IslandRules cached;
    
    public final boolean enabled;
    public final IslandSettings settings;
    public final int maskQuartY;
    public final boolean bedrockFloor;
    public final int blurRadius;
    public final boolean debugStructures;
    public final BlockState top, filler, stone, deepslate;
    
    public final boolean oceanEnabled;
    public final int oceanFloorY, oceanFloorNoise, underBiomeBelowY;
    public final BlockState oceanFloorBlock;
    /** Null when disabled. */
    public final ResourceKey<Biome> underBiome;
    
    public enum FootprintMode { FULL, CENTER, OFF }
    
    public final FootprintMode footprintMode;
    public final int shoreRadius;
    public final int footprintRadius, footprintMaxDelta;
    
    private final Set<ResourceLocation> biomeIds = new HashSet<>();
    private final List<TagKey<Biome>> biomeTags = new ArrayList<>();
    private final Set<ResourceLocation> blockedStructures = new HashSet<>();
    private final Set<ResourceLocation> skipFootprintStructures = new HashSet<>();
    private final Set<ResourceLocation> centerOnlyStructures = new HashSet<>();
    
    private IslandRules() {
        this.enabled = SkyIslandsConfig.ENABLED.get();
        this.settings = SkyIslandsConfig.readSettings();
        this.maskQuartY = SkyIslandsConfig.MASK_SAMPLE_QUART_Y.get();
        this.bedrockFloor = SkyIslandsConfig.BEDROCK_FLOOR.get();
        this.blurRadius = SkyIslandsConfig.MASK_BLUR_RADIUS.get();
        this.debugStructures = SkyIslandsConfig.DEBUG_STRUCTURES.get();
        this.top = block(SkyIslandsConfig.TOP_BLOCK.get(), Blocks.GRASS_BLOCK);
        this.filler = block(SkyIslandsConfig.FILLER_BLOCK.get(), Blocks.DIRT);
        this.stone = block(SkyIslandsConfig.STONE_BLOCK.get(), Blocks.STONE);
        this.deepslate = block(SkyIslandsConfig.DEEPSLATE_BLOCK.get(), Blocks.DEEPSLATE);
        
        this.oceanEnabled = SkyIslandsConfig.OCEAN_ENABLED.get();
        this.oceanFloorY = SkyIslandsConfig.OCEAN_FLOOR_Y.get();
        this.oceanFloorNoise = SkyIslandsConfig.OCEAN_FLOOR_NOISE.get();
        this.oceanFloorBlock = block(SkyIslandsConfig.OCEAN_FLOOR_BLOCK.get(), Blocks.GRAVEL);
        this.underBiomeBelowY = SkyIslandsConfig.OCEAN_UNDER_BIOME_BELOW_Y.get();
        String under = SkyIslandsConfig.OCEAN_UNDER_BIOME.get().trim();
        this.underBiome = (!oceanEnabled || under.isEmpty()) ? null
                : ResourceKey.create(Registries.BIOME, new ResourceLocation(under));
        
        this.footprintMode = FootprintMode.valueOf(SkyIslandsConfig.FOOTPRINT_MODE.get().toUpperCase(java.util.Locale.ROOT));
        this.shoreRadius = SkyIslandsConfig.OCEAN_SHORE_RADIUS.get();
        this.footprintRadius = SkyIslandsConfig.FOOTPRINT_RADIUS.get();
        this.footprintMaxDelta = SkyIslandsConfig.FOOTPRINT_MAX_DELTA.get();
        
        for (String s : SkyIslandsConfig.MASK_BIOMES.get()) {
            if (s.startsWith("#")) {
                biomeTags.add(TagKey.create(Registries.BIOME, new ResourceLocation(s.substring(1))));
            } else {
                biomeIds.add(new ResourceLocation(s));
            }
        }
        for (String s : SkyIslandsConfig.STRUCT_BLOCKED.get()) blockedStructures.add(new ResourceLocation(s));
        for (String s : SkyIslandsConfig.STRUCT_SKIP_FOOTPRINT.get()) skipFootprintStructures.add(new ResourceLocation(s));
        for (String s : SkyIslandsConfig.STRUCT_CENTER_ONLY.get()) centerOnlyStructures.add(new ResourceLocation(s));
    }
    
    private static BlockState block(String id, Block fallback) {
        Block b = ForgeRegistries.BLOCKS.getValue(new ResourceLocation(id));
        return (b == null ? fallback : b).defaultBlockState();
    }
    
    public static IslandRules get() {
        IslandRules r = cached;
        if (r == null) {
            synchronized (IslandRules.class) {
                if (cached == null) cached = new IslandRules();
                r = cached;
            }
        }
        return r;
    }
    
    /** Is this biome one of the configured sky-island biomes? */
    public boolean matches(Holder<Biome> biome) {
        if (biome == null) return false;
        if (!biomeIds.isEmpty() && biome.unwrapKey().map(k -> biomeIds.contains(k.location())).orElse(false)) return true;
        for (TagKey<Biome> tag : biomeTags) {
            if (biome.is(tag)) return true;
        }
        return false;
    }
    
    public boolean structureBlocked(ResourceLocation id) {
        return id != null && blockedStructures.contains(id);
    }
    
    public boolean structureSkipsFootprint(ResourceLocation id) {
        return id != null && skipFootprintStructures.contains(id);
    }
    
    /** Effective footprint mode for one structure: per-structure lists win over the global mode. */
    public FootprintMode footprintModeFor(ResourceLocation id) {
        if (id != null && skipFootprintStructures.contains(id)) return FootprintMode.OFF;
        if (id != null && centerOnlyStructures.contains(id)) return FootprintMode.CENTER;
        return footprintMode;
    }
}