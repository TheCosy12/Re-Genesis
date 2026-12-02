package com.cosy.regenesisid.stalagmite;

import com.cosy.regenesisid.util.Reference;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.item.Item;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

@EventBusSubscriber(modid = Reference.MODID, value = Side.CLIENT)
public class StalagmiteClient {

    @SubscribeEvent
    public static void onRegisterModels(ModelRegistryEvent event) {
        for (BlockStalagmite stalagmite : StalagmiteRegistry.getAll()) {
            ModelLoader.setCustomModelResourceLocation(
                    Item.getItemFromBlock(stalagmite), 0,
                    new ModelResourceLocation(stalagmite.getRegistryName(), "inventory"));
        }
    }
}