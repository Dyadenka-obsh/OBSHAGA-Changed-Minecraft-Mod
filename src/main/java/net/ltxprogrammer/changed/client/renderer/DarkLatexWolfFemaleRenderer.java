package net.ltxprogrammer.changed.client.renderer;

import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.client.renderer.layers.CustomEyesLayer;
import net.ltxprogrammer.changed.client.renderer.layers.LatexParticlesLayer;
import net.ltxprogrammer.changed.client.renderer.layers.TransfurCapeLayer;
import net.ltxprogrammer.changed.client.renderer.model.DarkLatexWolfFemaleModel;
import net.ltxprogrammer.changed.client.renderer.model.armor.ArmorLatexFemaleWolfModel;
import net.ltxprogrammer.changed.entity.beast.DarkLatexWolfFemale;
import net.ltxprogrammer.changed.util.Color3;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class DarkLatexWolfFemaleRenderer extends AdvancedHumanoidRenderer<DarkLatexWolfFemale, DarkLatexWolfFemaleModel> {
   public static final ResourceLocation DEFAULT_SKIN_LOCATION = Changed.modResource("textures/dark_latex_wolf_female.png");

   public DarkLatexWolfFemaleRenderer(Context context) {
      super(context, new DarkLatexWolfFemaleModel(context.bakeLayer(DarkLatexWolfFemaleModel.LAYER_LOCATION)), ArmorLatexFemaleWolfModel.MODEL_SET, 0.5F);
      this.addLayer(new LatexParticlesLayer<>(this, (DarkLatexWolfFemaleModel)this.getModel(), ((DarkLatexWolfFemaleModel)this.model)::isPartNotMask));
      this.addLayer(TransfurCapeLayer.normalCape(this, context.getModelSet()));
      this.addLayer(
         CustomEyesLayer.builder(this, context.getModelSet())
            .withSclera(Color3.fromInt(2368548))
            .withIris(CustomEyesLayer.fixedIfNotDarkLatexOverrideLeft(Color3.WHITE), CustomEyesLayer.fixedIfNotDarkLatexOverrideRight(Color3.WHITE))
            .build()
      );
   }

   public ResourceLocation getTextureLocation(DarkLatexWolfFemale entity) {
      return DEFAULT_SKIN_LOCATION;
   }
}
