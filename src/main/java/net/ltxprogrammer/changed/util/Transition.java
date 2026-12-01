package net.ltxprogrammer.changed.util;

import net.minecraft.util.Mth;

public class Transition {
   public static float linear(float x) {
      return x;
   }

   public static float smoothStep(float x) {
      return (float)Mth.smoothstep((double)x);
   }

   public static float easeInOutSine(float x) {
      return -(Mth.cos((float) Math.PI * x) - 1.0F) / 2.0F;
   }

   public static float easeInOutBack(float x) {
      double c1 = 1.70158;
      double c2 = 2.5949095;
      return (float)(
         (double)x < 0.5
            ? Math.pow((double)(2.0F * x), 2.0) * (7.189819 * (double)x - 2.5949095) / 2.0
            : (Math.pow((double)(2.0F * x - 2.0F), 2.0) * (3.5949095 * (double)(x * 2.0F - 2.0F) + 2.5949095) + 2.0) / 2.0
      );
   }

   public static float easeOutElastic(float x) {
      double c4 = Math.PI * 2.0 / 3.0;
      return (float)(
         x == 0.0F ? 0.0 : (x == 1.0F ? 1.0 : Math.pow(2.0, (double)(-10.0F * x)) * Math.sin(((double)(x * 10.0F) - 0.75) * (Math.PI * 2.0 / 3.0)) + 1.0)
      );
   }
}
