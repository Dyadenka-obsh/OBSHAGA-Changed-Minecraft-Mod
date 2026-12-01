package net.ltxprogrammer.changed.client.renderer;

import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.client.renderer.layers.CustomEyesLayer;
import net.ltxprogrammer.changed.client.renderer.layers.GasMaskLayer;
import net.ltxprogrammer.changed.client.renderer.layers.LatexParticlesLayer;
import net.ltxprogrammer.changed.client.renderer.layers.TransfurCapeLayer;
import net.ltxprogrammer.changed.client.renderer.model.LatexSiameseCatModel;
import net.ltxprogrammer.changed.client.renderer.model.armor.ArmorLatexFemaleCatModel;
import net.ltxprogrammer.changed.entity.beast.LatexSiameseCat;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class LatexSiameseCatRenderer extends AdvancedHumanoidRenderer<LatexSiameseCat, LatexSiameseCatModel> {
   public static final ResourceLocation DEFAULT_SKIN_LOCATION = Changed.modResource("textures/latex_siamese_cat.png");

   public LatexSiameseCatRenderer(Context context) {
      super(context, new LatexSiameseCatModel(context.bakeLayer(LatexSiameseCatModel.LAYER_LOCATION)), ArmorLatexFemaleCatModel.MODEL_SET, 0.5F);
      this.addLayer(new LatexParticlesLayer<>(this, (LatexSiameseCatModel)this.getModel()));
      this.addLayer(TransfurCapeLayer.normalCape(this, context.getModelSet()));
      this.addLayer(new CustomEyesLayer(this, context.getModelSet()));
      this.addLayer(GasMaskLayer.forSnouted(this, context.getModelSet()));
   }

   public ResourceLocation getTextureLocation(LatexSiameseCat entity) {
      return DEFAULT_SKIN_LOCATION;
   }
}
