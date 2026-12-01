package net.ltxprogrammer.changed.client.renderer;

import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.client.renderer.layers.CustomEyesLayer;
import net.ltxprogrammer.changed.client.renderer.layers.GasMaskLayer;
import net.ltxprogrammer.changed.client.renderer.layers.LatexParticlesLayer;
import net.ltxprogrammer.changed.client.renderer.layers.TransfurCapeLayer;
import net.ltxprogrammer.changed.client.renderer.model.LatexPinkYuinDragonModel;
import net.ltxprogrammer.changed.client.renderer.model.armor.ArmorLatexMaleWingedDragonModel;
import net.ltxprogrammer.changed.entity.beast.LatexPinkYuinDragon;
import net.ltxprogrammer.changed.util.Color3;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class LatexPinkYuinDragonRenderer extends AdvancedHumanoidRenderer<LatexPinkYuinDragon, LatexPinkYuinDragonModel> {
   public static final ResourceLocation DEFAULT_SKIN_LOCATION = Changed.modResource("textures/latex_pink_yuin_dragon.png");

   public LatexPinkYuinDragonRenderer(Context context) {
      super(context, new LatexPinkYuinDragonModel(context.bakeLayer(LatexPinkYuinDragonModel.LAYER_LOCATION)), ArmorLatexMaleWingedDragonModel.MODEL_SET, 0.5F);
      this.addLayer(new LatexParticlesLayer<>(this, (LatexPinkYuinDragonModel)this.getModel()));
      this.addLayer(TransfurCapeLayer.normalCape(this, context.getModelSet()));
      this.addLayer(CustomEyesLayer.builder(this, context.getModelSet()).withSclera(Color3.WHITE).withIris(Color3.fromInt(7899635)).build());
      this.addLayer(GasMaskLayer.forSnouted(this, context.getModelSet()));
   }

   public ResourceLocation getTextureLocation(LatexPinkYuinDragon entity) {
      return DEFAULT_SKIN_LOCATION;
   }
}
