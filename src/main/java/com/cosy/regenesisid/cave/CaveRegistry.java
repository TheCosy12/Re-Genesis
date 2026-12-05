package com.cosy.regenesisid.cave;

import com.cosy.regenesisid.util.Reference;
import net.minecraft.block.Block;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.GameRegistry;

/**
 * Włącza przebudowę jaskiń: podmienia generatory jaskiń i kanionów, dodaje jeziora lawy
 * i zarośnięte jaskinie w dżungli. Ustawienia są na górze poszczególnych klas.
 */
@EventBusSubscriber(modid = Reference.MODID)
public class CaveRegistry {

    static {
        // Generatory terenu (jaskinie, kaniony, podmiana skał) słuchają zdarzeń na osobnej magistrali Forge
        MinecraftForge.TERRAIN_GEN_BUS.register(new CaveGenHandler());
        // Dekoracje po wygenerowaniu terenu (mniejsza waga = wcześniej)
        GameRegistry.registerWorldGenerator(new LavaLakeGen(), 8);      // przed grzybami i stalagmitami
        GameRegistry.registerWorldGenerator(new JungleCaveGen(), 9);    // omszałe jaskinie w dżungli
    }

    // Pusta metoda: wymusza załadowanie tej klasy przy starcie gry, żeby uruchomił się blok static powyżej
    @SubscribeEvent
    public static void onRegisterBlocks(RegistryEvent.Register<Block> event) {
    }
}
