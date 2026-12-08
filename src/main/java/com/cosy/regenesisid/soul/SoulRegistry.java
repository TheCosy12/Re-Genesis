package com.cosy.regenesisid.soul;

import com.cosy.regenesisid.accessory.AccessoryType;
import com.cosy.regenesisid.items.ItemAccessory;
import com.cosy.regenesisid.util.Reference;
import net.minecraft.block.Block;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.GameRegistry;

/**
 * Rejestruje Pierścień Duszy i Kryształ Odkupienia.
 * Pierścień Duszy to zwykły przedmiot slotu pierścienia. Rejestruje go istniejący system przedmiotów moda
 * (konstruktor ItemBase dodaje go do listy), więc nie trzeba nic zmieniać w ModItems.
 * Nie ma receptury (nie można go wytworzyć).
 */
@EventBusSubscriber(modid = Reference.MODID)
public class SoulRegistry {

    public static final Block CRYSTAL = new BlockCrystalOfRedemption();
    public static final Item RING_SOUL = new ItemAccessory("ring_soul", AccessoryType.RING);

    @SubscribeEvent
    public static void onRegisterBlocks(RegistryEvent.Register<Block> event) {
        event.getRegistry().register(CRYSTAL);
        GameRegistry.registerTileEntity(TileEntityCrystal.class, new ResourceLocation(Reference.MODID, "crystal_of_redemption"));
    }

    @SubscribeEvent
    public static void onRegisterItems(RegistryEvent.Register<Item> event) {
        // Totem Nieśmiertelności jest usunięty z gry: chowamy go też z kreatywnego
        Items.TOTEM_OF_UNDYING.setCreativeTab(null);
    }
}
