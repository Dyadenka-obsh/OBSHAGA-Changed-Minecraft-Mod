package net.ltxprogrammer.changed.init;

import com.mojang.serialization.MapCodec;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.item.loot.RandomVariantFunction;
import net.ltxprogrammer.changed.item.loot.SetVariantFunction;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ChangedLootItemFunctions {
   public static final DeferredRegister<LootItemFunctionType<?>> REGISTRY = DeferredRegister.create(Registries.LOOT_FUNCTION_TYPE, Changed.MODID);
   public static final DeferredHolder<LootItemFunctionType<?>, LootItemFunctionType<SetVariantFunction>> SET_VARIANT = register("set_variant", SetVariantFunction.CODEC);
   public static final DeferredHolder<LootItemFunctionType<?>, LootItemFunctionType<RandomVariantFunction>> RANDOM_VARIANT = register("random_variant", RandomVariantFunction.CODEC);

   private static <T extends LootItemFunction> DeferredHolder<LootItemFunctionType<?>, LootItemFunctionType<T>> register(String name, MapCodec<T> codec) {
      return REGISTRY.register(name, () -> new LootItemFunctionType<>(codec));
   }
}
