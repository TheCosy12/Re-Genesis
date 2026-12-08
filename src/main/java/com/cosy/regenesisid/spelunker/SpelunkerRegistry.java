package com.cosy.regenesisid.spelunker;

import com.cosy.regenesisid.ore.OreRegistry;
import com.cosy.regenesisid.util.Reference;
import net.minecraft.init.Items;
import net.minecraft.init.PotionTypes;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.potion.PotionType;
import net.minecraftforge.common.brewing.BrewingRecipeRegistry;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/**
 * Efekt i mikstura speleologa.
 * Receptura w statywie alchemicznym:
 *   mikstura dziwna (Awkward) + odłamek ametystu = mikstura speleologa (3 minuty)
 *   mikstura speleologa + czerwony pył (redstone) = wydłużona mikstura speleologa (8 minut)
 *   proch strzelniczy (gunpowder) zamienia ją w miksturę do rzucania, jak zwykle.
 */
@EventBusSubscriber(modid = Reference.MODID)
public class SpelunkerRegistry {

    public static final int DURATION_TICKS = 1800;       // 1.5 minuty (20 ticków = 1 sekunda)
    public static final int LONG_DURATION_TICKS = 3600;  // 3 minut

    public static final Potion SPELUNKER_EFFECT = new PotionSpelunker();
    public static final PotionType SPELUNKER_TYPE =
            new PotionType("spelunker", new PotionEffect(SPELUNKER_EFFECT, DURATION_TICKS));
    public static final PotionType LONG_SPELUNKER_TYPE =
            new PotionType("spelunker", new PotionEffect(SPELUNKER_EFFECT, LONG_DURATION_TICKS));

    static {
        SPELUNKER_TYPE.setRegistryName(Reference.MODID, "spelunker");
        LONG_SPELUNKER_TYPE.setRegistryName(Reference.MODID, "long_spelunker");
    }

    @SubscribeEvent
    public static void onRegisterPotions(RegistryEvent.Register<Potion> event) {
        event.getRegistry().register(SPELUNKER_EFFECT);
    }

    @SubscribeEvent
    public static void onRegisterPotionTypes(RegistryEvent.Register<PotionType> event) {
        event.getRegistry().register(SPELUNKER_TYPE);
        event.getRegistry().register(LONG_SPELUNKER_TYPE);

        // Receptury w statywie alchemicznym
        BrewingRecipeRegistry.addRecipe(
                new PotionTypeBrewing(PotionTypes.AWKWARD, OreRegistry.AMETHYST_SHARD, SPELUNKER_TYPE));
        BrewingRecipeRegistry.addRecipe(
                new PotionTypeBrewing(SPELUNKER_TYPE, Items.REDSTONE, LONG_SPELUNKER_TYPE));
    }
}
