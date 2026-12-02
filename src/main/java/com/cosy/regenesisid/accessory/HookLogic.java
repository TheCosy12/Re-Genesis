package com.cosy.regenesisid.accessory;

import com.cosy.regenesisid.init.ModItems;
import com.cosy.regenesisid.util.Reference;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagDouble;
import net.minecraft.nbt.NBTTagInt;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Hak: R wystrzeliwuje hak w blok, w który celujesz (do 10 kratek).
 * Gracz jest przyciągany do punktu, a potem wisi w miejscu (maksymalnie 4 sekundy)
 * albo do naciśnięcia skoku. Stan haka i punkt zaczepienia są zapisane w przedmiocie,
 * dzięki temu klient widzi stan (zmiana tekstury) i wie, gdzie narysować linkę.
 */
@EventBusSubscriber(modid = Reference.MODID)
public class HookLogic {

    // ---- USTAWIENIA ----
    private static final double RANGE = 10.0D;          // zasięg w kratkach
    private static final double PULL_SPEED = 0.9D;      // prędkość przyciągania (kratki na tick)
    private static final double STOP_DISTANCE = 1.5D;   // przy takiej odległości od celu gracz "zawisa"
    private static final int MAX_PULL_TICKS = 40;       // po tylu tickach (2 s) hak odpuszcza, jeśli nie dotarł
    private static final int MAX_HANG_TICKS = 80;       // tyle gracz może wisieć (80 ticków = 4 sekundy)
    private static final int COOLDOWN_TICKS = 20;       // przerwa między wystrzałami (1 sekunda)

    // Dane zapisane w przedmiocie
    public static final String TAG_STATE = "regenesis_hook_state";
    private static final String TAG_HIT_X = "regenesis_hook_hx";
    private static final String TAG_HIT_Y = "regenesis_hook_hy";
    private static final String TAG_HIT_Z = "regenesis_hook_hz";
    public static final int STATE_NONE = 0;     // schowany
    public static final int STATE_PULLING = 1;  // wypuszczony, ciągnie gracza
    public static final int STATE_HANGING = 2;  // gracz wisi na haku

    private static class Pull {
        final Vec3d target;
        int ticks = 0;
        int hangTicks = 0;
        boolean hanging = false;

        Pull(Vec3d target) {
            this.target = target;
        }
    }

    private static final Map<UUID, Pull> PULLS = new HashMap<>();
    private static final Map<UUID, Long> LAST_USE = new HashMap<>();

    // ---- Dane w przedmiocie ----

    public static int getState(ItemStack stack) {
        if (stack.isEmpty() || !stack.hasTagCompound()) {
            return STATE_NONE;
        }
        return stack.getTagCompound().getInteger(TAG_STATE);
    }

    /** Punkt, w którym hak jest zaczepiony (do narysowania linki). Null, jeśli brak. */
    public static Vec3d getHitPoint(ItemStack stack) {
        if (stack.isEmpty() || !stack.hasTagCompound()) {
            return null;
        }
        NBTTagCompound tag = stack.getTagCompound();
        if (!tag.hasKey(TAG_HIT_X)) {
            return null;
        }
        return new Vec3d(tag.getDouble(TAG_HIT_X), tag.getDouble(TAG_HIT_Y), tag.getDouble(TAG_HIT_Z));
    }

    private static void setHitPoint(EntityPlayer player, Vec3d hit) {
        ItemStack stack = AccessoryHelper.find(player, ModItems.HOOK);
        if (stack.isEmpty()) {
            return;
        }
        stack.setTagInfo(TAG_HIT_X, new NBTTagDouble(hit.x));
        stack.setTagInfo(TAG_HIT_Y, new NBTTagDouble(hit.y));
        stack.setTagInfo(TAG_HIT_Z, new NBTTagDouble(hit.z));
    }

    private static void setState(EntityPlayer player, int state) {
        ItemStack stack = AccessoryHelper.find(player, ModItems.HOOK);
        if (stack.isEmpty() || getState(stack) == state) {
            return;
        }
        if (state == STATE_NONE) {
            NBTTagCompound tag = stack.getTagCompound();
            if (tag != null) {
                tag.removeTag(TAG_STATE);
                tag.removeTag(TAG_HIT_X);
                tag.removeTag(TAG_HIT_Y);
                tag.removeTag(TAG_HIT_Z);
                if (tag.getKeySet().isEmpty()) {
                    stack.setTagCompound(null);
                }
            }
        } else {
            stack.setTagInfo(TAG_STATE, new NBTTagInt(state));
        }
    }

    private static void playSound(EntityPlayer player, SoundEvent sound, float volume, float pitch) {
        player.world.playSound(null, player.posX, player.posY, player.posZ, sound, SoundCategory.PLAYERS, volume, pitch);
    }

    // ---- Akcje wywoływane z wiadomości sieciowych (serwer) ----

    /** Gracz nacisnął R. */
    public static void start(EntityPlayerMP player) {
        if (player.isSpectator() || !AccessoryHelper.has(player, ModItems.HOOK)) {
            return;
        }
        long now = player.world.getTotalWorldTime();
        Long last = LAST_USE.get(player.getUniqueID());
        if (last != null && now - last < COOLDOWN_TICKS) {
            return;
        }

        RayTraceResult hit = player.rayTrace(RANGE, 1.0F);
        if (hit == null || hit.typeOfHit != RayTraceResult.Type.BLOCK) {
            return;
        }

        // Cel: punkt trafienia, lekko odsunięty od ściany, żeby nie wciskać gracza w blok
        Vec3i side = hit.sideHit.getDirectionVec();
        Vec3d target = hit.hitVec.add(side.getX() * 0.6D, side.getY() * 0.6D, side.getZ() * 0.6D);

        PULLS.put(player.getUniqueID(), new Pull(target));
        LAST_USE.put(player.getUniqueID(), now);
        setHitPoint(player, hit.hitVec); // najpierw punkt zaczepienia...
        setState(player, STATE_PULLING); // ...potem stan (klient dostaje oba naraz)
        playSound(player, AccessorySounds.HOOK_LAUNCH, 0.8F, 1.2F);
    }

    /** Hak się chowa i puszcza gracza (skok, upłynął czas albo hak nie dotarł). */
    public static void release(EntityPlayer player) {
        if (PULLS.remove(player.getUniqueID()) != null) {
            setState(player, STATE_NONE);
            player.fallDistance = 0.0F;
            playSound(player, AccessorySounds.HOOK_RELEASE, 0.8F, 1.0F);
        }
    }

    // ---- Co tick ----

    @SubscribeEvent
    public static void onTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.side != Side.SERVER) {
            return;
        }
        EntityPlayer player = event.player;
        Pull pull = PULLS.get(player.getUniqueID());

        // Brak aktywnego haka: upewniamy się, że przedmiot nie został w stanie "wypuszczony"
        if (pull == null) {
            ItemStack stack = AccessoryHelper.find(player, ModItems.HOOK);
            if (getState(stack) != STATE_NONE) {
                setState(player, STATE_NONE);
            }
            return;
        }

        // Gracz zginął albo zdjął hak
        if (player.isDead || !AccessoryHelper.has(player, ModItems.HOOK)) {
            PULLS.remove(player.getUniqueID());
            return;
        }

        player.fallDistance = 0.0F;

        // Faza 2: gracz wisi (maks. 4 sekundy). Blokadę ruchu robi klient, serwer pilnuje czasu.
        if (pull.hanging) {
            player.motionX = 0.0D;
            player.motionY = 0.0D;
            player.motionZ = 0.0D;
            pull.hangTicks++;
            if (pull.hangTicks > MAX_HANG_TICKS) {
                release(player);
            }
            return;
        }

        // Faza 1: ciągniemy gracza do celu
        pull.ticks++;
        Vec3d diff = pull.target.subtract(player.getPositionEyes(1.0F));
        double dist = Math.sqrt(diff.x * diff.x + diff.y * diff.y + diff.z * diff.z);

        if (dist < STOP_DISTANCE) {
            pull.hanging = true;
            setState(player, STATE_HANGING);
            player.motionX = 0.0D;
            player.motionY = 0.0D;
            player.motionZ = 0.0D;
            player.velocityChanged = true;
            playSound(player, AccessorySounds.HOOK_ATTACH, 1.0F, 0.9F);
            return;
        }

        if (pull.ticks > MAX_PULL_TICKS) {
            // Nie dotarł na czas (np. zablokowany przez ścianę): hak puszcza
            player.motionX *= 0.3D;
            player.motionY *= 0.3D;
            player.motionZ *= 0.3D;
            player.velocityChanged = true;
            release(player);
            return;
        }

        Vec3d dir = diff.scale(1.0D / dist);
        player.motionX = dir.x * PULL_SPEED;
        player.motionY = dir.y * PULL_SPEED;
        player.motionZ = dir.z * PULL_SPEED;
        player.velocityChanged = true; // serwer wyśle nową prędkość do klienta
    }

    // Po wylogowaniu lub zmianie wymiaru kasujemy stan haka
    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        PULLS.remove(event.player.getUniqueID());
    }

    @SubscribeEvent
    public static void onDimensionChange(PlayerEvent.PlayerChangedDimensionEvent event) {
        PULLS.remove(event.player.getUniqueID());
    }
}
