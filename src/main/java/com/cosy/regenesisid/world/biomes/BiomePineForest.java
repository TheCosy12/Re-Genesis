package com.cosy.regenesisid.world.biomes;

import com.cosy.regenesisid.world.gen.WorldGenPineTree;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.feature.WorldGenAbstractTree;
import java.util.Random;

public class BiomePineForest extends Biome {
    private static final WorldGenPineTree PINE_TREE = new WorldGenPineTree(false);

    public BiomePineForest() {
        super(new BiomeProperties("Pine Forest")
                .setBaseHeight(0.25F)
                .setHeightVariation(0.2F)
                .setTemperature(0.3F)
                .setRainfall(0.6F));
        setRegistryName("pine_forest");

        this.decorator.treesPerChunk = 8;
        this.decorator.grassPerChunk = 4;
        this.spawnableCreatureList.add(new SpawnListEntry(EntityWolf.class, 5, 2, 4));
    }

    @Override
    public WorldGenAbstractTree getRandomTreeFeature(Random rand) {
        return PINE_TREE;
    }
}