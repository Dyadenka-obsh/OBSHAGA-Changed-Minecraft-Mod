package net.ltxprogrammer.changed.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.ltxprogrammer.changed.client.renderer.layers.DarkLatexMaskLayer;
import net.ltxprogrammer.changed.client.renderer.layers.GasMaskLayer;
import net.ltxprogrammer.changed.client.renderer.layers.LatexParticlesLayer;
import net.ltxprogrammer.changed.client.renderer.layers.TransfurCapeLayer;
import net.ltxprogrammer.changed.client.renderer.model.LatexHumanModel;
import net.ltxprogrammer.changed.client.renderer.model.armor.ArmorHumanModel;
import net.ltxprogrammer.changed.entity.BasicPlayerInfo;
import net.ltxprogrammer.changed.entity.beast.LatexHuman;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public class LatexHumanRenderer extends AdvancedHumanoidRenderer<LatexHuman, LatexHumanModel> {
   public LatexHumanRenderer(Context context, boolean slim) {
      super(
         context,
         new LatexHumanModel(context.bakeLayer(slim ? LatexHumanModel.LAYER_LOCATION_SLIM : LatexHumanModel.LAYER_LOCATION)),
         ArmorHumanModel.MODEL_SET,
         0.5F
      );
      this.addLayer(new LatexParticlesLayer<>(this, (LatexHumanModel)this.getModel()));
      this.addLayer(TransfurCapeLayer.normalCape(this, context.getModelSet()));
      this.addLayer(new DarkLatexMaskLayer(this, context.getModelSet()));
      this.addLayer(new GasMaskLayer(this, context.getModelSet()));
   }

   public static EntityRendererProvider<LatexHuman> forModelSize(boolean slim) {
      return context -> new LatexHumanRenderer(context, slim);
   }

   public ResourceLocation getTextureLocation(LatexHuman human) {
      return human.getSkinTextureLocation();
   }

   public void render(LatexHuman latex, float yRot, float p_115457_, PoseStack p_115458_, MultiBufferSource bufferSource, int p_115460_) {
      if (latex.getUnderlyingPlayer() instanceof AbstractClientPlayer clientPlayer) {
         ((LatexHumanModel)this.model).setModelProperties(clientPlayer);
      } else {
         ((LatexHumanModel)this.model).defaultModelProperties();
      }

      super.render(latex, yRot, p_115457_, p_115458_, bufferSource, p_115460_);
   }

   protected void scale(LatexHuman entity, PoseStack pose, float partialTick) {
      float f = 0.9375F;
      pose.scale(0.9375F, 0.9375F, 0.9375F);
   }

   protected void scaleForBPI(@NotNull LatexHuman entity, BasicPlayerInfo bpi, PoseStack poseStack) {
   }
}
