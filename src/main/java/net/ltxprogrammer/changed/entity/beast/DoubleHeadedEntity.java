package net.ltxprogrammer.changed.entity.beast;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.control.LookControl;
import net.minecraft.world.phys.Vec3;

public interface DoubleHeadedEntity {
   float getHead2YRot(float var1);

   float getHead2XRot(float var1);

   default float getHead2YRot() {
      return this.getHead2YRot(1.0F);
   }

   default float getHead2XRot() {
      return this.getHead2XRot(1.0F);
   }

   void setHead2YRot(float var1);

   void setHead2XRot(float var1);

   Vec3 getLookAngle2();

   void lerpHead2To(float var1, float var2, int var3);

   public static class NamedLookControl extends LookControl {
      protected final String name;

      public NamedLookControl(Mob mob, String name) {
         super(mob);
         this.name = name;
      }

      protected boolean resetXRotOnTick() {
         return false;
      }

      public String toString() {
         return this.name;
      }
   }
}
