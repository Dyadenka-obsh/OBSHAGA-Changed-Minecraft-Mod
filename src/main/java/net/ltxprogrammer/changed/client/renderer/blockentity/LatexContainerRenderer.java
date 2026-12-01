package net.ltxprogrammer.changed.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.block.entity.LatexContainerBlockEntity;
import net.ltxprogrammer.changed.entity.latex.IClientLatexTypeExtensions;
import net.ltxprogrammer.changed.util.Color3;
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
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;

public class LatexContainerRenderer<T extends LatexContainerBlockEntity> implements BlockEntityRenderer<T> {
   public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Changed.modResource("latex_fill"), "main");
   public static final ResourceLocation TEXTURE = Changed.modResource("textures/block/latex_fill.png");
   private static final RenderType renderType = RenderType.entityCutout(TEXTURE);
   private final ModelPart goo;

   public LatexContainerRenderer(Context context) {
      this.goo = context.bakeLayer(LAYER_LOCATION);
   }

   public static LayerDefinition createLatexFill() {
      MeshDefinition meshdefinition = new MeshDefinition();
      PartDefinition partdefinition = meshdefinition.getRoot();
      partdefinition.addOrReplaceChild(
         "LatexLiquidFill",
         CubeListBuilder.create().texOffs(0, 0).addBox(-2.0F, -12.0F, -2.0F, 4.0F, 16.0F, 4.0F, CubeDeformation.NONE),
         PartPose.offset(-8.0F, 16.0F, 8.0F)
      );
      return LayerDefinition.create(meshdefinition, 32, 32);
   }

   public void render(T blockEntity, float partialTicks, PoseStack pose, MultiBufferSource buffers, int packedLight, int packedOverlay) {
      if (blockEntity.getFillLevel() != 0 && !blockEntity.getFillType().isAir()) {
         Color3 color = IClientLatexTypeExtensions.of(blockEntity.getFillType()).getColor();
         pose.pushPose();
         float fillPercent = (float)blockEntity.getFillLevel() / 16.0F;
         pose.translate(1.0F, 1.0F - fillPercent / 4.0F - 0.75F, 0.0F);
         pose.scale(1.0F, fillPercent, 1.0F);
         this.goo.render(pose, buffers.getBuffer(renderType), packedLight, packedOverlay, FastColor.ARGB32.colorFromFloat(1.0F, color.red(), color.green(), color.blue()));
         pose.popPose();
      }
   }
}
