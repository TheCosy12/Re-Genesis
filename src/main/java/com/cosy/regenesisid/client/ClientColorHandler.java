package com.cosy.regenesisid.client;

import com.cosy.regenesisid.init.ModBlocks;
import com.cosy.regenesisid.util.Reference;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.ItemBlock;
import net.minecraft.world.ColorizerFoliage;
import net.minecraft.world.biome.BiomeColorHelper;
import net.minecraftforge.client.event.ColorHandlerEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

@EventBusSubscriber(modid = Reference.MODID, value = Side.CLIENT)
public class ClientColorHandler {

    // Kolor liści w świecie zależy od biomu
    @SubscribeEvent
    public static void onBlockColors(ColorHandlerEvent.Block event) {
        event.getBlockColors().registerBlockColorHandler(
                (state, world, pos, tintIndex) -> (world != null && pos != null)
                        ? BiomeColorHelper.getFoliageColorAtPos(world, pos)
                        : ColorizerFoliage.getFoliageColorBasic(),
                ModBlocks.PINE_LEAVES);
    }

    // Kolor liści w ekwipunku (jako przedmiot)
    @SubscribeEvent
    public static void onItemColors(ColorHandlerEvent.Item event) {
        event.getItemColors().registerItemColorHandler(
                (stack, tintIndex) -> {
                    IBlockState state = ((ItemBlock) stack.getItem()).getBlock().getDefaultState();
                    return event.getBlockColors().colorMultiplier(state, null, null, tintIndex);
                },
                ModBlocks.PINE_LEAVES);
    }
}