package net.ltxprogrammer.changed.client.renderer;

import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.client.renderer.layers.CustomEyesLayer;
import net.ltxprogrammer.changed.client.renderer.layers.GasMaskLayer;
import net.ltxprogrammer.changed.client.renderer.layers.LatexParticlesLayer;
import net.ltxprogrammer.changed.client.renderer.layers.TransfurCapeLayer;
import net.ltxprogrammer.changed.client.renderer.model.LatexSirenModel;
import net.ltxprogrammer.changed.client.renderer.model.armor.ArmorModelPicker;
import net.ltxprogrammer.changed.client.renderer.model.armor.ArmorSirenAbdomenModel;
import net.ltxprogrammer.changed.client.renderer.model.armor.ArmorSirenUpperBodyModel;
import net.ltxprogrammer.changed.entity.beast.LatexSiren;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class LatexSirenRenderer extends AdvancedHumanoidRenderer<LatexSiren, LatexSirenModel> {
   public static final ResourceLocation DEFAULT_SKIN_LOCATION = Changed.modResource("textures/latex_siren.png");

   public LatexSirenRenderer(Context context) {
      super(
         context,
         new LatexSirenModel(context.bakeLayer(LatexSirenModel.LAYER_LOCATION)),
         ArmorModelPicker.legless(context.getModelSet(), ArmorSirenUpperBodyModel.MODEL_SET, ArmorSirenAbdomenModel.MODEL_SET),
         0.5F
      );
      this.addLayer(new CustomEyesLayer(this, context.getModelSet()));
      this.addLayer(TransfurCapeLayer.normalCape(this, context.getModelSet()));
      this.addLayer(new LatexParticlesLayer<>(this, (LatexSirenModel)this.model));
      this.addLayer(GasMaskLayer.forLargeSnouted(this, context.getModelSet()));
   }

   public ResourceLocation getTextureLocation(LatexSiren entity) {
      return DEFAULT_SKIN_LOCATION;
   }
}
