package com.cosy.regenesisid.tools;

import com.cosy.regenesisid.util.Reference;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.item.Item;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

/** Modele przedmiotów narzędzi i zbroi (ikony). Tylko klient. */
@EventBusSubscriber(modid = Reference.MODID, value = Side.CLIENT)
public class ToolsClient {

    @SubscribeEvent
    public static void onRegisterModels(ModelRegistryEvent event) {
        for (Item item : ToolsRegistry.getAll()) {
            ModelLoader.setCustomModelResourceLocation(item, 0,
                    new ModelResourceLocation(item.getRegistryName().toString(), "inventory"));
        }
    }
}
