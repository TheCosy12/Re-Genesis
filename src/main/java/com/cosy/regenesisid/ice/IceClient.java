package com.cosy.regenesisid.ice;

import com.cosy.regenesisid.util.Reference;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.item.Item;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

/** Model przedmiotu popękanego lodu (ikona w ekwipunku). Tylko klient. */
@EventBusSubscriber(modid = Reference.MODID, value = Side.CLIENT)
public class IceClient {

    @SubscribeEvent
    public static void onRegisterModels(ModelRegistryEvent event) {
        ModelLoader.setCustomModelResourceLocation(Item.getItemFromBlock(IceRegistry.CRACKED_ICE), 0,
                new ModelResourceLocation(IceRegistry.CRACKED_ICE.getRegistryName(), "inventory"));
    }
}
