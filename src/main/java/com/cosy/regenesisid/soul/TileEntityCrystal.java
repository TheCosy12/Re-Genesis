package com.cosy.regenesisid.soul;

import net.minecraft.init.SoundEvents;
import net.minecraft.inventory.ItemStackHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.ITickable;
import net.minecraft.util.NonNullList;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Dane Kryształu Odkupienia: przechowywane przedmioty oraz efekty otoczenia (cząsteczki i dźwięk). */
public class TileEntityCrystal extends TileEntity implements ITickable {

    public static final int MAX_STACKS = 64;

    // ---- USTAWIENIA EFEKTÓW ----
    private static final int PARTICLE_INTERVAL = 3;  // średnio co ile ticków pojawia się cząsteczka (większa = rzadziej)
    private static final int AMBIENT_INTERVAL = 140; // średnio co ile ticków odzywa się dźwięk otoczenia
    private static final float AMBIENT_VOLUME = 0.25F;

    private NonNullList<ItemStack> stored = NonNullList.withSize(MAX_STACKS, ItemStack.EMPTY);

    /** Zapisuje przedmioty w kryształe. Zwraca te, które się nie zmieściły (powyżej MAX_STACKS). */
    public List<ItemStack> setStored(List<ItemStack> items) {
        clearStored();
        List<ItemStack> overflow = new ArrayList<>();
        for (int i = 0; i < items.size(); i++) {
            if (i < MAX_STACKS) {
                stored.set(i, items.get(i));
            } else {
                overflow.add(items.get(i));
            }
        }
        markDirty();
        return overflow;
    }

    public List<ItemStack> getStoredStacks() {
        return stored;
    }

    public void clearStored() {
        for (int i = 0; i < stored.size(); i++) {
            stored.set(i, ItemStack.EMPTY);
        }
    }

    @Override
    public void update() {
        if (world == null || !world.isRemote) {
            return; // efekty tylko po stronie klienta
        }
        Random random = world.rand;

        // Subtelne magiczne cząsteczki wokół kryształu
        if (random.nextInt(PARTICLE_INTERVAL) == 0) {
            double x = pos.getX() + 0.5D + (random.nextDouble() - 0.5D) * 0.9D;
            double y = pos.getY() + random.nextDouble() * 2.0D;
            double z = pos.getZ() + 0.5D + (random.nextDouble() - 0.5D) * 0.9D;
            world.spawnParticle(EnumParticleTypes.PORTAL, x, y, z,
                    (random.nextDouble() - 0.5D) * 0.4D, -random.nextDouble() * 0.2D, (random.nextDouble() - 0.5D) * 0.4D);
        }

        // Cichy ambient portalu
        if (random.nextInt(AMBIENT_INTERVAL) == 0) {
            world.playSound(pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D,
                    SoundEvents.BLOCK_PORTAL_AMBIENT, SoundCategory.AMBIENT, AMBIENT_VOLUME, 1.5F, false);
        }
    }

    // Kryształ wystaje 2 kratki w górę, więc obszar renderowania musi być wyższy niż jeden blok
    @Override
    public AxisAlignedBB getRenderBoundingBox() {
        return new AxisAlignedBB(pos.getX() - 0.5D, pos.getY(), pos.getZ() - 0.5D,
                pos.getX() + 1.5D, pos.getY() + 2.5D, pos.getZ() + 1.5D);
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound compound) {
        super.writeToNBT(compound);
        ItemStackHelper.saveAllItems(compound, stored);
        return compound;
    }

    @Override
    public void readFromNBT(NBTTagCompound compound) {
        super.readFromNBT(compound);
        stored = NonNullList.withSize(MAX_STACKS, ItemStack.EMPTY);
        ItemStackHelper.loadAllItems(compound, stored);
    }
}
