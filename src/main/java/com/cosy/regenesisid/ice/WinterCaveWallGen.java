package com.cosy.regenesisid.ice;

import com.cosy.regenesisid.cave.BiomeCategory;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraftforge.fml.common.IWorldGenerator;

import java.util.Random;

/**
 * W jaskiniach pod biomami zimowymi pokrywa ściany, sufity i podłogi jedną warstwą bloków:
 * najwięcej śniegu, trochę zbitego lodu (packed ice) i zwykłego lodu. Zastępuje tylko odsłonięty blok skały
 * (grubość 1 blok), rud nie rusza.
 */
public class WinterCaveWallGen implements IWorldGenerator {

    // ---- USTAWIENIA ----
    private static final float SNOW_SHARE = 0.70F;        // 70% śnieg
    private static final float PACKED_ICE_SHARE = 0.15F;  // 15% zbity lód, reszta (15%) zwykły lód
    private static final int MIN_Y = 5;
    private static final int DEPTH_UNDER_SURFACE = 4;     // nie ruszamy warstwy tuż pod powierzchnią
    private static final int BIOME_SAMPLE_DISTANCE = 10;  // miękka granica biomów: próbkujemy biomy dookoła

    private static final int[][] OFFSETS = {{0, 0}, {1, 0}, {-1, 0}, {0, 1}, {0, -1}};

    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world,
                         IChunkGenerator chunkGenerator, IChunkProvider chunkProvider) {
        if (world.provider.getDimension() != 0) {
            return; // tylko Overworld
        }
        int baseX = chunkX * 16 + 8;
        int baseZ = chunkZ * 16 + 8;

        // Ułamek biomów zimowych dookoła, liczony dla kratek 4x4 (oszczędza czas)
        double[][] weights = new double[4][4];
        boolean anyWinter = false;
        for (int cx = 0; cx < 4; cx++) {
            for (int cz = 0; cz < 4; cz++) {
                weights[cx][cz] = winterFraction(world, baseX + cx * 4 + 2, baseZ + cz * 4 + 2);
                anyWinter |= weights[cx][cz] > 0;
            }
        }
        if (!anyWinter) {
            return;
        }

        for (int dx = 0; dx < 16; dx++) {
            for (int dz = 0; dz < 16; dz++) {
                double weight = weights[dx >> 2][dz >> 2];
                // losowo, według udziału biomu zimowego, dzięki temu granica jest miękka
                if (weight <= 0 || random.nextDouble() >= weight) {
                    continue;
                }
                int x = baseX + dx;
                int z = baseZ + dz;
                int top = world.getHeight(x, z) - DEPTH_UNDER_SURFACE;
                for (int y = MIN_Y; y <= top; y++) {
                    BlockPos pos = new BlockPos(x, y, z);
                    if (isCoverable(world.getBlockState(pos)) && touchesCave(world, pos)) {
                        world.setBlockState(pos, pickCover(random), 2);
                    }
                }
            }
        }
    }

    private static double winterFraction(World world, int x, int z) {
        int winter = 0;
        for (int[] offset : OFFSETS) {
            Biome biome = world.getBiome(new BlockPos(x + offset[0] * BIOME_SAMPLE_DISTANCE, 0,
                    z + offset[1] * BIOME_SAMPLE_DISTANCE));
            if (BiomeCategory.isWinter(biome)) {
                winter++;
            }
        }
        return winter / (double) OFFSETS.length;
    }

    // Pokrywamy tylko zwykłe skały (rudy, bedrock i woda zostają)
    private static boolean isCoverable(IBlockState state) {
        Block block = state.getBlock();
        return block == Blocks.STONE || block == Blocks.DIRT || block == Blocks.GRAVEL || block == Blocks.SAND;
    }

    // Blok styka się z jaskinią, jeśli ma obok powietrze
    private static boolean touchesCave(World world, BlockPos pos) {
        for (EnumFacing side : EnumFacing.values()) {
            if (world.isAirBlock(pos.offset(side))) {
                return true;
            }
        }
        return false;
    }

    private static IBlockState pickCover(Random random) {
        float roll = random.nextFloat();
        if (roll < SNOW_SHARE) {
            return Blocks.SNOW.getDefaultState();
        }
        if (roll < SNOW_SHARE + PACKED_ICE_SHARE) {
            return Blocks.PACKED_ICE.getDefaultState();
        }
        return Blocks.ICE.getDefaultState();
    }
}
