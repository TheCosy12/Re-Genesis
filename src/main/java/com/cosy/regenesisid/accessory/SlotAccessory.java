package com.cosy.regenesisid.accessory;

import com.cosy.regenesisid.items.ItemAccessory;
import net.minecraft.item.ItemStack;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.SlotItemHandler;

import javax.annotation.Nonnull;

/** Slot, do którego pasuje tylko przedmiot określonego typu. */
public class SlotAccessory extends SlotItemHandler {

    private final AccessoryType type;

    public SlotAccessory(IItemHandler handler, int index, int x, int y, AccessoryType type) {
        super(handler, index, x, y);
        this.type = type;
    }

    @Override
    public boolean isItemValid(@Nonnull ItemStack stack) {
        return stack.getItem() instanceof ItemAccessory
                && ((ItemAccessory) stack.getItem()).getType() == type;
    }

    @Override
    public int getSlotStackLimit() {
        return 1;
    }
}
