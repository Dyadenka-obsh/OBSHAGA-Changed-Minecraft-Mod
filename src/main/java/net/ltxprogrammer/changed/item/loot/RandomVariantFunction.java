package net.ltxprogrammer.changed.item.loot;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.ltxprogrammer.changed.entity.variant.TransfurVariant;
import net.ltxprogrammer.changed.init.ChangedLootItemFunctions;
import net.ltxprogrammer.changed.init.ChangedRegistry;
import net.ltxprogrammer.changed.item.Syringe;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import org.jetbrains.annotations.NotNull;

public class RandomVariantFunction extends LootItemConditionalFunction {
   public static final MapCodec<RandomVariantFunction> CODEC = RecordCodecBuilder.mapCodec(
      instance -> commonFields(instance)
         .and(ResourceLocation.CODEC.listOf().optionalFieldOf("variants").forGetter(f -> Optional.ofNullable(f.variants)))
         .apply(instance, (conditions, variants) -> new RandomVariantFunction(conditions, variants.orElseGet(
            () -> TransfurVariant.getPublicTransfurVariants().map(ChangedRegistry.TRANSFUR_VARIANT::getKey).toList()
         )))
   );

   final List<ResourceLocation> variants;

   RandomVariantFunction(List<LootItemCondition> conditions, List<ResourceLocation> variant) {
      super(conditions);
      this.variants = variant;
   }

   @NotNull
   @Override
   public LootItemFunctionType<RandomVariantFunction> getType() {
      return ChangedLootItemFunctions.RANDOM_VARIANT.get();
   }

   @NotNull
   @Override
   protected ItemStack run(@NotNull ItemStack itemStack, @NotNull LootContext context) {
      if (this.variants != null && !this.variants.isEmpty()) {
         Syringe.setUnpureVariant(itemStack, this.variants.get(context.getRandom().nextInt(this.variants.size())));
      }

      return itemStack;
   }

   public static class Builder extends LootItemConditionalFunction.Builder<RandomVariantFunction.Builder> {
      private final List<ResourceLocation> variants = new ArrayList<>();

      @NotNull
      @Override
      protected RandomVariantFunction.Builder getThis() {
         return this;
      }

      public RandomVariantFunction.Builder withVariant(TransfurVariant<?> variant) {
         this.variants.add(variant.getFormId());
         return this;
      }

      public RandomVariantFunction.Builder withVariant(ResourceLocation variant) {
         this.variants.add(variant);
         return this;
      }

      public RandomVariantFunction.Builder withAllVariants() {
         this.variants.addAll(TransfurVariant.getPublicTransfurVariants().map(ChangedRegistry.TRANSFUR_VARIANT::getKey).toList());
         return this;
      }

      @NotNull
      @Override
      public LootItemFunction build() {
         return this.buildTyped();
      }

      public RandomVariantFunction buildTyped() {
         return new RandomVariantFunction(this.getConditions(), this.variants);
      }
   }
}
