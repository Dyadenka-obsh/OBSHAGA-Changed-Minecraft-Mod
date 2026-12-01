package net.ltxprogrammer.changed.client.renderer;

import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.client.renderer.layers.LatexParticlesLayer;
import net.ltxprogrammer.changed.client.renderer.model.PureWhiteLatexWolfPupModel;
import net.ltxprogrammer.changed.client.renderer.model.armor.ArmorNoneModel;
import net.ltxprogrammer.changed.entity.beast.PureWhiteLatexWolfPup;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Pose;
import org.jetbrains.annotations.NotNull;

public class PureWhiteLatexWolfPupRenderer extends AdvancedHumanoidRenderer<PureWhiteLatexWolfPup, PureWhiteLatexWolfPupModel> {
   public static final ResourceLocation DEFAULT_SKIN_LOCATION = Changed.modResource("textures/pure_white_latex_wolf_pup.png");

   public PureWhiteLatexWolfPupRenderer(Context context) {
      super(context, new PureWhiteLatexWolfPupModel(context.bakeLayer(PureWhiteLatexWolfPupModel.LAYER_LOCATION)), ArmorNoneModel.MODEL_SET, 0.4F);
      this.addLayer(new LatexParticlesLayer<>(this, (PureWhiteLatexWolfPupModel)this.getModel()));
   }

   public ResourceLocation getTextureLocation(PureWhiteLatexWolfPup entity) {
      return DEFAULT_SKIN_LOCATION;
   }

   protected float getFlipDegrees(PureWhiteLatexWolfPup entity) {
      return entity.getPose() == Pose.SLEEPING ? 0.0F : super.getFlipDegrees(entity);
   }

   protected boolean isEntityUprightType(@NotNull PureWhiteLatexWolfPup entity) {
      return false;
   }
}
