package com.cosy.regenesisid.blocks;

import com.cosy.regenesisid.init.ModBlocks;
import com.cosy.regenesisid.init.ModItems;
import com.cosy.regenesisid.util.ModTabs;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.item.ItemBlock;

public class BlockBase extends Block {
    public BlockBase(String name, Material material) {
        super(material);
        setRegistryName(name);
        setTranslationKey(name);
        setCreativeTab(ModTabs.REGENESIS_TAB);
        ModBlocks.BLOCKS.add(this);
        ModItems.ITEMS.add(new ItemBlock(this).setRegistryName(name));
    }
}