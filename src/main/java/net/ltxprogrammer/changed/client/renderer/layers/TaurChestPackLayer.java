package net.ltxprogrammer.changed.client.renderer.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.ltxprogrammer.changed.client.renderer.model.AdvancedHumanoidModel;
import net.ltxprogrammer.changed.client.renderer.model.LowerTorsoedModel;
import net.ltxprogrammer.changed.client.renderer.model.TaurChestPackModel;
import net.ltxprogrammer.changed.data.AccessorySlotType;
import net.ltxprogrammer.changed.data.AccessorySlots;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.entity.beast.LatexTaur;
import net.ltxprogrammer.changed.init.ChangedAccessorySlots;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;

public class TaurChestPackLayer<T extends ChangedEntity & LatexTaur<T>, M extends AdvancedHumanoidModel<T> & LowerTorsoedModel> extends RenderLayer<T, M> {
   private final TaurChestPackModel chestPackModel;

   public TaurChestPackLayer(RenderLayerParent<T, M> parent, EntityModelSet modelSet) {
      super(parent);
      this.chestPackModel = new TaurChestPackModel(modelSet.bakeLayer(TaurChestPackModel.LAYER_LOCATION));
   }

   public void render(
      PoseStack pose,
      MultiBufferSource bufferSource,
      int i,
      T entity,
      float p_116670_,
      float p_116671_,
      float p_116672_,
      float p_116673_,
      float p_116674_,
      float p_116675_
   ) {
      if (entity.getUnderlyingPlayer() != null) {
         if (AccessorySlots.getForEntity(entity)
            .flatMap(slots -> slots.getItem((AccessorySlotType)ChangedAccessorySlots.LOWER_BODY_SIDE.get()))
            .map(stack -> !stack.isEmpty())
            .orElse(false)) {
            ((AdvancedHumanoidModel)this.getParentModel()).swapResetPoseStack(pose);
            pose.pushPose();
            ModelPart modelpart = ((LowerTorsoedModel)((AdvancedHumanoidModel)this.getParentModel())).getLowerTorso();
            modelpart.translateAndRotate(pose);
            pose.translate(0.0, -1.635, 0.4375);
            this.chestPackModel
               .renderToBuffer(
                  pose,
                  bufferSource.getBuffer(this.chestPackModel.renderType(this.chestPackModel.getTexture())),
                  i,
                  OverlayTexture.NO_OVERLAY,
                  -1
               );
            pose.popPose();
            ((AdvancedHumanoidModel)this.getParentModel()).swapResetPoseStack(pose);
         }
      }
   }
}
