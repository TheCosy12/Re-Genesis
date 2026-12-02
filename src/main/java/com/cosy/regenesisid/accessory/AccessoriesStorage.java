package com.cosy.regenesisid.accessory;

import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.common.capabilities.Capability;

/** Zapis i odczyt akcesoriów do/z NBT. */
public class AccessoriesStorage implements Capability.IStorage<IAccessories> {

    @Override
    public NBTBase writeNBT(Capability<IAccessories> capability, IAccessories instance, EnumFacing side) {
        return instance.getHandler().serializeNBT();
    }

    @Override
    public void readNBT(Capability<IAccessories> capability, IAccessories instance, EnumFacing side, NBTBase nbt) {
        instance.getHandler().deserializeNBT((NBTTagCompound) nbt);
    }
}
