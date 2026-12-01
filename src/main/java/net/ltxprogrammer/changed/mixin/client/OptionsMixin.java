package net.ltxprogrammer.changed.mixin.client;

import net.ltxprogrammer.changed.client.ChangedClient;
import net.ltxprogrammer.changed.client.ChangedOptions;
import net.ltxprogrammer.changed.tutorial.ChangedTutorialSteps;
import net.minecraft.client.Options;
import net.minecraft.client.Options.FieldAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({Options.class})
public abstract class OptionsMixin implements ChangedOptions {
   @Unique
   private ChangedTutorialSteps changedTutorialStep = ChangedTutorialSteps.SELECT_ABILITY;

   @Override
   public ChangedTutorialSteps getChangedTutorialStep() {
      return this.changedTutorialStep;
   }

   @Override
   public void setChangedTutorialStep(ChangedTutorialSteps step) {
      this.changedTutorialStep = step;
   }

   @Inject(
      method = {"processOptions"},
      at = {@At("RETURN")}
   )
   private void processOptions(FieldAccess access, CallbackInfo callback) {
      this.changedTutorialStep = (ChangedTutorialSteps)access.process(
         "changed__tutorialStep", this.changedTutorialStep, ChangedTutorialSteps::getByName, ChangedTutorialSteps::getName
      );
   }

   @Inject(
      method = {"getEffectiveRenderDistance"},
      at = {@At("HEAD")},
      cancellable = true
   )
   public void waveVisionRenderDistance(CallbackInfoReturnable<Integer> cir) {
      if (ChangedClient.shouldBeRenderingWaveVision()) {
         cir.setReturnValue(2);
      }
   }
}
