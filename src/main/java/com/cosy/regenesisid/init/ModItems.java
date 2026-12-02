package com.cosy.regenesisid.init;

import com.cosy.regenesisid.accessory.AccessoryType;
import com.cosy.regenesisid.items.ItemAccessory;
import com.cosy.regenesisid.items.ItemBase;
import com.cosy.regenesisid.items.ItemHook;
import net.minecraft.item.Item;
import java.util.ArrayList;
import java.util.List;

public class ModItems {
    public static final List<Item> ITEMS = new ArrayList<>();
    public static final Item PINE_CONE = new ItemBase("pine_cone");
    public static final Item RING_FIRE = new ItemAccessory("ring_fire", AccessoryType.RING);
    public static final Item RING_WATER = new ItemAccessory("ring_water", AccessoryType.RING);
    public static final Item RING_EARTH = new ItemAccessory("ring_earth", AccessoryType.RING);
    public static final Item RING_WIND = new ItemAccessory("ring_wind", AccessoryType.RING);
    public static final Item NECKLACE_MINER = new ItemAccessory("necklace_miner", AccessoryType.NECKLACE);
    public static final Item NECKLACE_RESTORATION = new ItemAccessory("necklace_restoration", AccessoryType.NECKLACE);
    public static final Item NECKLACE_BRAWLER = new ItemAccessory("necklace_brawler", AccessoryType.NECKLACE);
    public static final Item NECKLACE_TRAVELER = new ItemAccessory("necklace_traveler", AccessoryType.NECKLACE);
    public static final Item WINGS = new ItemAccessory("wings", AccessoryType.WINGS);
    public static final Item HOOK = new ItemHook();
}