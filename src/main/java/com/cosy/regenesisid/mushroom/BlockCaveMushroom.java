package com.cosy.regenesisid.mushroom;

import com.cosy.regenesisid.util.ModTabs;
import net.minecraft.block.BlockBush;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

/** Mały grzyb jaskiniowy: płaska tekstura jak kwiatek, rośnie na każdym litym podłożu, może świecić. */
public class BlockCaveMushroom extends BlockBush {

    private static final AxisAlignedBB AABB = new AxisAlignedBB(0.25D, 0.0D, 0.25D, 0.75D, 0.5D, 0.75D);

    private final int minY;
    private final int maxY;
    private final int weight;

    /**
     * @param light  jasność 0.0 - 1.0 (poziom światła / 15, np. 0.47 = poziom 7)
     * @param minY   najniżej, gdzie generator go stawia
     * @param maxY   najwyżej, gdzie generator go stawia
     * @param weight waga losowania (większa = częstszy)
     */
    public BlockCaveMushroom(String name, float light, int minY, int maxY, int weight) {
        super(Material.PLANTS);
        this.minY = minY;
        this.maxY = maxY;
        this.weight = weight;
        setRegistryName(name);
        setTranslationKey(name);
        setCreativeTab(ModTabs.REGENESIS_TAB);
        setSoundType(SoundType.PLANT);
        setHardness(0.0F);
        setLightLevel(light);
        setTickRandomly(false);
    }

    public int getMinY() {
        return minY;
    }

    public int getMaxY() {
        return maxY;
    }

    public int getWeight() {
        return weight;
    }

    @Override
    public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos) {
        return AABB;
    }

    // Grzyb rośnie na każdym litym bloku (kamień, ziemia, żwir...)
    @Override
    public boolean canPlaceBlockAt(World world, BlockPos pos) {
        return world.getBlockState(pos).getBlock().isReplaceable(world, pos)
                && canBlockStay(world, pos, getDefaultState());
    }

    @Override
    public boolean canBlockStay(World world, BlockPos pos, IBlockState state) {
        return world.getBlockState(pos.down()).isTopSolid();
    }
}
