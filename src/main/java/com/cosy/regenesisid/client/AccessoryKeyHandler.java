package com.cosy.regenesisid.client;

import com.cosy.regenesisid.accessory.AccessoryHelper;
import com.cosy.regenesisid.accessory.AccessorySounds;
import com.cosy.regenesisid.accessory.HookLogic;
import com.cosy.regenesisid.init.ModItems;
import com.cosy.regenesisid.network.MessageDoubleJump;
import com.cosy.regenesisid.network.MessageHook;
import com.cosy.regenesisid.network.MessageHookRelease;
import com.cosy.regenesisid.network.ModNetwork;
import com.cosy.regenesisid.util.Reference;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.util.MovementInput;
import net.minecraftforge.client.event.InputUpdateEvent;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;
import org.lwjgl.input.Keyboard;

/** Klawisz haka (R), blokada ruchu na haku, podwójny skok (pierścień wiatru) i skrzydła. Po stronie klienta. */
@EventBusSubscriber(modid = Reference.MODID, value = Side.CLIENT)
public class AccessoryKeyHandler {

    // ---- USTAWIENIA ----
    private static final double DOUBLE_JUMP_POWER = 0.52D; // siła drugiego skoku (zwykły skok to 0.42)
    private static final int WING_MAX_TICKS = 100;         // 5 sekund wznoszenia
    private static final double WING_ASCEND_SPEED = 0.15D; // prędkość wznoszenia (kratki na tick)
    private static final double WING_GLIDE_FALL = -0.08D;  // najszybsze opadanie po wyczerpaniu skrzydeł
    private static final int WING_SOUND_INTERVAL = 12;     // co ile ticków machnięcie skrzydeł
    private static final double HOOK_RELEASE_JUMP = 0.42D; // podskok przy puszczeniu haka (0 = brak podskoku)

    public static final KeyBinding HOOK_KEY =
            new KeyBinding("key.regenesis.hook", Keyboard.KEY_R, "key.categories.regenesis");

    private static boolean jumpWasDown = false;
    private static boolean jumpReleasedInAir = false; // czy w powietrzu puszczono już spację
    private static boolean doubleJumpUsed = false;
    private static boolean hookHanging = false;       // czy gracz wisi na haku (blokada ruchu)
    private static int flightTicks = 0;
    private static int hookIgnoreTicks = 0;           // chwila po puszczeniu haka, zanim serwer potwierdzi
    private static int wingSoundTimer = 0;

    /** Wywoływane z ReGenesis.init (tylko na kliencie). */
    public static void register() {
        ClientRegistry.registerKeyBinding(HOOK_KEY);
    }

    // Klawisz R -> wysyłamy do serwera sygnał użycia haka
    @SubscribeEvent
    public static void onKeyInput(InputEvent.KeyInputEvent event) {
        while (HOOK_KEY.isPressed()) {
            EntityPlayerSP player = Minecraft.getMinecraft().player;
            if (player != null && AccessoryHelper.has(player, ModItems.HOOK)) {
                ModNetwork.CHANNEL.sendToServer(new MessageHook());
            }
        }
    }

    // Na haku gracz nie może chodzić, skakać ani się skradać. Rozglądanie się, bicie, stawianie i jedzenie działają.
    @SubscribeEvent
    public static void onInputUpdate(InputUpdateEvent event) {
        if (hookHanging) {
            MovementInput input = event.getMovementInput();
            input.moveForward = 0.0F;
            input.moveStrafe = 0.0F;
            input.jump = false;
            input.sneak = false;
        }
    }

    // Co tick: hak (trzymanie), podwójny skok i skrzydła
    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayerSP player = mc.player;
        if (player == null) {
            hookHanging = false;
            hookIgnoreTicks = 0;
            return;
        }
        if (mc.currentScreen != null) {
            return;
        }

        boolean jumpDown = mc.gameSettings.keyBindJump.isKeyDown();
        boolean jumpPressedNow = jumpDown && !jumpWasDown; // dopiero co naciśnięta spacja
        jumpWasDown = jumpDown;
        hookHanging = false;

        // ---- HAK ----
        if (hookIgnoreTicks > 0) {
            hookIgnoreTicks--;
        } else {
            int hookState = HookLogic.getState(AccessoryHelper.find(player, ModItems.HOOK));
            if (hookState != HookLogic.STATE_NONE) {
                if (jumpPressedNow) {
                    // Skok = hak się chowa i puszcza gracza
                    ModNetwork.CHANNEL.sendToServer(new MessageHookRelease());
                    hookIgnoreTicks = 10;
                    jumpReleasedInAir = false;
                    if (hookState == HookLogic.STATE_HANGING) {
                        player.motionY = HOOK_RELEASE_JUMP;
                    }
                } else if (hookState == HookLogic.STATE_HANGING) {
                    // Wiszenie: trzymamy gracza w miejscu i odnawiamy skoki i skrzydła
                    hookHanging = true;
                    player.motionX = 0.0D;
                    player.motionY = 0.0D;
                    player.motionZ = 0.0D;
                    player.setSprinting(false);
                    doubleJumpUsed = false;
                    flightTicks = 0;
                    jumpReleasedInAir = false;
                }
                return; // na haku nie działa podwójny skok ani skrzydła
            }
        }

        // ---- Sytuacje, w których nic nie robimy i odnawiamy możliwości ----
        if (player.onGround || player.capabilities.isFlying || player.isElytraFlying()
                || player.isInWater() || player.isInLava() || player.isOnLadder() || player.isRiding()) {
            flightTicks = 0;
            doubleJumpUsed = false;
            jumpReleasedInAir = false;
            return;
        }

        // ---- PODWÓJNY SKOK ----
        // Działa dopiero, gdy gracz jest w powietrzu i PUŚCIŁ spację po oderwaniu od ziemi.
        if (!jumpDown) {
            jumpReleasedInAir = true;
        }
        if (jumpPressedNow && jumpReleasedInAir && !doubleJumpUsed
                && AccessoryHelper.has(player, ModItems.RING_WIND)) {
            player.motionY = DOUBLE_JUMP_POWER;
            doubleJumpUsed = true;
            jumpReleasedInAir = false;
            ModNetwork.CHANNEL.sendToServer(new MessageDoubleJump());
        }

        // ---- SKRZYDŁA: przytrzymanie spacji w powietrzu ----
        if (jumpDown && AccessoryHelper.has(player, ModItems.WINGS)) {
            if (flightTicks < WING_MAX_TICKS) {
                // powolne wznoszenie (nie przeszkadzamy, jeśli gracz już szybciej leci w górę)
                if (player.motionY < WING_ASCEND_SPEED) {
                    player.motionY = WING_ASCEND_SPEED;
                    flightTicks++;
                    if (--wingSoundTimer <= 0) {
                        player.playSound(AccessorySounds.WINGS_FLAP, 0.4F, 1.0F);
                        wingSoundTimer = WING_SOUND_INTERVAL;
                    }
                }
            } else if (player.motionY < WING_GLIDE_FALL) {
                // po wyczerpaniu: powolne opadanie
                player.motionY = WING_GLIDE_FALL;
            }
        }
    }
}
