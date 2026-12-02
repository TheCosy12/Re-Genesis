package com.cosy.regenesisid.accessory;

import com.cosy.regenesisid.init.ModItems;
import com.cosy.regenesisid.util.Reference;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@EventBusSubscriber(modid = Reference.MODID)
public class AccessoryMovement {

    // Ze skrzydłami lądowanie nie boli
    @SubscribeEvent
    public static void onFall(LivingFallEvent event) {
        if (event.getEntityLiving() instanceof EntityPlayer
                && AccessoryHelper.has((EntityPlayer) event.getEntityLiving(), ModItems.WINGS)) {
            event.setCanceled(true);
        }
    }
}
