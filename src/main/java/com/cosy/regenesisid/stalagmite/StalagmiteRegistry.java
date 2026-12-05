package com.cosy.regenesisid.stalagmite;

import com.cosy.regenesisid.ore.OreRegistry;
import com.cosy.regenesisid.util.Reference;
import net.minecraft.block.Block;
import net.minecraft.block.BlockStone;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.GameRegistry;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Predicate;

/**
 * Lista wszystkich stalagmitów i ich rejestracja w grze.
 *
 * ŻEBY DODAĆ NOWY WARIANT (np. sandstone):
 *   1. Dopisz tu jedną linijkę: register("sandstone", state -> state.getBlock() == Blocks.SANDSTONE);
 *   2. Dodaj pliki: 2 tekstury, blockstate, 2 modele i tekstura ikony (patrz instrukcja).
 *   3. Dopisz nazwę w en_us.lang.
 * Generator świata sam zacznie go używać na pasującym podłożu.
 */
@EventBusSubscriber(modid = Reference.MODID)
public class StalagmiteRegistry {

    private static final List<BlockStalagmite> ALL = new ArrayList<>();

    static {
        // ---- WARIANTY: nazwa + warunek "na jakim podłożu rośnie" ----
        register("stone", stoneVariant(BlockStone.EnumType.STONE));
        register("granite", stoneVariant(BlockStone.EnumType.GRANITE));
        register("diorite", stoneVariant(BlockStone.EnumType.DIORITE));
        register("andesite", stoneVariant(BlockStone.EnumType.ANDESITE));
        // Pustynia: ściany jaskiń to sandstone_hardened, a płytko pod piaskiem zwykły sandstone
        register("sandstone_hardened", state -> state.getBlock() == OreRegistry.SANDSTONE_HARDENED
                || state.getBlock() == Blocks.SANDSTONE);

        // Generator świata (uruchamia się przy tworzeniu nowych kawałków mapy)
        GameRegistry.registerWorldGenerator(new StalagmiteWorldGen(), 10);
    }

    private static void register(String name, Predicate<IBlockState> ground) {
        ALL.add(new BlockStalagmite("stalagmite_" + name, ground));
    }

    // Zwykły kamień, granit, dioryt i andezyt to ten sam blok (Blocks.STONE) w różnych wariantach.
    // Wersje wypolerowane (smooth) celowo nie pasują.
    private static Predicate<IBlockState> stoneVariant(BlockStone.EnumType type) {
        return state -> state.getBlock() == Blocks.STONE && state.getValue(BlockStone.VARIANT) == type;
    }

    public static List<BlockStalagmite> getAll() {
        return Collections.unmodifiableList(ALL);
    }

    /** Zwraca stalagmit pasujący do podłoża albo null, jeśli na tym bloku nic nie rośnie. */
    public static BlockStalagmite forGround(IBlockState state) {
        for (BlockStalagmite stalagmite : ALL) {
            if (stalagmite.matchesGround(state)) {
                return stalagmite;
            }
        }
        return null;
    }

    @SubscribeEvent
    public static void onRegisterBlocks(RegistryEvent.Register<Block> event) {
        for (BlockStalagmite stalagmite : ALL) {
            event.getRegistry().register(stalagmite);
        }
    }

    @SubscribeEvent
    public static void onRegisterItems(RegistryEvent.Register<Item> event) {
        for (BlockStalagmite stalagmite : ALL) {
            event.getRegistry().register(new ItemBlock(stalagmite).setRegistryName(stalagmite.getRegistryName()));
        }
    }
}
