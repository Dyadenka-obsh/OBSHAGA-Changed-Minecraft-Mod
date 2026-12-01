package net.ltxprogrammer.changed.world.enchantments;

import net.ltxprogrammer.changed.init.ChangedEnchantments;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.Enchantments;

public final class LatexProtectionEnchantment {
    private LatexProtectionEnchantment() {
    }

    public static float getLatexProtection(LivingEntity entity, float progression) {
        int protection = ChangedEnchantments.getEnchantmentLevel(Enchantments.PROTECTION, entity);
        int tfResistance = ChangedEnchantments.getEnchantmentLevel(ChangedEnchantments.TRANSFUR_RESISTANCE, entity);
        float tfResistanceDiscount = progression * tfResistance * 0.15F;
        float protectionDiscount = progression * protection * 0.075F;
        return progression - Math.max(tfResistanceDiscount, protectionDiscount);
    }
}
