package com.estie.arcanecontent.world.skylandsahh;

import java.util.List;
import com.estie.arcanecontent.world.skylandsahh.field.IslandSettings;
import net.minecraftforge.common.ForgeConfigSpec;

/** Forge COMMON config. Register with: ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, SkyIslandsConfig.SPEC); */
public final class SkyIslandsConfig {
    public static final ForgeConfigSpec SPEC;
    
    static final ForgeConfigSpec.BooleanValue ENABLED;
    static final ForgeConfigSpec.ConfigValue<List<? extends String>> MASK_BIOMES;
    static final ForgeConfigSpec.IntValue MASK_SAMPLE_QUART_Y;
    static final ForgeConfigSpec.BooleanValue BEDROCK_FLOOR;
    static final ForgeConfigSpec.ConfigValue<String> TOP_BLOCK, FILLER_BLOCK, STONE_BLOCK, DEEPSLATE_BLOCK;
    
    static final ForgeConfigSpec.BooleanValue OCEAN_ENABLED;
    static final ForgeConfigSpec.IntValue OCEAN_FLOOR_Y, OCEAN_FLOOR_NOISE, OCEAN_UNDER_BIOME_BELOW_Y, OCEAN_SHORE_RADIUS;
    static final ForgeConfigSpec.ConfigValue<String> OCEAN_FLOOR_BLOCK, OCEAN_UNDER_BIOME;
    
    static final ForgeConfigSpec.IntValue MASK_BLUR_RADIUS;
    static final ForgeConfigSpec.BooleanValue DEBUG_STRUCTURES;
    
    static final ForgeConfigSpec.ConfigValue<String> FOOTPRINT_MODE;
    static final ForgeConfigSpec.IntValue FOOTPRINT_RADIUS, FOOTPRINT_MAX_DELTA;
    static final ForgeConfigSpec.ConfigValue<List<? extends String>> STRUCT_BLOCKED, STRUCT_SKIP_FOOTPRINT, STRUCT_CENTER_ONLY;
    
    static final ForgeConfigSpec.IntValue CELL_SIZE, MIN_RADIUS, MAX_RADIUS, MIN_Y, MAX_Y, MAX_THICKNESS,
            MIN_SATELLITES, MAX_SATELLITES, MAX_SPIRES, MAX_PINNACLES, PINNACLE_MAX_HEIGHT, MIN_DEBRIS, MAX_DEBRIS;
    static final ForgeConfigSpec.DoubleValue TINY_CHANCE, SMALL_CHANCE, LARGE_CHANCE, MASSIVE_CHANCE, CLUSTER_CHANCE, CLASSIC_W, BOWL_W, CRESCENT_W, TERRACE_W;
    
    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        
        b.push("general");
        ENABLED = b.comment("Master switch.").define("enabled", true);
        MASK_BIOMES = b.comment("Biomes that become sky islands. Entries starting with '#' are biome tags.",
                        "Include rivers, otherwise river strips stay behind as vanilla terrain walls.")
                .defineListAllowEmpty("maskBiomes",
                        List.of("minecraft:plains", "minecraft:sunflower_plains", "#minecraft:is_river"), o -> o instanceof String);
        MASK_SAMPLE_QUART_Y = b.comment("Quart Y used to read the 'surface' biome of a column (block Y / 4).",
                        "75 mirrors DistrictBiomeSource.SURFACE_QUART_Y (high above the ground so depth-based cave biomes never match).")
                .defineInRange("maskSampleQuartY", 75, -16, 79);
        BEDROCK_FLOOR = b.comment("Place a single bedrock layer at the bottom of island columns (only matters when ocean.enabled = false).")
                .define("bedrockFloor", false);
        MASK_BLUR_RADIUS = b.comment("Smoothing radius (in quarts = 4 blocks) of the island region border. Higher = smoother, rounder border,",
                        "and plains patches narrower than about 4*radius blocks disappear. Islands also taper over about this distance.")
                .defineInRange("maskBlurRadius", 6, 1, 12);
        DEBUG_STRUCTURES = b.comment("Log every structure start decision made in island chunks.").define("debugStructures", false);
        b.pop();
        
        b.push("blocks");
        TOP_BLOCK = b.define("top", "minecraft:grass_block");
        FILLER_BLOCK = b.define("filler", "minecraft:dirt");
        STONE_BLOCK = b.define("stone", "minecraft:stone");
        DEEPSLATE_BLOCK = b.define("deepslate", "minecraft:deepslate");
        b.pop();
        
        b.push("ocean");
        OCEAN_ENABLED = b.comment("Fill the space below the islands with ocean (solid floor + water up to sea level) instead of void.")
                .define("enabled", true);
        OCEAN_FLOOR_Y = b.comment("Average ocean floor height.").defineInRange("floorY", 28, -48, 58);
        OCEAN_FLOOR_NOISE = b.comment("+/- blocks of rolling variation on the floor.").defineInRange("floorNoise", 6, 0, 30);
        OCEAN_SHORE_RADIUS = b.comment("Width of the sloping shore between vanilla terrain and the ocean, in quarts (4 blocks).",
                        "The ground blends from the vanilla surface (at the border) to the ocean floor over about radius*4 blocks.",
                        "Higher = longer, gentler slope. Also costs a little more per chunk.")
                .defineInRange("shoreRadius", 16, 2, 24);
        OCEAN_FLOOR_BLOCK = b.comment("Top 3 layers of the ocean floor.").define("floorBlock", "minecraft:gravel");
        OCEAN_UNDER_BIOME = b.comment("Biome stored for island columns below 'underBiomeBelowY' (needs the DistrictBiomeSource wrapper). Empty = disabled.")
                .define("underBiome", "minecraft:deep_ocean");
        OCEAN_UNDER_BIOME_BELOW_Y = b.comment("Block Y below which the under-biome applies (sea level + 1).")
                .defineInRange("underBiomeBelowY", 64, -64, 320);
        b.pop();
        
        b.push("structures");
        FOOTPRINT_MODE = b.comment("How strictly a structure start in an island chunk is checked for ground:",
                        "full   = solid ground of similar height on a grid around the start (see footprintRadius / footprintMaxHeightDelta)",
                        "center = only the start column needs island ground, the surroundings may hang over the void/ocean",
                        "off    = no check at all; structures start wherever vanilla places them (they sit at the heightmap height:",
                        "         island top, ocean floor or water surface)")
                .defineInList("footprintMode", "full", List.of("full", "center", "off"));
        FOOTPRINT_RADIUS = b.comment("Half-size (blocks) of the square checked around the structure start.")
                .defineInRange("footprintRadius", 32, 4, 128);
        FOOTPRINT_MAX_DELTA = b.comment("Max ground height difference (blocks) within the footprint.")
                .defineInRange("footprintMaxHeightDelta", 6, 0, 32);
        STRUCT_BLOCKED = b.comment("Structures never generated in island columns.")
                .defineListAllowEmpty("blocked", List.of("minecraft:mineshaft", "minecraft:mineshaft_mesa", "minecraft:buried_treasure"),
                        o -> o instanceof String);
        STRUCT_SKIP_FOOTPRINT = b.comment("Per-structure override: these use mode 'off' no matter what footprintMode says.")
                .defineListAllowEmpty("skipFootprint", List.of("minecraft:stronghold"), o -> o instanceof String);
        STRUCT_CENTER_ONLY = b.comment("Per-structure override: these use mode 'center' no matter what footprintMode says.")
                .defineListAllowEmpty("centerOnly", List.of(), o -> o instanceof String);
        b.pop();
        
        IslandSettings d = IslandSettings.defaults();
        b.push("islands");
        CELL_SIZE = b.defineInRange("cellSize", d.cellSize, 48, 512);
        CLUSTER_CHANCE = b.defineInRange("clusterChance", d.clusterChance, 0.0, 1.0);
        MIN_RADIUS = b.defineInRange("minRadius", d.minRadius, 8, 128);
        MAX_RADIUS = b.defineInRange("maxRadius", d.maxRadius, 8, 160);
        MIN_Y = b.defineInRange("minY", d.minY, -32, 280);
        MAX_Y = b.defineInRange("maxY", d.maxY, -32, 300);
        MAX_THICKNESS = b.defineInRange("maxThickness", d.maxThickness, 20, 300);
        MIN_SATELLITES = b.defineInRange("minSatellites", d.minSatellites, 0, 8);
        MAX_SATELLITES = b.defineInRange("maxSatellites", d.maxSatellites, 0, 8);
        MAX_SPIRES = b.defineInRange("maxSpires", d.maxSpires, 0, 6);
        MAX_PINNACLES = b.comment("Rock needles rising from big islands.").defineInRange("maxPinnacles", d.maxPinnacles, 0, 8);
        PINNACLE_MAX_HEIGHT = b.defineInRange("pinnacleMaxHeight", d.pinnacleMaxHeight, 8, 120);
        MIN_DEBRIS = b.comment("Small floating rubble per cluster.").defineInRange("minDebris", d.minDebris, 0, 40);
        MAX_DEBRIS = b.defineInRange("maxDebris", d.maxDebris, 0, 60);
        TINY_CHANCE = b.comment("Cluster size mix: remainder is medium.").defineInRange("tinyChance", d.tinyChance, 0.0, 1.0);
        SMALL_CHANCE = b.defineInRange("smallChance", d.smallChance, 0.0, 1.0);
        LARGE_CHANCE = b.defineInRange("largeChance", d.largeChance, 0.0, 1.0);
        MASSIVE_CHANCE = b.defineInRange("massiveChance", d.massiveChance, 0.0, 1.0);
        CLASSIC_W = b.defineInRange("classicWeight", d.classicWeight, 0.0, 10.0);
        BOWL_W = b.defineInRange("bowlWeight", d.bowlWeight, 0.0, 10.0);
        CRESCENT_W = b.defineInRange("crescentWeight", d.crescentWeight, 0.0, 10.0);
        TERRACE_W = b.defineInRange("terraceWeight", d.terraceWeight, 0.0, 10.0);
        b.pop();
        
        SPEC = b.build();
    }
    
    private SkyIslandsConfig() {}
    
    static IslandSettings readSettings() {
        IslandSettings s = new IslandSettings();
        s.cellSize = CELL_SIZE.get();
        s.clusterChance = CLUSTER_CHANCE.get();
        s.minRadius = Math.min(MIN_RADIUS.get(), MAX_RADIUS.get());
        s.maxRadius = Math.max(MIN_RADIUS.get(), MAX_RADIUS.get());
        s.minY = Math.min(MIN_Y.get(), MAX_Y.get());
        s.maxY = Math.max(MIN_Y.get(), MAX_Y.get());
        s.maxThickness = MAX_THICKNESS.get();
        s.minSatellites = Math.min(MIN_SATELLITES.get(), MAX_SATELLITES.get());
        s.maxSatellites = Math.max(MIN_SATELLITES.get(), MAX_SATELLITES.get());
        s.maxSpires = MAX_SPIRES.get();
        s.maxPinnacles = MAX_PINNACLES.get();
        s.pinnacleMaxHeight = PINNACLE_MAX_HEIGHT.get();
        s.minDebris = Math.min(MIN_DEBRIS.get(), MAX_DEBRIS.get());
        s.maxDebris = Math.max(MIN_DEBRIS.get(), MAX_DEBRIS.get());
        s.tinyChance = TINY_CHANCE.get();
        s.smallChance = SMALL_CHANCE.get();
        s.largeChance = LARGE_CHANCE.get();
        s.massiveChance = MASSIVE_CHANCE.get();
        s.classicWeight = CLASSIC_W.get();
        s.bowlWeight = BOWL_W.get();
        s.crescentWeight = CRESCENT_W.get();
        s.terraceWeight = TERRACE_W.get();
        return s;
    }
}