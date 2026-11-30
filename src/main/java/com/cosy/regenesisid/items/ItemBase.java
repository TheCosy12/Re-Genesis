package com.cosy.regenesisid.items;

import com.cosy.regenesisid.init.ModItems;
import com.cosy.regenesisid.util.ModTabs;
import net.minecraft.item.Item;

public class ItemBase extends Item {
    public ItemBase(String name) {
        setRegistryName(name);
        setTranslationKey(name);
        setCreativeTab(ModTabs.REGENESIS_TAB);
        ModItems.ITEMS.add(this);
    }
}