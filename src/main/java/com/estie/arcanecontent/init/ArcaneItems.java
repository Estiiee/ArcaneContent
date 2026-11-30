package com.estie.arcanecontent.init;

import com.estie.arcanecontent.ArcaneContent;
import com.estie.arcanecontent.common.item.*;
import com.estie.arcanecontent.common.item.blooded.BloodedDragonType;
import com.estie.arcanecontent.common.item.blooded.ItemBloodedArmor;
import net.minecraft.world.item.*;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.EnumMap;
import java.util.Map;

public class ArcaneItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ArcaneContent.MODID);
    public static final DeferredRegister<Item> ITEMS_RU = DeferredRegister.create(ForgeRegistries.ITEMS, "regions_unexplored");
    
    public static final Map<BloodedDragonType, BloodedArmorSet> BLOODED_ARMOR_SETS = new EnumMap<>(
            BloodedDragonType.class);
    
    public record BloodedArmorSet(
            RegistryObject<Item> helmet, RegistryObject<Item> chestplate,
            RegistryObject<Item> leggings, RegistryObject<Item> boots) {
    }
    
    public static final RegistryObject<BlockItemOfSilly> BLOCK_OF_SILLY = ITEMS.register("block_of_silly",
            () -> new BlockItemOfSilly(ArcaneBlocks.BLOCK_OF_SILLY.get(), new Item.Properties()));
    public static final RegistryObject<BlockItem> FROSTBITTEN_LEAVES = ITEMS.register("frostbitten_leaves",
            () -> new BlockItem(ArcaneBlocks.FROSTBITTEN_LEAVES.get(), new Item.Properties()));
    
    public static final RegistryObject<ForgeSpawnEggItem> HOSTILE_GRAVE_GOLEM_EGG = ModList.get().isLoaded("goety") ? ITEMS.register("hostile_grave_golem_egg",
            () -> new ForgeSpawnEggItem(ArcaneEntities.HOSTILE_GRAVE_GOLEM, 0x2B2429, 0x2E9C9A, new Item.Properties())) : null;
    public static final RegistryObject<ForgeSpawnEggItem> HOSTILE_GRAVE_MONSTROSITY_EGG = ModList.get().isLoaded("goety") ? ITEMS.register("hostile_grave_monstrosity_egg",
            () -> new ForgeSpawnEggItem(ArcaneEntities.HOSTILE_GRAVE_MONSTROSITY, 0x2B2429, 0x8FE01E, new Item.Properties())) : null;
    
    public static final RegistryObject<Item> BLOODGOLD_SWORD = ITEMS.register("bloodgold_sword",
            () -> new BloodgoldSwordItem(ArcaneItemTiers.BLOODGOLD, 15, -2.4F, new Item.Properties()));
    public static final RegistryObject<Item> BLOODGOLD_PICKAXE = ITEMS.register("bloodgold_pickaxe",
            () -> new BloodgoldPickaxeItem(ArcaneItemTiers.BLOODGOLD, 10, -2.8F, new Item.Properties()));
    public static final RegistryObject<Item> BLOODGOLD_AXE = ITEMS.register("bloodgold_axe",
            () -> new BloodgoldAxeItem(ArcaneItemTiers.BLOODGOLD, 24, -3.0F, new Item.Properties()));
    public static final RegistryObject<Item> BLOODGOLD_SHOVEL = ITEMS.register("bloodgold_shovel",
            () -> new BloodgoldShovelItem(ArcaneItemTiers.BLOODGOLD, 12, -3.0F, new Item.Properties()));
    public static final RegistryObject<Item> BLOODGOLD_SICKLE = ITEMS.register("bloodgold_sickle",
            () -> new BloodgoldSickleItem(ArcaneItemTiers.BLOODGOLD, 8, -2.0F, new Item.Properties()));
    
    public static final RegistryObject<Item> BLOODGOLD_HELMET = ITEMS.register("bloodgold_helmet",
            () -> new BloodgoldArmorItem(ArcaneArmorMaterials.BLOODGOLD, ArmorItem.Type.HELMET, new Item.Properties()));
    public static final RegistryObject<Item> BLOODGOLD_CHESTPLATE = ITEMS.register("bloodgold_chestplate",
            () -> new BloodgoldArmorItem(ArcaneArmorMaterials.BLOODGOLD, ArmorItem.Type.CHESTPLATE, new Item.Properties()));
    public static final RegistryObject<Item> BLOODGOLD_LEGGINGS = ITEMS.register("bloodgold_leggings",
            () -> new BloodgoldArmorItem(ArcaneArmorMaterials.BLOODGOLD, ArmorItem.Type.LEGGINGS, new Item.Properties()));
    public static final RegistryObject<Item> BLOODGOLD_BOOTS = ITEMS.register("bloodgold_boots",
            () -> new BloodgoldArmorItem(ArcaneArmorMaterials.BLOODGOLD, ArmorItem.Type.BOOTS, new Item.Properties()));
    
    public static final RegistryObject<Item> DRAGONSTEEL_POWER_HELMET = ITEMS.register("dragonsteel_power_helmet",
            () -> new DragonsteelPowerArmorItem(ArcaneArmorMaterials.DRAGONSTEEL_POWER, ArmorItem.Type.HELMET, new Item.Properties()));
    public static final RegistryObject<Item> DRAGONSTEEL_POWER_CHESTPLATE = ITEMS.register("dragonsteel_power_chestplate",
            () -> new DragonsteelPowerArmorItem(ArcaneArmorMaterials.DRAGONSTEEL_POWER, ArmorItem.Type.CHESTPLATE, new Item.Properties()));
    public static final RegistryObject<Item> DRAGONSTEEL_POWER_LEGGINGS = ITEMS.register("dragonsteel_power_leggings",
            () -> new DragonsteelPowerArmorItem(ArcaneArmorMaterials.DRAGONSTEEL_POWER, ArmorItem.Type.LEGGINGS, new Item.Properties()));
    public static final RegistryObject<Item> DRAGONSTEEL_POWER_BOOTS = ITEMS.register("dragonsteel_power_boots",
            () -> new DragonsteelPowerArmorItem(ArcaneArmorMaterials.DRAGONSTEEL_POWER, ArmorItem.Type.BOOTS, new Item.Properties()));
    
    //Regions Unexplored
    public static final RegistryObject<BlockItem> ARGILLITE_GRASS_BLOCK = ITEMS_RU.register(
            "argillite_grass_block", () -> new BlockItem(ArcaneBlocks.ARGILLITE_GRASS_BLOCK.get(), new Item.Properties()));
    public static final RegistryObject<BlockItem> ARGILLITE = ITEMS_RU.register(
            "argillite", () -> new BlockItem(ArcaneBlocks.ARGILLITE.get(), new Item.Properties()));
    public static final RegistryObject<BlockItem> BLADED_GRASS = ITEMS_RU.register(
            "bladed_grass", () -> new BlockItem(ArcaneBlocks.BLADED_GRASS.get(), new Item.Properties()));
    public static final RegistryObject<BlockItem> BLADED_TALL_GRASS = ITEMS_RU.register(
            "bladed_tall_grass", () -> new BlockItem(ArcaneBlocks.BLADED_TALL_GRASS.get(), new Item.Properties()));
    public static final RegistryObject<BlockItem> CORPSE_FLOWER = ITEMS_RU.register(
            "corpse_flower", () -> new BlockItem(ArcaneBlocks.CORPSE_FLOWER.get(), new Item.Properties()));
    public static final RegistryObject<BlockItem> DUSKTRAP = ITEMS_RU.register(
            "dusktrap", () -> new BlockItem(ArcaneBlocks.DUSKTRAP.get(), new Item.Properties()));
    public static final RegistryObject<BlockItem> DROPLEAF = ITEMS_RU.register(
            "dropleaf", () -> new BlockItem(ArcaneBlocks.DROPLEAF.get(), new Item.Properties()));
    public static final RegistryObject<BlockItem> BRIMSPROUT = ITEMS_RU.register(
            "brimsprout", () -> new BlockItem(ArcaneBlocks.BRIMSPROUT.get(), new Item.Properties()));
    
    static {
        for (BloodedDragonType type : BloodedDragonType.values()) {
            String prefix = "blooded_" + type.getId();
            RegistryObject<Item> helmet = ITEMS.register(prefix + "_helmet",
                    () -> new ItemBloodedArmor(type, ArmorItem.Type.HELMET));
            RegistryObject<Item> chestplate = ITEMS.register(prefix + "_chestplate",
                    () -> new ItemBloodedArmor(type, ArmorItem.Type.CHESTPLATE));
            RegistryObject<Item> leggings = ITEMS.register(prefix + "_leggings",
                    () -> new ItemBloodedArmor(type, ArmorItem.Type.LEGGINGS));
            RegistryObject<Item> boots = ITEMS.register(prefix + "_boots",
                    () -> new ItemBloodedArmor(type, ArmorItem.Type.BOOTS));
            BLOODED_ARMOR_SETS.put(type, new BloodedArmorSet(helmet, chestplate, leggings, boots));
        }
    }
}