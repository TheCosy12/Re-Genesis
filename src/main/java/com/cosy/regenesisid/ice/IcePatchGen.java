package com.cosy.regenesisid.ice;

import com.cosy.regenesisid.cave.BiomeCategory;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraftforge.fml.common.IWorldGenerator;

import java.util.Random;

/**
 * Skupiska lodu pod ziemią w biomach zimowych: duża plama zwykłego lodu, a w jej środku kilka do kilkunastu
 * kratek popękanego lodu (w słupkach 1-3 bloki, więc po załamaniu gracz wpada w dziurę).
 * Plamy powstają na podłogach jaskiń oraz na tafli wody w podziemnych jeziorkach.
 */
public class IcePatchGen implements IWorldGenerator {

    // ---- USTAWIENIA ----
    private static final int ATTEMPTS_PER_CHUNK = 6;   // ile losowych kolumn sprawdzamy w chunku
    private static final float PATCH_CHANCE = 0.25F;   // szansa na plamę na znalezionej podłodze lub tafli wody
    private static final int MIN_Y = 6;
    private static final int MAX_Y = 62;
    private static final int MIN_DEPTH_UNDER_SURFACE = 4;
    private static final int MIN_RADIUS = 4;           // promień plamy lodu
    private static final int MAX_RADIUS = 8;
    private static final int MIN_CORE_RADIUS = 1;      // promień środka z popękanym lodem (1 = ok. 5 kratek, 2 = ok. 13)
    private static final int MAX_CORE_RADIUS = 2;
    private static final int MAX_FLOOR_CORE_DEPTH = 3; // maks. wysokość słupka popękanego lodu na podłodze
    private static final int MAX_WATER_CORE_DEPTH = 2; // maks. grubość popękanego lodu na wodzie
    private static final float PACKED_ICE_SHARE = 0.20F; // część plamy to zbity lód zamiast zwykłego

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
            if (!BiomeCategory.isWinter(world.getBiome(new BlockPos(x, 0, z)))) {
                continue;
            }
            int top = Math.min(MAX_Y, world.getHeight(x, z) - MIN_DEPTH_UNDER_SURFACE);
            for (int y = top; y >= MIN_Y; y--) {
                BlockPos pos = new BlockPos(x, y, z);
                boolean water = isWaterSurface(world, pos);
                if (water || isFloor(world, pos)) {
                    if (random.nextFloat() < PATCH_CHANCE) {
                        generatePatch(world, random, pos, water);
                    }
                    break; // na kolumnę najwyżej jedna plama
                }
            }
        }
    }

    // Tafla wody: woda z powietrzem nad nią
    private static boolean isWaterSurface(World world, BlockPos pos) {
        return world.getBlockState(pos).getMaterial() == Material.WATER && world.isAirBlock(pos.up());
    }

    // Podłoga jaskini: 2 wolne bloki nad litym podłożem
    private static boolean isFloor(World world, BlockPos pos) {
        return world.isAirBlock(pos) && world.isAirBlock(pos.up()) && isGround(world.getBlockState(pos.down()));
    }

    private static boolean isGround(IBlockState state) {
        Block block = state.getBlock();
        return block == Blocks.STONE || block == Blocks.DIRT || block == Blocks.GRAVEL || block == Blocks.SAND
                || block == Blocks.SNOW || block == Blocks.ICE || block == Blocks.PACKED_ICE;
    }

    private static IBlockState iceBlock(Random random) {
        return random.nextFloat() < PACKED_ICE_SHARE
                ? Blocks.PACKED_ICE.getDefaultState() : Blocks.ICE.getDefaultState();
    }

    private static void generatePatch(World world, Random random, BlockPos center, boolean water) {
        int radius = MIN_RADIUS + random.nextInt(MAX_RADIUS - MIN_RADIUS + 1);
        int coreRadius = MIN_CORE_RADIUS + random.nextInt(MAX_CORE_RADIUS - MIN_CORE_RADIUS + 1);
        IBlockState cracked = IceRegistry.CRACKED_ICE.getDefaultState();

        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                int dist2 = dx * dx + dz * dz;
                if (dist2 > radius * radius) {
                    continue;
                }
                // nierówny brzeg plamy
                if (dist2 > (radius - 1) * (radius - 1) && random.nextBoolean()) {
                    continue;
                }
                BlockPos p = center.add(dx, 0, dz);
                if (!world.isBlockLoaded(p)) {
                    continue;
                }
                boolean core = dist2 <= coreRadius * coreRadius;

                if (water) {
                    if (!isWaterSurface(world, p)) {
                        continue;
                    }
                    if (core) {
                        // popękany lód zastępuje wierzch wody (1-2 warstwy)
                        int depth = 1 + random.nextInt(MAX_WATER_CORE_DEPTH);
                        for (int k = 0; k < depth; k++) {
                            BlockPos q = p.down(k);
                            if (world.getBlockState(q).getMaterial() != Material.WATER) {
                                break;
                            }
                            world.setBlockState(q, cracked, 2);
                        }
                    } else {
                        world.setBlockState(p, iceBlock(random), 2);
                    }
                } else {
                    if (!isFloor(world, p)) {
                        continue;
                    }
                    if (core) {
                        // słupek popękanego lodu wpuszczony w podłogę (1-3 bloki)
                        int depth = 1 + random.nextInt(MAX_FLOOR_CORE_DEPTH);
                        for (int k = 1; k <= depth; k++) {
                            BlockPos q = p.down(k);
                            if (!isGround(world.getBlockState(q))) {
                                break;
                            }
                            world.setBlockState(q, cracked, 2);
                        }
                    } else {
                        world.setBlockState(p.down(), iceBlock(random), 2);
                    }
                }
            }
        }
    }
}
