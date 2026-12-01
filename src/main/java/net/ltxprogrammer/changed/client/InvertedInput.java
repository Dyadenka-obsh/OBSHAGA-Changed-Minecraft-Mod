package net.ltxprogrammer.changed.client;

import net.minecraft.client.player.Input;
import net.minecraft.world.phys.Vec2;

public class InvertedInput extends Input {
   public final Input wrappedInput;

   public InvertedInput(Input wrappedInput) {
      this.wrappedInput = wrappedInput;
   }

   public void tick(boolean movingSlowly, float sneakSpeed) {
      super.tick(movingSlowly, sneakSpeed);
      this.wrappedInput.tick(movingSlowly, sneakSpeed);
      this.down = this.wrappedInput.up;
      this.up = this.wrappedInput.down;
      this.left = this.wrappedInput.right;
      this.right = this.wrappedInput.left;
      this.forwardImpulse = -this.wrappedInput.forwardImpulse;
      this.leftImpulse = -this.wrappedInput.leftImpulse;
      this.jumping = this.wrappedInput.jumping;
      this.shiftKeyDown = this.wrappedInput.shiftKeyDown;
   }

   public Vec2 getMoveVector() {
      return super.getMoveVector().scale(-1.0F);
   }
}
