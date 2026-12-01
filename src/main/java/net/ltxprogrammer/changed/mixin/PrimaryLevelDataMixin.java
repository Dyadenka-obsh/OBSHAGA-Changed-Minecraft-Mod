package net.ltxprogrammer.changed.mixin;

import javax.annotation.Nullable;
import net.ltxprogrammer.changed.Changed;
import net.minecraft.SharedConstants;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.storage.PrimaryLevelData;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({PrimaryLevelData.class})
public abstract class PrimaryLevelDataMixin {
   // TODO(stage-8): restore Changed.dataFixer updatePlayerTag if needed

   @Inject(
      method = {"hasConfirmedExperimentalWarning"},
      at = {@At("RETURN")},
      cancellable = true,
      remap = false
   )
   public void hasConfirmedExperimentalWarning(CallbackInfoReturnable<Boolean> callback) {
      callback.setReturnValue(true);
   }
}
