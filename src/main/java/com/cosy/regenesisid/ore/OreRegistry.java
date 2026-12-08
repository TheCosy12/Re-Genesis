package com.cosy.regenesisid.ore;

import com.cosy.regenesisid.util.ModTabs;
import com.cosy.regenesisid.util.Reference;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.GameRegistry;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Tworzy i rejestruje wszystkie bloki rud, sandstone_hardened oraz przedmioty (jadeit, miedź, ametyst).
 * Bloki powstają pętlą: każda ruda x każda skała (jeśli istnieje dla niej odmiana).
 */
@EventBusSubscriber(modid = Reference.MODID)
public class OreRegistry {

    public static final Block SANDSTONE_HARDENED;
    public static final Item JADE;
    public static final Item COPPER_INGOT;
    public static final Item AMETHYST_SHARD;
    public static final Item RAW_IRON;
    public static final Item RAW_GOLD;
    public static final Item RAW_COPPER;

    private static final Map<String, Block> ORE_BLOCKS = new LinkedHashMap<>();
    private static final List<Block> ALL_BLOCKS = new ArrayList<>();
    private static final List<Item> ALL_ITEMS = new ArrayList<>();

    static {
        // Nowa skała ścian jaskiń pustynnych (generowanie dojdzie przy jaskiniach)
        SANDSTONE_HARDENED = new Block(Material.ROCK) {
            {
                setSoundType(SoundType.STONE); // tu wolno, bo jesteśmy wewnątrz podklasy bloku
            }
        };
        SANDSTONE_HARDENED.setRegistryName("sandstone_hardened");
        SANDSTONE_HARDENED.setTranslationKey("sandstone_hardened");
        SANDSTONE_HARDENED.setCreativeTab(ModTabs.REGENESIS_TAB);
        SANDSTONE_HARDENED.setHardness(0.8F);
        SANDSTONE_HARDENED.setResistance(4.0F);
        SANDSTONE_HARDENED.setHarvestLevel("pickaxe", 0);
        ALL_BLOCKS.add(SANDSTONE_HARDENED);

        JADE = createItem("jade");
        COPPER_INGOT = createItem("copper_ingot");
        AMETHYST_SHARD = createItem("amethyst_shard");
        RAW_IRON = createItem("raw_iron");
        RAW_GOLD = createItem("raw_gold");
        RAW_COPPER = createItem("raw_copper");

        for (OreType ore : OreType.ALL) {
            for (HostRock host : HostRock.values()) {
                if (!ore.hasVariantIn(host)) {
                    continue; // brak tekstury tej odmiany
                }
                if (host == HostRock.STONE && ore.hasVanillaBlock()) {
                    continue; // w zwykłym kamieniu używamy rudy z Minecrafta
                }
                String name = blockName(ore, host);
                BlockOreVariant block = new BlockOreVariant(name, ore);
                ORE_BLOCKS.put(key(ore, host), block);
                ALL_BLOCKS.add(block);
            }
        }

        // Generator rud oraz wyłączenie rud z vanilli (żeby nie dublowały się z naszymi)
        GameRegistry.registerWorldGenerator(new OreGenerator(), 5);
        MinecraftForge.ORE_GEN_BUS.register(new VanillaOreBlocker());
    }

    private static Item createItem(String name) {
        Item item = new Item();
        item.setRegistryName(name);
        item.setTranslationKey(name);
        item.setCreativeTab(ModTabs.REGENESIS_TAB);
        ALL_ITEMS.add(item);
        return item;
    }

    private static String key(OreType ore, HostRock host) {
        return ore.getName() + ":" + host.getName();
    }

    /** Nazwa bloku: copper_ore (nowa ruda w kamieniu) albo granite_coal_ore (ruda w innej skale). */
    private static String blockName(OreType ore, HostRock host) {
        return host == HostRock.STONE ? ore.getName() + "_ore" : host.getName() + "_" + ore.getName() + "_ore";
    }

    /** Blok rudy dla danej rudy i skały, albo null, jeśli takiej odmiany nie ma. */
    public static Block getOreBlock(OreType ore, HostRock host) {
        if (host == HostRock.STONE && ore.hasVanillaBlock()) {
            return ore.getVanillaBlock();
        }
        return ORE_BLOCKS.get(key(ore, host));
    }

    public static List<Block> getAllBlocks() {
        return Collections.unmodifiableList(ALL_BLOCKS);
    }

    public static List<Item> getAllItems() {
        return Collections.unmodifiableList(ALL_ITEMS);
    }

    @SubscribeEvent
    public static void onRegisterBlocks(RegistryEvent.Register<Block> event) {
        for (Block block : ALL_BLOCKS) {
            event.getRegistry().register(block);
        }
    }

    @SubscribeEvent
    public static void onRegisterItems(RegistryEvent.Register<Item> event) {
        for (Block block : ALL_BLOCKS) {
            event.getRegistry().register(new ItemBlock(block).setRegistryName(block.getRegistryName()));
        }
        for (Item item : ALL_ITEMS) {
            event.getRegistry().register(item);
        }
        // Surowe rudy -> sztabki (piec i blast furnace korzystają z tych samych receptur przetapiania)
        GameRegistry.addSmelting(RAW_IRON, new ItemStack(Items.IRON_INGOT), 0.7F);
        GameRegistry.addSmelting(RAW_GOLD, new ItemStack(Items.GOLD_INGOT), 1.0F);
        GameRegistry.addSmelting(RAW_COPPER, new ItemStack(COPPER_INGOT), 0.7F);

        // Bloki rud tych trzech metali (np. z Silk Touch) też da się przetopić na sztabki
        smeltOreBlocks(OreType.IRON, new ItemStack(Items.IRON_INGOT), 0.7F);
        smeltOreBlocks(OreType.GOLD, new ItemStack(Items.GOLD_INGOT), 1.0F);
        smeltOreBlocks(OreType.COPPER, new ItemStack(COPPER_INGOT), 0.7F);
    }

    // Dodaje przetapianie wszystkich bloków danej rudy (we wszystkich skałach). Rudy z Minecrafta już to mają.
    private static void smeltOreBlocks(OreType ore, ItemStack result, float xp) {
        for (HostRock host : HostRock.values()) {
            Block block = getOreBlock(ore, host);
            if (block != null && block != ore.getVanillaBlock()) {
                GameRegistry.addSmelting(block, result, xp);
            }
        }
    }
}
