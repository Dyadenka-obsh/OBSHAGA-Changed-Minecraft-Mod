package net.ltxprogrammer.changed.client.renderer.model;

import com.mojang.blaze3d.vertex.PoseStack;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.HumanoidArm;

public interface DoubleArmedModel<T extends ChangedEntity> extends AdvancedArmedModel<T> {
   void translateToUpperHand(T var1, HumanoidArm var2, PoseStack var3);

   void translateToLowerHand(T var1, HumanoidArm var2, PoseStack var3);

   ModelPart getOtherArm(HumanoidArm var1);

   @Override
   default void translateToHand(T entity, HumanoidArm arm, PoseStack poseStack) {
      this.translateToUpperHand(entity, arm, poseStack);
   }
}
