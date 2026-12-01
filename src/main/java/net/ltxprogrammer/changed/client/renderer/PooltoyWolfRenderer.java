package net.ltxprogrammer.changed.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.client.renderer.layers.CustomEyesLayer;
import net.ltxprogrammer.changed.client.renderer.layers.GasMaskLayer;
import net.ltxprogrammer.changed.client.renderer.layers.LatexTranslucentLayer;
import net.ltxprogrammer.changed.client.renderer.layers.TransfurCapeLayer;
import net.ltxprogrammer.changed.client.renderer.model.PooltoyWolfModel;
import net.ltxprogrammer.changed.client.renderer.model.armor.ArmorPooltoyWolfModel;
import net.ltxprogrammer.changed.entity.SpringType;
import net.ltxprogrammer.changed.entity.beast.PooltoyWolf;
import net.ltxprogrammer.changed.util.Color3;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class PooltoyWolfRenderer extends AdvancedHumanoidRenderer<PooltoyWolf, PooltoyWolfModel> {
   public static final ResourceLocation DEFAULT_SKIN_LOCATION = Changed.modResource("textures/pooltoy_wolf.png");

   public PooltoyWolfRenderer(Context context) {
      super(context, new PooltoyWolfModel(context.bakeLayer(PooltoyWolfModel.LAYER_LOCATION)), ArmorPooltoyWolfModel.MODEL_SET, 0.5F);
      LatexTranslucentLayer<PooltoyWolf, PooltoyWolfModel> translucent = new LatexTranslucentLayer<>(
         this, (PooltoyWolfModel)this.model, Changed.modResource("textures/pooltoy_wolf_translucent.png")
      );
      this.addLayer(translucent);
      this.addLayer(TransfurCapeLayer.normalCape(this, context.getModelSet()));
      this.addLayer(
         new CustomEyesLayer(
            this,
            context.getModelSet(),
            CustomEyesLayer.fixedColor(Color3.fromInt(14408667)),
            CustomEyesLayer.translucentIrisColorLeft(0.5F),
            CustomEyesLayer.translucentIrisColorRight(0.5F)
         )
      );
      this.addLayer(GasMaskLayer.forSnouted(this, context.getModelSet()));
   }

   public ResourceLocation getTextureLocation(PooltoyWolf entity) {
      return DEFAULT_SKIN_LOCATION;
   }

   protected void scale(PooltoyWolf entity, PoseStack pose, float deltaTime) {
      super.scale(entity, pose, deltaTime);
      float spring = entity.getSimulatedSpring(SpringType.MODERATE_STRONG, SpringType.Direction.VERTICAL, deltaTime) * -0.125F;
      pose.scale(1.3F - spring, 1.3F + spring, 1.3F - spring);
   }
}
