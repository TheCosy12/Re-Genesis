package com.cosy.regenesisid.accessory;

import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityInject;

public class AccessoryCapability {
    /** Forge sam wstawia tu wartość po zarejestrowaniu capability w preInit. */
    @CapabilityInject(IAccessories.class)
    public static Capability<IAccessories> ACCESSORIES = null;
}
