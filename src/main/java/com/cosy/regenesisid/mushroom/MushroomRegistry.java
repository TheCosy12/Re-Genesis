package com.cosy.regenesisid.mushroom;

import com.cosy.regenesisid.util.Reference;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.GameRegistry;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Lista grzybów i ich rejestracja.
 *
 * ŻEBY DODAĆ NOWY GRZYB: dopisz jedną linijkę register(...), dodaj teksturę, blockstate i 2 modele
 * (skopiuj pliki któregoś grzyba i zmień nazwę) oraz nazwę w en_us.lang.
 */
@EventBusSubscriber(modid = Reference.MODID)
public class MushroomRegistry {

    private static final List<BlockCaveMushroom> ALL = new ArrayList<>();

    static {
        // register(nazwa, jasność 0-1, minY, maxY, waga)
        register("glow_shroom", 0.47F, 8, 62, 6);   // świeci słabo (poziom 7), w całych jaskiniach
        register("ember_shroom", 0.80F, 4, 28, 4);  // świeci mocno (poziom 12), tylko głęboko
        register("pale_shroom", 0.0F, 16, 62, 3);   // nie świeci, dla urozmaicenia

        GameRegistry.registerWorldGenerator(new MushroomWorldGen(), 11);
    }

    private static void register(String name, float light, int minY, int maxY, int weight) {
        ALL.add(new BlockCaveMushroom(name, light, minY, maxY, weight));
    }

    public static List<BlockCaveMushroom> getAll() {
        return Collections.unmodifiableList(ALL);
    }

    /** Losuje grzyba pasującego do wysokości (z uwzględnieniem wag) albo null. */
    public static BlockCaveMushroom pick(int y, Random random) {
        int total = 0;
        for (BlockCaveMushroom m : ALL) {
            if (y >= m.getMinY() && y <= m.getMaxY()) {
                total += m.getWeight();
            }
        }
        if (total <= 0) {
            return null;
        }
        int roll = random.nextInt(total);
        for (BlockCaveMushroom m : ALL) {
            if (y >= m.getMinY() && y <= m.getMaxY()) {
                roll -= m.getWeight();
                if (roll < 0) {
                    return m;
                }
            }
        }
        return null;
    }

    @SubscribeEvent
    public static void onRegisterBlocks(RegistryEvent.Register<Block> event) {
        for (BlockCaveMushroom mushroom : ALL) {
            event.getRegistry().register(mushroom);
        }
    }

    @SubscribeEvent
    public static void onRegisterItems(RegistryEvent.Register<Item> event) {
        for (BlockCaveMushroom mushroom : ALL) {
            event.getRegistry().register(new ItemBlock(mushroom).setRegistryName(mushroom.getRegistryName()));
        }
    }
}
