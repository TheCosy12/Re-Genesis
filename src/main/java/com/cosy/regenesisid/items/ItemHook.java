package com.cosy.regenesisid.items;

import com.cosy.regenesisid.accessory.AccessoryType;
import com.cosy.regenesisid.accessory.HookLogic;
import com.cosy.regenesisid.util.Reference;
import net.minecraft.util.ResourceLocation;

/** Hak. Ma dwie tekstury: normalną i "wypuszczoną" (gdy hak jest w użyciu). */
public class ItemHook extends ItemAccessory {

    public ItemHook() {
        super("hook", AccessoryType.HOOK);
        // Właściwość "cast" = 1, gdy hak jest wypuszczony. Model JSON wybiera na jej podstawie teksturę.
        addPropertyOverride(new ResourceLocation(Reference.MODID, "cast"),
                (stack, world, entity) -> HookLogic.getState(stack) != HookLogic.STATE_NONE ? 1.0F : 0.0F);
    }
}
