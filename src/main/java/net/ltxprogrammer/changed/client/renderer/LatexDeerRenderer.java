package net.ltxprogrammer.changed.client.renderer;

import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.client.renderer.layers.CustomEyesLayer;
import net.ltxprogrammer.changed.client.renderer.layers.GasMaskLayer;
import net.ltxprogrammer.changed.client.renderer.layers.LatexParticlesLayer;
import net.ltxprogrammer.changed.client.renderer.layers.TransfurCapeLayer;
import net.ltxprogrammer.changed.client.renderer.model.LatexDeerModel;
import net.ltxprogrammer.changed.client.renderer.model.armor.ArmorLatexDeerModel;
import net.ltxprogrammer.changed.entity.beast.LatexDeer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class LatexDeerRenderer extends AdvancedHumanoidRenderer<LatexDeer, LatexDeerModel> {
   public static final ResourceLocation DEFAULT_SKIN_LOCATION = Changed.modResource("textures/latex_deer.png");

   public LatexDeerRenderer(Context context) {
      super(context, new LatexDeerModel(context.bakeLayer(LatexDeerModel.LAYER_LOCATION)), ArmorLatexDeerModel.MODEL_SET, 0.5F);
      this.addLayer(new LatexParticlesLayer<>(this, (LatexDeerModel)this.getModel()));
      this.addLayer(TransfurCapeLayer.normalCape(this, context.getModelSet()));
      this.addLayer(new CustomEyesLayer(this, context.getModelSet()));
      this.addLayer(GasMaskLayer.forSnouted(this, context.getModelSet()));
   }

   public ResourceLocation getTextureLocation(LatexDeer entity) {
      return DEFAULT_SKIN_LOCATION;
   }
}
