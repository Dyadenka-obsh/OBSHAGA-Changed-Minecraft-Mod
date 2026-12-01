package net.ltxprogrammer.changed.util;

public class KeyStateTracker {
   private boolean isDown;
   private boolean isDownO;
   private int flips;

   public KeyStateTracker(boolean initialState) {
      this.isDown = initialState;
      this.isDownO = initialState;
   }

   public KeyStateTracker() {
      this(false);
   }

   public void copyFrom(KeyStateTracker other) {
      this.isDown = other.isDown;
      this.isDownO = other.isDownO;
      this.flips = other.flips;
   }

   public void reset(boolean initialState) {
      this.isDown = initialState;
      this.isDownO = initialState;
      this.flips = 0;
   }

   public boolean isEffectivelyDown() {
      return (this.flips + (this.isDown ? 1 : 0)) % 2 == 1;
   }

   public int getFlipCount() {
      return this.flips;
   }

   public boolean queueKeyState(boolean isDown) {
      if (this.isEffectivelyDown() == isDown) {
         return false;
      } else {
         this.flips++;
         return true;
      }
   }

   public int handleStateUpdates(KeyStateTracker.KeyStateConsumer consumer) {
      int handleCount = 0;

      do {
         if (this.flips > 0) {
            this.flips--;
            this.isDown = !this.isDown;
         }

         consumer.accept(this.isDown, this.isDownO, handleCount == 0);
         handleCount++;
         this.isDownO = this.isDown;
      } while (this.flips > 0);

      return handleCount;
   }

   public interface KeyStateConsumer {
      void accept(boolean var1, boolean var2, boolean var3);
   }
}
