package net.ltxprogrammer.changed.mixin.render;

import com.mojang.datafixers.util.Pair;
import java.util.Map;
import java.util.Set;
import net.ltxprogrammer.changed.client.CubeExtender;
import net.ltxprogrammer.changed.util.Cacheable;
import net.minecraft.client.model.geom.ModelPart.Cube;
import net.minecraft.client.model.geom.ModelPart.Polygon;
import net.minecraft.client.model.geom.ModelPart.Vertex;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.util.RandomSource;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin({Cube.class})
public abstract class CubeMixin implements CubeExtender {
   @Shadow
   @Final
   private Polygon[] polygons;
   @Shadow
   @Final
   public float minX;
   @Shadow
   @Final
   public float minY;
   @Shadow
   @Final
   public float minZ;
   @Shadow
   @Final
   public float maxX;
   @Shadow
   @Final
   public float maxY;
   @Shadow
   @Final
   public float maxZ;
   @Unique
   private Cacheable<Vector3f> visualMin;
   @Unique
   private Cacheable<Vector3f> visualMax;
   @Unique
   private static final Vertex NULL_VERTEX = new Vertex(0.0F, 0.0F, 0.0F, 0.0F, 0.0F);

   @Override
   public Vector3f getVisualMin() {
      if (this.visualMin == null) {
         this.visualMin = Cacheable.of(() -> {
            Vector3f min = null;

            for (Polygon polygon : this.polygons) {
               for (Vertex vertex : polygon.vertices) {
                  if (min == null) {
                     min = new Vector3f(vertex.pos);
                  } else {
                     min.x = Math.min(min.x, vertex.pos.x);
                     min.y = Math.min(min.y, vertex.pos.y);
                     min.z = Math.min(min.z, vertex.pos.z);
                  }
               }
            }

            return min;
         });
      }

      return this.visualMin.get();
   }

   @Override
   public Vector3f getVisualMax() {
      if (this.visualMax == null) {
         this.visualMax = Cacheable.of(() -> {
            Vector3f max = null;

            for (Polygon polygon : this.polygons) {
               for (Vertex vertex : polygon.vertices) {
                  if (max == null) {
                     max = new Vector3f(vertex.pos);
                  } else {
                     max.x = Math.max(max.x, vertex.pos.x);
                     max.y = Math.max(max.y, vertex.pos.y);
                     max.z = Math.max(max.z, vertex.pos.z);
                  }
               }
            }

            return max;
         });
      }

      return this.visualMax.get();
   }

   @Unique
   private Polygon getFaceFromDirection(Direction dir) {
      Vector3f step = dir.getAxis() == Axis.Y ? dir.getOpposite().step() : dir.step();

      for (Polygon polygon : this.polygons) {
         if (polygon.normal.dot(step) >= 0.95F) {
            return polygon;
         }
      }

      return null;
   }

   @Override
   public void copyUVStarts(Set<Pair<Direction, Direction>> directions) {
      for (Pair<Direction, Direction> copy : directions) {
         Direction fromDir = (Direction)copy.getFirst();
         Direction toDir = (Direction)copy.getSecond();
         if (fromDir != toDir) {
            Polygon from = this.getFaceFromDirection(fromDir);
            Polygon to = this.getFaceFromDirection(toDir);
            if (from != to && from != null && to != null) {
               for (int i = 0; i < from.vertices.length && i < to.vertices.length; i++) {
                  Vertex fromVtx = from.vertices[i];
                  Vertex toVtx = to.vertices[i];
                  to.vertices[i] = new Vertex(toVtx.pos, fromVtx.u, fromVtx.v);
               }
            }
         }
      }
   }

   @Override
   public void overrideFaceTexOffs(Map<Direction, Pair<Integer, Integer>> overrides, float texWidth, float texHeight) {
      float f = 0.0F / texWidth;
      float f1 = 0.0F / texHeight;
      overrides.forEach(
         (faceDir, offsets) -> {
            Polygon face = this.getFaceFromDirection(faceDir);
            if (face != null) {
               int oppositeU = 0;
               int oppositeV = 0;
               switch (faceDir) {
                  case NORTH:
                  case SOUTH:
                     oppositeU = (Integer)offsets.getFirst() + (int)(this.maxX - this.minX);
                     oppositeV = (Integer)offsets.getSecond() + (int)(this.maxY - this.minY);
                     break;
                  case EAST:
                  case WEST:
                     oppositeU = (Integer)offsets.getFirst() + (int)(this.maxZ - this.minZ);
                     oppositeV = (Integer)offsets.getSecond() + (int)(this.maxY - this.minY);
                     break;
                  case UP:
                  case DOWN:
                     oppositeU = (Integer)offsets.getFirst() + (int)(this.maxX - this.minX);
                     oppositeV = (Integer)offsets.getSecond() + (int)(this.maxZ - this.minZ);
               }

               face.vertices[0] = face.vertices[0]
                  .remap((float)oppositeU / texWidth - f, (float)((Integer)offsets.getSecond()).intValue() / texHeight + f1);
               face.vertices[1] = face.vertices[1]
                  .remap((float)((Integer)offsets.getFirst()).intValue() / texWidth + f, (float)((Integer)offsets.getSecond()).intValue() / texHeight + f1);
               face.vertices[2] = face.vertices[2]
                  .remap((float)((Integer)offsets.getFirst()).intValue() / texWidth + f, (float)oppositeV / texHeight - f1);
               face.vertices[3] = face.vertices[3].remap((float)oppositeU / texWidth - f, (float)oppositeV / texHeight - f1);
            }
         }
      );
   }

   @Override
   public Polygon[] getPolygons() {
      return this.polygons;
   }

   @Override
   public Polygon getRandomPolygonWeighted(RandomSource random) {
      float[] weights = new float[this.polygons.length];
      float totalWeight = 0.0F;

      for (int i = 0; i < this.polygons.length; i++) {
         Polygon polygon = this.polygons[i];
         Vector3f min = null;
         Vector3f max = null;

         for (Vertex vertex : polygon.vertices) {
            if (min == null) {
               min = new Vector3f(vertex.pos);
            }

            if (max == null) {
               max = new Vector3f(vertex.pos);
            }

            min.x = Math.min(min.x, vertex.pos.x);
            min.y = Math.min(min.y, vertex.pos.y);
            min.z = Math.min(min.z, vertex.pos.z);
            max.x = Math.max(max.x, vertex.pos.x);
            max.y = Math.max(max.y, vertex.pos.y);
            max.z = Math.max(max.z, vertex.pos.z);
         }

         if (min == null) {
            weights[i] = 0.0F;
         } else {
            if (max.x == min.x) {
               weights[i] = Math.abs((max.y - min.y) * (max.z - min.z));
            } else if (max.y == min.y) {
               weights[i] = Math.abs((max.x - min.x) * (max.z - min.z));
            } else {
               weights[i] = Math.abs((max.x - min.x) * (max.y - min.y));
            }

            totalWeight += weights[i];
         }
      }

      Polygon polygon = null;
      float chosenPolygon = random.nextFloat() * totalWeight;

      for (int i = 0; i < this.polygons.length; i++) {
         if (!(weights[i] <= 0.0F) && !((chosenPolygon -= weights[i]) > 0.0F)) {
            return this.polygons[i];
         }
      }

      throw new IndexOutOfBoundsException();
   }
}
