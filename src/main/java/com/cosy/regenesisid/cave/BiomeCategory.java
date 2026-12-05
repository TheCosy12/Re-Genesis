package com.cosy.regenesisid.cave;

import net.minecraft.world.biome.Biome;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.BiomeDictionary.Type;

/** Dzieli biomy na kategorie, od których zależy rodzaj skały i wystrój jaskiń. */
public class BiomeCategory {

    /** Biomy umiarkowane: równiny i lasy (bez zimnych, gorących, dżungli, sawann, bagien, gór, oceanów). */
    public static boolean isTemperate(Biome biome) {
        if (!has(biome, Type.FOREST) && !has(biome, Type.PLAINS)) {
            return false;
        }
        return !(has(biome, Type.COLD) || has(biome, Type.HOT) || has(biome, Type.SANDY)
                || has(biome, Type.JUNGLE) || has(biome, Type.SAVANNA) || has(biome, Type.MESA)
                || has(biome, Type.SWAMP) || has(biome, Type.MOUNTAIN) || has(biome, Type.OCEAN)
                || has(biome, Type.RIVER) || has(biome, Type.BEACH));
    }

    /** Pustynie (piaszczyste biomy bez plaż). */
    public static boolean isDesert(Biome biome) {
        return has(biome, Type.SANDY) && !has(biome, Type.BEACH);
    }

    public static boolean isJungle(Biome biome) {
        return has(biome, Type.JUNGLE);
    }

    /** Biomy zimowe: śnieżne (lodowe równiny, zimowa tajga, lodowe góry), bez zamarzniętych oceanów. */
    public static boolean isWinter(Biome biome) {
        return has(biome, Type.SNOWY) && !has(biome, Type.OCEAN);
    }

    private static boolean has(Biome biome, Type type) {
        return BiomeDictionary.hasType(biome, type);
    }
}
