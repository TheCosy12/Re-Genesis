package com.cosy.regenesisid.ore;

import com.cosy.regenesisid.util.Reference;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/**
 * Ruda żelaza i złota z Minecrafta (w zwykłym kamieniu) wypuszcza surowy metal (raw iron / raw gold),
 * tak jak nasze odmiany tych rud. Z Silk Touch dalej wypada sam blok rudy. Fortune działa jak w Minecrafcie.
 */
@EventBusSubscriber(modid = Reference.MODID)
public class RawOreDrops {

    @SubscribeEvent
    public static void onHarvest(BlockEvent.HarvestDropsEvent event) {
        if (event.isSilkTouching()) {
            return;
        }
        Block block = event.getState().getBlock();
        Item raw;
        if (block == Blocks.IRON_ORE) {
            raw = OreRegistry.RAW_IRON;
        } else if (block == Blocks.GOLD_ORE) {
            raw = OreRegistry.RAW_GOLD;
        } else {
            return;
        }
        int count = 1;
        int fortune = event.getFortuneLevel();
        if (fortune > 0) {
            int bonus = event.getWorld().rand.nextInt(fortune + 2) - 1;
            count *= Math.max(bonus, 0) + 1;
        }
        event.getDrops().clear();
        event.getDrops().add(new ItemStack(raw, count));
    }
}
