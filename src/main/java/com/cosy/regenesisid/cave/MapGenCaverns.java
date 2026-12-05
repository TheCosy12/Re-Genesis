package com.cosy.regenesisid.cave;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkPrimer;
import net.minecraft.world.gen.MapGenBase;

/**
 * Wielkie jaskinie (kawerny): duże, nieregularne komnaty z płaską podłogą.
 * Powstają z kilku nakładających się elips. Nigdy nie sięgają bliżej powierzchni niż SURFACE_MARGIN
 * i nigdy nie schodzą do strefy lawy z Minecrafta (poniżej Y 11).
 */
public class MapGenCaverns extends MapGenBase {

    // ---- USTAWIENIA ----
    private static final int CAVERN_CHANCE = 12;   // 1 z tylu chunków jest "źródłem" wielkiej jaskini (mniej = częściej)
    private static final int MIN_Y = 18;           // wysokość środka jaskini (najniżej)
    private static final int MAX_Y = 46;           // wysokość środka jaskini (najwyżej)
    private static final int MIN_CARVE_Y = 11;     // nigdy nie kopiemy niżej (poniżej jest lawa z vanilli)
    private static final int MIN_RADIUS = 10;      // promień poziomy jaskini (kratki)
    private static final int MAX_RADIUS = 22;
    private static final int MIN_HEIGHT = 5;       // promień pionowy
    private static final int MAX_HEIGHT = 10;
    private static final int SURFACE_MARGIN = 8;   // tyle skały musi zostać pod powierzchnią
    private static final double FLOOR_CUT = -0.6;  // spłaszczenie podłogi (-1 = pełna elipsa, -0.6 = płaska podłoga)

    @Override
    protected void recursiveGenerate(World world, int chunkX, int chunkZ, int originalX, int originalZ,
                                     ChunkPrimer primer) {
        // Cała losowość jest tutaj, przed rzeźbieniem, żeby każdy chunk dostał ten sam kształt jaskini
        if (rand.nextInt(CAVERN_CHANCE) != 0) {
            return;
        }
        double cx = chunkX * 16 + rand.nextInt(16);
        double cy = MIN_Y + rand.nextInt(MAX_Y - MIN_Y + 1);
        double cz = chunkZ * 16 + rand.nextInt(16);
        double baseRx = MIN_RADIUS + rand.nextInt(MAX_RADIUS - MIN_RADIUS + 1);
        double baseRy = MIN_HEIGHT + rand.nextInt(MAX_HEIGHT - MIN_HEIGHT + 1);
        int lobes = 4 + rand.nextInt(4);

        for (int i = 0; i < lobes; i++) {
            double lx = cx + (rand.nextDouble() * 2 - 1) * baseRx * 0.7;
            double ly = cy + (rand.nextDouble() * 2 - 1) * baseRy * 0.4;
            double lz = cz + (rand.nextDouble() * 2 - 1) * baseRx * 0.7;
            double scale = 0.5 + rand.nextDouble() * 0.5;
            carveLobe(primer, originalX, originalZ, lx, ly, lz, baseRx * scale, baseRy * scale);
        }
    }

    private void carveLobe(ChunkPrimer primer, int chunkX, int chunkZ,
                           double cx, double cy, double cz, double rx, double ry) {
        int originX = chunkX * 16;
        int originZ = chunkZ * 16;
        int minX = Math.max(originX, (int) Math.floor(cx - rx));
        int maxX = Math.min(originX + 15, (int) Math.ceil(cx + rx));
        int minZ = Math.max(originZ, (int) Math.floor(cz - rx));
        int maxZ = Math.min(originZ + 15, (int) Math.ceil(cz + rx));
        if (minX > maxX || minZ > maxZ) {
            return; // ta część jaskini nie leży w tym chunku
        }
        int minY = Math.max(MIN_CARVE_Y, (int) Math.floor(cy - ry));
        int maxY = Math.min(120, (int) Math.ceil(cy + ry));

        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                double dx = (x + 0.5 - cx) / rx;
                double dz = (z + 0.5 - cz) / rx;
                double horizontal = dx * dx + dz * dz;
                if (horizontal >= 1.0) {
                    continue;
                }
                int lx = x - originX;
                int lz = z - originZ;
                int ceiling = surfaceHeight(primer, lx, lz) - SURFACE_MARGIN;
                for (int y = minY; y <= Math.min(maxY, ceiling); y++) {
                    double dy = (y + 0.5 - cy) / ry;
                    if (dy < FLOOR_CUT || horizontal + dy * dy >= 1.0) {
                        continue;
                    }
                    IBlockState state = primer.getBlockState(lx, y, lz);
                    // Skałę kopiemy, a wodę i lawę, która wpadła w bryłę jaskini, usuwamy
                    if (isCarvable(state) || state.getMaterial().isLiquid()) {
                        primer.setBlockState(lx, y, lz, Blocks.AIR.getDefaultState());
                    }
                }
            }
        }
        removeHangingLiquids(primer, minX - originX, maxX - originX, minZ - originZ, maxZ - originZ, minY, maxY);
    }

    // Usuwa ciecz, pod którą jest puste miejsce (wisiałaby w powietrzu i się nie rozlewała).
    // Idziemy od dołu do góry, więc usuwa też całe kolumny cieczy.
    private static void removeHangingLiquids(ChunkPrimer primer, int minLX, int maxLX, int minLZ, int maxLZ,
                                             int minY, int maxY) {
        for (int lx = minLX; lx <= maxLX; lx++) {
            for (int lz = minLZ; lz <= maxLZ; lz++) {
                for (int y = Math.max(1, minY); y <= Math.min(255, maxY + 1); y++) {
                    if (primer.getBlockState(lx, y, lz).getMaterial().isLiquid()
                            && primer.getBlockState(lx, y - 1, lz).getMaterial() == Material.AIR) {
                        primer.setBlockState(lx, y, lz, Blocks.AIR.getDefaultState());
                    }
                }
            }
        }
    }

    // Wysokość powierzchni w kolumnie: pierwszy lity blok od góry (woda i lód się nie liczą,
    // dzięki temu jaskinie nie przebijają dna oceanów i rzek)
    private static int surfaceHeight(ChunkPrimer primer, int lx, int lz) {
        for (int y = 255; y > 0; y--) {
            Material material = primer.getBlockState(lx, y, lz).getMaterial();
            if (material != Material.AIR && !material.isLiquid()
                    && material != Material.ICE && material != Material.PACKED_ICE) {
                return y;
            }
        }
        return 0;
    }

    private static boolean isCarvable(IBlockState state) {
        Block block = state.getBlock();
        return block == Blocks.STONE || block == Blocks.DIRT || block == Blocks.GRASS
                || block == Blocks.SAND || block == Blocks.GRAVEL || block == Blocks.SANDSTONE
                || block == Blocks.RED_SANDSTONE || block == Blocks.HARDENED_CLAY
                || block == Blocks.STAINED_HARDENED_CLAY || block == Blocks.MYCELIUM;
    }
}