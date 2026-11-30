package com.cosy.regenesisid.world.gen;

import com.cosy.regenesisid.init.ModBiomes;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraftforge.fml.common.IWorldGenerator;
import java.util.Random;

public class WorldGenHandler implements IWorldGenerator {
    private static final WorldGenStructure CABIN = new WorldGenStructure("cabin");

    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world, IChunkGenerator chunkGenerator, IChunkProvider chunkProvider) {
        if (world.provider.getDimension() == 0) { // Overworld
            // Szansa 1 na 80 chunków na wygenerowanie chatki w naszym biomie
            if (random.nextInt(80) == 0) {
                int x = chunkX * 16 + random.nextInt(16);
                int z = chunkZ * 16 + random.nextInt(16);
                BlockPos pos = world.getTopSolidOrLiquidBlock(new BlockPos(x, 0, z));

                if (world.getBiome(pos) == ModBiomes.PINE_FOREST && world.getBlockState(pos.down()).getMaterial().isSolid()) {
                    CABIN.generate(world, random, pos);
                }
            }
        }
    }
}