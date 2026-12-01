package net.ltxprogrammer.changed.client.renderer;

import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.client.renderer.layers.CustomEyesLayer;
import net.ltxprogrammer.changed.client.renderer.layers.DoubleItemInHandLayer;
import net.ltxprogrammer.changed.client.renderer.layers.GasMaskLayer;
import net.ltxprogrammer.changed.client.renderer.layers.LatexParticlesLayer;
import net.ltxprogrammer.changed.client.renderer.layers.LatexTranslucentLayer;
import net.ltxprogrammer.changed.client.renderer.layers.TransfurCapeLayer;
import net.ltxprogrammer.changed.client.renderer.model.LatexBeeModel;
import net.ltxprogrammer.changed.client.renderer.model.armor.ArmorLatexBeeModel;
import net.ltxprogrammer.changed.entity.beast.LatexBee;
import net.ltxprogrammer.changed.util.Color3;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class LatexBeeRenderer extends AdvancedHumanoidRenderer<LatexBee, LatexBeeModel> {
   public static final ResourceLocation DEFAULT_SKIN_LOCATION = Changed.modResource("textures/latex_bee.png");

   public LatexBeeRenderer(Context context) {
      super(context, new LatexBeeModel(context.bakeLayer(LatexBeeModel.LAYER_LOCATION)), ArmorLatexBeeModel.MODEL_SET, 0.5F);
      LatexTranslucentLayer<LatexBee, LatexBeeModel> translucent = new LatexTranslucentLayer<>(
         this, (LatexBeeModel)this.model, Changed.modResource("textures/latex_bee_translucent.png")
      );
      this.addLayer(translucent);
      this.addLayer(new DoubleItemInHandLayer(this, context.getItemInHandRenderer()));
      this.addLayer(new LatexParticlesLayer<>(this, (LatexBeeModel)this.getModel()).addModel(translucent.getModel(), entity -> translucent.getTexture()));
      this.addLayer(TransfurCapeLayer.normalCape(this, context.getModelSet()));
      this.addLayer(CustomEyesLayer.builder(this, context.getModelSet()).withSclera(Color3.fromInt(1776411)).build());
      this.addLayer(GasMaskLayer.forNormal(this, context.getModelSet()));
   }

   public ResourceLocation getTextureLocation(LatexBee entity) {
      return DEFAULT_SKIN_LOCATION;
   }
}
