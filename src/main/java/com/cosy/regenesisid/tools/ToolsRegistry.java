package com.cosy.regenesisid.tools;

import com.cosy.regenesisid.ore.OreRegistry;
import com.cosy.regenesisid.util.ModTabs;
import com.cosy.regenesisid.util.Reference;
import net.minecraft.init.SoundEvents;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.Item.ToolMaterial;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemArmor.ArmorMaterial;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemHoe;
import net.minecraft.item.ItemPickaxe;
import net.minecraft.item.ItemSpade;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraftforge.common.util.EnumHelper;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Narzędzia i zbroje z miedzi, ametystu i jadeitu.
 *
 * TU ZMIENIASZ STATYSTYKI. Materiał narzędzi:
 *   addToolMaterial(nazwa, poziom kilofa, wytrzymałość, szybkość kopania, obrażenia, zaklinanie)
 * Poziom kilofa: 0 drewno/złoto, 1 kamień, 2 żelazo, 3 diament.
 * Dla porównania: żelazo 2/250/6.0/2.0/14, diament 3/1561/8.0/3.0/10, złoto 0/32/12.0/0.0/22.
 */
@EventBusSubscriber(modid = Reference.MODID)
public class ToolsRegistry {

    private static final List<Item> ALL = new ArrayList<>();

    static {
        // ---- MIEDŹ: kopie tak szybko jak złoto (12), reszta jak żelazo, wytrzymałość 125 ----
        ToolMaterial copperTools = EnumHelper.addToolMaterial("REGENESIS_COPPER", 2, 125, 12.0F, 2.0F, 14);
        // Zbroja: ochrona jak żelazna, wytrzymałość proporcjonalnie do narzędzi (125/250 żelaza)
        ArmorMaterial copperArmor = EnumHelper.addArmorMaterial("REGENESIS_COPPER", "regenesis:copper",
                8, new int[]{2, 5, 6, 2}, 9, SoundEvents.ITEM_ARMOR_EQUIP_IRON, 0.0F);
        addSet("copper", copperTools, copperArmor, 8.0F, -3.1F, OreRegistry.COPPER_INGOT);

        // ---- AMETYST: zamiennik diamentu, ale wytrzymałość 3124 (2x diament) ----
        ToolMaterial amethystTools = EnumHelper.addToolMaterial("REGENESIS_AMETHYST", 3, 3124, 8.0F, 3.0F, 10);
        ArmorMaterial amethystArmor = EnumHelper.addArmorMaterial("REGENESIS_AMETHYST", "regenesis:amethyst",
                66, new int[]{3, 6, 8, 3}, 10, SoundEvents.ITEM_ARMOR_EQUIP_DIAMOND, 2.0F);
        addSet("amethyst", amethystTools, amethystArmor, 8.0F, -3.0F, OreRegistry.AMETHYST_SHARD);

        // ---- JADEIT: zamiennik diamentu, wytrzymałość 800, ale kopie tak szybko jak złoto (12) ----
        ToolMaterial jadeTools = EnumHelper.addToolMaterial("REGENESIS_JADE", 3, 800, 12.0F, 3.0F, 10);
        ArmorMaterial jadeArmor = EnumHelper.addArmorMaterial("REGENESIS_JADE", "regenesis:jade",
                17, new int[]{3, 6, 8, 3}, 10, SoundEvents.ITEM_ARMOR_EQUIP_DIAMOND, 2.0F);
        addSet("jade", jadeTools, jadeArmor, 8.0F, -3.0F, OreRegistry.JADE);
    }

    // Siekiera potrzebuje własnej podklasy, bo konstruktor w Minecrafcie jest chroniony
    private static class ModAxe extends ItemAxe {
        ModAxe(ToolMaterial material, float damage, float speed) {
            super(material, damage, speed);
        }
    }

    private static class ModPickaxe extends ItemPickaxe {
        ModPickaxe(ToolMaterial material) {
            super(material);
        }
    }

    /** Tworzy komplet: kilof, siekiera, łopata, motyka, miecz, hełm, napierśnik, spodnie i buty. */
    private static void addSet(String name, ToolMaterial tools, ArmorMaterial armor,
                               float axeDamage, float axeSpeed, Item repairItem) {
        tools.setRepairItem(new ItemStack(repairItem));
        armor.setRepairItem(new ItemStack(repairItem));

        add(name + "_pickaxe", new ModPickaxe(tools));
        add(name + "_axe", new ModAxe(tools, axeDamage, axeSpeed));
        add(name + "_shovel", new ItemSpade(tools));
        add(name + "_hoe", new ItemHoe(tools));
        add(name + "_sword", new ItemSword(tools));

        add(name + "_helmet", new ItemArmor(armor, 0, EntityEquipmentSlot.HEAD));
        add(name + "_chestplate", new ItemArmor(armor, 0, EntityEquipmentSlot.CHEST));
        add(name + "_leggings", new ItemArmor(armor, 0, EntityEquipmentSlot.LEGS));
        add(name + "_boots", new ItemArmor(armor, 0, EntityEquipmentSlot.FEET));
    }

    private static void add(String name, Item item) {
        item.setRegistryName(name);
        item.setTranslationKey(name);
        item.setCreativeTab(ModTabs.REGENESIS_TAB);
        ALL.add(item);
    }

    public static List<Item> getAll() {
        return Collections.unmodifiableList(ALL);
    }

    @SubscribeEvent
    public static void onRegisterItems(RegistryEvent.Register<Item> event) {
        for (Item item : ALL) {
            event.getRegistry().register(item);
        }
    }
}
