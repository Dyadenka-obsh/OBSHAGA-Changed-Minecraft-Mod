package net.ltxprogrammer.changed.client.renderer;

import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.client.renderer.layers.CustomEyesLayer;
import net.ltxprogrammer.changed.client.renderer.layers.GasMaskLayer;
import net.ltxprogrammer.changed.client.renderer.layers.LatexParticlesLayer;
import net.ltxprogrammer.changed.client.renderer.layers.TransfurCapeLayer;
import net.ltxprogrammer.changed.client.renderer.model.LatexMingCatModel;
import net.ltxprogrammer.changed.client.renderer.model.armor.ArmorLatexMaleCatModel;
import net.ltxprogrammer.changed.entity.beast.LatexMingCat;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class LatexMingCatRenderer extends AdvancedHumanoidRenderer<LatexMingCat, LatexMingCatModel> {
   public static final ResourceLocation DEFAULT_SKIN_LOCATION = Changed.modResource("textures/latex_ming_cat.png");

   public LatexMingCatRenderer(Context context) {
      super(context, new LatexMingCatModel(context.bakeLayer(LatexMingCatModel.LAYER_LOCATION)), ArmorLatexMaleCatModel.MODEL_SET, 0.5F);
      this.addLayer(new LatexParticlesLayer<>(this, (LatexMingCatModel)this.getModel()));
      this.addLayer(TransfurCapeLayer.normalCape(this, context.getModelSet()));
      this.addLayer(new CustomEyesLayer(this, context.getModelSet()));
      this.addLayer(GasMaskLayer.forSnouted(this, context.getModelSet()));
   }

   public ResourceLocation getTextureLocation(LatexMingCat entity) {
      return DEFAULT_SKIN_LOCATION;
   }
}
