package com.cosy.regenesisid.dev;

import com.cosy.regenesisid.util.Reference;
import net.minecraft.item.Item;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** Przedmioty deweloperskie (tylko w kreatywnym, bez receptur). */
@EventBusSubscriber(modid = Reference.MODID)
public class DevRegistry {

    public static final Item BIOME_LOCATOR = new ItemBiomeLocator();

    @SubscribeEvent
    public static void onRegisterItems(RegistryEvent.Register<Item> event) {
        event.getRegistry().register(BIOME_LOCATOR);
    }
}
