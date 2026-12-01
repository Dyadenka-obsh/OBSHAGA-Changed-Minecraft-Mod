package net.ltxprogrammer.changed.world.features.structures.facility;

import java.util.Stack;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure.GenerationContext;

public class FacilityGenerationStack {
   private final Stack<ConfiguredFacilityPiece> stack;
   private final BoundingBox parentPieceBoundingBox;
   private final GenerationContext context;
   private final int depthRemaining;

   public FacilityGenerationStack(Stack<ConfiguredFacilityPiece> stack, BoundingBox parentPieceBoundingBox, GenerationContext context, int depthRemaining) {
      this.stack = stack;
      this.parentPieceBoundingBox = parentPieceBoundingBox;
      this.context = context;
      this.depthRemaining = depthRemaining;
   }

   public Stream<ConfiguredFacilityPiece> stream() {
      return this.stack.stream();
   }

   public ConfiguredFacilityPiece getParent() {
      return this.stack.peek();
   }

   public BoundingBox getParentPieceBoundingBox() {
      return this.parentPieceBoundingBox;
   }

   public ChunkGenerator getChunkGenerator() {
      return this.context.chunkGenerator();
   }

   public GenerationContext getContext() {
      return this.context;
   }

   public int sequentialMatch(Predicate<ConfiguredFacilityPiece> predicate) {
      for (int i = this.stack.size() - 1; i >= 0; i--) {
         if (!predicate.test(this.stack.elementAt(i))) {
            return this.stack.size() - (i + 1);
         }
      }

      return this.stack.size();
   }

   public int getDepthRemaining() {
      return this.depthRemaining;
   }
}
