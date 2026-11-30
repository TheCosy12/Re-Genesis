package com.cosy.regenesisid.enchantments;

import com.cosy.regenesisid.init.ModEnchantments;
import com.cosy.regenesisid.util.Reference;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.EnumEnchantmentType;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@EventBusSubscriber(modid = Reference.MODID)
public class EnchantmentVampirism extends Enchantment {

    public EnchantmentVampirism() {
        super(Rarity.RARE, EnumEnchantmentType.WEAPON, new EntityEquipmentSlot[]{EntityEquipmentSlot.MAINHAND});
        setName("vampirism");
        setRegistryName("vampirism");
        ModEnchantments.ENCHANTMENTS.add(this);
    }

    @Override
    public int getMaxLevel() { return 3; }

    @Override
    public int getMinEnchantability(int enchantmentLevel) { return 10 + 10 * enchantmentLevel; }

    @Override
    public int getMaxEnchantability(int enchantmentLevel) { return getMinEnchantability(enchantmentLevel) + 20; }

    // Działanie enchantu przy ataku
    @SubscribeEvent
    public static void onAttack(LivingAttackEvent event) {
        if (event.getSource().getTrueSource() instanceof EntityLivingBase) {
            EntityLivingBase attacker = (EntityLivingBase) event.getSource().getTrueSource();
            int level = EnchantmentHelper.getEnchantmentLevel(ModEnchantments.VAMPIRISM, attacker.getHeldItemMainhand());
            if (level > 0 && !attacker.world.isRemote) {
                attacker.heal(level * 0.5F);
            }
        }
    }
}