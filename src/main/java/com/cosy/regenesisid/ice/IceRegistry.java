package com.cosy.regenesisid.ice;

import com.cosy.regenesisid.util.Reference;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.GameRegistry;

/** Rejestruje popękany lód i włącza zimowe jaskinie (śnieg i lód na ścianach, skupiska lodu). */
@EventBusSubscriber(modid = Reference.MODID)
public class IceRegistry {

    public static final BlockCrackedIce CRACKED_ICE = new BlockCrackedIce();

    static {
        // Mniejsza waga = wcześniej. Ściany pokrywamy przed lawą, stalagmitami i grzybami,
        // a skupiska lodu robimy na końcu, żeby nic ich nie nadpisało.
        GameRegistry.registerWorldGenerator(new WinterCaveWallGen(), 7);
        GameRegistry.registerWorldGenerator(new IcePatchGen(), 13);
    }

    @SubscribeEvent
    public static void onRegisterBlocks(RegistryEvent.Register<Block> event) {
        event.getRegistry().register(CRACKED_ICE);
    }

    @SubscribeEvent
    public static void onRegisterItems(RegistryEvent.Register<Item> event) {
        event.getRegistry().register(new ItemBlock(CRACKED_ICE).setRegistryName(CRACKED_ICE.getRegistryName()));
    }
}
