package com.estie.arcanecontent.mixin.eeeabsmobs;

import com.eeeab.eeeabsmobs.sever.init.BlockInit;
import com.eeeab.eeeabsmobs.sever.world.portal.PortalStructureHelper;
import com.estie.arcanecontent.common.block.PortalCoreBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PortalStructureHelper.class)
public abstract class PortalStructureHelperMixin {
    
    @ModifyVariable(method = "isPositionValid", at = @At("STORE"), remap = false, name = "block")
    private static Block arcane$coreAsLock1(Block block) {
        return block instanceof PortalCoreBlock ? BlockInit.BOUNDARY_CORE.get() : block;
    }
    
    @ModifyVariable(method = "checkCompleteStructure", at = @At("STORE"), remap = false, name = "block")
    private static Block arcane$coreAsLock2(Block block) {
        return block instanceof PortalCoreBlock ? BlockInit.BOUNDARY_CORE.get() : block;
    }
    
    @Inject(method = "placePortalBlocks", at = @At("TAIL"), remap = false)
    private static void placePortalBlocks(ServerLevel level, BlockPos startPos, CallbackInfo ci) {
        level.playSound(null, startPos, SoundEvents.END_PORTAL_SPAWN, SoundSource.BLOCKS, 1.0F, 1.0F);
    }
}