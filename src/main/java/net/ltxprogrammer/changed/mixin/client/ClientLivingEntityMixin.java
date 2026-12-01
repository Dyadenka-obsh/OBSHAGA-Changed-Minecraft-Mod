package net.ltxprogrammer.changed.mixin.client;

import java.util.Optional;
import java.util.function.Supplier;
import net.ltxprogrammer.changed.client.ClientLivingEntityExtender;
import net.ltxprogrammer.changed.client.animations.AnimationContainer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({LivingEntity.class})
public class ClientLivingEntityMixin implements ClientLivingEntityExtender {
   @Unique
   private AnimationContainer animationContainer = null;

   @Inject(
      method = {"tick"},
      at = {@At("HEAD")}
   )
   private void tickAnimations(CallbackInfo ci) {
      if (this.animationContainer != null) {
         this.animationContainer.tick();
         if (this.animationContainer.isEmpty()) {
            this.animationContainer = null;
         }
      }
   }

   @Override
   public Optional<AnimationContainer> getAnimations() {
      return Optional.ofNullable(this.animationContainer);
   }

   @Override
   public AnimationContainer getAnimationsOrCreate(Supplier<AnimationContainer> factory) {
      if (this.animationContainer != null) {
         return this.animationContainer;
      } else {
         this.animationContainer = factory.get();
         return this.animationContainer;
      }
   }
}
