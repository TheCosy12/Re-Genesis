package com.cosy.regenesisid.items;

import com.cosy.regenesisid.accessory.AccessoryType;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.translation.I18n;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.List;

/** Przedmiot, który można włożyć do slotu akcesoriów określonego typu. */
public class ItemAccessory extends ItemBase {
    private final AccessoryType type;

    public ItemAccessory(String name, AccessoryType type) {
        super(name);
        this.type = type;
        setMaxStackSize(1);
    }

    public AccessoryType getType() {
        return type;
    }

    // Opis pod nazwą przedmiotu. Klucz w pliku lang: item.<nazwa>.desc
    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, @Nullable World world, List<String> tooltip, ITooltipFlag flag) {
        String key = getTranslationKey() + ".desc";
        if (I18n.canTranslate(key)) {
            // translateToLocal nie formatuje tekstu, więc znak % jest bezpieczny
            tooltip.add(I18n.translateToLocal(key));
        }
    }
}