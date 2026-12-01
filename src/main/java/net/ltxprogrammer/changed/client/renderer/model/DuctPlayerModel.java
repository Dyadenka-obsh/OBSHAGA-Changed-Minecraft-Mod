package net.ltxprogrammer.changed.client.renderer.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.ltxprogrammer.changed.Changed;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;

public class DuctPlayerModel extends Model {
   public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Changed.modResource("duct_player"), "main");
   private final ModelPart bb_main;

   public DuctPlayerModel(ModelPart root) {
      super(RenderType::entityCutoutNoCull);
      this.bb_main = root.getChild("bb_main");
   }

   public static LayerDefinition createRoot() {
      MeshDefinition meshdefinition = new MeshDefinition();
      PartDefinition partdefinition = meshdefinition.getRoot();
      PartDefinition bb_main = partdefinition.addOrReplaceChild(
         "bb_main",
         CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -14.0F, -6.0F, 12.0F, 12.0F, 12.0F, new CubeDeformation(-0.25F)),
         PartPose.offsetAndRotation(0.0F, 8.0F, 0.0F, 0.0F, 0.0F, (float) Math.PI)
      );
      return LayerDefinition.create(meshdefinition, 64, 64);
   }

   public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, int color) {
      this.bb_main.render(poseStack, vertexConsumer, packedLight, packedOverlay, color);
   }
}
