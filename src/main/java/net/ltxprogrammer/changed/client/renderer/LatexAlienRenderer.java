package net.ltxprogrammer.changed.client.renderer;

import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.client.renderer.layers.EmissiveBodyLayer;
import net.ltxprogrammer.changed.client.renderer.layers.LatexParticlesLayer;
import net.ltxprogrammer.changed.client.renderer.model.LatexAlienModel;
import net.ltxprogrammer.changed.client.renderer.model.armor.ArmorLatexAlienModel;
import net.ltxprogrammer.changed.entity.beast.LatexAlien;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class LatexAlienRenderer extends AdvancedHumanoidRenderer<LatexAlien, LatexAlienModel> {
   public static final ResourceLocation DEFAULT_SKIN_LOCATION = Changed.modResource("textures/latex_alien.png");

   public LatexAlienRenderer(Context context) {
      super(context, new LatexAlienModel(context.bakeLayer(LatexAlienModel.LAYER_LOCATION)), ArmorLatexAlienModel.MODEL_SET, 0.5F);
      this.addLayer(new LatexParticlesLayer<>(this, (LatexAlienModel)this.model));
      this.addLayer(new EmissiveBodyLayer(this, Changed.modResource("textures/latex_alien_emissive.png")));
   }

   public ResourceLocation getTextureLocation(LatexAlien entity) {
      return DEFAULT_SKIN_LOCATION;
   }
}
