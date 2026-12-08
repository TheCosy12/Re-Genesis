package com.cosy.regenesisid.soul;

import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.init.SoundEvents;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumBlockRenderType;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.Random;

/**
 * Kryształ Odkupienia: 2 kratki wysokości, rysowany własnym modelem (TESRCrystal).
 * Nie ma GUI, nie jest skrzynką. Po zniszczeniu wyrzuca wszystkie przechowywane przedmioty na ziemię.
 */
public class BlockCrystalOfRedemption extends Block {

    // Kolizja: wąski słup wysoki jak cały kryształ (2 kratki)
    private static final AxisAlignedBB COLLISION_AABB = new AxisAlignedBB(0.1D, 0.0D, 0.1D, 0.9D, 2.0D, 0.9D);
    // Ramka zaznaczenia obejmuje tylko dolną kratkę (celuj w dolną część, żeby go uderzyć)
    private static final AxisAlignedBB SELECTION_AABB = new AxisAlignedBB(0.1D, 0.0D, 0.1D, 0.9D, 1.0D, 0.9D);

    // Dźwięki uderzania i niszczenia. Na razie dźwięki szkła z Minecrafta (wyższy ton), patrz instrukcja,
    // jak podmienić na ametyst z 1.17.
    private static final SoundType CRYSTAL_SOUND = new SoundType(1.0F, 1.4F,
            SoundEvents.BLOCK_GLASS_BREAK, SoundEvents.BLOCK_GLASS_STEP, SoundEvents.BLOCK_GLASS_PLACE,
            SoundEvents.BLOCK_GLASS_HIT, SoundEvents.BLOCK_GLASS_FALL);

    public BlockCrystalOfRedemption() {
        super(Material.GLASS);
        setRegistryName("crystal_of_redemption");
        setTranslationKey("crystal_of_redemption");
        setSoundType(CRYSTAL_SOUND);
        setHardness(2.0F);
        setResistance(12.0F);
    }

    @Override
    public boolean hasTileEntity(IBlockState state) {
        return true;
    }

    @Nullable
    @Override
    public TileEntity createTileEntity(World world, IBlockState state) {
        return new TileEntityCrystal();
    }

    // Model rysuje TESR, więc blok jest niewidoczny dla zwykłego renderowania
    @Override
    public EnumBlockRenderType getRenderType(IBlockState state) {
        return EnumBlockRenderType.INVISIBLE;
    }

    @Override
    public boolean isOpaqueCube(IBlockState state) {
        return false;
    }

    @Override
    public boolean isFullCube(IBlockState state) {
        return false;
    }

    // Kryształ świeci (stały poziom światła)
    @Override
    public int getLightValue(IBlockState state) {
        return 10;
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

    // Sam blok niczego nie wypuszcza (przedmioty wyrzuca breakBlock)
    @Override
    public Item getItemDropped(IBlockState state, Random rand, int fortune) {
        return Items.AIR;
    }

    @Override
    public int quantityDropped(Random random) {
        return 0;
    }

    @Override
    public boolean canSilkHarvest(World world, BlockPos pos, IBlockState state, EntityPlayer player) {
        return false;
    }

    @Override
    public ItemStack getPickBlock(IBlockState state, RayTraceResult target, World world, BlockPos pos,
                                  EntityPlayer player) {
        return ItemStack.EMPTY;
    }

    // Zniszczenie: wszystkie przechowywane przedmioty lądują na ziemi
    @Override
    public void breakBlock(World world, BlockPos pos, IBlockState state) {
        TileEntity tileEntity = world.getTileEntity(pos);
        if (tileEntity instanceof TileEntityCrystal && !world.isRemote) {
            TileEntityCrystal crystal = (TileEntityCrystal) tileEntity;
            for (ItemStack stack : crystal.getStoredStacks()) {
                if (!stack.isEmpty()) {
                    InventoryHelper.spawnItemStack(world, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, stack);
                }
            }
            crystal.clearStored();
        }
        super.breakBlock(world, pos, state);
    }
}
