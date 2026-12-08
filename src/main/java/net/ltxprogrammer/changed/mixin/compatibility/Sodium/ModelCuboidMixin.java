package net.ltxprogrammer.changed.mixin.compatibility.Sodium;

import com.mojang.datafixers.util.Pair;
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import java.util.Map;
import net.caffeinemc.mods.sodium.client.render.immediate.model.ModelCuboid;
import net.ltxprogrammer.changed.extension.sodium.ModelCuboidExtender;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin(
   value = {ModelCuboid.class},
   remap = false
)
public abstract class ModelCuboidMixin implements ModelCuboidExtender {
   @Shadow
   @Final
   public long[] textures;

   @Shadow
   private static void writeTexCoords(long[] textures, int faceIndex, float u1, float v1, float u2, float v2) {
   }

   @Shadow
   private static int getFaceIndex(Direction dir) {
      return 0;
   }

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

               Direction targetDir = faceDir.getAxis() == Axis.Y ? faceDir.getOpposite() : faceDir;
               float u0 = scaleU * (float)((Integer)offsets.getFirst()).intValue();
               float v0 = scaleV * (float)((Integer)offsets.getSecond()).intValue();
               float u1 = scaleU * oppositeU;
               float v1 = scaleV * oppositeV;
               this.overrideFaceTexOffs.put(targetDir, new ModelCuboidExtender.UVSet(u0, v0, u1, v1));
               if (this.textures != null) {
                  writeTexCoords(this.textures, getFaceIndex(targetDir), u0, v0, u1, v1);
               }
            }
         );
      }
   }
}
