package com.cosy.regenesisid.network;

import com.cosy.regenesisid.util.Reference;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;

public class ModNetwork {

    public static final SimpleNetworkWrapper CHANNEL = NetworkRegistry.INSTANCE.newSimpleChannel(Reference.MODID);

    /** Wywołaj w preInit. Każda wiadomość ma swój unikalny numer. */
    public static void init() {
        CHANNEL.registerMessage(MessageHook.Handler.class, MessageHook.class, 0, Side.SERVER);
        CHANNEL.registerMessage(MessageDoubleJump.Handler.class, MessageDoubleJump.class, 1, Side.SERVER);
        CHANNEL.registerMessage(MessageHookRelease.Handler.class, MessageHookRelease.class, 2, Side.SERVER);
    }
}
