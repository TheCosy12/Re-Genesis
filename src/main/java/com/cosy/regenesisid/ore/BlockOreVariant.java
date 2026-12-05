package com.cosy.regenesisid.ore;

import com.cosy.regenesisid.util.ModTabs;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.Item;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.Random;

/** Jeden blok rudy (dowolnej rudy w dowolnej skale). Zachowanie bierze z OreType. */
public class BlockOreVariant extends Block {

    private static final Random RANDOM = new Random();
    private final OreType ore;

    public BlockOreVariant(String name, OreType ore) {
        super(Material.ROCK);
        this.ore = ore;
        setRegistryName(name);
        setTranslationKey(name);
        setCreativeTab(ModTabs.REGENESIS_TAB);
        setSoundType(SoundType.STONE);
        setHardness(3.0F);      // jak ruda z Minecrafta
        setResistance(5.0F);
        setHarvestLevel("pickaxe", ore.getHarvestLevel());
    }

    @Override
    public Item getItemDropped(IBlockState state, Random rand, int fortune) {
        return ore.getDropItem();
    }

    @Override
    public int quantityDropped(Random random) {
        return ore.rollQuantity(random);
    }

    @Override
    public int quantityDroppedWithBonus(int fortune, Random random) {
        if (ore == OreType.IRON || ore == OreType.GOLD || ore == OreType.COPPER) {
            return quantityDropped(random); // bez Fortune, jak w vanilli
        }
        return super.quantityDroppedWithBonus(fortune, random);
    }

    @Override
    public int damageDropped(IBlockState state) {
        return ore.getDropMeta();
    }

    // Doświadczenie wypada tylko wtedy, gdy ruda nie wypada jako ten sam blok (tak jak w Minecrafcie)
    @Override
    public int getExpDrop(IBlockState state, IBlockAccess world, BlockPos pos, int fortune) {
        if (getItemDropped(state, RANDOM, fortune) != Item.getItemFromBlock(this)) {
            Random rand = world instanceof World ? ((World) world).rand : RANDOM;
            return ore.rollXp(rand);
        }
        return 0;
    }
}
