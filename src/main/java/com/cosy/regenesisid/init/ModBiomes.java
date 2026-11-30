package com.cosy.regenesisid.init;

import com.cosy.regenesisid.world.biomes.BiomePineForest;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.BiomeManager;
import net.minecraftforge.common.BiomeManager.BiomeEntry;
import net.minecraftforge.common.BiomeManager.BiomeType;
import net.minecraftforge.registries.IForgeRegistry;

public class ModBiomes {
    public static final Biome PINE_FOREST = new BiomePineForest();

    public static void registerBiomes(IForgeRegistry<Biome> registry) {
        registry.register(PINE_FOREST);
        BiomeDictionary.addTypes(PINE_FOREST, BiomeDictionary.Type.FOREST, BiomeDictionary.Type.CONIFEROUS);
        BiomeManager.addBiome(BiomeType.COOL, new BiomeEntry(PINE_FOREST, 10));
        BiomeManager.addSpawnBiome(PINE_FOREST);
    }
}