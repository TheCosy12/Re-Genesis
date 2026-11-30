package com.cosy.regenesisid.init;

import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.registry.GameRegistry;

public class ModRecipes {
    public static void init() {
        // Receptura w piecu (przepalenie szyszki daje węgiel drzewny)
        GameRegistry.addSmelting(ModItems.PINE_CONE, new ItemStack(Items.COAL, 1, 1), 0.15F);
    }
}