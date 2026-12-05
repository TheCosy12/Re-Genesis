package com.cosy.regenesisid.cave;

import com.cosy.regenesisid.ore.OreRegistry;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraftforge.fml.common.IWorldGenerator;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * Jeziora lawy na podłodze jaskiń. Lawa jest wpuszczona w podłogę (poziom lawy jest o jeden niżej
 * niż podłoga), więc nie rozlewa się po jaskini. Jezioro powstaje tylko tam, gdzie brzeg jest szczelny.
 */
public class LavaLakeGen implements IWorldGenerator {

    // ---- USTAWIENIA ----
    private static final int ATTEMPTS_PER_CHUNK = 4;   // ile losowych kolumn sprawdzamy w chunku
    private static final float LAKE_CHANCE = 0.12F;    // szansa na jezioro na znalezionej podłodze jaskini
    private static final int MIN_Y = 8;                // najniżej
    private static final int MAX_Y = 30;               // najwyżej (lawa tylko głęboko)
    private static final int MIN_RADIUS = 3;
    private static final int MAX_RADIUS = 7;
    private static final int MAX_DEPTH = 3;            // maksymalna głębokość lawy
    private static final int MIN_SIZE = 10;            // minimalna liczba kolumn jeziora (mniejsze odrzucamy)

    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world,
                         IChunkGenerator chunkGenerator, IChunkProvider chunkProvider) {
        if (world.provider.getDimension() != 0) {
            return; // tylko Overworld
        }
        int baseX = chunkX * 16 + 8;
        int baseZ = chunkZ * 16 + 8;

        for (int i = 0; i < ATTEMPTS_PER_CHUNK; i++) {
            int x = baseX + random.nextInt(16);
            int z = baseZ + random.nextInt(16);
            int top = Math.min(MAX_Y, world.getHeight(x, z) - 8);
            for (int y = top; y >= MIN_Y; y--) {
                BlockPos pos = new BlockPos(x, y, z);
                if (isFloor(world, pos)) {
                    if (random.nextFloat() < LAKE_CHANCE) {
                        tryLake(world, random, pos);
                    }
                    break; // na kolumnę najwyżej jedno jezioro
                }
            }
        }
    }

    // Podłoga jaskini: 3 wolne bloki nad litą skałą
    private static boolean isFloor(World world, BlockPos pos) {
        return world.isAirBlock(pos) && world.isAirBlock(pos.up()) && world.isAirBlock(pos.up(2))
                && isRock(world.getBlockState(pos.down()));
    }

    private static boolean isRock(IBlockState state) {
        Block block = state.getBlock();
        return block == Blocks.STONE || block == Blocks.DIRT || block == Blocks.GRAVEL
                || block == Blocks.SANDSTONE || block == Blocks.RED_SANDSTONE
                || block == Blocks.HARDENED_CLAY || block == Blocks.STAINED_HARDENED_CLAY
                || block == OreRegistry.SANDSTONE_HARDENED;
    }

    private static void tryLake(World world, Random random, BlockPos center) {
        int radius = MIN_RADIUS + random.nextInt(MAX_RADIUS - MIN_RADIUS + 1);

        // 1) Kandydaci: kolumny w kole, gdzie jest podłoga jaskini (powietrze nad skałą)
        Set<BlockPos> candidates = new HashSet<>();
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                int dist2 = dx * dx + dz * dz;
                if (dist2 > radius * radius) {
                    continue;
                }
                // nierówny brzeg
                if (dist2 > (radius - 1) * (radius - 1) && random.nextBoolean()) {
                    continue;
                }
                BlockPos p = center.add(dx, 0, dz);
                if (world.isBlockLoaded(p) && world.isAirBlock(p) && isRock(world.getBlockState(p.down()))) {
                    candidates.add(p);
                }
            }
        }

        // 2) Szczelność: lawa leży o jeden poziom niżej niż podłoga. Kolumna jest bezpieczna,
        //    jeśli każdy sąsiad na poziomie lawy jest lity (albo też należy do jeziora).
        List<BlockPos> lake = new ArrayList<>();
        for (BlockPos p : candidates) {
            boolean safe = true;
            for (EnumFacing side : EnumFacing.HORIZONTALS) {
                BlockPos neighbour = p.offset(side).down();
                if (!world.isBlockLoaded(neighbour) || !isRock(world.getBlockState(neighbour))) {
                    safe = false;
                    break;
                }
            }
            if (safe) {
                lake.add(p);
            }
        }
        if (lake.size() < MIN_SIZE) {
            return; // za małe albo nieszczelne
        }

        // 3) Wpuszczamy lawę w podłogę, głębiej w środku jeziora
        for (BlockPos p : lake) {
            double dist = Math.sqrt(p.distanceSq(center.getX(), p.getY(), center.getZ())) / radius;
            int depth = Math.max(1, (int) Math.round(MAX_DEPTH * (1.0 - dist * dist)));
            for (int k = 1; k <= depth; k++) {
                BlockPos cell = p.down(k);
                if (!world.isBlockLoaded(cell) || !isRock(world.getBlockState(cell))) {
                    break;
                }
                world.setBlockState(cell, Blocks.LAVA.getDefaultState(), 2);
            }
        }
    }
}
