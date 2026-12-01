package net.ltxprogrammer.changed.init;

import com.mojang.serialization.Codec;
import it.unimi.dsi.fastutil.ints.IntList;
import java.util.List;
import javax.annotation.Nullable;
import net.ltxprogrammer.changed.ability.IAbstractChangedEntity;
import net.ltxprogrammer.changed.ability.ILatexAssimilatedEntity;
import net.ltxprogrammer.changed.entity.TransfurContext;
import net.ltxprogrammer.changed.entity.animation.AnimationCategory;
import net.ltxprogrammer.changed.entity.animation.AnimationEvent;
import net.ltxprogrammer.changed.entity.animation.AnimationParameters;
import net.ltxprogrammer.changed.entity.animation.StasisAnimationParameters;
import net.ltxprogrammer.changed.entity.animation.StunAnimationParameters;
import net.ltxprogrammer.changed.entity.animation.TransfurAnimationParameters;
import net.ltxprogrammer.changed.entity.variant.TransfurVariant;
import net.ltxprogrammer.changed.network.ChangedPackets;
import net.ltxprogrammer.changed.network.packet.AnimationEventPacket;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ChangedAnimationEvents {
   public static final DeferredRegister<AnimationEvent<?>> REGISTRY = ChangedRegistry.ANIMATION_EVENTS.createDeferred("changed");
   public static final DeferredHolder<AnimationEvent<?>, AnimationEvent<TransfurAnimationParameters>> TRANSFUR = register(
      "transfur", TransfurAnimationParameters.CODEC
   );
   public static final DeferredHolder<AnimationEvent<?>, AnimationEvent<StasisAnimationParameters>> STASIS_IDLE = register(
      "stasis_idle", StasisAnimationParameters.CODEC
   );
   public static final DeferredHolder<AnimationEvent<?>, AnimationEvent<StunAnimationParameters>> SHOCK_STUN = register(
      "shock_stun", StunAnimationParameters.CODEC
   );

   private static <T extends AnimationParameters> DeferredHolder<AnimationEvent<?>, AnimationEvent<T>> register(String name, Codec<T> parameters) {
      return REGISTRY.register(name, () -> new AnimationEvent(parameters));
   }

   public static <T extends AnimationParameters> void broadcastEntityAnimation(LivingEntity livingEntity, AnimationEvent<T> event, @Nullable T parameters) {
      if (!livingEntity.level().isClientSide) {
         ChangedPackets.sendToPlayersTrackingEntityAndSelf(
            livingEntity, new AnimationEventPacket<>(livingEntity.getId(), event, null, parameters, IntList.of(), List.of())
         );
      }
   }

   public static <T extends AnimationParameters> void broadcastEntityAnimation(
      LivingEntity livingEntity, AnimationEvent<T> event, AnimationCategory category, @Nullable T parameters
   ) {
      if (!livingEntity.level().isClientSide) {
         ChangedPackets.sendToPlayersTrackingEntityAndSelf(
            livingEntity, new AnimationEventPacket<>(livingEntity.getId(), event, category, parameters, IntList.of(), List.of())
         );
      }
   }

   public static <T extends AnimationParameters> void broadcastEntityAnimation(LivingEntity livingEntity, AnimationEventPacket<T> packet) {
      if (!livingEntity.level().isClientSide) {
         ChangedPackets.sendToPlayersTrackingEntityAndSelf(livingEntity, packet);
      }
   }

   public static void broadcastTransfurAnimation(LivingEntity livingEntity, TransfurVariant<?> variant, TransfurContext context) {
      if (!livingEntity.level().isClientSide && livingEntity.level().getGameRules().getBoolean(ChangedGameRules.RULE_DO_TRANSFUR_ANIMATION)) {
         if (context.source() != null) {
            ChangedPackets.sendToPlayersTrackingEntityAndSelf(
               livingEntity,
               AnimationEventPacket.Builder.of(
                     livingEntity,
                     (AnimationEvent<TransfurAnimationParameters>)TRANSFUR.get(),
                     AnimationCategory.TRANSFUR,
                     new TransfurAnimationParameters(variant, context.cause())
                  )
                  .addEntity((LivingEntity)context.source().map(IAbstractChangedEntity::getEntity, ILatexAssimilatedEntity::getEntity))
                  .build()
            );
         } else {
            ChangedPackets.sendToPlayersTrackingEntityAndSelf(
               livingEntity,
               AnimationEventPacket.Builder.of(
                     livingEntity,
                     (AnimationEvent<TransfurAnimationParameters>)TRANSFUR.get(),
                     AnimationCategory.TRANSFUR,
                     new TransfurAnimationParameters(variant, context.cause())
                  )
                  .build()
            );
         }
      }
   }
}
