package com.cosy.regenesisid.cave;

import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkPrimer;
import net.minecraft.world.gen.MapGenBase;

/** Kaniony z Minecrafta + dodatkowe kopie z innym losowaniem (więcej kanionów). */
public class MapGenMultiRavine extends MapGenBase {

    // ---- USTAWIENIE ----
    // Ile dodatkowych generatorów kanionów dokładamy do oryginalnego (0 = bez zmian, 2 = około 3x częściej)
    private static final int EXTRA_GENERATORS = 2;

    private final MapGenBase vanilla;
    private final MapGenBase[] extras = new MapGenBase[EXTRA_GENERATORS];

    public MapGenMultiRavine(MapGenBase vanilla) {
        this.vanilla = vanilla;
        for (int i = 0; i < EXTRA_GENERATORS; i++) {
            extras[i] = new ExtraRavine(0x5DEECE66DL * (i + 1) + 11L * i);
        }
    }

    @Override
    public void generate(World world, int chunkX, int chunkZ, ChunkPrimer primer) {
        vanilla.generate(world, chunkX, chunkZ, primer);
        for (MapGenBase extra : extras) {
            extra.generate(world, chunkX, chunkZ, primer);
        }
    }
}
