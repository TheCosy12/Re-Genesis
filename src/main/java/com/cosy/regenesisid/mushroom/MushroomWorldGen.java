package com.cosy.regenesisid.mushroom;

import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraftforge.fml.common.IWorldGenerator;

import java.util.Random;

/** Rozsiewa kępki grzybów po podłodze jaskiń. */
public class MushroomWorldGen implements IWorldGenerator {

    // ---- USTAWIENIA GĘSTOŚCI ----
    private static final int COLUMNS_PER_CHUNK = 16;   // ile losowych kolumn sprawdzamy w chunku
    private static final float PLACE_CHANCE = 0.18F;   // szansa na kępkę na znalezionej podłodze jaskini
    private static final int MIN_Y = 4;
    private static final int MAX_Y = 62;
    private static final int MIN_DEPTH_UNDER_SURFACE = 4;
    private static final int MAX_EXTRA_MUSHROOMS = 3;  // do tylu dodatkowych grzybów w kępce

    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world,
                         IChunkGenerator chunkGenerator, IChunkProvider chunkProvider) {
        if (world.provider.getDimension() != 0) {
            return; // tylko Overworld
        }
        int baseX = chunkX * 16 + 8;
        int baseZ = chunkZ * 16 + 8;
        for (int i = 0; i < COLUMNS_PER_CHUNK; i++) {
            tryColumn(world, random, baseX + random.nextInt(16), baseZ + random.nextInt(16));
        }
    }

    private static void tryColumn(World world, Random random, int x, int z) {
        int top = Math.min(world.getHeight(x, z) - MIN_DEPTH_UNDER_SURFACE, MAX_Y);

        for (int y = top; y >= MIN_Y; y--) {
            BlockPos pos = new BlockPos(x, y, z);
            if (!world.isAirBlock(pos) || !world.getBlockState(pos.down()).isTopSolid()) {
                continue; // szukamy powietrza nad litym blokiem
            }
            if (world.canSeeSky(pos) || random.nextFloat() >= PLACE_CHANCE) {
                continue;
            }
            BlockCaveMushroom mushroom = MushroomRegistry.pick(y, random);
            if (mushroom == null) {
                continue;
            }
            placeCluster(world, random, mushroom, pos);
            return;
        }
    }

    // Kępka: jeden grzyb w punkcie startowym i kilka obok (ten sam gatunek)
    private static void placeCluster(World world, Random random, BlockCaveMushroom mushroom, BlockPos origin) {
        world.setBlockState(origin, mushroom.getDefaultState(), 2);
        int extra = random.nextInt(MAX_EXTRA_MUSHROOMS + 1);
        for (int i = 0; i < extra; i++) {
            BlockPos p = origin.add(random.nextInt(5) - 2, random.nextInt(3) - 1, random.nextInt(5) - 2);
            if (world.isBlockLoaded(p) && mushroom.canPlaceBlockAt(world, p)) {
                world.setBlockState(p, mushroom.getDefaultState(), 2);
            }
        }
    }
}
