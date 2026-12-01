package net.ltxprogrammer.changed.client.renderer;

import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.client.renderer.layers.CustomEyesLayer;
import net.ltxprogrammer.changed.client.renderer.layers.EmissiveBodyLayer;
import net.ltxprogrammer.changed.client.renderer.layers.GasMaskLayer;
import net.ltxprogrammer.changed.client.renderer.layers.LatexParticlesLayer;
import net.ltxprogrammer.changed.client.renderer.layers.TransfurCapeLayer;
import net.ltxprogrammer.changed.client.renderer.model.LatexHypnoCatModel;
import net.ltxprogrammer.changed.client.renderer.model.armor.ArmorLatexMaleCatModel;
import net.ltxprogrammer.changed.entity.beast.LatexHypnoCat;
import net.ltxprogrammer.changed.util.Color3;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class LatexHypnoCatRenderer extends AdvancedHumanoidRenderer<LatexHypnoCat, LatexHypnoCatModel> {
   public static final ResourceLocation DEFAULT_SKIN_LOCATION = Changed.modResource("textures/latex_hypno_cat.png");

   public LatexHypnoCatRenderer(Context context) {
      super(context, new LatexHypnoCatModel(context.bakeLayer(LatexHypnoCatModel.LAYER_LOCATION)), ArmorLatexMaleCatModel.MODEL_SET, 0.5F);
      this.addLayer(new EmissiveBodyLayer(this, Changed.modResource("textures/latex_hypno_cat_emissive.png")));
      this.addLayer(new LatexParticlesLayer<>(this, (LatexHypnoCatModel)this.getModel()));
      this.addLayer(TransfurCapeLayer.normalCape(this, context.getModelSet()));
      this.addLayer(
         CustomEyesLayer.builder(this, context.getModelSet())
            .withSclera(Color3.fromInt(5396845))
            .withIris(CustomEyesLayer.fixedColorGlowing(Color3.fromInt(14155590)))
            .build()
      );
      this.addLayer(GasMaskLayer.forSnouted(this, context.getModelSet()));
   }

   public ResourceLocation getTextureLocation(LatexHypnoCat entity) {
      return DEFAULT_SKIN_LOCATION;
   }
}
