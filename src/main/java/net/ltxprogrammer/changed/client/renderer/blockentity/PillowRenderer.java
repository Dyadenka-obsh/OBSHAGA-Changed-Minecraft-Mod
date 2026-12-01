package net.ltxprogrammer.changed.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.Arrays;
import java.util.Comparator;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.block.Pillow;
import net.ltxprogrammer.changed.block.entity.PillowBlockEntity;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.world.item.DyeColor;

public class PillowRenderer implements BlockEntityRenderer<PillowBlockEntity> {
   public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Changed.modResource("pillow"), "main");
   public static final RenderType[] RENDER_TYPES = Arrays.stream(DyeColor.values())
      .sorted(Comparator.comparingInt(DyeColor::getId))
      .map(color -> RenderType.entitySolid(Changed.modResource("textures/block/pillow/" + color.getName() + ".png")))
      .toArray(RenderType[]::new);
   private final ModelPart pillow;

   public PillowRenderer(Context context) {
      this.pillow = context.bakeLayer(LAYER_LOCATION);
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition meshdefinition = new MeshDefinition();
      PartDefinition partdefinition = meshdefinition.getRoot();
      PartDefinition root = partdefinition.addOrReplaceChild(
         "root", CubeListBuilder.create().texOffs(0, 0).addBox(0.0F, 0.0F, 0.0F, 13.0F, 5.0F, 13.0F, CubeDeformation.NONE), PartPose.ZERO
      );
      return LayerDefinition.create(meshdefinition, 64, 32);
   }

   public void render(PillowBlockEntity entity, float partialTicks, PoseStack stack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
      stack.pushPose();
      stack.translate(0.5, 0.0, 0.5);
      stack.mulPose(Axis.YP.rotationDegrees(180.0F - (float)Pillow.getRot16ForState(entity.getBlockState()) * 22.5F));
      stack.translate(-0.40625, 0.0, -0.40625);
      VertexConsumer vertexconsumer = bufferSource.getBuffer(RENDER_TYPES[entity.getColor().getId()]);
      this.pillow.render(stack, vertexconsumer, packedLight, packedOverlay);
      stack.popPose();
   }
}
