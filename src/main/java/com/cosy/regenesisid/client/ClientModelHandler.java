package com.cosy.regenesisid.client;

import com.cosy.regenesisid.init.ModBlocks;
import com.cosy.regenesisid.init.ModItems;
import com.cosy.regenesisid.util.Reference;
import net.minecraft.block.BlockLeaves;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.block.statemap.StateMap;
import net.minecraft.item.Item;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

@EventBusSubscriber(modid = Reference.MODID, value = Side.CLIENT)
public class ClientModelHandler {

    @SubscribeEvent
    public static void onModelRegister(ModelRegistryEvent event) {
        // Ignorujemy stany rozkładu liści w JSON-ie blockstates (upraszcza plik JSON)
        ModelLoader.setCustomStateMapper(
                ModBlocks.PINE_LEAVES,
                new StateMap.Builder().ignore(BlockLeaves.CHECK_DECAY, BlockLeaves.DECAYABLE).build()
        );

        for (Item item : ModItems.ITEMS) {
            ModelLoader.setCustomModelResourceLocation(
                    item, 0, new ModelResourceLocation(item.getRegistryName(), "inventory")
            );
        }
    }
}