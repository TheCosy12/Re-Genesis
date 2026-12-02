package com.cosy.regenesisid.accessory;

import com.cosy.regenesisid.util.Reference;
import net.minecraft.util.ResourceLocation;

/**
 * Rodzaje akcesoriów. KOLEJNOŚĆ TU = KOLEJNOŚĆ SLOTÓW (od góry):
 * slot 1 = RING, slot 2 = NECKLACE, slot 3 = WINGS, slot 4 = HOOK.
 */
public enum AccessoryType {
    RING("ring"),
    NECKLACE("necklace"),
    WINGS("wings"),
    HOOK("hook");

    private final String name;

    AccessoryType(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    /** Ikona widoczna w pustym slocie: textures/items/empty_slot_<nazwa>.png */
    public ResourceLocation getIconLocation() {
        return new ResourceLocation(Reference.MODID, "items/empty_slot_" + name);
    }
}
