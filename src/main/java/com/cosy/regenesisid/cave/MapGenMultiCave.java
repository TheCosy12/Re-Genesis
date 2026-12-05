package com.cosy.regenesisid.cave;

import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkPrimer;
import net.minecraft.world.gen.MapGenBase;

/**
 * Zwykłe jaskinie z Minecrafta + nasze wielkie jaskinie (kawerny)
 * + podmiana skał (mini biomy granitu/diorytu/andezytu, sandstone_hardened na pustyni).
 */
public class MapGenMultiCave extends MapGenBase {

    private final MapGenBase vanilla;
    private final MapGenCaverns caverns = new MapGenCaverns();
    private final RockPatchGen rockPatches = new RockPatchGen();

    public MapGenMultiCave(MapGenBase vanilla) {
        this.vanilla = vanilla;
    }

    @Override
    public void generate(World world, int chunkX, int chunkZ, ChunkPrimer primer) {
        vanilla.generate(world, chunkX, chunkZ, primer);
        caverns.generate(world, chunkX, chunkZ, primer);
        rockPatches.apply(world, chunkX, chunkZ, primer); // na końcu, żeby ściany jaskiń dostały nową skałę
    }
}
