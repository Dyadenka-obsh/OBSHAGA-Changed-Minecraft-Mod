package net.ltxprogrammer.changed.client.renderer;

import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.client.renderer.layers.AdditionalEyesLayer;
import net.ltxprogrammer.changed.client.renderer.layers.CustomEyesLayer;
import net.ltxprogrammer.changed.client.renderer.layers.DoubleItemInHandLayer;
import net.ltxprogrammer.changed.client.renderer.layers.GasMaskLayer;
import net.ltxprogrammer.changed.client.renderer.layers.LatexParticlesLayer;
import net.ltxprogrammer.changed.client.renderer.layers.TransfurCapeLayer;
import net.ltxprogrammer.changed.client.renderer.model.LatexStigerModel;
import net.ltxprogrammer.changed.client.renderer.model.armor.ArmorLatexStigerModel;
import net.ltxprogrammer.changed.entity.beast.LatexStiger;
import net.ltxprogrammer.changed.util.Color3;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class LatexStigerRenderer extends AdvancedHumanoidRenderer<LatexStiger, LatexStigerModel> {
   public static final ResourceLocation DEFAULT_SKIN_LOCATION = Changed.modResource("textures/latex_stiger.png");

   public LatexStigerRenderer(Context context) {
      super(context, new LatexStigerModel(context.bakeLayer(LatexStigerModel.LAYER_LOCATION)), ArmorLatexStigerModel.MODEL_SET, 0.5F);
      this.addLayer(new DoubleItemInHandLayer(this, context.getItemInHandRenderer()));
      this.addLayer(new LatexParticlesLayer<>(this, (LatexStigerModel)this.getModel()));
      this.addLayer(TransfurCapeLayer.normalCape(this, context.getModelSet()));
      this.addLayer(CustomEyesLayer.builder(this, context.getModelSet()).withSclera(Color3.WHITE).build());
      this.addLayer(AdditionalEyesLayer.builder(this, context.getModelSet()).withSclera(Color3.WHITE).build(Changed.modResource("latex_stiger")));
      this.addLayer(GasMaskLayer.forSnouted(this, context.getModelSet()));
   }

   public ResourceLocation getTextureLocation(LatexStiger entity) {
      return DEFAULT_SKIN_LOCATION;
   }
}
