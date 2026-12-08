package com.cosy.regenesisid.soul;

import com.cosy.regenesisid.util.Reference;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

/** Podłącza renderer kryształu. Tylko klient. */
@EventBusSubscriber(modid = Reference.MODID, value = Side.CLIENT)
public class SoulClient {

    @SubscribeEvent
    public static void onRegisterModels(ModelRegistryEvent event) {
        ClientRegistry.bindTileEntitySpecialRenderer(TileEntityCrystal.class, new TESRCrystal());
    }
}
