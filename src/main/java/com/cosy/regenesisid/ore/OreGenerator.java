package com.cosy.regenesisid.ore;

import net.minecraft.block.Block;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraftforge.fml.common.IWorldGenerator;

import java.util.Random;

/**
 * Generuje wszystkie rudy (też te z Minecrafta, bo ich oryginalne generowanie jest wyłączone).
 * Odmiana rudy zależy od skały, w której rośnie żyła: w granicie powstanie granitowa ruda itd.
 */
public class OreGenerator implements IWorldGenerator {

    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world,
                         IChunkGenerator chunkGenerator, IChunkProvider chunkProvider) {
        if (world.provider.getDimension() != 0) {
            return; // tylko Overworld
        }
        int baseX = chunkX * 16 + 8;
        int baseZ = chunkZ * 16 + 8;

        for (OreType ore : OreType.ALL) {
            // Ułamkowa liczba żył: 0.7 oznacza 70% szans na jedną żyłę
            int veins = (int) ore.getVeinsPerChunk();
            if (random.nextFloat() < ore.getVeinsPerChunk() - veins) {
                veins++;
            }
            for (int i = 0; i < veins; i++) {
                int x = baseX + random.nextInt(16);
                int z = baseZ + random.nextInt(16);
                int y = ore.getMinY() + random.nextInt(ore.getMaxY() - ore.getMinY() + 1);
                BlockPos origin = new BlockPos(x, y, z);
                if (ore.allowsBiome(world.getBiome(origin))) {
                    generateVein(world, random, ore, origin);
                }
            }
        }
    }

    // Żyła to "robak": zaczyna w punkcie startowym i losowo wędruje o jeden blok, zamieniając skałę w rudę
    private static void generateVein(World world, Random random, OreType ore, BlockPos origin) {
        BlockPos pos = origin;
        for (int i = 0; i < ore.getVeinSize(); i++) {
            if (world.isBlockLoaded(pos)) { // nie ruszamy niewygenerowanych kawałków świata
                HostRock host = HostRock.of(world.getBlockState(pos));
                if (host != null && ore.generatesIn(host)) {
                    Block oreBlock = OreRegistry.getOreBlock(ore, host);
                    if (oreBlock != null) {
                        world.setBlockState(pos, oreBlock.getDefaultState(), 2);
                    }
                }
            }
            pos = pos.offset(EnumFacing.byIndex(random.nextInt(6)));
        }
    }
}
