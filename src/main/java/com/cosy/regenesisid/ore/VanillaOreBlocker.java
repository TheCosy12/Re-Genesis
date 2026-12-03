package com.cosy.regenesisid.ore;

import net.minecraftforge.event.terraingen.OreGenEvent;
import net.minecraftforge.fml.common.eventhandler.Event;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** Wyłącza oryginalne generowanie rud z Minecrafta, bo zastępuje je OreGenerator (rzadsze, z odmianami). */
public class VanillaOreBlocker {

    @SubscribeEvent
    public void onGenerateMinable(OreGenEvent.GenerateMinable event) {
        String type = event.getType().name();
        if (type.equals("COAL") || type.equals("IRON") || type.equals("GOLD")
                || type.equals("REDSTONE") || type.equals("DIAMOND") || type.equals("LAPIS")
                || type.equals("EMERALD")) {
            event.setResult(Event.Result.DENY);
        }
    }
}
