package net.ltxprogrammer.changed.item.loot;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import net.ltxprogrammer.changed.entity.variant.TransfurVariant;
import net.ltxprogrammer.changed.init.ChangedLootItemFunctions;
import net.ltxprogrammer.changed.item.Syringe;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class SetVariantFunction extends LootItemConditionalFunction {
   public static final MapCodec<SetVariantFunction> CODEC = RecordCodecBuilder.mapCodec(
      instance -> commonFields(instance)
         .and(ResourceLocation.CODEC.optionalFieldOf("variant").forGetter(f -> Optional.ofNullable(f.variant)))
         .apply(instance, (conditions, variant) -> new SetVariantFunction(conditions, variant.orElse(null)))
   );

   @Nullable
   final ResourceLocation variant;

   SetVariantFunction(List<LootItemCondition> conditions, @Nullable ResourceLocation variant) {
      super(conditions);
      this.variant = variant;
   }

   @NotNull
   @Override
   public LootItemFunctionType<SetVariantFunction> getType() {
      return ChangedLootItemFunctions.SET_VARIANT.get();
   }

   @NotNull
   @Override
   protected ItemStack run(@NotNull ItemStack itemStack, @NotNull LootContext context) {
      if (this.variant != null) {
         Syringe.setUnpureVariant(itemStack, this.variant);
      }

      return itemStack;
   }

   public static class Builder extends LootItemConditionalFunction.Builder<SetVariantFunction.Builder> {
      private ResourceLocation variant = null;

      @NotNull
      @Override
      protected SetVariantFunction.Builder getThis() {
         return this;
      }

      public SetVariantFunction.Builder withVariant(TransfurVariant<?> variant) {
         this.variant = variant.getFormId();
         return this;
      }

      public SetVariantFunction.Builder withVariant(ResourceLocation variant) {
         this.variant = variant;
         return this;
      }

      @NotNull
      @Override
      public LootItemFunction build() {
         return new SetVariantFunction(this.getConditions(), this.variant);
      }
   }
}
