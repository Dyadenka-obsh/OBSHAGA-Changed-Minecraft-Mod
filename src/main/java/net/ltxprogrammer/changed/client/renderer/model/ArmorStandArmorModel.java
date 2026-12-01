package net.ltxprogrammer.changed.client.renderer.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.ltxprogrammer.changed.entity.decoration.AbstractArmorStand;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

public abstract class ArmorStandArmorModel<T extends AbstractArmorStand> extends EntityModel<T> {
   public abstract void renderForSlot(
      T var1,
      RenderLayerParent<? super T, ?> var2,
      ItemStack var3,
      EquipmentSlot var4,
      PoseStack var5,
      VertexConsumer var6,
      int var7,
      int var8,
      float var9,
      float var10,
      float var11,
      float var12
   );

   public abstract void prepareVisibility(EquipmentSlot var1, ItemStack var2);

   public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, int color) {
   }
}
