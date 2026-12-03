package com.cosy.regenesisid.ore;

import com.cosy.regenesisid.util.Reference;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.item.Item;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

/** Modele przedmiotów rud (ikony w ekwipunku). Tylko klient. */
@EventBusSubscriber(modid = Reference.MODID, value = Side.CLIENT)
public class OreClient {

    @SubscribeEvent
    public static void onRegisterModels(ModelRegistryEvent event) {
        for (Block block : OreRegistry.getAllBlocks()) {
            register(Item.getItemFromBlock(block), block.getRegistryName().toString());
        }
        for (Item item : OreRegistry.getAllItems()) {
            register(item, item.getRegistryName().toString());
        }
    }

    private static void register(Item item, String registryName) {
        ModelLoader.setCustomModelResourceLocation(item, 0, new ModelResourceLocation(registryName, "inventory"));
    }
}
