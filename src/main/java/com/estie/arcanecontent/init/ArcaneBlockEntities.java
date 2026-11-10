package com.estie.arcanecontent.init;

import com.estie.arcanecontent.ArcaneContent;
import com.estie.arcanecontent.common.block.entity.PortalCoreBE;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ArcaneBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, ArcaneContent.MODID);
    
    public static final RegistryObject<BlockEntityType<PortalCoreBE>> PORTAL_CORE =
            BLOCK_ENTITIES.register("portal_core", () -> BlockEntityType.Builder.of(PortalCoreBE::new, ArcaneBlocks.PORTAL_CORE.get()).build(null));
}
