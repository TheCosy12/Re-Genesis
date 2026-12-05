package com.cosy.regenesisid.dev;

import com.cosy.regenesisid.util.Reference;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

/** Model przedmiotów deweloperskich (ikona). Tylko klient. */
@EventBusSubscriber(modid = Reference.MODID, value = Side.CLIENT)
public class DevClient {

    @SubscribeEvent
    public static void onRegisterModels(ModelRegistryEvent event) {
        ModelLoader.setCustomModelResourceLocation(DevRegistry.BIOME_LOCATOR, 0,
                new ModelResourceLocation(DevRegistry.BIOME_LOCATOR.getRegistryName(), "inventory"));
    }
}
