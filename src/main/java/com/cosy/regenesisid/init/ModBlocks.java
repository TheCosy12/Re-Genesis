package com.cosy.regenesisid.init;

import com.cosy.regenesisid.blocks.BlockBase;
import com.cosy.regenesisid.blocks.BlockBlastFurnace;
import com.cosy.regenesisid.blocks.trees.BlockPineLeaves;
import com.cosy.regenesisid.blocks.trees.BlockPineLog;
import com.cosy.regenesisid.blocks.trees.BlockPineSapling;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import java.util.ArrayList;
import java.util.List;

public class ModBlocks {
    public static final List<Block> BLOCKS = new ArrayList<>();

    public static final Block PINE_LOG = new BlockPineLog("log_pine");
    public static final Block PINE_LEAVES = new BlockPineLeaves("leaves_pine");
    public static final Block PINE_SAPLING = new BlockPineSapling("sapling_pine");
    public static final Block PINE_PLANKS = new BlockBase("planks_pine", Material.WOOD)
            .setHardness(2.0F).setResistance(5.0F);
    public static final Block FAST_FURNACE = new BlockBlastFurnace("blast_furnace");
}