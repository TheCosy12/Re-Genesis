package com.cosy.regenesisid.util;

import com.cosy.regenesisid.init.ModItems;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.ItemStack;

public class ModTabs {
    public static final CreativeTabs REGENESIS_TAB = new CreativeTabs("regenesis_tab") {
        @Override
        public ItemStack createIcon() {
            return new ItemStack(ModItems.PINE_CONE);
        }
    };
}