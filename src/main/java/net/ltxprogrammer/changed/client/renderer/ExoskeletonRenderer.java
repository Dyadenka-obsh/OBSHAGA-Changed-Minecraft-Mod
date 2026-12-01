package net.ltxprogrammer.changed.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.ltxprogrammer.changed.client.renderer.model.ExoskeletonModel;
import net.ltxprogrammer.changed.entity.robot.Exoskeleton;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public class ExoskeletonRenderer extends MobRenderer<Exoskeleton, ExoskeletonModel> {
   public ExoskeletonRenderer(Context context) {
      super(context, new ExoskeletonModel(context.bakeLayer(ExoskeletonModel.LAYER_LOCATION_SUIT)), 0.4F);
      this.addLayer(new ExoskeletonRenderer.VisorLayer(this, context.getModelSet()));
   }

   @NotNull
   public ResourceLocation getTextureLocation(@NotNull Exoskeleton entity) {
      return ((ExoskeletonModel)this.model).getTexture(entity);
   }

   @Override
   protected void setupRotations(Exoskeleton exoskeleton, PoseStack poseStack, float bob, float bodyYRot, float partialTicks, float scale) {
      super.setupRotations(exoskeleton, poseStack, bob, bodyYRot, partialTicks, scale);
      if (exoskeleton.isCharging() && exoskeleton.getSleepingPos().isPresent()) {
         poseStack.translate(0.0, 0.0625, 0.0);
      }
   }

   protected float getFlipDegrees(Exoskeleton exoskeleton) {
      return exoskeleton.isCharging() ? 0.0F : super.getFlipDegrees(exoskeleton);
   }

   private Vec3 getPosition(LivingEntity entity, double eyeHeight, float partialTicks) {
      double d0 = Mth.lerp((double)partialTicks, entity.xOld, entity.getX());
      double d1 = Mth.lerp((double)partialTicks, entity.yOld, entity.getY()) + eyeHeight;
      double d2 = Mth.lerp((double)partialTicks, entity.zOld, entity.getZ());
      return new Vec3(d0, d1, d2);
   }

   public void render(Exoskeleton exoskeleton, float yRot, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
      poseStack.pushPose();
      float hurtTime = (float)exoskeleton.getHurtTime() - partialTicks;
      float damageTime = exoskeleton.getDamage() - partialTicks;
      if (damageTime < 0.0F) {
         damageTime = 0.0F;
      }

      if (hurtTime > 0.0F) {
         poseStack.mulPose(Axis.YP.rotationDegrees(Mth.sin(hurtTime) * hurtTime * damageTime / 10.0F * exoskeleton.getHurtDir()));
      }

      super.render(exoskeleton, yRot, partialTicks, poseStack, bufferSource, packedLight);
      poseStack.popPose();
      LivingEntity target = exoskeleton.getActiveAttackTarget();
      if (target != null) {
         float attackScale = exoskeleton.getAttackAnimationScale(partialTicks);
         float worldTicks = (float)(exoskeleton.tickCount % 10) + partialTicks;
         float f2 = worldTicks * 0.5F % 1.0F;
         float eyeHeight = exoskeleton.getBbHeight();
         poseStack.pushPose();
         poseStack.translate(0.0, (double)eyeHeight, 0.0);
         Vec3 laserTarget = this.getPosition(target, (double)target.getBbHeight() * 0.5, partialTicks);
         Vec3 laserSource = this.getPosition(exoskeleton, (double)eyeHeight, partialTicks);
         float rotate = worldTicks / 10.0F * (float) (Math.PI * 2);
         EmittedLaserRenderer.renderBeam(laserSource, laserTarget, 0.125F, rotate, 0.25F, poseStack, bufferSource);
         poseStack.popPose();
      }
   }

   public static class VisorLayer extends RenderLayer<Exoskeleton, ExoskeletonModel> {
      private final ExoskeletonModel.VisorModel model;

      public VisorLayer(RenderLayerParent<Exoskeleton, ExoskeletonModel> parent, EntityModelSet modelSet) {
         super(parent);
         this.model = new ExoskeletonModel.VisorModel(modelSet.bakeLayer(ExoskeletonModel.LAYER_LOCATION_VISOR));
      }

      public void render(
         PoseStack pose,
         MultiBufferSource bufferSource,
         int packedLight,
         Exoskeleton entity,
         float limbSwing,
         float limbSwingAmount,
         float partialTicks,
         float ageInTicks,
         float netHeadYaw,
         float headPitch
      ) {
         this.model.matchParentAnim((ExoskeletonModel)this.getParentModel());
         this.model
            .renderToBuffer(
               pose,
               bufferSource.getBuffer(this.model.renderType(this.model.getTexture(entity))),
               packedLight,
               LivingEntityRenderer.getOverlayCoords(entity, 0.0F),
               -1
            );
      }
   }
}
