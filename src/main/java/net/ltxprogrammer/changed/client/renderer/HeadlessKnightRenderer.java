package net.ltxprogrammer.changed.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.client.renderer.layers.LatexParticlesLayer;
import net.ltxprogrammer.changed.client.renderer.layers.TaurChestPackLayer;
import net.ltxprogrammer.changed.client.renderer.layers.TransfurCapeLayer;
import net.ltxprogrammer.changed.client.renderer.model.HeadlessKnightModel;
import net.ltxprogrammer.changed.client.renderer.model.armor.ArmorLatexCentaurLowerModel;
import net.ltxprogrammer.changed.entity.beast.HeadlessKnight;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.layers.SaddleLayer;
import net.minecraft.resources.ResourceLocation;

public class HeadlessKnightRenderer extends AdvancedHumanoidRenderer<HeadlessKnight, HeadlessKnightModel> {
   public static final ResourceLocation DEFAULT_SKIN_LOCATION = Changed.modResource("textures/headless_knight.png");

   public HeadlessKnightRenderer(Context context) {
      super(context, new HeadlessKnightModel(context.bakeLayer(HeadlessKnightModel.LAYER_LOCATION)), ArmorLatexCentaurLowerModel.MODEL_SET_NO_TORSO, 0.7F);
      this.addLayer(new LatexParticlesLayer<>(this, (HeadlessKnightModel)this.getModel()));
      this.addLayer(TransfurCapeLayer.normalCape(this, context.getModelSet()));
      this.addLayer(new SaddleLayer(this, (HeadlessKnightModel)this.getModel(), Changed.modResource("textures/white_latex_centaur_saddle.png")));
      this.addLayer(new TaurChestPackLayer(this, context.getModelSet()));
   }

   public ResourceLocation getTextureLocation(HeadlessKnight entity) {
      return DEFAULT_SKIN_LOCATION;
   }

   protected void scale(HeadlessKnight entity, PoseStack pose, float partialTick) {
      super.scale(entity, pose, partialTick);
      pose.scale(1.05F, 1.05F, 1.05F);
   }
}
