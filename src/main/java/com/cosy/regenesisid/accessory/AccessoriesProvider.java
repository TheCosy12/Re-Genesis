package com.cosy.regenesisid.accessory;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/** Przykleja akcesoria do gracza i zapisuje je razem z jego danymi. */
public class AccessoriesProvider implements ICapabilitySerializable<NBTTagCompound> {

    private final IAccessories instance = new Accessories();

    @Override
    public boolean hasCapability(@Nonnull Capability<?> capability, @Nullable EnumFacing facing) {
        return capability == AccessoryCapability.ACCESSORIES;
    }

    @Nullable
    @Override
    public <T> T getCapability(@Nonnull Capability<T> capability, @Nullable EnumFacing facing) {
        if (capability == AccessoryCapability.ACCESSORIES) {
            return AccessoryCapability.ACCESSORIES.cast(instance);
        }
        return null;
    }

    @Override
    public NBTTagCompound serializeNBT() {
        return instance.getHandler().serializeNBT();
    }

    @Override
    public void deserializeNBT(NBTTagCompound nbt) {
        instance.getHandler().deserializeNBT(nbt);
    }
}
