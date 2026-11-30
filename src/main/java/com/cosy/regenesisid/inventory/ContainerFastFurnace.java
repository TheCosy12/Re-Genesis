package com.cosy.regenesisid.inventory;

import com.cosy.regenesisid.tileentity.TileEntityBlastFurnace;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IContainerListener;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;

public class ContainerFastFurnace extends Container {
    private final TileEntityBlastFurnace te;
    private int cookTime, burnTime, currentBurnTime;

    public ContainerFastFurnace(InventoryPlayer playerInv, TileEntityBlastFurnace te) {
        this.te = te;
        addSlotToContainer(new SlotItemHandler(te.inventory, 0, 56, 17));  // wejście
        addSlotToContainer(new SlotItemHandler(te.inventory, 1, 56, 53));  // paliwo
        addSlotToContainer(new SlotItemHandler(te.inventory, 2, 116, 35) { // wyjście
            @Override
            public boolean isItemValid(ItemStack stack) { return false; }
        });

        // Ekwipunek gracza
        for (int y = 0; y < 3; y++)
            for (int x = 0; x < 9; x++)
                addSlotToContainer(new Slot(playerInv, x + y * 9 + 9, 8 + x * 18, 84 + y * 18));

        for (int x = 0; x < 9; x++)
            addSlotToContainer(new Slot(playerInv, x, 8 + x * 18, 142));
    }

    @Override
    public void detectAndSendChanges() {
        super.detectAndSendChanges();
        for (IContainerListener listener : listeners) {
            if (cookTime != te.cookTime) listener.sendWindowProperty(this, 0, te.cookTime);
            if (burnTime != te.burnTime) listener.sendWindowProperty(this, 1, te.burnTime);
            if (currentBurnTime != te.currentBurnTime) listener.sendWindowProperty(this, 2, te.currentBurnTime);
        }
        cookTime = te.cookTime;
        burnTime = te.burnTime;
        currentBurnTime = te.currentBurnTime;
    }

    @Override
    public void updateProgressBar(int id, int data) {
        if (id == 0) te.cookTime = data;
        else if (id == 1) te.burnTime = data;
        else if (id == 2) te.currentBurnTime = data;
    }

    @Override
    public boolean canInteractWith(EntityPlayer playerIn) {
        return playerIn.getDistanceSq(te.getPos().add(0.5, 0.5, 0.5)) <= 64.0D;
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer playerIn, int index) {
        ItemStack stack = ItemStack.EMPTY;
        Slot slot = inventorySlots.get(index);
        if (slot != null && slot.getHasStack()) {
            ItemStack itemstack1 = slot.getStack();
            stack = itemstack1.copy();
            if (index < 3) {
                if (!mergeItemStack(itemstack1, 3, 39, true)) return ItemStack.EMPTY;
            } else if (!mergeItemStack(itemstack1, 0, 2, false)) {
                return ItemStack.EMPTY;
            }
            if (itemstack1.isEmpty()) slot.putStack(ItemStack.EMPTY);
            else slot.onSlotChanged();
        }
        return stack;
    }
}