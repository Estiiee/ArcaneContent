package com.estie.arcanecontent.common.item;

import com.estie.arcanecontent.ArcaneContent;
import com.estie.arcanecontent.init.ArcaneEffects;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.model.DefaultedItemGeoModel;
import software.bernie.geckolib.renderer.GeoArmorRenderer;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.function.Consumer;

public class DragonsteelPowerArmorItem extends ArmorItem implements GeoItem {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    
    public DragonsteelPowerArmorItem(ArmorMaterial material, ArmorItem.Type type, Item.Properties properties) {
        super(material, type, properties);
    }
    
    @Override
    public boolean isDamageable(ItemStack stack) {
        return false;
    }
    
    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            private GeoArmorRenderer<?> renderer;
            
            @Override
            public HumanoidModel<?> getHumanoidArmorModel(LivingEntity entity, ItemStack stack, EquipmentSlot slot, HumanoidModel<?> original) {
                if (this.renderer == null)
                    this.renderer = new GeoArmorRenderer<>(
                            new DefaultedItemGeoModel<DragonsteelPowerArmorItem>(
                                    new ResourceLocation(ArcaneContent.MODID, "armor/dragonsteel_power")));
                this.renderer.prepForRender(entity, stack, slot, original);
                return this.renderer;
            }
        });
    }
    
    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllerRegistrar) {}
    
    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }
    
    private static boolean hasFullSet(LivingEntity entity) {
        for (ItemStack stack : entity.getArmorSlots()) {
            if (!(stack.getItem() instanceof DragonsteelPowerArmorItem)) return false;
        }
        return true;
    }
    
    @Mod.EventBusSubscriber
    public static class Handler {
        
        /* I have no idea why this event is not called at all. but now other entities benefit too ig
        @SubscribeEvent
        public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
            if (event.phase == TickEvent.Phase.START || event.player.level().isClientSide) return;
            Player player = event.player;
            if (player.tickCount % 100 != 0) return;
            
            if (hasFullSet(player)) player.addEffect(new MobEffectInstance(ArcaneEffects.DRACONIC_SHIELDING.get(), 210, 0, true, true));
        }
         */
        
        @SubscribeEvent
        public static void onLivingTick(LivingEvent.LivingTickEvent event) {
            LivingEntity entity = event.getEntity();
            if (entity.level().isClientSide || entity.tickCount % 100 != 0) return;
            
            if (hasFullSet(entity)) entity.addEffect(new MobEffectInstance(ArcaneEffects.DRACONIC_SHIELDING.get(), 210, 0, true, true));
        }
    }
}