package com.estie.arcanecontent.datagen.providers.tags;

import com.estie.arcanecontent.ArcaneContent;
import com.estie.arcanecontent.init.ArcaneItems;
import com.estie.arcanecontent.init.ArcaneTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.data.ExistingFileHelper;

import java.util.concurrent.CompletableFuture;

public class ArcaneItemTagsProvider extends ItemTagsProvider {
    public ArcaneItemTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, CompletableFuture<TagsProvider.TagLookup<Block>> blockTags, ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, blockTags, ArcaneContent.MODID, existingFileHelper);
    }
    
    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(ArcaneTags.BLOODGOLD_REPAIR)
                .addOptional(new ResourceLocation("irons_spellbooks", "pyrium_ingot"));
        
        tag(ItemTags.SWORDS)
                .add(ArcaneItems.BLOODGOLD_SWORD.get());
        
        tag(ItemTags.PICKAXES)
                .add(ArcaneItems.BLOODGOLD_PICKAXE.get());
        
        tag(ItemTags.AXES)
                .add(ArcaneItems.BLOODGOLD_AXE.get());
        
        tag(ItemTags.SHOVELS)
                .add(ArcaneItems.BLOODGOLD_SHOVEL.get());
        
        tag(ItemTags.HOES)
                .add(ArcaneItems.BLOODGOLD_SICKLE.get());
        
    }
}
