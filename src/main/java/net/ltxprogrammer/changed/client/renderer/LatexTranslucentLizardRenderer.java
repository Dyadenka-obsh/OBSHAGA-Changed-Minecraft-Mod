package net.ltxprogrammer.changed.client.renderer;

import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.client.renderer.layers.CustomEyesLayer;
import net.ltxprogrammer.changed.client.renderer.layers.GasMaskLayer;
import net.ltxprogrammer.changed.client.renderer.layers.LatexParticlesLayer;
import net.ltxprogrammer.changed.client.renderer.layers.LatexTranslucentLayer;
import net.ltxprogrammer.changed.client.renderer.layers.TransfurCapeLayer;
import net.ltxprogrammer.changed.client.renderer.model.LatexTranslucentLizardModel;
import net.ltxprogrammer.changed.client.renderer.model.armor.ArmorLatexMaleDragonModel;
import net.ltxprogrammer.changed.entity.beast.LatexTranslucentLizard;
import net.ltxprogrammer.changed.util.Color3;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class LatexTranslucentLizardRenderer extends AdvancedHumanoidRenderer<LatexTranslucentLizard, LatexTranslucentLizardModel> {
   public static final ResourceLocation DEFAULT_SKIN_LOCATION = Changed.modResource("textures/latex_translucent_lizard_inner.png");

   public LatexTranslucentLizardRenderer(Context context) {
      super(context, new LatexTranslucentLizardModel(context.bakeLayer(LatexTranslucentLizardModel.LAYER_LOCATION)), ArmorLatexMaleDragonModel.MODEL_SET, 0.5F);
      LatexTranslucentLayer<LatexTranslucentLizard, LatexTranslucentLizardModel> translucent = new LatexTranslucentLayer<>(
         this, (LatexTranslucentLizardModel)this.model, Changed.modResource("textures/latex_translucent_lizard_outer.png")
      );
      this.addLayer(translucent);
      this.addLayer(
         new LatexParticlesLayer<>(this, (LatexTranslucentLizardModel)this.getModel()).addModel(translucent.getModel(), entity -> translucent.getTexture())
      );
      this.addLayer(TransfurCapeLayer.normalCape(this, context.getModelSet()));
      this.addLayer(
         CustomEyesLayer.builder(this, context.getModelSet())
            .withSclera(CustomEyesLayer.fixedColor(Color3.fromInt(16758860), 0.5F))
            .withIris(CustomEyesLayer.fixedColor(Color3.fromInt(10636098), 0.75F))
            .build()
      );
      this.addLayer(GasMaskLayer.forSnouted(this, context.getModelSet()));
   }

   public ResourceLocation getTextureLocation(LatexTranslucentLizard entity) {
      return DEFAULT_SKIN_LOCATION;
   }
}
