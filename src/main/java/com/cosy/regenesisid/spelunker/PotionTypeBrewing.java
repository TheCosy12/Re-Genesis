package com.cosy.regenesisid.spelunker;

import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionType;
import net.minecraft.potion.PotionUtils;
import net.minecraftforge.common.brewing.IBrewingRecipe;

import javax.annotation.Nonnull;

/**
 * Receptura w statywie alchemicznym: mikstura typu A + składnik = mikstura typu B.
 * Działa też dla mikstur wyrzucanych i długotrwałych (zachowuje rodzaj butelki).
 */
public class PotionTypeBrewing implements IBrewingRecipe {

    private final PotionType inputType;
    private final Item ingredient;
    private final PotionType outputType;

    public PotionTypeBrewing(PotionType inputType, Item ingredient, PotionType outputType) {
        this.inputType = inputType;
        this.ingredient = ingredient;
        this.outputType = outputType;
    }

    private static boolean isPotionItem(Item item) {
        return item == Items.POTIONITEM || item == Items.SPLASH_POTION || item == Items.LINGERING_POTION;
    }

    @Override
    public boolean isInput(@Nonnull ItemStack input) {
        return isPotionItem(input.getItem()) && PotionUtils.getPotionFromItem(input) == inputType;
    }

    @Override
    public boolean isIngredient(@Nonnull ItemStack stack) {
        return stack.getItem() == ingredient;
    }

    @Nonnull
    @Override
    public ItemStack getOutput(@Nonnull ItemStack input, @Nonnull ItemStack ingredientStack) {
        if (!isInput(input) || !isIngredient(ingredientStack)) {
            return ItemStack.EMPTY;
        }
        return PotionUtils.addPotionToItemStack(new ItemStack(input.getItem()), outputType);
    }
}
