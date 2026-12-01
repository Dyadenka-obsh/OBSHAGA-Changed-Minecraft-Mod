package net.ltxprogrammer.changed.init;

import net.ltxprogrammer.changed.Changed;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

public class ChangedEnchantments {
    public static final ResourceKey<Enchantment> TRANSFUR_RESISTANCE = key("latex_protection");
    public static final ResourceKey<Enchantment> FORM_FITTING = key("form_fitting");

    private static ResourceKey<Enchantment> key(String name) {
        return ResourceKey.create(Registries.ENCHANTMENT, Changed.modResource(name));
    }

    public static Holder<Enchantment> getHolder(RegistryAccess registryAccess, ResourceKey<Enchantment> key) {
        return registryAccess.lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(key);
    }

    public static int getItemEnchantmentLevel(RegistryAccess registryAccess, ResourceKey<Enchantment> key, ItemStack stack) {
        return EnchantmentHelper.getItemEnchantmentLevel(getHolder(registryAccess, key), stack);
    }

    public static int getEnchantmentLevel(ResourceKey<Enchantment> key, LivingEntity entity) {
        return EnchantmentHelper.getEnchantmentLevel(getHolder(entity.level().registryAccess(), key), entity);
    }
}
