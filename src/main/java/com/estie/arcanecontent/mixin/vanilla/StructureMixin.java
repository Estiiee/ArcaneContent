package com.estie.arcanecontent.mixin.vanilla;

import java.util.function.Predicate;
import com.estie.arcanecontent.world.skylandsahh.gen.IslandHooks;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Structure.class)
public abstract class StructureMixin {

    /**
     * v1 policy: no structure starts over island columns (they'd be placed at the old ground height / in the void).
     * Structure ids can be whitelisted in the config.
     */
    @Inject(method = "generate", at = @At("HEAD"), cancellable = true)
    private void skyislands$suppress(RegistryAccess registries, ChunkGenerator generator, BiomeSource biomeSource,
                                     RandomState randomState, StructureTemplateManager templates, long seed, ChunkPos chunkPos,
                                     int references, LevelHeightAccessor heightAccessor, Predicate<Holder<Biome>> validBiome,
                                     CallbackInfoReturnable<StructureStart> cir) {
        if (!(generator instanceof NoiseBasedChunkGenerator noise)) return;
        var id = registries.registryOrThrow(Registries.STRUCTURE).getKey((Structure) (Object) this);
        if (IslandHooks.suppressStructure(noise, randomState, chunkPos, id)) {
            cir.setReturnValue(StructureStart.INVALID_START);
        }
    }
}
