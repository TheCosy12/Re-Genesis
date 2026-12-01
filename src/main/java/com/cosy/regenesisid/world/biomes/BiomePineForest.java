package com.cosy.regenesisid.world.biomes;

import com.cosy.regenesisid.world.gen.WorldGenPineTree;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.feature.WorldGenAbstractTree;
import java.util.Random;

public class BiomePineForest extends Biome {
    private static final WorldGenPineTree PINE_TREE = new WorldGenPineTree(false);

    // Kolory zapisane jako 0xRRGGBB (czerwony, zielony, niebieski)
    private static final int GRASS_COLOR = 0x5C8F4A;
    private static final int WATER_COLOR = 0x3A7CA5;
    private static final int FOLIAGE_DARK_COLOR = 0x3F7A4A; // ciemny odcień (taki jak teraz)
    private static final int FOLIAGE_LIGHT_COLOR = 0x7FC24A; // jasny odcień

    public BiomePineForest() {
        super(new BiomeProperties("Pine Forest")
                .setBaseHeight(0.25F)
                .setHeightVariation(0.2F)
                .setTemperature(0.3F)
                .setRainfall(0.6F)
                .setWaterColor(WATER_COLOR));
        setRegistryName("pine_forest");

        this.decorator.treesPerChunk = 8;
        this.decorator.grassPerChunk = 4;
        this.spawnableCreatureList.add(new SpawnListEntry(EntityWolf.class, 5, 2, 4));
    }

    @Override
    public WorldGenAbstractTree getRandomTreeFeature(Random rand) {
        return PINE_TREE;
    }

    @Override
    public int getGrassColorAtPos(BlockPos pos) {
        return GRASS_COLOR;
    }

    @Override
    public int getFoliageColorAtPos(BlockPos pos) {
        // Szum zwraca liczbę od 0 do 1. Mniejsza skala (0.06) = większe plamy.
        float n = smoothNoise(pos.getX() * 0.06F, pos.getZ() * 0.06F);
        // Podniesienie do kwadratu sprawia, że jasne plamy są rzadsze niż ciemne
        float t = n * n;
        return blend(FOLIAGE_DARK_COLOR, FOLIAGE_LIGHT_COLOR, t);
    }

    // Płynne mieszanie dwóch kolorów (t = 0 daje kolor a, t = 1 daje kolor b)
    private static int blend(int a, int b, float t) {
        int r = (int) (((a >> 16) & 0xFF) * (1 - t) + ((b >> 16) & 0xFF) * t);
        int g = (int) (((a >> 8) & 0xFF) * (1 - t) + ((b >> 8) & 0xFF) * t);
        int bl = (int) ((a & 0xFF) * (1 - t) + (b & 0xFF) * t);
        return (r << 16) | (g << 8) | bl;
    }

    // Losowa, ale zawsze taka sama liczba 0..1 dla danego punktu
    private static float hash(int x, int z) {
        int h = x * 374761393 + z * 668265263;
        h = (h ^ (h >> 13)) * 1274126177;
        h = h ^ (h >> 16);
        return (h & 0xFFFF) / 65535.0F;
    }

    // Płynny szum: miesza losowe wartości z czterech sąsiednich punktów siatki
    private static float smoothNoise(float x, float z) {
        int x0 = (int) Math.floor(x);
        int z0 = (int) Math.floor(z);
        float fx = x - x0;
        float fz = z - z0;
        fx = fx * fx * (3 - 2 * fx);
        fz = fz * fz * (3 - 2 * fz);
        float top = hash(x0, z0) + (hash(x0 + 1, z0) - hash(x0, z0)) * fx;
        float bottom = hash(x0, z0 + 1) + (hash(x0 + 1, z0 + 1) - hash(x0, z0 + 1)) * fx;
        return top + (bottom - top) * fz;
    }
}