package com.cosy.regenesisid.accessory;

import net.minecraftforge.items.ItemStackHandler;

public class Accessories implements IAccessories {

    private final ItemStackHandler handler = new ItemStackHandler(AccessoryType.values().length) {
        @Override
        public int getSlotLimit(int slot) {
            return 1; // w każdym slocie tylko 1 przedmiot
        }
    };

    @Override
    public ItemStackHandler getHandler() {
        return handler;
    }
}
