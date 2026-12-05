package com.cosy.regenesisid.spelunker;

import com.cosy.regenesisid.util.Reference;
import net.minecraft.potion.Potion;

/** Efekt "Speleolog": podświetla rudy w pobliżu (samo podświetlanie rysuje klient w SpelunkerClient). */
public class PotionSpelunker extends Potion {

    public PotionSpelunker() {
        super(false, 0xE8C34F); // false = efekt pozytywny, kolor płynu w butelce
        setRegistryName(Reference.MODID, "spelunker");
        setPotionName("effect.spelunker");
    }
}
