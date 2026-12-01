package net.ltxprogrammer.changed.entity.beast;

import net.minecraft.world.phys.Vec3;

public interface TripleHeadedEntity extends DoubleHeadedEntity {
   float getLeftHeadYRot(float var1);

   float getLeftHeadXRot(float var1);

   @Override
   default float getHead2YRot(float partialTicks) {
      return this.getLeftHeadYRot(partialTicks);
   }

   @Override
   default float getHead2XRot(float partialTicks) {
      return this.getLeftHeadXRot(partialTicks);
   }

   default float getLeftHeadYRot() {
      return DoubleHeadedEntity.super.getHead2YRot();
   }

   default float getLeftHeadXRot() {
      return DoubleHeadedEntity.super.getHead2XRot();
   }

   void setLeftHeadYRot(float var1);

   void setLeftHeadXRot(float var1);

   @Override
   default void setHead2YRot(float value) {
      this.setLeftHeadYRot(value);
   }

   @Override
   default void setHead2XRot(float value) {
      this.setLeftHeadXRot(value);
   }

   Vec3 getLookAngleLeft();

   @Override
   default Vec3 getLookAngle2() {
      return this.getLookAngleLeft();
   }

   void lerpLeftHeadTo(float var1, float var2, int var3);

   @Override
   default void lerpHead2To(float yRot, float xRot, int steps) {
      this.lerpLeftHeadTo(yRot, xRot, steps);
   }

   float getRightHeadYRot(float var1);

   float getRightHeadXRot(float var1);

   default float getRightHeadYRot() {
      return this.getRightHeadYRot(1.0F);
   }

   default float getRightHeadXRot() {
      return this.getRightHeadXRot(1.0F);
   }

   void setRightHeadYRot(float var1);

   void setRightHeadXRot(float var1);

   Vec3 getLookAngleRight();

   void lerpRightHeadTo(float var1, float var2, int var3);
}
