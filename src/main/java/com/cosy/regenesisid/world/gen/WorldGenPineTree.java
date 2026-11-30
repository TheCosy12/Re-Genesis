package com.cosy.regenesisid.world.gen;

import com.cosy.regenesisid.init.ModBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenAbstractTree;
import java.util.Random;

public class WorldGenPineTree extends WorldGenAbstractTree {
    private static final IBlockState LOG = ModBlocks.PINE_LOG.getDefaultState();
    private static final IBlockState LEAVES = ModBlocks.PINE_LEAVES.getDefaultState();

    public WorldGenPineTree(boolean notify) {
        super(notify);
    }

    @Override
    public boolean generate(World worldIn, Random rand, BlockPos pos) {
        int height = 7 + rand.nextInt(5); // wysokość 7-11 bloków
        if (pos.getY() < 1 || pos.getY() + height + 1 > worldIn.getHeight()) return false;

        Block soil = worldIn.getBlockState(pos.down()).getBlock();
        if (soil != Blocks.GRASS && soil != Blocks.DIRT) return false;

        // Sprawdzenie miejsca
        for (int y = pos.getY(); y <= pos.getY() + 1 + height; y++) {
            int radius = (y - pos.getY() < 2) ? 0 : 2;
            for (int x = -radius; x <= radius; x++) {
                for (int z = -radius; z <= radius; z++) {
                    BlockPos checkPos = new BlockPos(pos.getX() + x, y, pos.getZ() + z);
                    if (!isReplaceable(worldIn, checkPos)) return false;
                }
            }
        }

        // Korona sosny (stożek od 3. bloku w górę)
        int maxRadius = 2;
        for (int yOff = height; yOff >= 3; yOff--) {
            int layerFromTop = height - yOff;
            int r = (layerFromTop == 0) ? 0 : (layerFromTop % 2 == 1 ? 1 : maxRadius);
            for (int x = -r; x <= r; x++) {
                for (int z = -r; z <= r; z++) {
                    if (Math.abs(x) == r && Math.abs(z) == r && r > 0) continue; // zaokrąglenie rogów
                    BlockPos leafPos = pos.add(x, yOff, z);
                    if (worldIn.getBlockState(leafPos).getBlock().canBeReplacedByLeaves(worldIn.getBlockState(leafPos), worldIn, leafPos)) {
                        setBlockAndNotifyAdequately(worldIn, leafPos, LEAVES);
                    }
                }
            }
        }
        // Czubek nad pniem
        setBlockAndNotifyAdequately(worldIn, pos.up(height + 1), LEAVES);

        // Pień
        for (int yOff = 0; yOff <= height; yOff++) {
            setBlockAndNotifyAdequately(worldIn, pos.up(yOff), LOG);
        }
        return true;
    }
}