package com.cosy.regenesisid.accessory;

import com.cosy.regenesisid.init.ModItems;
import com.cosy.regenesisid.util.Reference;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.MobEffects;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.oredict.OreDictionary;

import java.util.ArrayList;
import java.util.List;

/**
 * Tu są wszystkie działania akcesoriów.
 * Żeby dodać nowe akcesorium, dopisz kolejny blok w odpowiednim zdarzeniu
 * (albo nowe zdarzenie) i użyj: AccessoryHelper.has(player, ModItems.TWOJ_PRZEDMIOT).
 */
@EventBusSubscriber(modid = Reference.MODID)
public class AccessoryEffects {

    // ---- USTAWIENIA (tu zmieniasz liczby) ----
    private static final int EFFECT_CHECK_INTERVAL = 10;   // co ile ticków odświeżamy efekty (20 ticków = 1 sekunda)
    private static final int EFFECT_DURATION = 30;         // jak długo trwa odświeżony efekt (w tickach)
    private static final int WATER_BREATH_MAX_TICKS = 100; // 5 sekund oddychania pod wodą
    private static final float FIRE_CHANCE = 0.20F;        // 20% szans na podpalenie
    private static final int FIRE_SECONDS = 5;             // jak długo płonie przeciwnik
    private static final float ORE_DOUBLE_CHANCE = 0.05F;  // 5% szans na podwójną rudę
    private static final float RESTORE_HEALTH = 2.0F;      // 2 punkty życia = 1 serce
    private static final int BRAWLER_DURATION = 40;        // 2 sekundy
    private static final String WATER_TICKS_TAG = "regenesis_water_ticks";

    // ---- Zdarzenie co tick gracza: efekty stałe (haste, szybkość, oddychanie pod wodą) ----
    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.side != Side.SERVER) {
            return;
        }
        EntityPlayer player = event.player;

        if (player.ticksExisted % EFFECT_CHECK_INTERVAL == 0) {
            if (AccessoryHelper.has(player, ModItems.NECKLACE_MINER)) {
                player.addPotionEffect(new PotionEffect(MobEffects.HASTE, EFFECT_DURATION, 0, true, false));
            }
            if (AccessoryHelper.has(player, ModItems.NECKLACE_TRAVELER)) {
                player.addPotionEffect(new PotionEffect(MobEffects.SPEED, EFFECT_DURATION, 0, true, false));
            }
        }

        handleWaterRing(player);
    }

    // Pierścień wody: oddychanie pod wodą przez 5 sekund od wejścia do wody.
    // Poza wodą "bateria" ładuje się z powrotem (2x szybciej niż się zużywa).
    private static void handleWaterRing(EntityPlayer player) {
        NBTTagCompound data = player.getEntityData();
        int ticks = data.getInteger(WATER_TICKS_TAG);
        int newTicks = ticks;

        if (AccessoryHelper.has(player, ModItems.RING_WATER)) {
            if (player.isInWater()) {
                if (ticks < WATER_BREATH_MAX_TICKS) {
                    player.addPotionEffect(new PotionEffect(MobEffects.WATER_BREATHING, 5, 0, true, false));
                    newTicks = ticks + 1;
                }
            } else if (ticks > 0) {
                newTicks = Math.max(0, ticks - 2);
            }
        } else {
            newTicks = 0;
        }

        if (newTicks != ticks) {
            data.setInteger(WATER_TICKS_TAG, newTicks);
        }
    }

    // ---- Zabicie potwora: naszyjnik przywracania i naszyjnik awanturnika ----
    @SubscribeEvent
    public static void onKill(LivingDeathEvent event) {
        Entity source = event.getSource().getTrueSource();
        if (!(source instanceof EntityPlayer)) {
            return;
        }
        EntityPlayer player = (EntityPlayer) source;
        if (player.world.isRemote) {
            return;
        }
        // Liczą się tylko wrogie potwory (zombie, szkielety itp.). Zwierzęta nie.
        if (!(event.getEntityLiving() instanceof IMob)) {
            return;
        }

        if (AccessoryHelper.has(player, ModItems.NECKLACE_RESTORATION)) {
            player.heal(RESTORE_HEALTH);
        }
        if (AccessoryHelper.has(player, ModItems.NECKLACE_BRAWLER)) {
            player.addPotionEffect(new PotionEffect(MobEffects.SPEED, BRAWLER_DURATION, 0));
            player.addPotionEffect(new PotionEffect(MobEffects.STRENGTH, BRAWLER_DURATION, 0));
        }
    }

    // ---- Walka: pierścień ognia ----
    @SubscribeEvent
    public static void onHurt(LivingHurtEvent event) {
        Entity source = event.getSource().getTrueSource();
        if (!(source instanceof EntityPlayer)) {
            return;
        }
        EntityPlayer player = (EntityPlayer) source;
        if (player.world.isRemote || event.getEntityLiving() == player) {
            return;
        }
        if (AccessoryHelper.has(player, ModItems.RING_FIRE) && player.getRNG().nextFloat() < FIRE_CHANCE) {
            event.getEntityLiving().setFire(FIRE_SECONDS);
        }
    }

    // ---- Kopanie: pierścień ziemi (5% szans na podwójny drop z rudy) ----
    @SubscribeEvent
    public static void onHarvest(BlockEvent.HarvestDropsEvent event) {
        EntityPlayer player = event.getHarvester();
        if (player == null || event.getWorld().isRemote) {
            return;
        }
        if (!AccessoryHelper.has(player, ModItems.RING_EARTH) || !isOre(event.getState())) {
            return;
        }
        if (player.getRNG().nextFloat() >= ORE_DOUBLE_CHANCE) {
            return;
        }
        List<ItemStack> extra = new ArrayList<>();
        for (ItemStack drop : event.getDrops()) {
            extra.add(drop.copy());
        }
        event.getDrops().addAll(extra);
    }

    // Blok jest rudą, jeśli w słowniku rud ma nazwę zaczynającą się od "ore" (oreIron, oreGold...)
    private static boolean isOre(IBlockState state) {
        Item item = Item.getItemFromBlock(state.getBlock());
        ItemStack stack = new ItemStack(item, 1, state.getBlock().getMetaFromState(state));
        if (stack.isEmpty()) {
            return false;
        }
        for (int id : OreDictionary.getOreIDs(stack)) {
            if (OreDictionary.getOreName(id).startsWith("ore")) {
                return true;
            }
        }
        return false;
    }
}
