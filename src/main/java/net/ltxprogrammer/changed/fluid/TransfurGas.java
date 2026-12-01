package net.ltxprogrammer.changed.fluid;

import com.google.common.collect.ImmutableList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import net.ltxprogrammer.changed.entity.LivingEntityDataExtension;
import net.ltxprogrammer.changed.entity.TransfurCause;
import net.ltxprogrammer.changed.entity.ai.NonLatexAssimilationDecision;
import net.ltxprogrammer.changed.entity.variant.TransfurVariant;
import net.ltxprogrammer.changed.entity.variant.TransfurVariantInstance;
import net.ltxprogrammer.changed.init.ChangedItems;
import net.ltxprogrammer.changed.init.ChangedTags;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.ltxprogrammer.changed.util.EntityUtil;
import net.minecraft.Util;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.ltxprogrammer.changed.Changed;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.fluids.BaseFlowingFluid.Properties;

@EventBusSubscriber(modid = Changed.MODID)
public abstract class TransfurGas extends Gas {
   public final ImmutableList<Supplier<? extends TransfurVariant<?>>> variants;

   protected TransfurGas(Properties properties, Supplier<? extends TransfurVariant<?>> variant) {
      super(properties);
      this.variants = ImmutableList.of(variant);
   }

   protected TransfurGas(Properties properties, List<Supplier<? extends TransfurVariant<?>>> variants) {
      super(properties);
      this.variants = ImmutableList.copyOf(variants);
   }

   public static Optional<TransfurGas> validEntityInGas(LivingEntity entity) {
      if (entity instanceof Player player && player.getAbilities().invulnerable) {
         return Optional.empty();
      }

      if (entity.getItemBySlot(EquipmentSlot.HEAD).is((Item)ChangedItems.GAS_MASK.get())) {
         return Optional.empty();
      } else if (!entity.getType().is(ChangedTags.EntityTypes.HUMANOIDS)) {
         return Optional.empty();
      } else {
         TransfurVariantInstance<?> variant = ProcessTransfur.getPlayerTransfurVariant(EntityUtil.playerOrNull(entity));
         if (variant != null) {
            return Optional.empty();
         } else {
            return entity instanceof LivingEntityDataExtension ext ? ext.isEyeInGas(TransfurGas.class) : Optional.empty();
         }
      }
   }

   protected Optional<NonLatexAssimilationDecision<?>> makeAssimilationDecision(LivingEntity target) {
      return Util.getRandomSafe(this.variants, target.getRandom())
         .map(Supplier::get)
         .map(variant -> NonLatexAssimilationDecision.fromBlockOrItem(variant, TransfurCause.FACE_HAZARD, 8.0F, 1.0F));
   }

   @SubscribeEvent
   public static void onLivingUpdate(EntityTickEvent.Post event) {
      if (!(event.getEntity() instanceof LivingEntity entity)) {
         return;
      }
      validEntityInGas(entity)
         .ifPresent(
            transfurGas -> {
               int air = entity.getAirSupply();
               int i = (int) entity.getAttributeValue(Attributes.OXYGEN_BONUS);
               air = i > 0 && entity.getRandom().nextInt(i + 1) > 0 ? air : air - 3;
               if (air <= 0) {
                  air = 0;
                  transfurGas.makeAssimilationDecision(entity)
                     .ifPresent(decision -> ProcessTransfur.progressTransfur(entity, (NonLatexAssimilationDecision<?>)decision));
               }

               entity.setAirSupply(air);
            }
         );
   }
}
