package com.cosy.regenesisid.loot;

import com.cosy.regenesisid.util.ModTabs;
import net.minecraft.block.BlockBush;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.Random;

/** Gliniany dzbanek. Rozbity wyrzuca losowy loot z tabeli LootConfig.POT. */
public class BlockLootPot extends BlockBush {

    // Wymiary jak w modelu: 6x9x6 pikseli
    private static final AxisAlignedBB AABB = new AxisAlignedBB(0.3125D, 0.0D, 0.3125D, 0.6875D, 0.5625D, 0.6875D);
    private static final Random FALLBACK_RANDOM = new Random();

    public BlockLootPot() {
        super(Material.CLAY);
        setRegistryName("loot_pot");
        setTranslationKey("loot_pot");
        setCreativeTab(ModTabs.REGENESIS_TAB);
        setSoundType(SoundType.GLASS); // dzbanek "pęka" jak szkło
        setHardness(0.01F);             // pęka bardzo szybko
        setResistance(0.5F);
        setTickRandomly(false);
    }

    @Override
    public boolean isOpaqueCube(IBlockState state) {
        return false;
    }

    @Override
    public boolean isFullCube(IBlockState state) {
        return false;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public BlockRenderLayer getRenderLayer() {
        return BlockRenderLayer.CUTOUT;
    }

    @Override
    public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos) {
        return AABB;
    }

    // Dzbanek jest lity: nie da się przez niego przejść
    @Nullable
    @Override
    public AxisAlignedBB getCollisionBoundingBox(IBlockState state, IBlockAccess world, BlockPos pos) {
        return AABB;
    }

    // Stoi tylko na litym podłożu
    @Override
    public boolean canPlaceBlockAt(World world, BlockPos pos) {
        return world.getBlockState(pos).getBlock().isReplaceable(world, pos)
                && canBlockStay(world, pos, getDefaultState());
    }

    @Override
    public boolean canBlockStay(World world, BlockPos pos, IBlockState state) {
        return world.getBlockState(pos.down()).isTopSolid();
    }

    // Zamiast dzbanka wypada loot z tabeli (LootConfig.POT)
    @Override
    public void getDrops(NonNullList<ItemStack> drops, IBlockAccess world, BlockPos pos, IBlockState state, int fortune) {
        Random random = world instanceof World ? ((World) world).rand : FALLBACK_RANDOM;
        drops.addAll(LootConfig.roll(LootConfig.POT, random));
    }
}
