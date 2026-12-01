package net.ltxprogrammer.changed.client.renderer.accessory;

import com.mojang.blaze3d.vertex.PoseStack;
import net.ltxprogrammer.changed.data.AccessorySlotContext;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;

public interface AccessoryRenderer {
   <T extends LivingEntity, M extends EntityModel<T>> void render(
      AccessorySlotContext<T> var1,
      PoseStack var2,
      RenderLayerParent<T, M> var3,
      MultiBufferSource var4,
      int var5,
      float var6,
      float var7,
      float var8,
      float var9,
      float var10,
      float var11
   );

   default <T extends LivingEntity, M extends EntityModel<T>> void renderFirstPersonOnArms(
      AccessorySlotContext<T> slotContext,
      PoseStack matrixStack,
      RenderLayerParent<T, M> renderLayerParent,
      MultiBufferSource renderTypeBuffer,
      int light,
      HumanoidArm arm,
      PartPose armPose,
      float partialTick
   ) {
   }
}
