package net.ltxprogrammer.changed.mixin.entity;

import net.ltxprogrammer.changed.world.LatexCoverState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({LightningBolt.class})
public abstract class LightingBoltMixin extends Entity {
   @Shadow
   protected abstract BlockPos getStrikePosition();

   public LightingBoltMixin(EntityType<?> entityType, Level level) {
      super(entityType, level);
   }

   @Inject(
      method = {"spawnFire"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void latexCoverIsStruckByLighting(CallbackInfo ci) {
      BlockPos strikePosition = this.getStrikePosition();
      Level level = this.level();
      LatexCoverState strikePositionCoverState = LatexCoverState.getAt(level, strikePosition);
      LightningBolt self = (LightningBolt)(Object)this;
      if (!strikePositionCoverState.isAir()) {
         ci.cancel();
         strikePositionCoverState.onStruckByLighting(level, strikePosition, self);
      }
   }
}
