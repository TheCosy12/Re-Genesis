package com.cosy.regenesisid.ore;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.BiomeHills;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.function.Supplier;

/**
 * Opis jednej rudy: co wypada, jak twarda jest i jak się generuje.
 * TU ZMIENIASZ GĘSTOŚĆ I WYSOKOŚCI RUD (metoda generate(...)).
 *
 * generate(żyły na chunk, wielkość żyły, minY, maxY)
 *  - żyły na chunk: może być ułamek (0.7 = średnio 7 żył na 10 chunków)
 */
public class OreType {

    public static final List<OreType> ALL = new ArrayList<>();

    // ---- Rudy z Minecrafta (odmiany w granicie, diorycie, andezycie i sandstone_hardened) ----
    // Liczby są przerzedzone względem vanilli (coal 20, iron 20, gold 2, redstone 8, diamond 1, lapis 1)
    public static final OreType COAL = new OreType("coal").harvest(0)
            .drops(() -> Items.COAL, 0, 1, 1).xp(0, 2)
            .vanilla(() -> Blocks.COAL_ORE).generate(10.0F, 10, 5, 120);

    public static final OreType IRON = new OreType("iron").harvest(1)
            .drops(() -> Item.getItemFromBlock(Blocks.IRON_ORE), 0, 1, 1).xp(0, 0)
            .vanilla(() -> Blocks.IRON_ORE).generate(7.0F, 8, 0, 64);

    public static final OreType GOLD = new OreType("gold").harvest(2)
            .drops(() -> Item.getItemFromBlock(Blocks.GOLD_ORE), 0, 1, 1).xp(0, 0)
            .vanilla(() -> Blocks.GOLD_ORE).generate(1.0F, 7, 0, 32);

    public static final OreType REDSTONE = new OreType("redstone").harvest(2)
            .drops(() -> Items.REDSTONE, 0, 4, 5).xp(1, 5)
            .vanilla(() -> Blocks.REDSTONE_ORE).generate(4.0F, 6, 0, 16);

    public static final OreType DIAMOND = new OreType("diamond").harvest(2)
            .drops(() -> Items.DIAMOND, 0, 1, 1).xp(3, 7)
            .vanilla(() -> Blocks.DIAMOND_ORE).generate(0.7F, 6, 0, 16);

    public static final OreType LAPIS = new OreType("lapis").harvest(1)
            .drops(() -> Items.DYE, 4, 4, 8).xp(2, 5)
            .vanilla(() -> Blocks.LAPIS_ORE).generate(0.6F, 5, 0, 32)
            .noVariantIn(HostRock.GRANITE); // brak tekstury granite_lapis_ore

    // Szmaragd: 1 żyła (pojedynczy blok) na chunk, wysokości 1-16, w każdej skale i w każdym biomie
    public static final OreType EMERALD = new OreType("emerald").harvest(2)
            .drops(() -> Items.EMERALD, 0, 1, 1).xp(3, 7)
            .vanilla(() -> Blocks.EMERALD_ORE).generate(1.0F, 1, 1, 16);

    // ---- Nowe rudy ----
    public static final OreType COPPER = new OreType("copper").harvest(1)
            .drops(() -> Item.getItemFromBlock(OreRegistry.getOreBlock(OreType.COPPER, HostRock.STONE)), 0, 1, 1)
            .xp(0, 0).generate(3.0F, 7, 21, 41);

    public static final OreType AMETHYST = new OreType("amethyst").harvest(2)
            .drops(() -> OreRegistry.AMETHYST_SHARD, 0, 1, 3).xp(2, 5).generate(1.2F, 4, 7, 15);

    public static final OreType JADE = new OreType("jade").harvest(2)
            .drops(() -> OreRegistry.JADE, 0, 1, 1).xp(3, 7).generate(0.8F, 3, 1, 5);

    private final String name;
    private int harvestLevel;
    private Supplier<Item> dropItem;
    private int dropMeta;
    private int minQuantity = 1;
    private int maxQuantity = 1;
    private int xpMin;
    private int xpMax;
    private Supplier<Block> vanillaBlock;
    private float veinsPerChunk;
    private int veinSize;
    private int minY;
    private int maxY;
    private boolean hillsOnly;
    private final Set<HostRock> noVariant = EnumSet.noneOf(HostRock.class);
    private final Set<HostRock> skipGenerating = EnumSet.noneOf(HostRock.class);

    private OreType(String name) {
        this.name = name;
        ALL.add(this);
    }

    private OreType harvest(int level) {
        this.harvestLevel = level;
        return this;
    }

    private OreType drops(Supplier<Item> item, int meta, int min, int max) {
        this.dropItem = item;
        this.dropMeta = meta;
        this.minQuantity = min;
        this.maxQuantity = max;
        return this;
    }

    private OreType xp(int min, int max) {
        this.xpMin = min;
        this.xpMax = max;
        return this;
    }

    private OreType vanilla(Supplier<Block> block) {
        this.vanillaBlock = block;
        return this;
    }

    private OreType generate(float veinsPerChunk, int veinSize, int minY, int maxY) {
        this.veinsPerChunk = veinsPerChunk;
        this.veinSize = veinSize;
        this.minY = minY;
        this.maxY = maxY;
        return this;
    }

    private OreType hillsOnly() {
        this.hillsOnly = true;
        return this;
    }

    private OreType noVariantIn(HostRock rock) {
        this.noVariant.add(rock);
        return this;
    }

    private OreType skipGeneratingIn(HostRock rock) {
        this.skipGenerating.add(rock);
        return this;
    }

    // ---- odczyt ----

    public String getName() {
        return name;
    }

    public int getHarvestLevel() {
        return harvestLevel;
    }

    public Item getDropItem() {
        return dropItem.get();
    }

    public int getDropMeta() {
        return dropMeta;
    }

    public int rollQuantity(Random random) {
        return minQuantity + random.nextInt(maxQuantity - minQuantity + 1);
    }

    public int rollXp(Random random) {
        return xpMax <= xpMin ? xpMin : xpMin + random.nextInt(xpMax - xpMin + 1);
    }

    /** Blok tej rudy w zwykłym kamieniu z Minecrafta, albo null dla nowych rud. */
    public Block getVanillaBlock() {
        return vanillaBlock == null ? null : vanillaBlock.get();
    }

    public boolean hasVanillaBlock() {
        return vanillaBlock != null;
    }

    public boolean hasVariantIn(HostRock rock) {
        return !noVariant.contains(rock);
    }

    public boolean generatesIn(HostRock rock) {
        return !skipGenerating.contains(rock);
    }

    public float getVeinsPerChunk() {
        return veinsPerChunk;
    }

    public int getVeinSize() {
        return veinSize;
    }

    public int getMinY() {
        return minY;
    }

    public int getMaxY() {
        return maxY;
    }

    public boolean allowsBiome(Biome biome) {
        return !hillsOnly || biome instanceof BiomeHills;
    }
}
