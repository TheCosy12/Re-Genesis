package com.cosy.regenesisid.cave;

import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkPrimer;
import net.minecraft.world.gen.MapGenRavine;

/** Dodatkowy generator kanionów: to samo co w Minecrafcie, ale z innym losowaniem (inne miejsca). */
public class ExtraRavine extends MapGenRavine {

    private final long salt;

    public ExtraRavine(long salt) {
        this.salt = salt;
    }

    @Override
    protected void recursiveGenerate(World world, int chunkX, int chunkZ, int originalX, int originalZ,
                                     ChunkPrimer primer) {
        // Zmieniamy ziarno losowania, żeby kaniony wypadły w innych miejscach niż oryginalne
        rand.setSeed(rand.nextLong() ^ salt);
        super.recursiveGenerate(world, chunkX, chunkZ, originalX, originalZ, primer);
    }
}
