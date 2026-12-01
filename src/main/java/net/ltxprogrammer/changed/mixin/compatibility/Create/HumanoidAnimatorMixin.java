package net.ltxprogrammer.changed.mixin.compatibility.Create;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.simibubi.create.foundation.render.PlayerSkyhookRenderer;
import java.util.Set;
import net.ltxprogrammer.changed.client.renderer.animate.HumanoidAnimator;
import net.ltxprogrammer.changed.client.renderer.model.AdvancedHumanoidModel;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.extension.ChangedCompatibility;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.player.AbstractClientPlayer;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(
   value = {HumanoidAnimator.class},
   remap = false
)
public abstract class HumanoidAnimatorMixin<T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> {
   @Shadow
   @Final
   public M entityModel;
   @Shadow
   public boolean crouching;
   @Shadow
   public float swimAmount;
   @Shadow
   public float flyAmount;
   @Shadow
   public float fallFlyingAmount;

   @Shadow
   public abstract void applyPropertyModel(HumanoidModel<?> var1);

   @WrapMethod(
      method = {"setupAnim"}
   )
   private void create$beforeSetupAnim(
      @NotNull T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, Operation<Void> original
   ) {
      if (entity.getUnderlyingPlayer() instanceof AbstractClientPlayer player) {
         PlayerSkyhookRenderer.beforeSetupAnim(player, this.entityModel.preparePropertyModel(entity));
         this.applyPropertyModel(this.entityModel);
         if (ChangedCompatibility.com_simibubi_create_foundation_render_PlayerSkyhookRenderer$hangingPlayers.getOr(Set.of()).contains(player.getUUID())) {
            limbSwing = 0.0F;
            limbSwingAmount = 0.0F;
            this.crouching = false;
            this.swimAmount = 0.0F;
            this.flyAmount = 0.0F;
            this.fallFlyingAmount = 0.0F;
         }
      }

      original.call(new Object[]{entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch});
      if (entity.getUnderlyingPlayer() instanceof AbstractClientPlayer playerx) {
         PlayerSkyhookRenderer.afterSetupAnim(playerx, this.entityModel.preparePropertyModel(entity));
         this.applyPropertyModel(this.entityModel);
      }
   }
}
