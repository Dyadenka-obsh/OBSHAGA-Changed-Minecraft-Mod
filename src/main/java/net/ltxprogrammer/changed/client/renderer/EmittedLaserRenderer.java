package net.ltxprogrammer.changed.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.math.Axis;
import java.util.List;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.entity.decoration.EmittedLaser;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

public class EmittedLaserRenderer extends EntityRenderer<EmittedLaser> {
   public static final ResourceLocation TEXTURE = Changed.modResource("textures/block/laser_beam.png");
   public static final RenderType BEAM_RENDER_TYPE = RenderType.entityCutout(TEXTURE);
   public static final RenderType BEAM_RENDER_HIGHLIGHT_TYPE = RenderType.eyes(TEXTURE);
   public static final List<RenderType> RENDER_TYPES = List.of(BEAM_RENDER_TYPE, BEAM_RENDER_HIGHLIGHT_TYPE);

   public EmittedLaserRenderer(Context context) {
      super(context);
   }

   public void render(EmittedLaser laser, float yRot, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
      float worldTicks = (float)(laser.tickCount % 10) + partialTicks;
      float rotate = worldTicks / 10.0F * (float) (Math.PI * 2);
      renderBeam(laser.getBeamStart(), laser.getBeamEnd(), laser.getBeamRadius(), rotate, 0.0F, poseStack, bufferSource);
   }

   public static void renderBeam(
      Vec3 laserSource, Vec3 laserTarget, float radius, float rotate, float zOffset, PoseStack poseStack, MultiBufferSource bufferSource
   ) {
      poseStack.pushPose();
      Vec3 laserDirection = laserTarget.subtract(laserSource);
      float laserLength = (float)laserDirection.length();
      laserDirection = laserDirection.normalize();
      float pitch = (float)Math.acos(laserDirection.y);
      float yaw = (float)Math.atan2(laserDirection.z, laserDirection.x);
      poseStack.mulPose(Axis.YP.rotationDegrees(((float) (Math.PI / 2) - yaw) * (180.0F / (float)Math.PI)));
      poseStack.translate(0.0, 0.0, (double)zOffset);
      poseStack.mulPose(Axis.XP.rotationDegrees(pitch * (180.0F / (float)Math.PI)));
      int i = 1;
      int red = 255;
      int green = 255;
      int blue = 255;
      float beamScaleEnd = radius * 4.0F;
      float beamScaleStart = radius * 4.0F;
      float f11 = Mth.cos(rotate + (float) (Math.PI * 3.0 / 4.0)) * beamScaleStart;
      float f12 = Mth.sin(rotate + (float) (Math.PI * 3.0 / 4.0)) * beamScaleStart;
      float f13 = Mth.cos(rotate + (float) (Math.PI / 4)) * beamScaleStart;
      float f14 = Mth.sin(rotate + (float) (Math.PI / 4)) * beamScaleStart;
      float f15 = Mth.cos(rotate + ((float) Math.PI * 5.0F / 4.0F)) * beamScaleStart;
      float f16 = Mth.sin(rotate + ((float) Math.PI * 5.0F / 4.0F)) * beamScaleStart;
      float f17 = Mth.cos(rotate + ((float) Math.PI * 7.0F / 4.0F)) * beamScaleStart;
      float f18 = Mth.sin(rotate + ((float) Math.PI * 7.0F / 4.0F)) * beamScaleStart;
      float f19 = Mth.cos(rotate + (float) Math.PI) * beamScaleEnd;
      float f20 = Mth.sin(rotate + (float) Math.PI) * beamScaleEnd;
      float f21 = Mth.cos(rotate + 0.0F) * beamScaleEnd;
      float f22 = Mth.sin(rotate + 0.0F) * beamScaleEnd;
      float f23 = Mth.cos(rotate + (float) (Math.PI / 2)) * beamScaleEnd;
      float f24 = Mth.sin(rotate + (float) (Math.PI / 2)) * beamScaleEnd;
      float f25 = Mth.cos(rotate + (float) (Math.PI * 3.0 / 2.0)) * beamScaleEnd;
      float f26 = Mth.sin(rotate + (float) (Math.PI * 3.0 / 2.0)) * beamScaleEnd;
      float f27 = 0.0F;
      float f28 = 0.4999F;
      float f29 = 0.0F;
      float f30 = 1.0F;
      Pose posestack$pose = poseStack.last();
      Matrix4f pose = posestack$pose.pose();
      Matrix3f normal = posestack$pose.normal();
      RENDER_TYPES.stream().<VertexConsumer>map(bufferSource::getBuffer).forEach(vertexConsumer -> {
         vertex(vertexConsumer, pose, normal, f19, laserLength, f20, red, green, blue, 1.0F, f30);
         vertex(vertexConsumer, pose, normal, f19, 0.0F, f20, red, green, blue, 1.0F, f29);
         vertex(vertexConsumer, pose, normal, f21, 0.0F, f22, red, green, blue, 0.0F, f29);
         vertex(vertexConsumer, pose, normal, f21, laserLength, f22, red, green, blue, 0.0F, f30);
         vertex(vertexConsumer, pose, normal, f23, laserLength, f24, red, green, blue, 1.0F, f30);
         vertex(vertexConsumer, pose, normal, f23, 0.0F, f24, red, green, blue, 1.0F, f29);
         vertex(vertexConsumer, pose, normal, f25, 0.0F, f26, red, green, blue, 0.0F, f29);
         vertex(vertexConsumer, pose, normal, f25, laserLength, f26, red, green, blue, 0.0F, f30);
         vertex(vertexConsumer, pose, normal, f19, 0.0F, f20, red, green, blue, 1.0F, f29);
         vertex(vertexConsumer, pose, normal, f19, laserLength, f20, red, green, blue, 1.0F, f30);
         vertex(vertexConsumer, pose, normal, f21, laserLength, f22, red, green, blue, 0.0F, f30);
         vertex(vertexConsumer, pose, normal, f21, 0.0F, f22, red, green, blue, 0.0F, f29);
         vertex(vertexConsumer, pose, normal, f23, 0.0F, f24, red, green, blue, 1.0F, f29);
         vertex(vertexConsumer, pose, normal, f23, laserLength, f24, red, green, blue, 1.0F, f30);
         vertex(vertexConsumer, pose, normal, f25, laserLength, f26, red, green, blue, 0.0F, f30);
         vertex(vertexConsumer, pose, normal, f25, 0.0F, f26, red, green, blue, 0.0F, f29);
      });
      poseStack.popPose();
   }

   private static void vertex(VertexConsumer buffer, Matrix4f pose, Matrix3f normal, float x, float y, float z, int red, int green, int blue, float u, float v) {
      buffer.addVertex(pose, x, y, z)
         .setColor(red, green, blue, 255)
         .setUv(u, v)
         .setOverlay(OverlayTexture.NO_OVERLAY)
         .setLight(15728880)
         .setNormal(0.0F, 1.0F, 0.0F);
   }

   public ResourceLocation getTextureLocation(EmittedLaser laser) {
      return TEXTURE;
   }
}
