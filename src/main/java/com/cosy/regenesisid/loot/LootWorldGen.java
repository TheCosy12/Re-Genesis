package com.cosy.regenesisid.loot;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityMobSpawner;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraftforge.fml.common.IWorldGenerator;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Rozstawia dzbanki w jaskiniach i w dungeonach (pokojach ze spawnerem). Ustawienia w LootConfig. */
public class LootWorldGen implements IWorldGenerator {

    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world,
                         IChunkGenerator chunkGenerator, IChunkProvider chunkProvider) {
        if (world.provider.getDimension() != 0) {
            return; // tylko Overworld
        }
        generateInCaves(world, random, chunkX, chunkZ);
        generateInDungeons(world, random, chunkX, chunkZ);
    }

    // ---------------------------------------------------------------- jaskinie

    private static void generateInCaves(World world, Random random, int chunkX, int chunkZ) {
        int baseX = chunkX * 16 + 8;
        int baseZ = chunkZ * 16 + 8;

        for (int i = 0; i < LootConfig.CAVE_ATTEMPTS_PER_CHUNK; i++) {
            int x = baseX + random.nextInt(16);
            int z = baseZ + random.nextInt(16);
            int top = Math.min(LootConfig.CAVE_MAX_Y, world.getHeight(x, z) - 4);

            for (int y = top; y >= LootConfig.CAVE_MIN_Y; y--) {
                BlockPos pos = new BlockPos(x, y, z);
                // Podłoga jaskini: powietrze nad litym blokiem, bez dostępu do nieba
                if (!world.isAirBlock(pos) || !world.getBlockState(pos.down()).isTopSolid() || world.canSeeSky(pos)) {
                    continue;
                }
                if (random.nextDouble() * 100.0 < LootConfig.CAVE_POT_CHANCE) {
                    placePot(world, pos);
                    int extra = LootConfig.CAVE_CLUSTER_MAX > 0 ? random.nextInt(LootConfig.CAVE_CLUSTER_MAX + 1) : 0;
                    for (int k = 0; k < extra; k++) {
                        BlockPos near = pos.add(random.nextInt(5) - 2, random.nextInt(3) - 1, random.nextInt(5) - 2);
                        if (world.isBlockLoaded(near) && LootRegistry.LOOT_POT.canPlaceBlockAt(world, near)) {
                            placePot(world, near);
                        }
                    }
                }
                break; // na kolumnę najwyżej jedno miejsce
            }
        }
    }

    // ---------------------------------------------------------------- dungeony

    private static void generateInDungeons(World world, Random random, int chunkX, int chunkZ) {
        if (LootConfig.DUNGEON_POTS_MAX <= 0) {
            return;
        }
        // Obszar, który został zapełniony przy generowaniu tego chunku (stąd pochodzą spawnery z tego przebiegu)
        int minX = chunkX * 16 + 8;
        int minZ = chunkZ * 16 + 8;
        int maxX = minX + 15;
        int maxZ = minZ + 15;

        // Spawnery leżą w danych kawałków mapy (tile entity), więc sprawdzamy 4 sąsiednie chunki
        for (int cx = chunkX; cx <= chunkX + 1; cx++) {
            for (int cz = chunkZ; cz <= chunkZ + 1; cz++) {
                Chunk chunk = world.getChunk(cx, cz);
                List<BlockPos> spawners = new ArrayList<>();
                for (TileEntity tileEntity : chunk.getTileEntityMap().values()) {
                    BlockPos p = tileEntity.getPos();
                    if (tileEntity instanceof TileEntityMobSpawner
                            && p.getX() >= minX && p.getX() <= maxX && p.getZ() >= minZ && p.getZ() <= maxZ) {
                        spawners.add(p);
                    }
                }
                for (BlockPos spawner : spawners) {
                    if (isDungeonFloor(world, spawner.down())) {
                        fillDungeon(world, random, spawner);
                    }
                }
            }
        }
    }

    // Pokój dungeonu ma podłogę z bruku lub omszałego bruku (to odróżnia go np. od spawnerów w kopalniach)
    private static boolean isDungeonFloor(World world, BlockPos pos) {
        Block block = world.getBlockState(pos).getBlock();
        return block == Blocks.COBBLESTONE || block == Blocks.MOSSY_COBBLESTONE;
    }

    private static void fillDungeon(World world, Random random, BlockPos spawner) {
        int radius = LootConfig.DUNGEON_ROOM_RADIUS;
        // Wolne miejsca w pokoju: powietrze nad podłogą z bruku
        List<BlockPos> spots = new ArrayList<>();
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                BlockPos p = spawner.add(dx, 0, dz);
                if (world.isBlockLoaded(p) && world.isAirBlock(p) && isDungeonFloor(world, p.down())) {
                    spots.add(p);
                }
            }
        }
        int min = Math.max(0, LootConfig.DUNGEON_POTS_MIN);
        int max = Math.max(min, LootConfig.DUNGEON_POTS_MAX);
        int count = min + random.nextInt(max - min + 1);
        for (int i = 0; i < count && !spots.isEmpty(); i++) {
            placePot(world, spots.remove(random.nextInt(spots.size())));
        }
    }

    private static void placePot(World world, BlockPos pos) {
        world.setBlockState(pos, LootRegistry.LOOT_POT.getDefaultState(), 2);
    }
}
