package net.ltxprogrammer.changed.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.math.Axis;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.ltxprogrammer.changed.block.entity.StasisChamberBlockEntity;
import net.ltxprogrammer.changed.client.ChangedClient;
import net.ltxprogrammer.changed.util.Color3;
import net.minecraft.Util;
import net.minecraft.client.model.geom.ModelPart.Vertex;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.client.ClientHooks;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector4f;

public class StasisChamberRenderer<T extends StasisChamberBlockEntity> implements BlockEntityRenderer<T> {
   private static final List<Vertex> TOP_SURFACE_VERTICES = (List<Vertex>)Util.make(new ArrayList(), list -> {
      float v0 = 0.0F;
      float v1 = 16.0F;
      float o0 = -8.975F;
      float o1 = 24.975F;
      makeQuad(list::add, v0, v1, v0, v1, v0, v1, v0, v1);
      makeQuad(list::add, o0, v0, v0, v1, 7.0F, v1, v0, v1);
      makeQuad(list::add, v1, o1, v0, v1, v0, 9.0F, v0, v1);
      makeQuad(list::add, v0, v1, o0, v0, v0, v1, 7.0F, v1);
      makeQuad(list::add, v0, v1, v1, o1, v0, v1, v0, 9.0F);
      makeQuad(list::add, o0, v0, o0, v0, 7.0F, v1, 7.0F, v1);
      makeQuad(list::add, o0, v0, v1, o1, 7.0F, v1, v0, 9.0F);
      makeQuad(list::add, v1, o1, o0, v0, v0, 9.0F, 7.0F, v1);
      makeQuad(list::add, v1, o1, v1, o1, v0, 9.0F, v0, 9.0F);
   });
   private static final float FLOWING_FLUID_TEX_SCALE = 0.5F;

   public StasisChamberRenderer(Context context) {
   }

   private static void makeQuad(Consumer<Vertex> out, float x0, float x1, float y0, float y1, float u0, float u1, float v0, float v1) {
      out.accept(new Vertex(x0, 0.0F, y0, u0, v0));
      out.accept(new Vertex(x1, 0.0F, y0, u1, v0));
      out.accept(new Vertex(x1, 0.0F, y1, u1, v1));
      out.accept(new Vertex(x0, 0.0F, y1, u0, v1));
      out.accept(new Vertex(x0, 0.0F, y0, u0, v0));
      out.accept(new Vertex(x0, 0.0F, y1, u0, v1));
      out.accept(new Vertex(x1, 0.0F, y1, u1, v1));
      out.accept(new Vertex(x1, 0.0F, y0, u1, v0));
   }

   private static void makeQuad(Consumer<Vertex> out, float x0, float x1, float y0, float y1, float z0, float z1, float u0, float u1, float v0, float v1) {
      out.accept(new Vertex(x0, y0, z0, u0, v0));
      out.accept(new Vertex(x1, y0, z1, u1, v0));
      out.accept(new Vertex(x1, y1, z1, u1, v1));
      out.accept(new Vertex(x0, y1, z0, u0, v1));
      out.accept(new Vertex(x0, y0, z0, u0, v0));
      out.accept(new Vertex(x0, y1, z0, u0, v1));
      out.accept(new Vertex(x1, y1, z1, u1, v1));
      out.accept(new Vertex(x1, y0, z1, u1, v0));
   }

   private void renderTopSurface(
      Pose pose, VertexConsumer buffer, int packedLight, int packedOverlay, float r, float g, float b, float a, TextureAtlasSprite sprite
   ) {
      Matrix4f matrix4f = pose.pose();
      Matrix3f matrix3f = pose.normal();
      Vector3f up = new Vector3f(0.0F, 1.0F, 0.0F);
      up.mul(matrix3f);

      for (Vertex vertex : TOP_SURFACE_VERTICES) {
         float x = vertex.pos.x() / 16.0F;
         float y = vertex.pos.y() / 16.0F;
         float z = vertex.pos.z() / 16.0F;
         Vector4f vector4f = new Vector4f(x, y, z, 1.0F);
         vector4f.mul(matrix4f);
         buffer.addVertex(vector4f.x(), vector4f.y(), vector4f.z())
            .setColor(r, g, b, a)
            .setUv(sprite.getU((float)(vertex.u / 16.0)), sprite.getV((float)(vertex.v / 16.0)))
            .setOverlay(packedOverlay)
            .setLight(packedLight)
            .setNormal(up.x(), up.y(), up.z());
      }
   }

   private void renderFrontSurface(
      Pose pose, VertexConsumer buffer, int packedLight, int packedOverlay, float r, float g, float b, float a, TextureAtlasSprite sprite, float blockSize
   ) {
      float v0 = 0.0F;
      float v1 = 16.0F;
      float o0 = -8.975F;
      float o1 = 24.975F;
      Matrix4f matrix4f = pose.pose();
      Matrix3f matrix3f = pose.normal();
      Vector3f front = new Vector3f(0.0F, 0.0F, 1.0F);
      front.mul(matrix3f);
      Vector3f left = new Vector3f(1.0F, 0.0F, 0.0F);
      left.mul(matrix3f);
      Vector3f right = new Vector3f(-1.0F, 0.0F, 0.0F);
      right.mul(matrix3f);
      BiConsumer<Vertex, Vector3f> intermediate = (vertex, normal) -> {
         float x = vertex.pos.x() / 16.0F;
         float y = vertex.pos.y() / 16.0F;
         float z = vertex.pos.z() / 16.0F;
         Vector4f vector4f = new Vector4f(x, y, z, 1.0F);
         vector4f.mul(matrix4f);
         buffer.addVertex(vector4f.x(), vector4f.y(), vector4f.z())
            .setColor(r, g, b, a)
            .setUv(sprite.getU((float)(vertex.u / 16.0)), sprite.getV((float)(vertex.v / 16.0)))
            .setOverlay(packedOverlay)
            .setLight(packedLight)
            .setNormal(normal.x(), normal.y(), normal.z());
      };
      float thisPos = 0.0F;

      while (blockSize > 0.0F) {
         float thisSize = Math.min(blockSize, 1.0F) * 16.0F;
         makeQuad(vertex -> intermediate.accept(vertex, front), o0, v0, thisPos, thisPos - thisSize, o0, o0, 3.5F, v1 * 0.5F, 0.0F, thisSize * 0.5F);
         makeQuad(vertex -> intermediate.accept(vertex, front), v0, v1, thisPos, thisPos - thisSize, o0, o0, v0 * 0.5F, v1 * 0.5F, 0.0F, thisSize * 0.5F);
         makeQuad(vertex -> intermediate.accept(vertex, front), v1, o1, thisPos, thisPos - thisSize, o0, o0, v0 * 0.5F, 4.5F, 0.0F, thisSize * 0.5F);
         makeQuad(vertex -> intermediate.accept(vertex, left), o1, o1, thisPos, thisPos - thisSize, v0, o0, v0 * 0.5F, 4.5F, 0.0F, thisSize * 0.5F);
         makeQuad(vertex -> intermediate.accept(vertex, right), o0, o0, thisPos, thisPos - thisSize, o0, v0, 3.5F, v1 * 0.5F, 0.0F, thisSize * 0.5F);
         blockSize--;
         thisPos -= thisSize;
      }
   }

   public void render(T blockEntity, float partialTicks, PoseStack pose, MultiBufferSource buffers, int packedLight, int packedOverlay) {
      blockEntity.getFluidType().ifPresent(fluid -> {
         float fillPercent = blockEntity.getFluidLevel(partialTicks);
         if (!(fillPercent <= 0.0F)) {
            pose.pushPose();
            pose.translate(0.0F, -1.0F, 0.0F);
            pose.translate(0.5F, 0.0F, 0.5F);

            pose.mulPose(switch ((Direction)blockEntity.getBlockState().getValue(HorizontalDirectionalBlock.FACING)) {
               case EAST -> Axis.YP.rotationDegrees(-90.0F);
               case WEST -> Axis.YP.rotationDegrees(90.0F);
               case SOUTH -> Axis.YP.rotationDegrees(180.0F);
               default -> new Quaternionf();
            });
            pose.translate(-0.5F, 0.0F, -0.5F);
            FluidState fluidState = fluid.defaultFluidState();
            TextureAtlasSprite[] sprites = net.neoforged.neoforge.client.textures.FluidSpriteCache.getFluidSprites(blockEntity.getLevel(), blockEntity.getBlockPos(), fluidState);
            int color = IClientFluidTypeExtensions.of(fluid).getTintColor(fluidState, blockEntity.getLevel(), blockEntity.getBlockPos());
            Color3 rgb = Color3.fromInt(color);
            float alpha = (float)(color >> 24 & 0xFF) / 255.0F;
            if (fluid.isSame(Fluids.WATER)) {
               alpha *= 0.5F;
            }

            float fillYLevel = fillPercent * 2.75F;
            pose.translate(0.0F, fillYLevel + 0.125F, 0.0F);
            if (fillYLevel + 0.125F >= 1.0F) {
               fluid.defaultFluidState().animateTick(blockEntity.getLevel(), blockEntity.getBlockPos().below(), blockEntity.getLevel().getRandom());
            }

            if (fillYLevel + 0.125F >= 2.0F) {
               fluid.defaultFluidState().animateTick(blockEntity.getLevel(), blockEntity.getBlockPos(), blockEntity.getLevel().getRandom());
            }

            if (fillYLevel + 0.25F >= 3.0F) {
               fluid.defaultFluidState().animateTick(blockEntity.getLevel(), blockEntity.getBlockPos().above(), blockEntity.getLevel().getRandom());
            }

            float renderAlpha = alpha;
            RenderType rendertype = ItemBlockRenderTypes.getRenderLayer(fluidState);
            Pose renderPose = pose.last();
            ChangedClient.recordTranslucentRender(buffers, rendertype, buffer -> {
               if (fillPercent < 1.0F) {
                  this.renderTopSurface(renderPose, buffer, packedLight, packedOverlay, rgb.red(), rgb.green(), rgb.blue(), renderAlpha, sprites[0]);
               }

               this.renderFrontSurface(renderPose, buffer, packedLight, packedOverlay, rgb.red(), rgb.green(), rgb.blue(), renderAlpha, sprites[1], fillYLevel);
            });
            pose.popPose();
         }
      });
   }
}
