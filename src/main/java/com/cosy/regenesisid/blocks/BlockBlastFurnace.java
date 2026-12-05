package com.cosy.regenesisid.blocks;

import com.cosy.regenesisid.ReGenesis;
import com.cosy.regenesisid.init.ModBlocks;
import com.cosy.regenesisid.init.ModItems;
import com.cosy.regenesisid.tileentity.TileEntityBlastFurnace;
import com.cosy.regenesisid.util.ModTabs;
import com.cosy.regenesisid.util.Reference;
import net.minecraft.block.BlockHorizontal;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.Mirror;
import net.minecraft.util.Rotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.IItemHandler;

import javax.annotation.Nullable;

public class BlockBlastFurnace extends BlockHorizontal {

    /** true, gdy piec się pali (zmienia teksturę przodu i daje światło). */
    public static final PropertyBool BURNING = PropertyBool.create("burning");

    // Podczas zmiany stanu "pali się" nie wolno wyrzucać przedmiotów z pieca
    private static boolean keepInventory = false;

    public BlockBlastFurnace(String name) {
        super(Material.ROCK);
        setRegistryName(name);
        setTranslationKey(name);
        setHardness(3.5F);
        setSoundType(SoundType.STONE);
        setCreativeTab(ModTabs.REGENESIS_TAB);
        setDefaultState(this.blockState.getBaseState().withProperty(FACING, EnumFacing.NORTH).withProperty(BURNING, false));
        ModBlocks.BLOCKS.add(this);
        ModItems.ITEMS.add(new ItemBlock(this).setRegistryName(name));
    }

    /** Włącza lub wyłącza stan "pali się" bez gubienia zawartości pieca. Wywołuje go TileEntityBlastFurnace. */
    public static void setBurning(World world, BlockPos pos, boolean burning) {
        IBlockState state = world.getBlockState(pos);
        if (!(state.getBlock() instanceof BlockBlastFurnace) || state.getValue(BURNING) == burning) {
            return;
        }
        TileEntity tileEntity = world.getTileEntity(pos);
        keepInventory = true;
        world.setBlockState(pos, state.withProperty(BURNING, burning), 3);
        keepInventory = false;
        if (tileEntity != null) {
            tileEntity.validate();
            world.setTileEntity(pos, tileEntity);
        }
    }

    // Płonący piec świeci (poziom 13 jak zwykły piec)
    @Override
    public int getLightValue(IBlockState state) {
        return state.getValue(BURNING) ? 13 : 0;
    }

    @Override
    public boolean hasTileEntity(IBlockState state) {
        return true;
    }

    @Nullable
    @Override
    public TileEntity createTileEntity(World world, IBlockState state) {
        return new TileEntityBlastFurnace();
    }

    @Override
    public boolean onBlockActivated(World worldIn, BlockPos pos, IBlockState state, EntityPlayer playerIn, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
        if (!worldIn.isRemote) {
            playerIn.openGui(ReGenesis.instance, Reference.GUI_FAST_FURNACE, worldIn, pos.getX(), pos.getY(), pos.getZ());
        }
        return true;
    }

    @Override
    public void breakBlock(World worldIn, BlockPos pos, IBlockState state) {
        if (!keepInventory) {
            TileEntity te = worldIn.getTileEntity(pos);
            if (te instanceof TileEntityBlastFurnace) {
                IItemHandler handler = te.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null);
                if (handler != null) {
                    for (int i = 0; i < handler.getSlots(); i++) {
                        ItemStack stack = handler.getStackInSlot(i);
                        if (!stack.isEmpty()) {
                            InventoryHelper.spawnItemStack(worldIn, pos.getX(), pos.getY(), pos.getZ(), stack);
                        }
                    }
                }
            }
        }
        super.breakBlock(worldIn, pos, state);
    }

    @Override
    public void onBlockPlacedBy(World worldIn, BlockPos pos, IBlockState state, EntityLivingBase placer, ItemStack stack) {
        worldIn.setBlockState(pos, state.withProperty(FACING, placer.getHorizontalFacing().getOpposite()), 2);
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, FACING, BURNING);
    }

    // Zapis w świecie: bity 0-1 = kierunek, bit 2 = pali się (stare światy: zawsze zgaszony)
    @Override
    public IBlockState getStateFromMeta(int meta) {
        return getDefaultState()
                .withProperty(FACING, EnumFacing.byHorizontalIndex(meta & 3))
                .withProperty(BURNING, (meta & 4) != 0);
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(FACING).getHorizontalIndex() | (state.getValue(BURNING) ? 4 : 0);
    }

    @Override
    public IBlockState withRotation(IBlockState state, Rotation rot) {
        return state.withProperty(FACING, rot.rotate(state.getValue(FACING)));
    }

    @Override
    public IBlockState withMirror(IBlockState state, Mirror mirrorIn) {
        return state.withRotation(mirrorIn.toRotation(state.getValue(FACING)));
    }
}
