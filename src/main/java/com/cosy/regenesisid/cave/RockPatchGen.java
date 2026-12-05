package com.cosy.regenesisid.cave;

import com.cosy.regenesisid.ore.OreRegistry;
import net.minecraft.block.BlockStone;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.ChunkPrimer;

/**
 * Zamienia kamień pod ziemią na inne skały, zależnie od biomu:
 *  - biomy umiarkowane: mini biomy granitu, diorytu i andezytu (plamy wśród zwykłego kamienia),
 *  - pustynie: cały podziemny kamień staje się sandstone_hardened (ściany jaskiń pustynnych).
 * Przejścia są miękkie: kształt plam wyznacza gładki szum, a na brzegach skały mieszają się losowo.
 * Działa na świeżo wygenerowanym chunku, przed dekoracjami (rudami, grzybami itd.).
 */
public class RockPatchGen {

    // ---- USTAWIENIA ----
    private static final double XZ_SCALE = 64.0;        // wielkość plam w poziomie (kratki, większa = większe plamy)
    private static final double Y_SCALE = 40.0;         // wielkość plam w pionie
    private static final double ROCK_THRESHOLD = 0.66;  // większa = mniej granitu/diorytu/andezytu, więcej zwykłego kamienia
                                                        // (0.66 to ok. 17% każdej skały i 49% zwykłego kamienia)
    private static final double SOFTNESS = 0.08;        // miękkość brzegów plam (0 = ostre, większa = szersze mieszanie)
    private static final int DEPTH_UNDER_SURFACE = 3;   // powierzchnia (3 górne warstwy skały) zostaje bez zmian
    private static final int BIOME_SAMPLE_DISTANCE = 10; // miękkie przejścia na granicy biomów: próbkujemy biomy dookoła

    private static final int[][] OFFSETS = {{0, 0}, {1, 0}, {-1, 0}, {0, 1}, {0, -1}};

    public void apply(World world, int chunkX, int chunkZ, ChunkPrimer primer) {
        long seed = world.getSeed();
        IBlockState hardened = OreRegistry.SANDSTONE_HARDENED.getDefaultState();

        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                int x = chunkX * 16 + lx;
                int z = chunkZ * 16 + lz;

                // Jaki ułamek biomów dookoła to pustynia, a jaki umiarkowany (daje miękką granicę biomów)
                int desert = 0;
                int temperate = 0;
                for (int[] offset : OFFSETS) {
                    Biome biome = world.getBiome(new BlockPos(x + offset[0] * BIOME_SAMPLE_DISTANCE, 0,
                            z + offset[1] * BIOME_SAMPLE_DISTANCE));
                    if (BiomeCategory.isDesert(biome)) {
                        desert++;
                    } else if (BiomeCategory.isTemperate(biome)) {
                        temperate++;
                    }
                }
                if (desert == 0 && temperate == 0) {
                    continue;
                }
                // Losowo (stałe dla kolumny) wybieramy, które reguły obowiązują w tej kolumnie
                double roll = lattice(seed ^ 0x7777L, x, 0, z);
                boolean isDesert = roll < desert / 5.0;
                boolean isTemperate = !isDesert && roll < (desert + temperate) / 5.0;
                if (!isDesert && !isTemperate) {
                    continue;
                }

                int top = surfaceHeight(primer, lx, lz) - DEPTH_UNDER_SURFACE;
                for (int y = 1; y <= top; y++) {
                    IBlockState state = primer.getBlockState(lx, y, lz);
                    if (state.getBlock() != Blocks.STONE
                            || state.getValue(BlockStone.VARIANT) != BlockStone.EnumType.STONE) {
                        continue; // ruszamy tylko zwykły kamień
                    }
                    if (isDesert) {
                        primer.setBlockState(lx, y, lz, hardened);
                    } else {
                        BlockStone.EnumType rock = pickRock(seed, x, y, z);
                        if (rock != null) {
                            primer.setBlockState(lx, y, lz,
                                    Blocks.STONE.getDefaultState().withProperty(BlockStone.VARIANT, rock));
                        }
                    }
                }
            }
        }
    }

    // Trzy niezależne pola szumu (granit, dioryt, andezyt). Wygrywa najwyższe, ale tylko jeśli
    // przekracza próg. W przeciwnym razie zostaje zwykły kamień. Losowe drgania wartości
    // dają miękkie, "poszarpane" przejścia na brzegach plam.
    private static BlockStone.EnumType pickRock(long seed, int x, int y, int z) {
        double granite = noise3(seed ^ 0x1111L, x / XZ_SCALE, y / Y_SCALE, z / XZ_SCALE)
                + (lattice(seed ^ 0x9999L, x, y, z) - 0.5) * SOFTNESS;
        double diorite = noise3(seed ^ 0x2222L, x / XZ_SCALE, y / Y_SCALE, z / XZ_SCALE)
                + (lattice(seed ^ 0x999AL, x, y, z) - 0.5) * SOFTNESS;
        double andesite = noise3(seed ^ 0x3333L, x / XZ_SCALE, y / Y_SCALE, z / XZ_SCALE)
                + (lattice(seed ^ 0x999BL, x, y, z) - 0.5) * SOFTNESS;

        double max = Math.max(granite, Math.max(diorite, andesite));
        if (max < ROCK_THRESHOLD) {
            return null; // zwykły kamień
        }
        if (max == granite) {
            return BlockStone.EnumType.GRANITE;
        }
        if (max == diorite) {
            return BlockStone.EnumType.DIORITE;
        }
        return BlockStone.EnumType.ANDESITE;
    }

    // Wysokość powierzchni: pierwszy lity blok od góry (woda i lód się nie liczą)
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

    // ---- Gładki szum 3D ("value noise") zależny od ziarna świata ----

    private static double noise3(long seed, double x, double y, double z) {
        int x0 = (int) Math.floor(x);
        int y0 = (int) Math.floor(y);
        int z0 = (int) Math.floor(z);
        double sx = smooth(x - x0);
        double sy = smooth(y - y0);
        double sz = smooth(z - z0);

        double c00 = lerp(lattice(seed, x0, y0, z0), lattice(seed, x0 + 1, y0, z0), sx);
        double c10 = lerp(lattice(seed, x0, y0 + 1, z0), lattice(seed, x0 + 1, y0 + 1, z0), sx);
        double c01 = lerp(lattice(seed, x0, y0, z0 + 1), lattice(seed, x0 + 1, y0, z0 + 1), sx);
        double c11 = lerp(lattice(seed, x0, y0 + 1, z0 + 1), lattice(seed, x0 + 1, y0 + 1, z0 + 1), sx);
        return lerp(lerp(c00, c10, sy), lerp(c01, c11, sy), sz);
    }

    private static double smooth(double t) {
        return t * t * (3.0 - 2.0 * t);
    }

    private static double lerp(double a, double b, double t) {
        return a + (b - a) * t;
    }

    // Losowa, ale zawsze taka sama wartość 0..1 dla danego punktu i ziarna
    private static double lattice(long seed, int x, int y, int z) {
        long h = seed ^ (x * 341873128712L) ^ (y * 132897987541L) ^ (z * 42317861L);
        h = h * 6364136223846793005L + 1442695040888963407L;
        h ^= (h >>> 29);
        h *= 0xBF58476D1CE4E5B9L;
        h ^= (h >>> 32);
        return ((h >>> 11) & 0xFFFFFL) / (double) 0x100000;
    }
}
