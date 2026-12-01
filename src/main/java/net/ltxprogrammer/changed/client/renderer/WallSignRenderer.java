package net.ltxprogrammer.changed.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.math.Axis;
import java.util.function.Function;
import net.ltxprogrammer.changed.client.ChangedClient;
import net.ltxprogrammer.changed.client.WallSignTextureManager;
import net.ltxprogrammer.changed.entity.decoration.WallSign;
import net.ltxprogrammer.changed.entity.decoration.WallSignVariant;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

public class WallSignRenderer extends EntityRenderer<WallSign> {
   private int lerpLight(float alpha, int lerp0, int lerp1) {
      int p00 = lerp0 & 65535;
      int p01 = lerp0 >> 16 & 65535;
      int p10 = lerp1 & 65535;
      int p11 = lerp1 >> 16 & 65535;
      return Mth.lerpInt(alpha, p00, p10) | Mth.lerpInt(alpha, p01, p11) << 16;
   }

   public WallSignRenderer(Context context) {
      super(context);
   }

   public void render(WallSign wallSign, float yRot, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
      poseStack.pushPose();
      poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - yRot));
      WallSignVariant variant = wallSign.getVariant();
      poseStack.scale(0.0625F, 0.0625F, 0.0625F);
      VertexConsumer vertexconsumer = bufferSource.getBuffer(RenderType.entitySolid(this.getTextureLocation(wallSign)));
      WallSignTextureManager textureManager = ChangedClient.wallSigns.get();
      this.renderSign(
         poseStack, vertexconsumer, wallSign, variant.getWidth(), variant.getHeight(), textureManager.get(variant), textureManager.getBackSprite(), packedLight
      );
      poseStack.popPose();
      super.render(wallSign, yRot, partialTicks, poseStack, bufferSource, packedLight);
   }

   public ResourceLocation getTextureLocation(WallSign wallSign) {
      return ChangedClient.wallSigns.get().getBackSprite().atlasLocation();
   }

   private void renderSign(
      PoseStack p_115559_, VertexConsumer buffer, WallSign wallSign, int width, int height, TextureAtlasSprite front, TextureAtlasSprite back, int packedLight
   ) {
      Pose posestack$pose = p_115559_.last();
      Matrix4f pose = posestack$pose.pose();
      Matrix3f normal = posestack$pose.normal();
      float leftMost = (float)(-width) / 2.0F;
      float bottomMost = (float)(-height) / 2.0F;
      float edgeV0 = back.getV0();
      float edgeVSliver = back.getV(1.0F / 16.0F);
      float edgeU0 = back.getU0();
      float edgeUSliver = back.getU(1.0F / 16.0F);
      int blockWidth = width <= 16 ? 1 : 1 + Mth.ceil((float)(width - 16) / 32.0F) * 2;
      int blockHeight = height <= 16 ? 1 : 1 + Mth.ceil((float)(height - 16) / 32.0F) * 2;
      MutableBlockPos globalBlockPos = new MutableBlockPos();
      WallSignRenderer.LightFetcher lightFetcher;
      if (wallSign.isItemRep()) {
         lightFetcher = (x, y, z) -> packedLight;
      } else {
         Direction direction = wallSign.getDirection();
         Function<BlockPos, Integer> sampler = blockPos -> LevelRenderer.getLightColor(wallSign.level(), blockPos);
         if (Minecraft.useAmbientOcclusion()) {
            lightFetcher = (x, y, z) -> {
               int y0 = Mth.floor(wallSign.getY() + (double)((y - 8.0F) / 16.0F));
               int y1 = Mth.floor(wallSign.getY() + (double)((y + 8.0F) / 16.0F));
               float yAlpha = (float)Mth.inverseLerp(wallSign.getY() + (double)(y / 16.0F), (double)y0 + 0.5, (double)y1 + 0.5);
               int x0;
               int x1;
               float xAlpha;
               if (direction == Direction.NORTH) {
                  x0 = Mth.floor(wallSign.getX() + (double)((x - 8.0F) / 16.0F));
                  x1 = Mth.floor(wallSign.getX() + (double)((x + 8.0F) / 16.0F));
                  xAlpha = (float)Mth.inverseLerp(wallSign.getX() + (double)(x / 16.0F), (double)x0 + 0.5, (double)x1 + 0.5);
               } else if (direction == Direction.WEST) {
                  x0 = Mth.floor(wallSign.getZ() - (double)((x - 8.0F) / 16.0F));
                  x1 = Mth.floor(wallSign.getZ() - (double)((x + 8.0F) / 16.0F));
                  xAlpha = (float)Mth.inverseLerp(wallSign.getZ() - (double)(x / 16.0F), (double)x0 + 0.5, (double)x1 + 0.5);
               } else if (direction == Direction.SOUTH) {
                  x0 = Mth.floor(wallSign.getX() - (double)((x - 8.0F) / 16.0F));
                  x1 = Mth.floor(wallSign.getX() - (double)((x + 8.0F) / 16.0F));
                  xAlpha = (float)Mth.inverseLerp(wallSign.getX() - (double)(x / 16.0F), (double)x0 + 0.5, (double)x1 + 0.5);
               } else if (direction == Direction.EAST) {
                  x0 = Mth.floor(wallSign.getZ() + (double)((x - 8.0F) / 16.0F));
                  x1 = Mth.floor(wallSign.getZ() + (double)((x + 8.0F) / 16.0F));
                  xAlpha = (float)Mth.inverseLerp(wallSign.getZ() + (double)(x / 16.0F), (double)x0 + 0.5, (double)x1 + 0.5);
               } else {
                  x0 = globalBlockPos.getZ();
                  x1 = globalBlockPos.getZ();
                  xAlpha = 0.5F;
               }

               MutableBlockPos sampleBlockPos = new MutableBlockPos();
               int l00;
               int l01;
               int l10;
               int l11;
               if (direction.getAxis() == net.minecraft.core.Direction.Axis.Z) {
                  l00 = sampler.apply(sampleBlockPos.set(x0, y0, globalBlockPos.getZ()));
                  l01 = sampler.apply(sampleBlockPos.set(x0, y1, globalBlockPos.getZ()));
                  l10 = sampler.apply(sampleBlockPos.set(x1, y0, globalBlockPos.getZ()));
                  l11 = sampler.apply(sampleBlockPos.set(x1, y1, globalBlockPos.getZ()));
               } else {
                  l00 = sampler.apply(sampleBlockPos.set(globalBlockPos.getX(), y0, x0));
                  l01 = sampler.apply(sampleBlockPos.set(globalBlockPos.getX(), y1, x0));
                  l10 = sampler.apply(sampleBlockPos.set(globalBlockPos.getX(), y0, x1));
                  l11 = sampler.apply(sampleBlockPos.set(globalBlockPos.getX(), y1, x1));
               }

               return this.lerpLight(xAlpha, this.lerpLight(yAlpha, l00, l01), this.lerpLight(yAlpha, l10, l11));
            };
         } else {
            lightFetcher = (x, y, z) -> sampler.apply(globalBlockPos);
         }
      }

      for (int blockX = 0; blockX < blockWidth; blockX++) {
         float backU0;
         float backU1;
         float leftX;
         float rightX;
         if (blockX > 0 && blockX < blockWidth - 1) {
            float partial = (float)((width - 16) % 32) * 0.5F;
            leftX = leftMost + (float)(blockX * 16) - (16.0F - partial);
            rightX = leftMost + (float)((blockX + 1) * 16) - (16.0F - partial);
            backU0 = back.getU0();
            backU1 = back.getU1();
         } else if (blockWidth == 1) {
            backU0 = back.getU((8.0F - (float)width * 0.5F) / 16.0F);
            backU1 = back.getU((8.0F + (float)width * 0.5F) / 16.0F);
            leftX = (float)(-width) * 0.5F;
            rightX = (float)width * 0.5F;
         } else {
            float sizeX = (float)((width - 16) % 32) * 0.5F;
            if (blockX == 0) {
               backU0 = back.getU((16.0F - sizeX) / 16.0F);
               backU1 = back.getU1();
               leftX = leftMost;
            } else {
               backU0 = back.getU0();
               backU1 = back.getU(sizeX / 16.0F);
               leftX = leftMost + (float)(blockX * 16) - (16.0F - sizeX);
            }

            rightX = leftX + sizeX;
         }

         float frontU0 = front.getU((16.0F - (leftX - leftMost) / (float)width * 16.0F) / 16.0F);
         float frontU1 = front.getU((16.0F - (rightX - leftMost) / (float)width * 16.0F) / 16.0F);

         for (int blockY = 0; blockY < blockHeight; blockY++) {
            float backV0;
            float backV1;
            float bottomY;
            float topY;
            if (blockY > 0 && blockY < blockHeight - 1) {
               float partial = (float)((height - 16) % 32) * 0.5F;
               backV0 = back.getV0();
               backV1 = back.getV1();
               bottomY = bottomMost + (float)(blockY * 16) - (16.0F - partial);
               topY = bottomMost + (float)((blockY + 1) * 16) - (16.0F - partial);
            } else if (blockHeight == 1) {
               backV0 = back.getV((8.0F - (float)height * 0.5F) / 16.0F);
               backV1 = back.getV((8.0F + (float)height * 0.5F) / 16.0F);
               bottomY = (float)(-height) * 0.5F;
               topY = (float)height * 0.5F;
            } else {
               float sizeY = (float)((height - 16) % 32) * 0.5F;
               if (blockY == 0) {
                  backV0 = back.getV0();
                  backV1 = back.getV(sizeY / 16.0F);
                  bottomY = bottomMost;
               } else {
                  backV0 = back.getV((16.0F - sizeY) / 16.0F);
                  backV1 = back.getV1();
                  bottomY = bottomMost + (float)(blockY * 16) - (16.0F - sizeY);
               }

               topY = bottomY + sizeY;
            }

            float frontV0 = front.getV((16.0F - (bottomY - bottomMost) / (float)height * 16.0F) / 16.0F);
            float frontV1 = front.getV((16.0F - (topY - bottomMost) / (float)height * 16.0F) / 16.0F);
            int globalBlockX = wallSign.getBlockX();
            int globalBlockY = Mth.floor(wallSign.getY() + (double)((topY + bottomY) / 2.0F / 16.0F));
            int globalBlockZ = wallSign.getBlockZ();
            Direction directionx = wallSign.getDirection();
            if (directionx == Direction.NORTH) {
               globalBlockX = Mth.floor(wallSign.getX() + (double)((rightX + leftX) / 2.0F / 16.0F));
            }

            if (directionx == Direction.WEST) {
               globalBlockZ = Mth.floor(wallSign.getZ() - (double)((rightX + leftX) / 2.0F / 16.0F));
            }

            if (directionx == Direction.SOUTH) {
               globalBlockX = Mth.floor(wallSign.getX() - (double)((rightX + leftX) / 2.0F / 16.0F));
            }

            if (directionx == Direction.EAST) {
               globalBlockZ = Mth.floor(wallSign.getZ() + (double)((rightX + leftX) / 2.0F / 16.0F));
            }

            globalBlockPos.set(globalBlockX, globalBlockY, globalBlockZ);
            this.vertex(pose, normal, buffer, rightX, bottomY, frontU1, frontV0, -0.5F, 0, 0, -1, lightFetcher);
            this.vertex(pose, normal, buffer, leftX, bottomY, frontU0, frontV0, -0.5F, 0, 0, -1, lightFetcher);
            this.vertex(pose, normal, buffer, leftX, topY, frontU0, frontV1, -0.5F, 0, 0, -1, lightFetcher);
            this.vertex(pose, normal, buffer, rightX, topY, frontU1, frontV1, -0.5F, 0, 0, -1, lightFetcher);
            this.vertex(pose, normal, buffer, rightX, topY, backU1, backV0, 0.5F, 0, 0, 1, lightFetcher);
            this.vertex(pose, normal, buffer, leftX, topY, backU0, backV0, 0.5F, 0, 0, 1, lightFetcher);
            this.vertex(pose, normal, buffer, leftX, bottomY, backU0, backV1, 0.5F, 0, 0, 1, lightFetcher);
            this.vertex(pose, normal, buffer, rightX, bottomY, backU1, backV1, 0.5F, 0, 0, 1, lightFetcher);
            this.vertex(pose, normal, buffer, rightX, topY, backU0, edgeV0, -0.5F, 0, 1, 0, lightFetcher);
            this.vertex(pose, normal, buffer, leftX, topY, backU1, edgeV0, -0.5F, 0, 1, 0, lightFetcher);
            this.vertex(pose, normal, buffer, leftX, topY, backU1, edgeVSliver, 0.5F, 0, 1, 0, lightFetcher);
            this.vertex(pose, normal, buffer, rightX, topY, backU0, edgeVSliver, 0.5F, 0, 1, 0, lightFetcher);
            this.vertex(pose, normal, buffer, rightX, bottomY, backU0, edgeV0, 0.5F, 0, -1, 0, lightFetcher);
            this.vertex(pose, normal, buffer, leftX, bottomY, backU1, edgeV0, 0.5F, 0, -1, 0, lightFetcher);
            this.vertex(pose, normal, buffer, leftX, bottomY, backU1, edgeVSliver, -0.5F, 0, -1, 0, lightFetcher);
            this.vertex(pose, normal, buffer, rightX, bottomY, backU0, edgeVSliver, -0.5F, 0, -1, 0, lightFetcher);
            this.vertex(pose, normal, buffer, rightX, topY, edgeUSliver, backV0, 0.5F, -1, 0, 0, lightFetcher);
            this.vertex(pose, normal, buffer, rightX, bottomY, edgeUSliver, backV1, 0.5F, -1, 0, 0, lightFetcher);
            this.vertex(pose, normal, buffer, rightX, bottomY, edgeU0, backV1, -0.5F, -1, 0, 0, lightFetcher);
            this.vertex(pose, normal, buffer, rightX, topY, edgeU0, backV0, -0.5F, -1, 0, 0, lightFetcher);
            this.vertex(pose, normal, buffer, leftX, topY, edgeUSliver, backV0, -0.5F, 1, 0, 0, lightFetcher);
            this.vertex(pose, normal, buffer, leftX, bottomY, edgeUSliver, backV1, -0.5F, 1, 0, 0, lightFetcher);
            this.vertex(pose, normal, buffer, leftX, bottomY, edgeU0, backV1, 0.5F, 1, 0, 0, lightFetcher);
            this.vertex(pose, normal, buffer, leftX, topY, edgeU0, backV0, 0.5F, 1, 0, 0, lightFetcher);
         }
      }
   }

   private void vertex(
      Matrix4f pose,
      Matrix3f normal,
      VertexConsumer buffer,
      float x,
      float y,
      float u,
      float v,
      float z,
      int normalX,
      int normalY,
      int normalZ,
      WallSignRenderer.LightFetcher lightFetcher
   ) {
      buffer.addVertex(pose, x, y, z)
         .setColor(255, 255, 255, 255)
         .setUv(u, v)
         .setOverlay(OverlayTexture.NO_OVERLAY)
         .setLight(lightFetcher.applyAsInt(x, y, z))
         .setNormal((float)normalX, (float)normalY, (float)normalZ);
   }

   private interface LightFetcher {
      int applyAsInt(float var1, float var2, float var3);
   }
}
