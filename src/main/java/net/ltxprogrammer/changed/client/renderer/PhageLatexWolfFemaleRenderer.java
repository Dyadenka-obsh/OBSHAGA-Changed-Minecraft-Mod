package net.ltxprogrammer.changed.client.renderer;

import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.client.renderer.layers.CustomEyesLayer;
import net.ltxprogrammer.changed.client.renderer.layers.LatexParticlesLayer;
import net.ltxprogrammer.changed.client.renderer.layers.LatexTranslucentLayer;
import net.ltxprogrammer.changed.client.renderer.layers.TransfurCapeLayer;
import net.ltxprogrammer.changed.client.renderer.model.PhageLatexWolfFemaleModel;
import net.ltxprogrammer.changed.client.renderer.model.armor.ArmorLatexFemaleWolfModel;
import net.ltxprogrammer.changed.entity.beast.PhageLatexWolfFemale;
import net.ltxprogrammer.changed.util.Color3;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class PhageLatexWolfFemaleRenderer extends AdvancedHumanoidRenderer<PhageLatexWolfFemale, PhageLatexWolfFemaleModel> {
   public static final ResourceLocation DEFAULT_SKIN_LOCATION = Changed.modResource("textures/phage_latex_wolf_female.png");

   public PhageLatexWolfFemaleRenderer(Context context) {
      super(context, new PhageLatexWolfFemaleModel(context.bakeLayer(PhageLatexWolfFemaleModel.LAYER_LOCATION)), ArmorLatexFemaleWolfModel.MODEL_SET, 0.5F);
      this.addLayer(new LatexParticlesLayer<>(this, (PhageLatexWolfFemaleModel)this.getModel(), ((PhageLatexWolfFemaleModel)this.model)::isPartNotMask));
      this.addLayer(TransfurCapeLayer.normalCape(this, context.getModelSet()));
      this.addLayer(
         CustomEyesLayer.builder(this, context.getModelSet())
            .withSclera(Color3.fromInt(2368548))
            .withIris(CustomEyesLayer.fixedIfNotDarkLatexOverrideLeft(Color3.WHITE), CustomEyesLayer.fixedIfNotDarkLatexOverrideRight(Color3.WHITE))
            .build()
      );
      this.addLayer(
         new LatexTranslucentLayer(this, (PhageLatexWolfFemaleModel)this.model, Changed.modResource("textures/phage_latex_wolf_female_translucent.png"))
      );
   }

   public ResourceLocation getTextureLocation(PhageLatexWolfFemale entity) {
      return DEFAULT_SKIN_LOCATION;
   }
}
