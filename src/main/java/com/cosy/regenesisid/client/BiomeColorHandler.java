package com.cosy.regenesisid.client;

import com.cosy.regenesisid.util.Reference;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.terraingen.BiomeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

@EventBusSubscriber(modid = Reference.MODID, value = Side.CLIENT)
public class BiomeColorHandler {

    // Kolor zapisany jako 0xRRGGBB. Złota trawa sawanny.
    private static final int SAVANNA_GRASS_COLOR = 0xD2B548;

    @SubscribeEvent
    public static void onGrassColor(BiomeEvent.GetGrassColor event) {
        ResourceLocation name = event.getBiome().getRegistryName();
        // Łapiemy każdy biom z "savanna" w nazwie (sawanna, plateau, odmiany)
        if (name != null && name.toString().contains("savanna")) {
            event.setNewColor(SAVANNA_GRASS_COLOR);
        }
    }
}