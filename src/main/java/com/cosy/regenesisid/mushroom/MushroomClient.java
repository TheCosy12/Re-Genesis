package com.cosy.regenesisid.mushroom;

import com.cosy.regenesisid.util.Reference;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.item.Item;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

/** Modele przedmiotów grzybów (ikony w ekwipunku). Tylko klient. */
@EventBusSubscriber(modid = Reference.MODID, value = Side.CLIENT)
public class MushroomClient {

    @SubscribeEvent
    public static void onRegisterModels(ModelRegistryEvent event) {
        for (BlockCaveMushroom mushroom : MushroomRegistry.getAll()) {
            ModelLoader.setCustomModelResourceLocation(Item.getItemFromBlock(mushroom), 0,
                    new ModelResourceLocation(mushroom.getRegistryName(), "inventory"));
        }
    }
}
