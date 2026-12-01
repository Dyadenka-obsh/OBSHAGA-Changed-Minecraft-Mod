package net.ltxprogrammer.changed.world;

import net.minecraft.world.level.chunk.PalettedContainer.CountConsumer;

public class LatexCoverCounter implements CountConsumer<LatexCoverState> {
   public int nonEmptyBlockCount;
   public int tickingLatexCoverCount;

   @Override
   public void accept(LatexCoverState state, int count) {
      if (state.isPresent()) {
         this.nonEmptyBlockCount += count;
         if (state.isRandomlyTicking()) {
            this.tickingLatexCoverCount += count;
         }
      }
   }
}
