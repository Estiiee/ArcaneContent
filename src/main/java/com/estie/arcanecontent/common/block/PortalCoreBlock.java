package com.estie.arcanecontent.common.block;

import com.eeeab.eeeabsmobs.sever.block.BlockVoidCrackPortalLock;
import com.eeeab.eeeabsmobs.sever.world.portal.PortalStructureHelper;
import com.estie.arcanecontent.Config;
import com.estie.arcanecontent.common.block.entity.PortalCoreBE;
import com.estie.arcanecontent.init.ArcaneBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nullable;

public class PortalCoreBlock extends BlockVoidCrackPortalLock implements EntityBlock {
    
    public PortalCoreBlock(Properties props) {
        super(props);
    }
    
    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        Item held = player.getItemInHand(hand).getItem();
        Item required = ForgeRegistries.ITEMS.getValue(Config.starlightPortalItem);
        if (held == required && !player.isShiftKeyDown()) {
            if (!level.isClientSide) {
                if (!(level.getBlockEntity(pos) instanceof PortalCoreBE core) || !core.isFull()) {
                    player.displayClientMessage(Component.translatable("arcanecontent.starlight_portal_not_ready"), true);
                    return InteractionResult.FAIL;
                }
                if (PortalStructureHelper.tryActivatePortalFromLock(level, pos)) {
                    core.consume();
                    return InteractionResult.SUCCESS;
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (level.isClientSide) player.displayClientMessage(Component.translatable("arcanecontent.starlight_portal_fail"), true);
        return InteractionResult.FAIL;
    }
    
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new PortalCoreBE(pos, state);
    }
    
    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide || type != ArcaneBlockEntities.PORTAL_CORE.get()) return null;
        return (lvl, p, s, be) -> ((PortalCoreBE) be).serverTick();
    }
}