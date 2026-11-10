package com.estie.arcanecontent.common.block.entity;

import com.Polarice3.Goety.common.blocks.entities.CursedCageBlockEntity;
import com.Polarice3.Goety.common.items.SoulTransferItem;
import com.Polarice3.Goety.utils.SEHelper;
import com.estie.arcanecontent.Config;
import com.estie.arcanecontent.init.ArcaneBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.EnergyStorage;
import net.minecraftforge.energy.IEnergyStorage;

import javax.annotation.Nullable;

public class PortalCoreBE extends BlockEntity {
    private class Energy extends EnergyStorage {
        Energy(int cap) { super(cap, Integer.MAX_VALUE, 0); }
        
        @Override
        public int receiveEnergy(int max, boolean simulate) {
            int r = super.receiveEnergy(max, simulate);
            if (r > 0 && !simulate) setChanged();
            return r;
        }
        
        void drain(int amt) { this.energy = Math.max(0, this.energy - amt); }
        void set(int v) { this.energy = v; }
    }
    
    private final Energy energy = new Energy(Config.starlightPortalEnergyCost);
    private final LazyOptional<IEnergyStorage> cap = LazyOptional.of(() -> energy);
    private int souls;
    
    public PortalCoreBE(BlockPos pos, BlockState state) {
        super(ArcaneBlockEntities.PORTAL_CORE.get(), pos, state);
    }
    
    public void serverTick() {
        if (souls >= Config.starlightPortalSoulCost) return;
        if (!(level.getBlockEntity(worldPosition.above()) instanceof CursedCageBlockEntity cage)) return;
        
        ItemStack gem = cage.getItem();
        if (!(gem.getItem() instanceof SoulTransferItem) || !gem.hasTag() || !gem.getTag().hasUUID("owner")) return;
        
        Player owner = level.getPlayerByUUID(gem.getTag().getUUID("owner"));
        if (owner == null || !SEHelper.getSEActive(owner)) return;
        
        int want = Math.min(Config.starlightPortalSoulRate, Config.starlightPortalSoulCost - souls);
        int available = SEHelper.getSESouls(owner);
        int take = Math.min(want, available);
        if (take <= 0) return;
        
        int before = SEHelper.getSESouls(owner);
        SEHelper.decreaseSoulsNoDiscount(owner, take);
        int moved = before - SEHelper.getSESouls(owner);
        
        if (moved > 0) {
            souls += moved;
            setChanged();
        }
    }
    
    public boolean isFull() {
        return energy.getEnergyStored() >= Config.starlightPortalEnergyCost && souls >= Config.starlightPortalSoulCost;
    }
    
    public void consume() {
        energy.drain(Config.starlightPortalEnergyCost);
        souls -= Config.starlightPortalSoulCost;
        setChanged();
    }
    
    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> c, @Nullable Direction side) {
        return c == ForgeCapabilities.ENERGY ? cap.cast() : super.getCapability(c, side);
    }
    
    @Override public void invalidateCaps() { super.invalidateCaps(); cap.invalidate(); }
    
    @Override protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("energy", energy.getEnergyStored());
        tag.putInt("souls", souls);
    }
    
    @Override public void load(CompoundTag tag) {
        super.load(tag);
        energy.set(tag.getInt("energy"));
        souls = tag.getInt("souls");
    }
}