package com.estie.arcanecontent.common.item;

import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class DragonsteelPowerArmorItem extends ArmorItem {
    
    public DragonsteelPowerArmorItem(ArmorMaterial material, ArmorItem.Type type, Item.Properties properties) {
        super(material, type, properties);
    }
    
    @Override
    public boolean isDamageable(ItemStack stack) {
        return false;
    }
}
