package net.ltxprogrammer.changed.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.client.renderer.layers.CustomEyesLayer;
import net.ltxprogrammer.changed.client.renderer.layers.DoubleItemInHandLayer;
import net.ltxprogrammer.changed.client.renderer.layers.GasMaskLayer;
import net.ltxprogrammer.changed.client.renderer.layers.LatexParticlesLayer;
import net.ltxprogrammer.changed.client.renderer.layers.TransfurCapeLayer;
import net.ltxprogrammer.changed.client.renderer.model.LatexSquidDogMaleModel;
import net.ltxprogrammer.changed.client.renderer.model.armor.ArmorLatexMaleSquidDogModel;
import net.ltxprogrammer.changed.entity.beast.LatexSquidDogMale;
import net.ltxprogrammer.changed.util.Color3;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class LatexSquidDogMaleRenderer extends AdvancedHumanoidRenderer<LatexSquidDogMale, LatexSquidDogMaleModel> {
   public static final ResourceLocation DEFAULT_SKIN_LOCATION = Changed.modResource("textures/latex_squid_dog_male.png");

   public LatexSquidDogMaleRenderer(Context context) {
      super(context, new LatexSquidDogMaleModel(context.bakeLayer(LatexSquidDogMaleModel.LAYER_LOCATION)), ArmorLatexMaleSquidDogModel.MODEL_SET, 0.65F);
      this.addLayer(new DoubleItemInHandLayer(this, context.getItemInHandRenderer()));
      this.addLayer(new LatexParticlesLayer<>(this, (LatexSquidDogMaleModel)this.getModel()));
      this.addLayer(TransfurCapeLayer.normalCape(this, context.getModelSet()));
      this.addLayer(CustomEyesLayer.builder(this, context.getModelSet()).withSclera(Color3.fromInt(1776411)).withIris(Color3.fromInt(14671839)).build());
      this.addLayer(GasMaskLayer.forSnouted(this, context.getModelSet()));
   }

   public ResourceLocation getTextureLocation(LatexSquidDogMale entity) {
      return DEFAULT_SKIN_LOCATION;
   }

   protected void scale(LatexSquidDogMale entity, PoseStack pose, float partialTick) {
      float f = 1.0525F;
      pose.scale(1.0525F, 1.0525F, 1.0525F);
   }
}
