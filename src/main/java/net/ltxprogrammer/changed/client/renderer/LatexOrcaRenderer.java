package net.ltxprogrammer.changed.client.renderer;

import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.client.renderer.layers.CustomEyesLayer;
import net.ltxprogrammer.changed.client.renderer.layers.GasMaskLayer;
import net.ltxprogrammer.changed.client.renderer.layers.LatexParticlesLayer;
import net.ltxprogrammer.changed.client.renderer.layers.TransfurCapeLayer;
import net.ltxprogrammer.changed.client.renderer.model.LatexOrcaModel;
import net.ltxprogrammer.changed.client.renderer.model.armor.ArmorLatexOrcaModel;
import net.ltxprogrammer.changed.entity.beast.LatexOrca;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class LatexOrcaRenderer extends AdvancedHumanoidRenderer<LatexOrca, LatexOrcaModel> {
   public static final ResourceLocation DEFAULT_SKIN_LOCATION = Changed.modResource("textures/latex_orca.png");

   public LatexOrcaRenderer(Context context) {
      super(context, new LatexOrcaModel(context.bakeLayer(LatexOrcaModel.LAYER_LOCATION)), ArmorLatexOrcaModel.MODEL_SET, 0.5F);
      this.addLayer(new LatexParticlesLayer<>(this, (LatexOrcaModel)this.model));
      this.addLayer(new CustomEyesLayer(this, context.getModelSet()));
      this.addLayer(TransfurCapeLayer.normalCape(this, context.getModelSet()));
      this.addLayer(GasMaskLayer.forLargeSnouted(this, context.getModelSet()));
   }

   public ResourceLocation getTextureLocation(LatexOrca entity) {
      return DEFAULT_SKIN_LOCATION;
   }
}
