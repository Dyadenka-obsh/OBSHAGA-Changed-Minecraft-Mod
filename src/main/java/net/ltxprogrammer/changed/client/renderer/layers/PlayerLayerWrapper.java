package net.ltxprogrammer.changed.client.renderer.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Optional;
import net.ltxprogrammer.changed.client.renderer.model.AdvancedHumanoidModel;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.CapeLayer;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.layers.ElytraLayer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.ParrotOnShoulderLayer;
import net.minecraft.client.renderer.entity.layers.PlayerItemInHandLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.layers.SpinAttackEffectLayer;
import net.minecraft.client.renderer.entity.layers.StuckInBodyLayer;
import net.minecraft.world.entity.player.Player;

public class PlayerLayerWrapper<T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> extends RenderLayer<T, M> {
   private static AdvancedHumanoidModel<?> overrideLayer = null;
   private boolean failedRender = false;
   private final RenderLayer<? super Player, PlayerModel<? super Player>> wrapped;

   public PlayerLayerWrapper(RenderLayerParent<T, M> parent, RenderLayer<? super Player, PlayerModel<? super Player>> wrapped) {
      super(parent);
      this.wrapped = wrapped;
   }

   public static boolean isWrappable(RenderLayer<?, ?> layer) {
      if (layer instanceof HumanoidArmorLayer) {
         return false;
      } else if (layer instanceof CustomHeadLayer) {
         return false;
      } else if (layer instanceof PlayerItemInHandLayer) {
         return false;
      } else if (layer instanceof CapeLayer) {
         return false;
      } else if (layer instanceof ElytraLayer) {
         return false;
      } else if (layer instanceof StuckInBodyLayer) {
         return false;
      } else if (layer instanceof ParrotOnShoulderLayer) {
         return false;
      } else if (layer instanceof SpinAttackEffectLayer) {
         return false;
      } else if (layer instanceof DarkLatexMaskLayer) {
         return false;
      } else {
         return layer instanceof GasMaskLayer ? false : !(layer instanceof AccessoryLayer);
      }
   }

   public void render(
      PoseStack pose,
      MultiBufferSource bufferSource,
      int light,
      T entity,
      float limbSwing,
      float limbSwingAmount,
      float partialTicks,
      float ageInTicks,
      float netHeadYaw,
      float headPitch
   ) {
      if (entity.getUnderlyingPlayer() != null && !this.hasFailedRender()) {
         overrideLayer = (AdvancedHumanoidModel<?>)this.getParentModel();

         try {
            this.wrapped
               .render(pose, bufferSource, light, entity.getUnderlyingPlayer(), limbSwing, limbSwingAmount, partialTicks, ageInTicks, netHeadYaw, headPitch);
         } catch (Exception var12) {
            this.failedRender = true;
            var12.printStackTrace();
         }

         overrideLayer = null;
      }
   }

   public static Optional<AdvancedHumanoidModel<?>> getOverrideLayer() {
      return Optional.ofNullable(overrideLayer);
   }

   public boolean hasFailedRender() {
      return this.failedRender;
   }
}
