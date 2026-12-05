package com.cosy.regenesisid.cave;

import net.minecraftforge.event.terraingen.InitMapGenEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** Podmienia generatory jaskiń i kanionów Overworldu na nasze rozszerzone wersje. */
public class CaveGenHandler {

    @SubscribeEvent
    public void onInitMapGen(InitMapGenEvent event) {
        String type = event.getType().name();
        if (type.equals("CAVE")) {
            event.setNewGen(new MapGenMultiCave(event.getNewGen()));
        } else if (type.equals("RAVINE")) {
            event.setNewGen(new MapGenMultiRavine(event.getNewGen()));
        }
    }
}
