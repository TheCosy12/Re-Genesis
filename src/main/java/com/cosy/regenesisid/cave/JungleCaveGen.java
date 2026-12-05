package com.cosy.regenesisid.cave;

import net.minecraft.block.Block;
import net.minecraft.block.BlockVine;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraftforge.fml.common.IWorldGenerator;

import java.util.Random;

/** Zarośnięte jaskinie pod dżunglą: omszały kamień na ścianach i podłodze oraz zwisające liany. */
public class JungleCaveGen implements IWorldGenerator {

    // ---- USTAWIENIA ----
    private static final int ATTEMPTS_PER_CHUNK = 14;  // ile miejsc w chunku próbujemy udekorować
    private static final int MIN_Y = 8;
    private static final int MAX_Y = 60;
    private static final int MIN_DEPTH_UNDER_SURFACE = 6;
    private static final int RADIUS = 4;               // promień udekorowanego kawałka jaskini
    private static final float MOSS_CHANCE = 0.15F;    // szansa na omszały kamień przy każdej wolnej kratce
    private static final float VINE_CHANCE = 0.18F;    // szansa na lianę przy każdej wolnej kratce przy ścianie
    private static final int MAX_VINE_LENGTH = 6;      // maksymalna długość zwisającej liany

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
            if (!BiomeCategory.isJungle(world.getBiome(new BlockPos(x, 0, z)))) {
                continue;
            }
            int top = Math.min(MAX_Y, world.getHeight(x, z) - MIN_DEPTH_UNDER_SURFACE);
            for (int y = top; y >= MIN_Y; y--) {
                BlockPos pos = new BlockPos(x, y, z);
                if (isCaveFloor(world, pos)) {
                    decorate(world, random, pos);
                    break; // na kolumnę najwyżej jeden udekorowany kawałek
                }
            }
        }
    }

    private static boolean isCaveFloor(World world, BlockPos pos) {
        return world.isAirBlock(pos) && world.isAirBlock(pos.up()) && !world.canSeeSky(pos)
                && isStoneLike(world.getBlockState(pos.down()));
    }

    private static boolean isStoneLike(IBlockState state) {
        Block block = state.getBlock();
        return block == Blocks.STONE || block == Blocks.DIRT || block == Blocks.GRAVEL;
    }

    private static void decorate(World world, Random random, BlockPos center) {
        for (int dx = -RADIUS; dx <= RADIUS; dx++) {
            for (int dz = -RADIUS; dz <= RADIUS; dz++) {
                if (dx * dx + dz * dz > RADIUS * RADIUS + 2) {
                    continue;
                }
                for (int dy = -2; dy <= 3; dy++) {
                    BlockPos p = center.add(dx, dy, dz);
                    if (!world.isBlockLoaded(p) || !world.isAirBlock(p)) {
                        continue;
                    }
                    // Mech: zwykły kamień obok wolnej kratki może stać się omszałym brukiem
                    for (EnumFacing side : EnumFacing.values()) {
                        BlockPos neighbour = p.offset(side);
                        if (world.getBlockState(neighbour).getBlock() == Blocks.STONE
                                && random.nextFloat() < MOSS_CHANCE) {
                            world.setBlockState(neighbour, Blocks.MOSSY_COBBLESTONE.getDefaultState(), 2);
                        }
                    }
                    // Liany przy ścianach
                    if (random.nextFloat() < VINE_CHANCE) {
                        placeVine(world, random, p);
                    }
                }
            }
        }
    }

    // Liana przyczepiona do ściany obok kratki p i zwisająca w dół, dopóki ściana trwa
    private static void placeVine(World world, Random random, BlockPos p) {
        EnumFacing[] sides = EnumFacing.HORIZONTALS;
        int start = random.nextInt(sides.length);
        for (int i = 0; i < sides.length; i++) {
            EnumFacing side = sides[(start + i) % sides.length];
            if (!world.getBlockState(p.offset(side)).isFullCube()) {
                continue;
            }
            IBlockState vine = Blocks.VINE.getDefaultState().withProperty(BlockVine.getPropertyFor(side), true);
            int length = 1 + random.nextInt(MAX_VINE_LENGTH);
            for (int k = 0; k < length; k++) {
                BlockPos q = p.down(k);
                if (!world.isAirBlock(q) || !world.getBlockState(q.offset(side)).isFullCube()) {
                    break;
                }
                world.setBlockState(q, vine, 2);
            }
            return;
        }
    }
}
