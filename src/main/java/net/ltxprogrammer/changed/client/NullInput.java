package net.ltxprogrammer.changed.client;

import net.minecraft.client.player.Input;
import net.minecraft.world.phys.Vec2;
import org.jetbrains.annotations.NotNull;

public class NullInput extends Input {
   public void tick(boolean movingSlowly, float sneakSpeed) {
      super.tick(movingSlowly, sneakSpeed);
      this.leftImpulse = 0.0F;
      this.forwardImpulse = 0.0F;
      this.up = false;
      this.down = false;
      this.left = false;
      this.right = false;
      this.jumping = false;
      this.shiftKeyDown = false;
   }

   @NotNull
   public Vec2 getMoveVector() {
      return Vec2.ZERO;
   }

   public boolean hasForwardImpulse() {
      return false;
   }
}
