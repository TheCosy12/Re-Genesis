package com.cosy.regenesisid.ice;

import com.cosy.regenesisid.util.ModTabs;
import net.minecraft.block.BlockBreakable;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.Random;

/**
 * Popękany lód. Można po nim normalnie chodzić, ale gdy gracz na niego skoczy lub spadnie,
 * załamuje się cały słup popękanego lodu bezpośrednio pod graczem (bez ograniczenia wysokości).
 */
public class BlockCrackedIce extends BlockBreakable {

    // Minimalna wysokość upadku (w kratkach), od której lód się załamuje. Zwykłe chodzenie ma upadek 0,
    // a skok w miejscu około 1.25. Zejście o pół kratki (płyta) jeszcze go nie łamie.
    private static final float MIN_FALL_DISTANCE = 0.5F;

    public BlockCrackedIce() {
        super(Material.ICE, false);
        setRegistryName("cracked_ice");
        setTranslationKey("cracked_ice");
        setCreativeTab(ModTabs.REGENESIS_TAB);
        setSoundType(SoundType.GLASS);
        setHardness(0.5F);
        setLightOpacity(3);
    }

    // Jak zwykły lód: nic nie wypada (z Silk Touch wypada sam blok)
    @Override
    public int quantityDropped(Random random) {
        return 0;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public BlockRenderLayer getRenderLayer() {
        return BlockRenderLayer.TRANSLUCENT; // półprzezroczysty jak lód
    }

    // Wywoływane, gdy ktoś spada lub ląduje na tym bloku
    @Override
    public void onFallenUpon(World world, BlockPos pos, Entity entity, float fallDistance) {
        super.onFallenUpon(world, pos, entity, fallDistance); // obrażenia od upadku jak zwykle
        if (world.isRemote || !(entity instanceof EntityPlayer) || fallDistance < MIN_FALL_DISTANCE) {
            return;
        }
        // Łamiemy cały słup popękanego lodu pod graczem, aż trafimy na inny blok
        BlockPos current = pos;
        while (world.getBlockState(current).getBlock() == this) {
            world.destroyBlock(current, false);
            current = current.down();
        }
    }
}
