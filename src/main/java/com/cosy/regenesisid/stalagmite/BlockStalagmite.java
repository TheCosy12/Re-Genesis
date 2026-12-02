package com.cosy.regenesisid.stalagmite;

import com.cosy.regenesisid.util.ModTabs;
import net.minecraft.block.BlockBush;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.function.Predicate;

public class BlockStalagmite extends BlockBush {

    // Kolizja: wąski słup, wysoki jak cały stalagmit (2 kratki). Nie zajmuje całego bloku 1x1x1.
    private static final AxisAlignedBB COLLISION_AABB = new AxisAlignedBB(0.25D, 0.0D, 0.25D, 0.75D, 2.0D, 0.75D);
    // Ramka zaznaczenia (podświetlenie, gdy patrzysz na blok)
    private static final AxisAlignedBB SELECTION_AABB = new AxisAlignedBB(0.2D, 0.0D, 0.2D, 0.8D, 1.0D, 0.8D);

    private final Predicate<IBlockState> ground;

    public BlockStalagmite(String name, Predicate<IBlockState> ground) {
        super(Material.ROCK);
        this.ground = ground;
        setRegistryName(name);
        setTranslationKey(name);
        setCreativeTab(ModTabs.REGENESIS_TAB);

        // Wytrzymałość jak zwykły kamień
        setSoundType(SoundType.STONE);
        setHardness(1.5F);
        setResistance(10.0F);
        setHarvestLevel("pickaxe", 0);

        setTickRandomly(false);
    }

    /** Czy ten stalagmit pasuje do podanego bloku podłoża (używa generator świata). */
    public boolean matchesGround(IBlockState state) {
        return ground.test(state);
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
        return SELECTION_AABB;
    }

    @Nullable
    @Override
    public AxisAlignedBB getCollisionBoundingBox(IBlockState state, IBlockAccess world, BlockPos pos) {
        return COLLISION_AABB;
    }

    @Override
    public boolean canPlaceBlockAt(World world, BlockPos pos) {
        return world.getBlockState(pos).getBlock().isReplaceable(world, pos)
                && canBlockStay(world, pos, getDefaultState());
    }

    @Override
    public boolean canBlockStay(World world, BlockPos pos, IBlockState state) {
        return world.getBlockState(pos.down()).isTopSolid();
    }

    // Kilof niszczy natychmiast, ręka i inne narzędzia jak przy zwykłym kamieniu
    @Override
    public float getPlayerRelativeBlockHardness(IBlockState state, EntityPlayer player, World world, BlockPos pos) {
        ItemStack held = player.getHeldItemMainhand();
        if (!held.isEmpty() && held.getItem().getToolClasses(held).contains("pickaxe")) {
            return 1.0F;
        }
        return super.getPlayerRelativeBlockHardness(state, player, world, pos);
    }
}