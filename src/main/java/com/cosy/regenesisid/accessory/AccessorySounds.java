package com.cosy.regenesisid.accessory;

import net.minecraft.init.SoundEvents;
import net.minecraft.util.SoundEvent;

/**
 * Wszystkie dźwięki akcesoriów w jednym miejscu.
 * Na razie używamy dźwięków z Minecrafta. Żeby podmienić na własne, zmienisz tylko te linijki.
 */
public class AccessorySounds {
    public static final SoundEvent HOOK_LAUNCH = SoundEvents.ENTITY_ARROW_SHOOT;          // wystrzał haka
    public static final SoundEvent HOOK_ATTACH = SoundEvents.BLOCK_TRIPWIRE_ATTACH;       // hak złapał (gracz dotarł na miejsce)
    public static final SoundEvent HOOK_RELEASE = SoundEvents.BLOCK_TRIPWIRE_DETACH;      // hak puszcza
    public static final SoundEvent DOUBLE_JUMP = SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP;  // podwójny skok
    public static final SoundEvent WINGS_FLAP = SoundEvents.ENTITY_BAT_TAKEOFF;           // machnięcie skrzydeł
}
