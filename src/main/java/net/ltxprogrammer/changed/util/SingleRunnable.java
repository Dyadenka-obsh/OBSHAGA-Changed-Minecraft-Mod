package net.ltxprogrammer.changed.util;

public class SingleRunnable implements Runnable {
   boolean check = false;
   protected final Runnable fn;

   public SingleRunnable(Runnable fn) {
      this.fn = fn;
   }

   @Override
   public void run() {
      if (!this.check) {
         this.check = true;
         this.fn.run();
      }
   }
}
