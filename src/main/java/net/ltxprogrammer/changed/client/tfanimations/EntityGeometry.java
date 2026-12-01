package net.ltxprogrammer.changed.client.tfanimations;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.datafixers.util.Pair;
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.Consumer;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.ltxprogrammer.changed.client.CubeExtender;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Rotation;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.joml.Vector4f;

public class EntityGeometry {
   public float x;
   public float y;
   public float z;
   public float xRot;
   public float yRot;
   public float zRot;
   public boolean visible = true;
   public final ObjectArrayList<EntityGeometry.Cube> cubes = new ObjectArrayList();
   public final Object2ObjectArrayMap<String, EntityGeometry> children = new Object2ObjectArrayMap();

   public static boolean isSkeletonName(String name) {
      return name.matches(".*_r[0-9]+$");
   }

   public static boolean isSkeletonName(String hint, String name) {
      return name.startsWith(hint + "_") && isSkeletonName(name);
   }

   public EntityGeometry() {
   }

   public EntityGeometry(List<EntityGeometry.Cube> cubes, Map<String, EntityGeometry> children) {
      this.cubes.addAll(cubes);
      this.children.putAll(children);
   }

   public EntityGeometry(EntityGeometry copyFrom) {
      this(copyFrom, null);
   }

   public EntityGeometry(EntityGeometry copyFrom, @Nullable Predicate<EntityGeometry> includeChild) {
      this.x = copyFrom.x;
      this.y = copyFrom.y;
      this.z = copyFrom.z;
      this.xRot = copyFrom.xRot;
      this.yRot = copyFrom.yRot;
      this.zRot = copyFrom.zRot;
      this.visible = copyFrom.visible;
      copyFrom.cubes.forEach(cube -> this.cubes.add(new EntityGeometry.Cube(cube)));
      copyFrom.children.forEach((name, modelPart) -> {
         if (includeChild == null || includeChild.test(modelPart)) {
            this.children.put(name, new EntityGeometry(modelPart, includeChild));
         }
      });
   }

   @Override
   public String toString() {
      return String.format("EntityGeometry[%d cubes] { %d children }", this.cubes.size(), this.children.size());
   }

   public EntityGeometry(ModelPart copyFrom) {
      this(copyFrom, null);
   }

   public EntityGeometry(ModelPart copyFrom, @Nullable Predicate<ModelPart> includeChild) {
      this.x = copyFrom.x;
      this.y = copyFrom.y;
      this.z = copyFrom.z;
      this.xRot = copyFrom.xRot;
      this.yRot = copyFrom.yRot;
      this.zRot = copyFrom.zRot;
      copyFrom.cubes.forEach(cube -> this.cubes.add(new EntityGeometry.Cube(cube)));
      copyFrom.children.forEach((name, modelPart) -> {
         if (includeChild == null || includeChild.test(modelPart)) {
            this.children.put(name, new EntityGeometry(modelPart, includeChild));
         }
      });
   }

   public void visit(Consumer<? super EntityGeometry> visitor) {
      visitor.accept(this);
      this.children.values().forEach(visitor);
   }

   public PartPose storePose() {
      return PartPose.offsetAndRotation(this.x, this.y, this.z, this.xRot, this.yRot, this.zRot);
   }

   public void loadPose(PartPose pose) {
      this.x = pose.x;
      this.y = pose.y;
      this.z = pose.z;
      this.xRot = pose.xRot;
      this.yRot = pose.yRot;
      this.zRot = pose.zRot;
   }

   public void copyPoseFrom(EntityGeometry part) {
      this.xRot = part.xRot;
      this.yRot = part.yRot;
      this.zRot = part.zRot;
      this.x = part.x;
      this.y = part.y;
      this.z = part.z;
   }

   public void copyPoseTreeFrom(EntityGeometry part) {
      this.copyPoseFrom(part);
      ObjectIterator var2 = part.children.entrySet().iterator();

      while (var2.hasNext()) {
         Entry<String, EntityGeometry> child = (Entry<String, EntityGeometry>)var2.next();
         if (this.hasChild(child.getKey())) {
            this.getChild(child.getKey()).copyPoseTreeFrom(child.getValue());
         }
      }
   }

   public void copyPoseFrom(ModelPart part) {
      this.xRot = part.xRot;
      this.yRot = part.yRot;
      this.zRot = part.zRot;
      this.x = part.x;
      this.y = part.y;
      this.z = part.z;
   }

   public boolean hasChild(String name) {
      return this.children.containsKey(name);
   }

   public EntityGeometry getChild(String name) {
      EntityGeometry part = (EntityGeometry)this.children.get(name);
      if (part == null) {
         throw new NoSuchElementException("Can't find part " + name);
      } else {
         return part;
      }
   }

   public void setPos(float x, float y, float z) {
      this.x = x;
      this.y = y;
      this.z = z;
   }

   public void setRotation(float xRot, float yRot, float zRot) {
      this.xRot = xRot;
      this.yRot = yRot;
      this.zRot = zRot;
   }

   public void render(PoseStack poseStack, VertexConsumer vertexConsumer, int overlay, int lightCoords) {
      this.render(poseStack, vertexConsumer, overlay, lightCoords, 1.0F, 1.0F, 1.0F, 1.0F);
   }

   public void render(PoseStack poseStack, VertexConsumer vertexConsumer, int overlay, int lightCoords, float red, float green, float blue, float alpha) {
      if (this.visible && (!this.cubes.isEmpty() || !this.children.isEmpty())) {
         poseStack.pushPose();
         this.translateAndRotate(poseStack);
         this.compile(poseStack.last(), vertexConsumer, overlay, lightCoords, red, green, blue, alpha);
         ObjectIterator var9 = this.children.values().iterator();

         while (var9.hasNext()) {
            EntityGeometry part = (EntityGeometry)var9.next();
            part.render(poseStack, vertexConsumer, overlay, lightCoords, red, green, blue, alpha);
         }

         poseStack.popPose();
      }
   }

   public void translateAndRotate(PoseStack poseStack) {
      poseStack.translate(this.x / 16.0F, this.y / 16.0F, this.z / 16.0F);
      if (this.xRot != 0.0F || this.yRot != 0.0F || this.zRot != 0.0F) {
         poseStack.mulPose(new Quaternionf().rotationZYX(this.zRot, this.yRot, this.xRot));
      }
   }

   private void compile(Pose pose, VertexConsumer vertexConsumer, int overlay, int lightCoords, float red, float green, float blue, float alpha) {
      ObjectListIterator var9 = this.cubes.iterator();

      while (var9.hasNext()) {
         EntityGeometry.Cube cube = (EntityGeometry.Cube)var9.next();
         cube.compile(pose, vertexConsumer, overlay, lightCoords, red, green, blue, alpha);
      }
   }

   public EntityGeometry offsetSize(float x, float y, float z) {
      this.visit(part -> {
         ObjectListIterator var4 = part.cubes.iterator();

         while (var4.hasNext()) {
            EntityGeometry.Cube cube = (EntityGeometry.Cube)var4.next();
            cube.offsetSize(x, y, z);
         }
      });
      return this;
   }

   public EntityGeometry move(float x, float y, float z) {
      this.x += x;
      this.y += y;
      this.z += z;
      return this;
   }

   public EntityGeometry collapseSimple() {
      this.children.forEach((name, part) -> part.collapseSimple());

      boolean collapsed;
      do {
         collapsed = false;

         for (String childName : Set.copyOf(this.children.keySet())) {
            EntityGeometry childPart = (EntityGeometry)this.children.get(childName);
            if (isSkeletonName(childName) && childPart.xRot == 0.0F && childPart.yRot == 0.0F && childPart.zRot == 0.0F) {
               childPart.cubes.forEach(cube -> this.cubes.add(cube.move(childPart.x, childPart.y, childPart.z)));
               childPart.children.forEach((name, part) -> this.children.put(childName + "/" + name, part.move(childPart.x, childPart.y, childPart.z)));
               this.children.remove(childName);
               collapsed = true;
            }
         }
      } while (collapsed);

      return this;
   }

   public EntityGeometry embedPositioning() {
      this.xRot = 0.0F;
      this.yRot = 0.0F;
      this.zRot = 0.0F;
      ObjectListIterator var1 = this.cubes.iterator();

      while (var1.hasNext()) {
         EntityGeometry.Cube cube = (EntityGeometry.Cube)var1.next();
         cube.move(this.x, this.y, this.z);
      }

      ObjectIterator var3 = this.children.values().iterator();

      while (var3.hasNext()) {
         EntityGeometry child = (EntityGeometry)var3.next();
         child.x = child.x + this.x;
         child.y = child.y + this.y;
         child.z = child.z + this.z;
      }

      this.x = 0.0F;
      this.y = 0.0F;
      this.z = 0.0F;
      this.children.forEach((name, part) -> part.embedPositioning());
      return this;
   }

   public static class Cube {
      public EntityGeometry.Polygon[] polygons;

      public Cube(EntityGeometry.Polygon[] copyPolys) {
         this.polygons = new EntityGeometry.Polygon[copyPolys.length];
         int i = 0;

         for (EntityGeometry.Polygon poly : copyPolys) {
            this.polygons[i++] = new EntityGeometry.Polygon(poly);
         }
      }

      public Cube(EntityGeometry.Cube copyFrom) {
         EntityGeometry.Polygon[] copyPolys = copyFrom.polygons;
         this.polygons = new EntityGeometry.Polygon[copyPolys.length];
         int i = 0;

         for (EntityGeometry.Polygon poly : copyPolys) {
            this.polygons[i++] = new EntityGeometry.Polygon(poly);
         }
      }

      public Cube(net.minecraft.client.model.geom.ModelPart.Cube copyFrom) {
         net.minecraft.client.model.geom.ModelPart.Polygon[] copyPolys = ((CubeExtender)copyFrom).getPolygons();
         this.polygons = new EntityGeometry.Polygon[copyPolys.length];
         int i = 0;

         for (net.minecraft.client.model.geom.ModelPart.Polygon poly : copyPolys) {
            this.polygons[i++] = new EntityGeometry.Polygon(poly);
         }
      }

      @Override
      public String toString() {
         Vector3f min = this.getMin();
         Vector3f max = this.getMax();
         Vector3f size = new Vector3f();
         max.sub(min, size);
         return String.format("Cube[%f,%f,%f] {%.2f,%.2f,%.2f -> %.2f,%.2f,%.2f}", size.x, size.y, size.z, min.x, min.y, min.z, max.x, max.y, max.z);
      }

      @Nullable
      public EntityGeometry.Polygon getFace(Direction normal) {
         for (EntityGeometry.Polygon poly : this.polygons) {
            if (poly.normal.dot(normal.step()) >= 0.95F) {
               return poly;
            }
         }

         return null;
      }

      public void putFace(EntityGeometry.Polygon polygon) {
         for (int i = 0; i < this.polygons.length; i++) {
            if (this.polygons[i].normal.dot(polygon.normal) >= 0.95F) {
               this.polygons[i] = polygon;
               return;
            }
         }
      }

      public void removeFace(Direction normal) {
         for (int i = 0; i < this.polygons.length; i++) {
            if (this.polygons[i].normal.dot(normal.step()) >= 0.95F) {
               EntityGeometry.Polygon[] replacement = new EntityGeometry.Polygon[this.polygons.length - 1];

               for (int x = 0; x < replacement.length; x++) {
                  replacement[x] = this.polygons[x < i ? x : x + 1];
               }

               this.polygons = replacement;
               return;
            }
         }
      }

      public EntityGeometry.Cube clampToFit(EntityGeometry.Cube clampBy) {
         return this.clampToFit(clampBy, this);
      }

      public EntityGeometry.Cube clampToFit(EntityGeometry.Cube clampBy, EntityGeometry.Cube dest) {
         return this.clampToFit(clampBy.getMin(), clampBy.getMax(), this);
      }

      public EntityGeometry.Cube clampToFit(Vector3fc clampMin, Vector3fc clampMax) {
         return this.clampToFit(clampMin, clampMax, this);
      }

      public EntityGeometry.Cube clampToFit(Vector3fc clampMin, Vector3fc clampMax, EntityGeometry.Cube dest) {
         Vector3f thisMin = this.getMin();
         Vector3f thisMax = this.getMax();
         Vector3f thisSize = new Vector3f();
         Vector3f thisCenter = new Vector3f();
         thisMax.sub(thisMin, thisSize);
         thisSize.mul(0.5F, thisCenter).add(thisMin);
         Vector3f sizeClamp = new Vector3f();
         clampMax.sub(clampMin, sizeClamp);
         EntityGeometry.Cube result = this.clampToFitSize(sizeClamp, dest);
         Vector3f resultSize = new Vector3f();
         Vector3f resultCenter = new Vector3f();
         result.getMax().sub(result.getMin(), resultSize);
         resultSize.mul(0.5F, resultCenter).add(result.getMin());
         Vector3f clampCenter = new Vector3f();
         clampMax.add(clampMin, clampCenter).mul(0.5F);
         Vector3f wantedMovement = new Vector3f();
         clampCenter.sub(resultCenter, wantedMovement);
         Vector3f allowedMovement = new Vector3f();
         thisSize.sub(resultSize, allowedMovement).mul(0.5F);
         Vector3f appliedMovement = new Vector3f(
            Mth.clamp(wantedMovement.x, -allowedMovement.x, allowedMovement.x),
            Mth.clamp(wantedMovement.y, -allowedMovement.y, allowedMovement.y),
            Mth.clamp(wantedMovement.z, -allowedMovement.z, allowedMovement.z)
         );
         return result.move(appliedMovement);
      }

      public EntityGeometry.Cube clampToFitSize(Vector3fc sizeClamp) {
         return this.clampToFitSize(sizeClamp, this);
      }

      public EntityGeometry.Cube clampToFitSize(Vector3fc sizeClamp, EntityGeometry.Cube dest) {
         Vector3f thisMin = this.getMin();
         Vector3f thisMax = this.getMax();
         Vector3f thisSize = new Vector3f();
         Vector3f thisCenter = new Vector3f();
         thisMax.sub(thisMin, thisSize);
         thisSize.mul(0.5F, thisCenter).add(thisMin);
         Vector3f deltaSize = new Vector3f();
         sizeClamp.sub(thisSize, deltaSize);
         deltaSize.set(Math.min(deltaSize.x, 0.0F), Math.min(deltaSize.y, 0.0F), Math.min(deltaSize.z, 0.0F));
         Vector3f scalarSize = new Vector3f();
         sizeClamp.div(thisSize, scalarSize);
         scalarSize.set(Math.min(scalarSize.x, 1.0F), Math.min(scalarSize.y, 1.0F), Math.min(scalarSize.z, 1.0F));

         for (Direction normal : Direction.values()) {
            EntityGeometry.Polygon thisFace = this.getFace(normal);
            EntityGeometry.Polygon destFace = dest.getFace(normal);
            if (thisFace != null && destFace != null) {
               float minU = Float.MAX_VALUE;
               float maxU = -Float.MAX_VALUE;
               float minV = Float.MAX_VALUE;
               float maxV = -Float.MAX_VALUE;

               for (int i = 0; i < thisFace.vertices.length; i++) {
                  if (thisFace.vertices[i].u < minU) {
                     minU = thisFace.vertices[i].u;
                  }

                  if (thisFace.vertices[i].v < minV) {
                     minV = thisFace.vertices[i].v;
                  }

                  if (thisFace.vertices[i].u > maxU) {
                     maxU = thisFace.vertices[i].u;
                  }

                  if (thisFace.vertices[i].v > maxV) {
                     maxV = thisFace.vertices[i].v;
                  }
               }

               float avgU = (minU + maxU) * 0.5F;
               float avgV = (minV + maxV) * 0.5F;

               for (int i = 0; i < thisFace.vertices.length; i++) {
                  destFace.vertices[i].pos.x = thisCenter.x + (thisFace.vertices[i].pos.x - thisCenter.x) * scalarSize.x;
                  destFace.vertices[i].pos.y = thisCenter.y + (thisFace.vertices[i].pos.y - thisCenter.y) * scalarSize.y;
                  destFace.vertices[i].pos.z = thisCenter.z + (thisFace.vertices[i].pos.z - thisCenter.z) * scalarSize.z;
                  float su;
                  float sv;
                  switch (normal) {
                     case NORTH:
                     case SOUTH:
                        su = scalarSize.x;
                        sv = scalarSize.y;
                        break;
                     case EAST:
                     case WEST:
                        su = scalarSize.z;
                        sv = scalarSize.y;
                        break;
                     case UP:
                     case DOWN:
                        su = scalarSize.x;
                        sv = scalarSize.z;
                        break;
                     default:
                        su = 0.0F;
                        sv = 0.0F;
                  }

                  destFace.vertices[i].u = avgU + (thisFace.vertices[i].u - avgU) * su;
                  destFace.vertices[i].v = avgV + (thisFace.vertices[i].v - avgV) * sv;
               }
            }
         }

         return dest;
      }

      public EntityGeometry.Cube scale(float x, float y, float z) {
         return this.scale(x, y, z, this);
      }

      public EntityGeometry.Cube scale(float x, float y, float z, EntityGeometry.Cube dest) {
         for (Direction normal : Direction.values()) {
            EntityGeometry.Polygon thisFace = this.getFace(normal);
            EntityGeometry.Polygon destFace = dest.getFace(normal);
            if (thisFace != null && destFace != null) {
               for (int i = 0; i < thisFace.vertices.length; i++) {
                  destFace.vertices[i].pos.x = thisFace.vertices[i].pos.x * x;
                  destFace.vertices[i].pos.y = thisFace.vertices[i].pos.y * y;
                  destFace.vertices[i].pos.z = thisFace.vertices[i].pos.z * z;
               }
            }
         }

         return dest;
      }

      public EntityGeometry.Cube offsetSize(float x, float y, float z) {
         return this.offsetSize(x, y, z, this);
      }

      public EntityGeometry.Cube offsetSize(float x, float y, float z, EntityGeometry.Cube dest) {
         Vector3f thisMin = this.getMin();
         Vector3f thisMax = this.getMax();
         Vector3f thisSize = new Vector3f();
         Vector3f thisCenter = new Vector3f();
         thisMax.sub(thisMin, thisSize);
         thisSize.mul(0.5F, thisCenter).add(thisMin);

         for (Direction normal : Direction.values()) {
            EntityGeometry.Polygon thisFace = this.getFace(normal);
            EntityGeometry.Polygon destFace = dest.getFace(normal);
            if (thisFace != null && destFace != null) {
               for (int i = 0; i < thisFace.vertices.length; i++) {
                  destFace.vertices[i].pos.x = thisFace.vertices[i].pos.x + (thisFace.vertices[i].pos.x < thisCenter.x ? -x : x);
                  destFace.vertices[i].pos.y = thisFace.vertices[i].pos.y + (thisFace.vertices[i].pos.y < thisCenter.y ? -y : y);
                  destFace.vertices[i].pos.z = thisFace.vertices[i].pos.z + (thisFace.vertices[i].pos.z < thisCenter.z ? -z : z);
               }
            }
         }

         return dest;
      }

      public EntityGeometry.Cube move(Vector3fc delta) {
         return this.move(delta.x(), delta.y(), delta.z(), this);
      }

      public EntityGeometry.Cube move(Vector3fc delta, EntityGeometry.Cube dest) {
         return this.move(delta.x(), delta.y(), delta.z(), dest);
      }

      public EntityGeometry.Cube move(float x, float y, float z) {
         return this.move(x, y, z, this);
      }

      public EntityGeometry.Cube move(float x, float y, float z, EntityGeometry.Cube dest) {
         for (Direction normal : Direction.values()) {
            EntityGeometry.Polygon thisFace = this.getFace(normal);
            EntityGeometry.Polygon destFace = dest.getFace(normal);
            if (thisFace != null && destFace != null) {
               thisFace.move(x, y, z, destFace);
            }
         }

         return dest;
      }

      public EntityGeometry.Cube growFace(@NotNull Direction targetFace, float offset) {
         for (Direction normal : Direction.values()) {
            if (normal != targetFace.getOpposite()) {
               EntityGeometry.Polygon face = this.getFace(normal);
               if (face != null) {
                  if (normal == targetFace) {
                     face.move(targetFace.step().mul(offset));
                  } else {
                     EntityGeometry.Polygon.Edge edge = EntityGeometry.Polygon.Edge.fromFaceAndDirection(normal, targetFace);
                     if (edge != null) {
                        face.growEdge(edge, offset);
                     }
                  }
               }
            }
         }

         return this;
      }

      public EntityGeometry.Cube shrinkFace(@NotNull Direction targetFace, float offset) {
         return this.growFace(targetFace, -offset);
      }

      public Pair<EntityGeometry.Cube, EntityGeometry.Cube> splitOnAxis(@NotNull Axis onAxis) {
         return this.splitOnAxis(onAxis, 0.5F);
      }

      public Pair<EntityGeometry.Cube, EntityGeometry.Cube> splitOnAxis(@NotNull Axis onAxis, float distribution) {
         Vector3f thisMin = this.getMin();
         Vector3f thisMax = this.getMax();
         Vector3f thisSize = new Vector3f();
         thisMax.sub(thisMin, thisSize);
         Vector3f deltaPositionFirst = new Vector3f();
         thisSize.mul(1.0F - distribution, deltaPositionFirst);
         Vector3f deltaPositionSecond = new Vector3f();
         thisSize.mul(distribution, deltaPositionSecond);
         EntityGeometry.Cube copyFirst = new EntityGeometry.Cube(this);
         EntityGeometry.Cube copySecond = new EntityGeometry.Cube(this);
         Direction dirFirst = Direction.fromAxisAndDirection(onAxis, AxisDirection.POSITIVE);
         Direction dirSecond = Direction.fromAxisAndDirection(onAxis, AxisDirection.NEGATIVE);
         copyFirst.shrinkFace(dirFirst, (float)onAxis.choose((double)deltaPositionFirst.x, (double)deltaPositionFirst.y, (double)deltaPositionFirst.z));
         copySecond.shrinkFace(dirSecond, (float)onAxis.choose((double)deltaPositionSecond.x, (double)deltaPositionSecond.y, (double)deltaPositionSecond.z));
         return Pair.of(copyFirst, copySecond);
      }

      public List<EntityGeometry.Cube> segment(List<EntityGeometry.Cube> toMatch) {
         return this.segment(toMatch, new ArrayList<>(toMatch.size()));
      }

      public List<EntityGeometry.Cube> segment(List<EntityGeometry.Cube> toMatch, List<EntityGeometry.Cube> output) {
         if (toMatch.size() == 1) {
            output.add(new EntityGeometry.Cube(this));
         }

         SplittingSource splittingCubes = SplittingSource.forCube(this, (t, u) -> {
         });
         return segment(splittingCubes, toMatch, new ArrayList<>(toMatch.size()));
      }

      public static List<EntityGeometry.Cube> segment(SplittingSource splittingCubes, List<EntityGeometry.Cube> toMatch) {
         return segment(splittingCubes, toMatch, new ArrayList<>(toMatch.size()));
      }

      public static List<EntityGeometry.Cube> segment(SplittingSource splittingCubes, List<EntityGeometry.Cube> toMatch, List<EntityGeometry.Cube> output) {
         for (int i = 0; i < toMatch.size(); i++) {
            EntityGeometry.Cube match = toMatch.get(i);
            int myIndex = i;
            output.add(splittingCubes.splitFor(match.getMin(), match.getMax(), (oldCube, newCube) -> output.set(myIndex, newCube)));
         }

         return output;
      }

      public static List<EntityGeometry.Cube.SegmentCompute> segmentDeferred(Set<EntityGeometry.Cube> availableSpace, List<EntityGeometry.Cube> toMatch) {
         return segmentDeferred(availableSpace, toMatch, new ArrayList<>(toMatch.size()));
      }

      public static List<EntityGeometry.Cube.SegmentCompute> segmentDeferred(
         Set<EntityGeometry.Cube> availableSpace, List<EntityGeometry.Cube> toMatch, List<EntityGeometry.Cube.SegmentCompute> output
      ) {
         return output;
      }

      public Vector3f getMin() {
         float minX = Float.MAX_VALUE;
         float minY = Float.MAX_VALUE;
         float minZ = Float.MAX_VALUE;

         for (EntityGeometry.Polygon poly : this.polygons) {
            for (EntityGeometry.Vertex vert : poly.vertices) {
               if (vert.pos.x < minX) {
                  minX = vert.pos.x;
               }

               if (vert.pos.y < minY) {
                  minY = vert.pos.y;
               }

               if (vert.pos.z < minZ) {
                  minZ = vert.pos.z;
               }
            }
         }

         return new Vector3f(minX, minY, minZ);
      }

      public Vector3f getMax() {
         float maxX = -Float.MAX_VALUE;
         float maxY = -Float.MAX_VALUE;
         float maxZ = -Float.MAX_VALUE;

         for (EntityGeometry.Polygon poly : this.polygons) {
            for (EntityGeometry.Vertex vert : poly.vertices) {
               if (vert.pos.x > maxX) {
                  maxX = vert.pos.x;
               }

               if (vert.pos.y > maxY) {
                  maxY = vert.pos.y;
               }

               if (vert.pos.z > maxZ) {
                  maxZ = vert.pos.z;
               }
            }
         }

         return new Vector3f(maxX, maxY, maxZ);
      }

      public void compile(Pose pose, VertexConsumer vertexConsumer, int overlay, int lightCoords, float red, float green, float blue, float alpha) {
         Matrix4f matrix4f = pose.pose();
         Matrix3f matrix3f = pose.normal();

         for (EntityGeometry.Polygon polygon : this.polygons) {
            Vector3f orientedNormal = matrix3f.transform(new Vector3f(polygon.normal));
            float nx = orientedNormal.x();
            float ny = orientedNormal.y();
            float nz = orientedNormal.z();

            for (EntityGeometry.Vertex vertex : polygon.vertices) {
               float x = vertex.pos.x() / 16.0F;
               float y = vertex.pos.y() / 16.0F;
               float z = vertex.pos.z() / 16.0F;
               Vector4f vector4f = matrix4f.transform(new Vector4f(x, y, z, 1.0F));
               vertexConsumer.addVertex(vector4f.x(), vector4f.y(), vector4f.z(), net.minecraft.util.FastColor.ARGB32.colorFromFloat(alpha, red, green, blue), vertex.u, vertex.v, lightCoords, overlay, nx, ny, nz);
            }
         }
      }

      public static class SegmentCompute {
         public static float EPSILON = 1.0E-5F;
         public EntityGeometry.Cube source;
         public Vector3fc min;
         public Vector3fc max;
         public boolean resolved = false;

         public SegmentCompute(EntityGeometry.Cube source) {
            this.source = source;
            this.min = source.getMin();
            this.max = source.getMax();
         }

         @Override
         public String toString() {
            Vector3f size = new Vector3f();
            this.max.sub(this.min, size);
            return String.format(
               "Cube.SegmentCompute[%f,%f,%f] {%.2f,%.2f,%.2f -> %.2f,%.2f,%.2f}",
               size.x,
               size.y,
               size.z,
               this.min.x(),
               this.min.y(),
               this.min.z(),
               this.max.x(),
               this.max.y(),
               this.max.z()
            );
         }

         public Vector3f getSize() {
            Vector3f r = new Vector3f();
            return this.max.sub(this.min, r);
         }

         public Vector3f getCenter() {
            Vector3f r = new Vector3f();
            return this.max.add(this.min, r).mul(0.5F);
         }

         public Vector3f getCenter(Direction surface) {
            Vector3f r = new Vector3f();
            Vector3f size = this.getSize().mul(surface.step()).mul(0.5F);
            return this.max.add(this.min, r).mul(0.5F).add(size);
         }

         @Nullable
         public Axis getBestAxisForSplit(EntityGeometry.Cube other) {
            return this.getBestAxisForSplit(new EntityGeometry.Cube.SegmentCompute(other));
         }

         @Nullable
         public Axis getBestAxisForSplit(EntityGeometry.Cube.SegmentCompute other) {
            Vector3f thisCenter = this.getCenter();
            Vector3f otherCenter = other.getCenter();
            Axis centerAxis = null;
            float dx = Mth.abs(thisCenter.x - otherCenter.x);
            float dy = Mth.abs(thisCenter.y - otherCenter.y);
            float dz = Mth.abs(thisCenter.z - otherCenter.z);
            if (dz < dy && dx < dy) {
               centerAxis = Axis.Y;
            } else if (dy < dz && dx < dz) {
               centerAxis = Axis.Z;
            } else if (dy < dx && dz < dx) {
               centerAxis = Axis.X;
            }

            return centerAxis;
         }

         public float rateSimilarity(EntityGeometry.Cube other) {
            return this.rateSimilarity(new EntityGeometry.Cube.SegmentCompute(other));
         }

         public float rateSimilarity(EntityGeometry.Cube.SegmentCompute other) {
            float lowest = Float.MAX_VALUE;

            for (Direction normal : Direction.values()) {
               float distance = this.getCenter(normal).distanceSquared(other.getCenter(normal));
               if (distance < lowest) {
                  lowest = distance;
               }
            }

            return lowest;
         }
      }
   }

   public static class Polygon {
      public EntityGeometry.Vertex[] vertices;
      public Vector3f normal;

      public Polygon(EntityGeometry.Polygon copyFrom) {
         this.vertices = new EntityGeometry.Vertex[copyFrom.vertices.length];
         int i = 0;

         for (EntityGeometry.Vertex poly : copyFrom.vertices) {
            this.vertices[i++] = new EntityGeometry.Vertex(poly);
         }

         this.normal = new Vector3f(copyFrom.normal);
      }

      public Polygon(net.minecraft.client.model.geom.ModelPart.Polygon copyFrom) {
         this.vertices = new EntityGeometry.Vertex[copyFrom.vertices.length];
         int i = 0;

         for (net.minecraft.client.model.geom.ModelPart.Vertex poly : copyFrom.vertices) {
            this.vertices[i++] = new EntityGeometry.Vertex(poly);
         }

         this.normal = new Vector3f(copyFrom.normal);
      }

      public EntityGeometry.Polygon growEdge(@NotNull EntityGeometry.Polygon.Edge edge, float offset) {
         Direction face = Direction.getNearest(this.normal.x, this.normal.y, this.normal.z);
         Vector3f downDir = new Vector3f(0.0F, -1.0F, 0.0F);
         Vector3f rightDir = new Vector3f(1.0F, 0.0F, 0.0F);
         EntityGeometry.Vertex topLeft = this.vertices[0];
         EntityGeometry.Vertex topRight = this.vertices[0];
         EntityGeometry.Vertex bottomLeft = this.vertices[0];
         EntityGeometry.Vertex bottomRight = this.vertices[0];
         switch (face.getAxis()) {
            case X:
               for (EntityGeometry.Vertex vert : this.vertices) {
                  if (vert.pos.y >= topLeft.pos.y && vert.pos.z * (float)face.getAxisDirection().getStep() <= topLeft.pos.z * (float)face.getAxisDirection().getStep()) {
                     topLeft = vert;
                  }

                  if (vert.pos.y >= topRight.pos.y && vert.pos.z * (float)face.getAxisDirection().getStep() >= topRight.pos.z * (float)face.getAxisDirection().getStep()) {
                     topRight = vert;
                  }

                  if (vert.pos.y <= bottomLeft.pos.y
                     && vert.pos.z * (float)face.getAxisDirection().getStep() <= bottomLeft.pos.z * (float)face.getAxisDirection().getStep()) {
                     bottomLeft = vert;
                  }

                  if (vert.pos.y <= bottomRight.pos.y
                     && vert.pos.z * (float)face.getAxisDirection().getStep() >= bottomRight.pos.z * (float)face.getAxisDirection().getStep()) {
                     bottomRight = vert;
                  }
               }

               rightDir.set(0.0F, 0.0F, (float)face.getAxisDirection().getStep());
               break;
            case Z:
               for (EntityGeometry.Vertex vert : this.vertices) {
                  if (vert.pos.y >= topLeft.pos.y && vert.pos.x * (float)face.getAxisDirection().getStep() >= topLeft.pos.x * (float)face.getAxisDirection().getStep()) {
                     topLeft = vert;
                  }

                  if (vert.pos.y >= topRight.pos.y && vert.pos.x * (float)face.getAxisDirection().getStep() <= topRight.pos.x * (float)face.getAxisDirection().getStep()) {
                     topRight = vert;
                  }

                  if (vert.pos.y <= bottomLeft.pos.y
                     && vert.pos.x * (float)face.getAxisDirection().getStep() >= bottomLeft.pos.x * (float)face.getAxisDirection().getStep()) {
                     bottomLeft = vert;
                  }

                  if (vert.pos.y <= bottomRight.pos.y
                     && vert.pos.x * (float)face.getAxisDirection().getStep() <= bottomRight.pos.x * (float)face.getAxisDirection().getStep()) {
                     bottomRight = vert;
                  }
               }

               rightDir.set((float)face.getAxisDirection().getStep(), 0.0F, 0.0F);
               break;
            case Y:
               for (EntityGeometry.Vertex vert : this.vertices) {
                  if (vert.pos.z <= topLeft.pos.z && vert.pos.x <= topLeft.pos.x) {
                     topLeft = vert;
                  }

                  if (vert.pos.z <= topRight.pos.z && vert.pos.x >= topRight.pos.x) {
                     topRight = vert;
                  }

                  if (vert.pos.z >= bottomLeft.pos.z && vert.pos.x <= bottomLeft.pos.x) {
                     bottomLeft = vert;
                  }

                  if (vert.pos.z >= bottomRight.pos.z && vert.pos.x >= bottomRight.pos.x) {
                     bottomRight = vert;
                  }
               }

               downDir.set(0.0F, 0.0F, (float)face.getAxisDirection().getStep());
         }

         switch (edge) {
            case UP:
               downDir.mul(-offset, -offset, -offset);
               topLeft.pos.add(downDir);
               topRight.pos.add(downDir);
               break;
            case DOWN:
               downDir.mul(offset, offset, offset);
               bottomLeft.pos.add(downDir);
               bottomRight.pos.add(downDir);
               break;
            case LEFT:
               rightDir.mul(-offset, -offset, -offset);
               topLeft.pos.add(rightDir);
               bottomLeft.pos.add(rightDir);
               break;
            case RIGHT:
               rightDir.mul(offset, offset, offset);
               topRight.pos.add(rightDir);
               bottomRight.pos.add(rightDir);
         }

         return this;
      }

      public EntityGeometry.Polygon shrinkEdge(@NotNull EntityGeometry.Polygon.Edge edge, float offset) {
         return this.growEdge(edge, -offset);
      }

      public EntityGeometry.Polygon move(Vector3fc vector3fc) {
         return this.move(vector3fc.x(), vector3fc.y(), vector3fc.z(), this);
      }

      public EntityGeometry.Polygon move(Vector3fc vector3fc, EntityGeometry.Polygon dest) {
         return this.move(vector3fc.x(), vector3fc.y(), vector3fc.z(), dest);
      }

      public EntityGeometry.Polygon move(float x, float y, float z) {
         return this.move(x, y, z, this);
      }

      public EntityGeometry.Polygon move(float x, float y, float z, EntityGeometry.Polygon dest) {
         for (int i = 0; i < this.vertices.length; i++) {
            dest.vertices[i].pos.x = this.vertices[i].pos.x + x;
            dest.vertices[i].pos.y = this.vertices[i].pos.y + y;
            dest.vertices[i].pos.z = this.vertices[i].pos.z + z;
         }

         return dest;
      }

      public static enum Edge {
         UP,
         RIGHT,
         DOWN,
         LEFT;

         public EntityGeometry.Polygon.Edge getOpposite() {
            return switch (this) {
               case UP -> DOWN;
               case DOWN -> UP;
               case LEFT -> RIGHT;
               case RIGHT -> LEFT;
            };
         }

         @Nullable
         public static EntityGeometry.Polygon.Edge fromFaceAndDirection(Direction face, Direction direction) {
            if (face.getAxis() == direction.getAxis()) {
               return null;
            } else if (face.getAxis().isHorizontal()) {
               direction = switch (face) {
                  case NORTH -> Rotation.CLOCKWISE_180.rotate(direction);
                  case EAST -> Rotation.CLOCKWISE_90.rotate(direction);
                  case WEST -> Rotation.COUNTERCLOCKWISE_90.rotate(direction);
                  default -> direction;
               };

               return switch (direction) {
                  case EAST -> RIGHT;
                  case WEST -> LEFT;
                  case UP -> UP;
                  case DOWN -> DOWN;
                  default -> null;
               };
            } else if (face == Direction.UP) {
               return switch (direction) {
                  case NORTH -> DOWN;
                  case EAST -> LEFT;
                  case WEST -> RIGHT;
                  default -> null;
                  case SOUTH -> UP;
               };
            } else if (face == Direction.DOWN) {
               return switch (direction) {
                  case NORTH -> DOWN;
                  case EAST -> RIGHT;
                  case WEST -> LEFT;
                  default -> null;
                  case SOUTH -> UP;
               };
            } else {
               return null;
            }
         }
      }
   }

   public static class Vertex {
      public final Vector3f pos;
      public float u;
      public float v;

      public Vertex(EntityGeometry.Vertex copyFrom) {
         this.pos = new Vector3f(copyFrom.pos);
         this.u = copyFrom.u;
         this.v = copyFrom.v;
      }

      public Vertex(net.minecraft.client.model.geom.ModelPart.Vertex copyFrom) {
         this.pos = new Vector3f(copyFrom.pos);
         this.u = copyFrom.u;
         this.v = copyFrom.v;
      }

      public Vertex(float x, float y, float z, float u, float v) {
         this(new Vector3f(x, y, z), u, v);
      }

      public EntityGeometry.Vertex remap(float u, float v) {
         return new EntityGeometry.Vertex(this.pos, u, v);
      }

      public Vertex(Vector3f pos, float u, float v) {
         this.pos = pos;
         this.u = u;
         this.v = v;
      }
   }
}
