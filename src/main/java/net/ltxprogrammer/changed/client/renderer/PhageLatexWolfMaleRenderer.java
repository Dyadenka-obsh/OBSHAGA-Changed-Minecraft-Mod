package net.ltxprogrammer.changed.client.renderer;

import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.client.renderer.layers.CustomEyesLayer;
import net.ltxprogrammer.changed.client.renderer.layers.LatexParticlesLayer;
import net.ltxprogrammer.changed.client.renderer.layers.LatexTranslucentLayer;
import net.ltxprogrammer.changed.client.renderer.layers.TransfurCapeLayer;
import net.ltxprogrammer.changed.client.renderer.model.PhageLatexWolfMaleModel;
import net.ltxprogrammer.changed.client.renderer.model.armor.ArmorLatexMaleWolfModel;
import net.ltxprogrammer.changed.entity.beast.PhageLatexWolfMale;
import net.ltxprogrammer.changed.util.Color3;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class PhageLatexWolfMaleRenderer extends AdvancedHumanoidRenderer<PhageLatexWolfMale, PhageLatexWolfMaleModel> {
   public static final ResourceLocation DEFAULT_SKIN_LOCATION = Changed.modResource("textures/phage_latex_wolf_male.png");

   public PhageLatexWolfMaleRenderer(Context context) {
      super(context, new PhageLatexWolfMaleModel(context.bakeLayer(PhageLatexWolfMaleModel.LAYER_LOCATION)), ArmorLatexMaleWolfModel.MODEL_SET, 0.5F);
      this.addLayer(new LatexParticlesLayer<>(this, (PhageLatexWolfMaleModel)this.getModel(), ((PhageLatexWolfMaleModel)this.model)::isPartNotMask));
      this.addLayer(TransfurCapeLayer.normalCape(this, context.getModelSet()));
      this.addLayer(
         CustomEyesLayer.builder(this, context.getModelSet())
            .withSclera(Color3.fromInt(2368548))
            .withIris(CustomEyesLayer.fixedIfNotDarkLatexOverrideLeft(Color3.WHITE), CustomEyesLayer.fixedIfNotDarkLatexOverrideRight(Color3.WHITE))
            .build()
      );
      this.addLayer(
         new LatexTranslucentLayer(this, (PhageLatexWolfMaleModel)this.model, Changed.modResource("textures/phage_latex_wolf_male_translucent.png"))
      );
   }

   public ResourceLocation getTextureLocation(PhageLatexWolfMale entity) {
      return DEFAULT_SKIN_LOCATION;
   }
}
