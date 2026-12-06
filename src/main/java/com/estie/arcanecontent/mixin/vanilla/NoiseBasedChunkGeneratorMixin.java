package com.estie.arcanecontent.mixin.vanilla;

import com.estie.arcanecontent.world.skylandsahh.gen.IslandHooks;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(NoiseBasedChunkGenerator.class)
public abstract class NoiseBasedChunkGeneratorMixin {

    /** Island pass: end of the AIR carving step (the only real one since 1.18; LIQUID_CARVERS is an empty status). */
    @Inject(method = "applyCarvers", at = @At("TAIL"))
    private void skyislands$afterCarvers(WorldGenRegion level, long seed, RandomState random, BiomeManager biomeManager,
                                         StructureManager structureManager, ChunkAccess chunk,
                                         GenerationStep.Carving step, CallbackInfo ci) {
        if (step == GenerationStep.Carving.AIR) {
            IslandHooks.applyToChunk((NoiseBasedChunkGenerator) (Object) this, random, chunk);
        }
    }

    /** Heights/columns for island columns, so structure placement, spawn logic, etc. see the islands. */
    @Inject(method = "getBaseHeight", at = @At("HEAD"), cancellable = true)
    private void skyislands$baseHeight(int x, int z, Heightmap.Types type, LevelHeightAccessor level, RandomState random,
                                       CallbackInfoReturnable<Integer> cir) {
        Integer h = IslandHooks.baseHeight((NoiseBasedChunkGenerator) (Object) this, random, x, z, type, level);
        if (h != null) cir.setReturnValue(h);
    }

    @Inject(method = "getBaseColumn", at = @At("HEAD"), cancellable = true)
    private void skyislands$baseColumn(int x, int z, LevelHeightAccessor level, RandomState random,
                                       CallbackInfoReturnable<NoiseColumn> cir) {
        NoiseColumn c = IslandHooks.baseColumn((NoiseBasedChunkGenerator) (Object) this, random, x, z, level);
        if (c != null) cir.setReturnValue(c);
    }
}
