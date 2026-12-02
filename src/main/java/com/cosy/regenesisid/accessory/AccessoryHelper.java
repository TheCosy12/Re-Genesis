package com.cosy.regenesisid.accessory;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.items.ItemStackHandler;

public class AccessoryHelper {

    /** Zwraca true, jeśli gracz ma dany przedmiot założony w którymkolwiek slocie akcesoriów. */
    public static boolean has(EntityPlayer player, Item item) {
        return !find(player, item).isEmpty();
    }

    /** Zwraca założony przedmiot (ten sam obiekt, który leży w slocie) albo ItemStack.EMPTY. */
    public static ItemStack find(EntityPlayer player, Item item) {
        IAccessories acc = player.getCapability(AccessoryCapability.ACCESSORIES, null);
        if (acc == null) {
            return ItemStack.EMPTY;
        }
        ItemStackHandler handler = acc.getHandler();
        for (int i = 0; i < handler.getSlots(); i++) {
            ItemStack stack = handler.getStackInSlot(i);
            if (stack.getItem() == item) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }
}
