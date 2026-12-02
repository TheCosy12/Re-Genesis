package com.cosy.regenesisid.stalagmite;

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

@EventBusSubscriber(modid = Reference.MODID)
public class StalagmiteRegistry {

    private static final List<BlockStalagmite> ALL = new ArrayList<>();

    static {
        // ---- WARIANTY: nazwa + warunek "na jakim podłożu rośnie" ----
        register("stone", stoneVariant(BlockStone.EnumType.STONE));
        register("granite", stoneVariant(BlockStone.EnumType.GRANITE));
        register("diorite", stoneVariant(BlockStone.EnumType.DIORITE));
        register("andesite", stoneVariant(BlockStone.EnumType.ANDESITE));

        // Generator świata
        GameRegistry.registerWorldGenerator(new StalagmiteWorldGen(), 10);
    }

    private static void register(String name, Predicate<IBlockState> ground) {
        ALL.add(new BlockStalagmite("stalagmite_" + name, ground));
    }

    private static Predicate<IBlockState> stoneVariant(BlockStone.EnumType type) {
        return state -> state.getBlock() == Blocks.STONE && state.getValue(BlockStone.VARIANT) == type;
    }

    public static List<BlockStalagmite> getAll() {
        return Collections.unmodifiableList(ALL);
    }

    /** Zwraca stalagmit pasujący do podłoża albo null. */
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