package com.cosy.regenesisid.loot;

import com.cosy.regenesisid.util.Reference;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.GameRegistry;

/** Rejestruje dzbanek i włącza ich generowanie w jaskiniach i dungeonach. */
@EventBusSubscriber(modid = Reference.MODID)
public class LootRegistry {

    public static final BlockLootPot LOOT_POT = new BlockLootPot();

    static {
        GameRegistry.registerWorldGenerator(new LootWorldGen(), 12);
    }

    @SubscribeEvent
    public static void onRegisterBlocks(RegistryEvent.Register<Block> event) {
        event.getRegistry().register(LOOT_POT);
    }

    @SubscribeEvent
    public static void onRegisterItems(RegistryEvent.Register<Item> event) {
        event.getRegistry().register(new ItemBlock(LOOT_POT).setRegistryName(LOOT_POT.getRegistryName()));
    }
}
