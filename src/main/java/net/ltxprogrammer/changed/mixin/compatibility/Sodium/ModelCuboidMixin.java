package net.ltxprogrammer.changed.mixin.compatibility.Sodium;

import com.mojang.datafixers.util.Pair;
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import java.util.Map;
import net.caffeinemc.mods.sodium.client.render.immediate.model.ModelCuboid;
import net.ltxprogrammer.changed.extension.sodium.ModelCuboidExtender;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin({ModelCuboid.class})
public abstract class ModelCuboidMixin implements ModelCuboidExtender {
   @Unique
   private Map<Direction, ModelCuboidExtender.UVSet> overrideFaceTexOffs = null;

   @Nullable
   @Override
   public Map<Direction, ModelCuboidExtender.UVSet> getOverrideFaceTexOffs() {
      return this.overrideFaceTexOffs;
   }

   @Override
   public void overrideFaceTexOffs(Map<Direction, Pair<Integer, Integer>> overrides, float texWidth, float texHeight, float sizeX, float sizeY, float sizeZ) {
      if (overrides != null && !overrides.isEmpty()) {
         float scaleU = 1.0F / texWidth;
         float scaleV = 1.0F / texHeight;
         this.overrideFaceTexOffs = new Object2ObjectArrayMap(overrides.size());
         overrides.forEach(
            (faceDir, offsets) -> {
               float oppositeU = 0.0F;
               float oppositeV = 0.0F;
               switch (faceDir) {
                  case NORTH:
                  case SOUTH:
                     oppositeU = (float)((Integer)offsets.getFirst()).intValue() + sizeX;
                     oppositeV = (float)((Integer)offsets.getSecond()).intValue() + sizeY;
                     break;
                  case EAST:
                  case WEST:
                     oppositeU = (float)((Integer)offsets.getFirst()).intValue() + sizeZ;
                     oppositeV = (float)((Integer)offsets.getSecond()).intValue() + sizeY;
                     break;
                  case UP:
                  case DOWN:
                     oppositeU = (float)((Integer)offsets.getFirst()).intValue() + sizeX;
                     oppositeV = (float)((Integer)offsets.getSecond()).intValue() + sizeZ;
               }

               this.overrideFaceTexOffs
                  .put(
                     faceDir.getAxis() == Axis.Y ? faceDir.getOpposite() : faceDir,
                     new ModelCuboidExtender.UVSet(
                        scaleU * (float)((Integer)offsets.getFirst()).intValue(),
                        scaleV * (float)((Integer)offsets.getSecond()).intValue(),
                        scaleU * oppositeU,
                        scaleV * oppositeV
                     )
                  );
            }
         );
      }
   }
}
