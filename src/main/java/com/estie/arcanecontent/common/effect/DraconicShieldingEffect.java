package com.estie.arcanecontent.common.effect;

import com.estie.arcanecontent.init.ArcaneDamageSources;
import com.estie.arcanecontent.init.ArcaneEffects;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

public class DraconicShieldingEffect extends MobEffect {
    
    public DraconicShieldingEffect(int pColor) {
        super(MobEffectCategory.BENEFICIAL, pColor);
    }
    
    @Override
    public Component getDisplayName() {
        return super.getDisplayName().copy().withStyle(ChatFormatting.DARK_RED);
    }
    
    @Override
    public void applyEffectTick(LivingEntity entity, int amplifier) {
        if (!entity.level().isClientSide)
            entity.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 210, 9, false, false));
    }
    
    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        return duration % 20 == 0;
    }
    
    @Mod.EventBusSubscriber
    public static class Handler {
        
        @SubscribeEvent
        public static void onLivingHurt(LivingHurtEvent event) {
            if (event.getSource().is(ArcaneDamageSources.VAPORIZED) && event.getEntity().hasEffect(ArcaneEffects.DRACONIC_SHIELDING.get()))
                event.setAmount(event.getAmount() * 0.1F);
        }
    }
}