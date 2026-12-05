package com.cosy.regenesisid.tileentity;

import com.cosy.regenesisid.blocks.BlockBlastFurnace;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityFurnace;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.ItemStackHandler;

public class TileEntityBlastFurnace extends TileEntity implements ITickable {
    // 0: wejście, 1: paliwo, 2: wyjście
    public final ItemStackHandler inventory = new ItemStackHandler(3) {
        @Override
        protected void onContentsChanged(int slot) {
            TileEntityBlastFurnace.this.markDirty();
        }
    };

    public int burnTime;
    public int currentBurnTime;
    public int cookTime;
    public final int totalCookTime = 80; // 80 ticków (4s) zamiast 200 (10s)

    private boolean lit = false; // czy ostatnio ustawiliśmy blok jako "płonący"

    @Override
    public void update() {
        if (world.isRemote) return;
        boolean dirty = false;

        if (burnTime > 0) {
            burnTime--;
            dirty = true;
        }

        ItemStack input = inventory.getStackInSlot(0);
        ItemStack fuel = inventory.getStackInSlot(1);

        if (burnTime == 0 && canSmelt() && !fuel.isEmpty()) {
            int fuelValue = TileEntityFurnace.getItemBurnTime(fuel);
            if (fuelValue > 0) {
                burnTime = currentBurnTime = fuelValue;
                fuel.shrink(1);
                dirty = true;
            }
        }

        if (burnTime > 0 && canSmelt()) {
            cookTime++;
            if (cookTime >= totalCookTime) {
                cookTime = 0;
                smeltItem();
            }
            dirty = true;
        } else if (cookTime > 0) {
            cookTime = 0;
            dirty = true;
        }

        // Tekstura i światło pieca zmieniają się, gdy zaczyna lub kończy się palenie
        boolean burning = burnTime > 0;
        if (burning != lit) {
            lit = burning;
            BlockBlastFurnace.setBurning(world, pos, burning);
        }

        if (dirty) markDirty();
    }

    private boolean canSmelt() {
        ItemStack input = inventory.getStackInSlot(0);
        if (input.isEmpty()) return false;
        ItemStack result = FurnaceRecipes.instance().getSmeltingResult(input);
        if (result.isEmpty()) return false;
        ItemStack output = inventory.getStackInSlot(2);
        if (output.isEmpty()) return true;
        if (!output.isItemEqual(result)) return false;
        return output.getCount() + result.getCount() <= output.getMaxStackSize();
    }

    private void smeltItem() {
        ItemStack input = inventory.getStackInSlot(0);
        ItemStack result = FurnaceRecipes.instance().getSmeltingResult(input);
        ItemStack output = inventory.getStackInSlot(2);
        if (output.isEmpty()) {
            inventory.setStackInSlot(2, result.copy());
        } else {
            output.grow(result.getCount());
        }
        input.shrink(1);
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound compound) {
        super.writeToNBT(compound);
        compound.setTag("Inventory", inventory.serializeNBT());
        compound.setInteger("BurnTime", burnTime);
        compound.setInteger("CurrentBurnTime", currentBurnTime);
        compound.setInteger("CookTime", cookTime);
        return compound;
    }

    @Override
    public void readFromNBT(NBTTagCompound compound) {
        super.readFromNBT(compound);
        inventory.deserializeNBT(compound.getCompoundTag("Inventory"));
        burnTime = compound.getInteger("BurnTime");
        currentBurnTime = compound.getInteger("CurrentBurnTime");
        cookTime = compound.getInteger("CookTime");
    }

    @Override
    public boolean hasCapability(Capability<?> capability, EnumFacing facing) {
        return capability == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY || super.hasCapability(capability, facing);
    }

    @Override
    public <T> T getCapability(Capability<T> capability, EnumFacing facing) {
        if (capability == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY) {
            return CapabilityItemHandler.ITEM_HANDLER_CAPABILITY.cast(inventory);
        }
        return super.getCapability(capability, facing);
    }
}
