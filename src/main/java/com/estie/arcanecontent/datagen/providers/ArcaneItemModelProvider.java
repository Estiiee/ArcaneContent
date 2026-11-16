package com.estie.arcanecontent.datagen.providers;

import com.estie.arcanecontent.ArcaneContent;
import com.estie.arcanecontent.init.ArcaneItems;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraftforge.client.model.generators.ItemModelProvider;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.registries.ForgeRegistries;

public class ArcaneItemModelProvider extends ItemModelProvider {
    public ArcaneItemModelProvider(PackOutput output, ExistingFileHelper efh) {
        super(output, ArcaneContent.MODID, efh);
    }
    
    @Override
    protected void registerModels() {
        withExistingParent("block_of_silly", modLoc("block/block_of_silly"));
        withExistingParent("frostbitten_leaves", modLoc("block/frostbitten_leaves"));
        withExistingParent("bloodgold_helmet", modLoc("item/bloodgold_helmet"));
        withExistingParent("bloodgold_chestplate", modLoc("item/bloodgold_chestplate"));
        withExistingParent("bloodgold_leggings", modLoc("item/bloodgold_leggings"));
        withExistingParent("bloodgold_boots", modLoc("item/bloodgold_boots"));
        withExistingParent("dragonsteel_power_helmet", modLoc("item/dragonsteel_power_helmet"));
        withExistingParent("dragonsteel_power_chestplate", modLoc("item/dragonsteel_power_chestplate"));
        withExistingParent("dragonsteel_power_leggings", modLoc("item/dragonsteel_power_leggings"));
        withExistingParent("dragonsteel_power_boots", modLoc("item/dragonsteel_power_boots"));
        if (ArcaneItems.HOSTILE_GRAVE_GOLEM_EGG != null) withExistingParent("hostile_grave_golem_egg", mcLoc("item/template_spawn_egg"));
        if (ArcaneItems.HOSTILE_GRAVE_MONSTROSITY_EGG != null) withExistingParent("hostile_grave_monstrosity_egg", mcLoc("item/template_spawn_egg"));
        
        for (ArcaneItems.BloodedArmorSet set : ArcaneItems.BLOODED_ARMOR_SETS.values()) {
            registerBloodedPiece(set.helmet().get());
            registerBloodedPiece(set.chestplate().get());
            registerBloodedPiece(set.leggings().get());
            registerBloodedPiece(set.boots().get());
        }
    }
    
    private void registerBloodedPiece(Item item) {
        ResourceLocation texture = new ResourceLocation("iceandfire",
                "item/" + ForgeRegistries.ITEMS.getKey(item).getPath());
        withExistingParent(ForgeRegistries.ITEMS.getKey(item).getPath(), mcLoc("item/generated"))
                .texture("layer0", texture);
    }
}
