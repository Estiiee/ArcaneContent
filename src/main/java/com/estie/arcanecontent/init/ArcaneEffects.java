package com.estie.arcanecontent.init;

import com.estie.arcanecontent.ArcaneContent;
import com.estie.arcanecontent.common.effect.DraconicShieldingEffect;
import net.minecraft.world.effect.MobEffect;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ArcaneEffects {
    public static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, ArcaneContent.MODID);
    
    public static final RegistryObject<MobEffect> DRACONIC_SHIELDING = EFFECTS.register("draconic_shielding",
            () -> new DraconicShieldingEffect(0xBA2E2E));
}