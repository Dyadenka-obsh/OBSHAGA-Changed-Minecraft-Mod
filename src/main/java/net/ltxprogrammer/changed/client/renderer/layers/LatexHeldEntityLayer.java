package net.ltxprogrammer.changed.client.renderer.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.ltxprogrammer.changed.ability.AbstractAbility;
import net.ltxprogrammer.changed.ability.GrabEntityAbilityInstance;
import net.ltxprogrammer.changed.client.LivingEntityRendererExtender;
import net.ltxprogrammer.changed.client.renderer.model.AdvancedHumanoidModel;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.extension.ChangedCompatibility;
import net.ltxprogrammer.changed.init.ChangedAbilities;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;

public class LatexHeldEntityLayer<T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> extends RenderLayer<T, M> {
   private final ModelPart torso;

   public LatexHeldEntityLayer(RenderLayerParent<T, M> parent) {
      super(parent);
      this.torso = ((AdvancedHumanoidModel)parent.getModel()).getTorso();
   }

   public void render(
      PoseStack pose,
      MultiBufferSource bufferSource,
      int packedLight,
      T entity,
      float limbSwing,
      float limbSwingAmount,
      float partialTicks,
      float ageInTicks,
      float netHeadYaw,
      float headPitch
   ) {
      GrabEntityAbilityInstance ability = entity.getAbilityInstance((AbstractAbility<GrabEntityAbilityInstance>)ChangedAbilities.GRAB_ENTITY_ABILITY.get());
      if (ability != null) {
         if (ability.grabbedEntity != null) {
            if (!ability.suited) {
               pose.pushPose();
               this.torso.translateAndRotate(pose);
               pose.translate(-0.0625, 0.0, -0.28125);
               pose.mulPose(Axis.ZP.rotationDegrees(-11.0F));
               if (Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(ability.grabbedEntity) instanceof LivingEntityRendererExtender ext) {
                  ChangedCompatibility.freezeIsFirstPersonRendering(false);
                  ext.directRender(ability.grabbedEntity, 0.0F, partialTicks, pose, bufferSource, packedLight);
                  ChangedCompatibility.thawIsFirstPersonRendering();
                  pose.popPose();
               }
            }
         }
      }
   }
}
