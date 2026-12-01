package net.ltxprogrammer.changed.client.tfanimations;

import com.mojang.datafixers.util.Pair;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public class SplittingSource {
   private static final BiConsumer<EntityGeometry.Cube, EntityGeometry.Cube> DONT_CARE = (t, u) -> {
   };
   private final Vector3fc originalWantedMin;
   private final Vector3fc originalWantedMax;
   private final EntityGeometry.Cube originalSource;
   private EntityGeometry.Cube source = null;
   @NotNull
   private BiConsumer<EntityGeometry.Cube, EntityGeometry.Cube> resizeConsumer = DONT_CARE;
   private Axis splitAxis = null;
   private List<SplittingSource> sources = null;
   private boolean clonedFlag = false;
   private boolean unclaimed = false;
   private boolean parentCube = false;
   private static final SplittingSource EMPTY = new SplittingSource.Empty();
   private static final float AXIS_THRESHOLD = 2.0F;
   private static final float PLANAR_RATIO_THRESHOLD = 0.35F;
   private static final float PLANAR_SIZE_RATIO_THRESHOLD = 0.6F;

   public SplittingSource(EntityGeometry.Cube source, Vector3fc originalWantedMin, Vector3fc originalWantedMax) {
      this.originalWantedMin = originalWantedMin;
      this.originalWantedMax = originalWantedMax;
      this.originalSource = source;
      this.source = source;
   }

   public void setResizeConsumer(@Nullable BiConsumer<EntityGeometry.Cube, EntityGeometry.Cube> consumer) {
      if (consumer == null) {
         this.resizeConsumer = DONT_CARE;
      } else {
         this.resizeConsumer = consumer;
      }
   }

   @Nullable
   public SplittingSource findSourceFor(EntityGeometry.Cube cube) {
      if (this.source == cube) {
         return this;
      } else if (this.sources == null) {
         return null;
      } else {
         for (SplittingSource source : this.sources) {
            SplittingSource found = source.findSourceFor(cube);
            if (found != null) {
               return found;
            }
         }

         return null;
      }
   }

   boolean isLeaf() {
      return this.sources == null;
   }

   public static SplittingSource empty() {
      return EMPTY;
   }

   public boolean isEmpty() {
      return false;
   }

   public static SplittingSource shallowCopy(SplittingSource source) {
      SplittingSource splittingSource = new SplittingSource(source.originalSource, source.originalWantedMin, source.originalWantedMax);
      splittingSource.resizeConsumer = source.resizeConsumer;
      splittingSource.source = source.source;
      return splittingSource;
   }

   public static SplittingSource forSplit(
      EntityGeometry.Cube source, Vector3fc wantedMin, Vector3fc wantedMax, BiConsumer<EntityGeometry.Cube, EntityGeometry.Cube> resizeConsumer
   ) {
      SplittingSource splittingSource = new SplittingSource(source, wantedMin, wantedMax);
      splittingSource.resizeConsumer = resizeConsumer;
      return splittingSource;
   }

   public static SplittingSource forCube(EntityGeometry.Cube source, BiConsumer<EntityGeometry.Cube, EntityGeometry.Cube> resizeConsumer) {
      SplittingSource splittingSource = new SplittingSource(source, source.getMin(), source.getMax());
      splittingSource.resizeConsumer = resizeConsumer;
      return splittingSource;
   }

   public static SplittingSource forSourceCubes(List<EntityGeometry.Cube> cubes) {
      if (cubes.isEmpty()) {
         return empty();
      } else if (cubes.size() == 1) {
         SplittingSource splittingSource = forCube(cubes.get(0), DONT_CARE);
         splittingSource.unclaimed = true;
         splittingSource.parentCube = true;
         return splittingSource;
      } else {
         SplittingSource splittingSource = new SplittingSource(null, new Vector3f(0.0F, 0.0F, 0.0F), new Vector3f(0.0F, 0.0F, 0.0F));
         splittingSource.sources = new ArrayList<>(cubes.size());

         for (EntityGeometry.Cube cube : cubes) {
            SplittingSource source = forCube(cube, DONT_CARE);
            source.unclaimed = true;
            source.parentCube = true;
            splittingSource.sources.add(source);
         }

         return splittingSource;
      }
   }

   public static SplittingSource forCubes(List<Pair<EntityGeometry.Cube, BiConsumer<EntityGeometry.Cube, EntityGeometry.Cube>>> cubes) {
      SplittingSource splittingSource = new SplittingSource(null, new Vector3f(0.0F, 0.0F, 0.0F), new Vector3f(0.0F, 0.0F, 0.0F));
      splittingSource.sources = new ArrayList<>(cubes.size());

      for (Pair<EntityGeometry.Cube, BiConsumer<EntityGeometry.Cube, EntityGeometry.Cube>> cube : cubes) {
         splittingSource.sources.add(forCube((EntityGeometry.Cube)cube.getFirst(), (BiConsumer<EntityGeometry.Cube, EntityGeometry.Cube>)cube.getSecond()));
      }

      return splittingSource;
   }

   public static SplittingSource forSources(SplittingSource... sources) {
      return forSources(List.of(sources));
   }

   public static SplittingSource forSources(List<SplittingSource> sources) {
      List<SplittingSource> view = new ArrayList<>(sources);

      for (int i = 0; i < view.size(); i++) {
         if (view.get(i).isEmpty()) {
            view.remove(i--);
         }
      }

      if (view.isEmpty()) {
         return empty();
      } else if (view.size() == 1) {
         return view.get(0);
      } else {
         SplittingSource splittingSource = new SplittingSource(null, new Vector3f(0.0F, 0.0F, 0.0F), new Vector3f(0.0F, 0.0F, 0.0F));
         splittingSource.sources = new ArrayList<>(view.size());
         splittingSource.sources.addAll(view);
         return splittingSource;
      }
   }

   private EntityGeometry.Cube cloneFor(Vector3fc wantedMin, Vector3fc wantedMax, BiConsumer<EntityGeometry.Cube, EntityGeometry.Cube> resizeConsumer) {
      if (!this.isLeaf() && !this.clonedFlag) {
         throw new IllegalStateException("cloneFor() called on a splitting source that is not a leaf node, or a previously cloned source");
      } else if (this.isLeaf()) {
         this.clonedFlag = true;
         if (this.unclaimed) {
            EntityGeometry.Cube resultCube = new EntityGeometry.Cube(this.source);
            this.sources = new ArrayList<>(1);
            this.sources.add(forSplit(resultCube, wantedMin, wantedMax, resizeConsumer));
            this.unclaimed = false;
            this.resizeConsumer = DONT_CARE;
            return resultCube;
         } else {
            EntityGeometry.Cube resultCube = new EntityGeometry.Cube(this.source);
            this.sources = new ArrayList<>(this.unclaimed ? 1 : 2);
            this.sources.add(shallowCopy(this));
            this.sources.add(forSplit(resultCube, wantedMin, wantedMax, resizeConsumer));
            this.resizeConsumer = DONT_CARE;
            return resultCube;
         }
      } else {
         EntityGeometry.Cube resultCube = new EntityGeometry.Cube(this.source);
         this.sources.add(forSplit(resultCube, wantedMin, wantedMax, resizeConsumer));
         return resultCube;
      }
   }

   private void recloneDownStream() {
      if (!this.clonedFlag) {
         throw new IllegalStateException("recloneDownStream() called on a splitting source that is not a previously cloned source");
      } else {
         for (int i = 0; i < this.sources.size(); i++) {
            SplittingSource source = this.sources.get(i);
            if (i == 0) {
               source.acceptNewSize(this.source);
            } else {
               EntityGeometry.Cube resultCube = new EntityGeometry.Cube(this.source).clampToFit(source.originalWantedMin, source.originalWantedMax);
               source.acceptNewSize(resultCube);
            }
         }
      }
   }

   private void resizeDownStream() {
      if (this.splitAxis == null) {
         throw new IllegalStateException("resizeDownStream() called on a splitting source that has a null splitAxis");
      } else {
         float remainingMass = 0.0F;
         List<Pair<Float, SplittingSource>> masses = new ArrayList<>(this.sources.size() + 1);

         for (SplittingSource source : this.sources) {
            float mass = source.getWantedMass();
            remainingMass += mass;
            masses.add(Pair.of(mass, source));
         }

         EntityGeometry.Cube splittingCube = this.source;

         for (Pair<Float, SplittingSource> mass : masses) {
            if (masses.get(masses.size() - 1) == mass) {
               ((SplittingSource)mass.getSecond()).acceptNewSize(splittingCube);
            } else {
               Pair<EntityGeometry.Cube, EntityGeometry.Cube> splits = splittingCube.splitOnAxis(this.splitAxis, (Float)mass.getFirst() / remainingMass);
               EntityGeometry.Cube lower = (EntityGeometry.Cube)splits.getFirst();
               EntityGeometry.Cube higher = (EntityGeometry.Cube)splits.getSecond();
               remainingMass -= mass.getFirst();
               ((SplittingSource)mass.getSecond()).acceptNewSize(lower);
               splittingCube = higher;
            }
         }
      }
   }

   private EntityGeometry.Cube resizeFor(Vector3fc wantedMin, Vector3fc wantedMax, BiConsumer<EntityGeometry.Cube, EntityGeometry.Cube> resizeConsumer) {
      if (this.splitAxis == null) {
         throw new IllegalStateException("resizeFor() called on a splitting source that has a null splitAxis");
      } else {
         Vector3f wantedSize = new Vector3f();
         Vector3f wantedCenter = new Vector3f();
         wantedMax.sub(wantedMin, wantedSize);
         wantedMax.add(wantedMin, wantedCenter).mul(0.5F);
         float wantedMass = wantedSize.x * wantedSize.y * wantedSize.z;
         float remainingMass = wantedMass;
         List<Pair<Float, SplittingSource>> masses = new ArrayList<>(this.sources.size() + 1);

         for (SplittingSource source : this.sources) {
            float mass = source.getWantedMass();
            remainingMass += mass;
            masses.add(Pair.of(mass, source));
         }

         int insertIndex = -1;

         for (int i = 0; i < this.sources.size(); i++) {
            Vector3f deltaCenter = this.sources.get(i).getWantedCenter().sub(wantedCenter);
            if ((float)this.splitAxis.choose((double)deltaCenter.x, (double)deltaCenter.y, (double)deltaCenter.z) > 0.0F) {
               insertIndex = i;
               masses.add(i, Pair.of(wantedMass, null));
               break;
            }
         }

         if (insertIndex == -1) {
            insertIndex = masses.size();
            masses.add(insertIndex, Pair.of(wantedMass, null));
         }

         EntityGeometry.Cube resultCube = null;
         EntityGeometry.Cube splittingCube = this.source;

         for (Pair<Float, SplittingSource> mass : masses) {
            if (masses.get(masses.size() - 1) == mass) {
               if (mass.getSecond() != null) {
                  ((SplittingSource)mass.getSecond()).acceptNewSize(splittingCube);
               } else {
                  resultCube = splittingCube;
                  SplittingSource subSource = forSplit(splittingCube, wantedMin, wantedMax, resizeConsumer);
                  this.sources.add(insertIndex, subSource);
               }
            } else {
               Pair<EntityGeometry.Cube, EntityGeometry.Cube> splits = splittingCube.splitOnAxis(this.splitAxis, (Float)mass.getFirst() / remainingMass);
               EntityGeometry.Cube lower = (EntityGeometry.Cube)splits.getFirst();
               EntityGeometry.Cube higher = (EntityGeometry.Cube)splits.getSecond();
               remainingMass -= mass.getFirst();
               if (mass.getSecond() != null) {
                  ((SplittingSource)mass.getSecond()).acceptNewSize(lower);
               } else {
                  resultCube = lower;
                  SplittingSource subSource = forSplit(lower, wantedMin, wantedMax, resizeConsumer);
                  this.sources.add(insertIndex, subSource);
               }

               splittingCube = higher;
            }
         }

         return resultCube;
      }
   }

   private void acceptNewSize(EntityGeometry.Cube newCube) {
      this.resizeConsumer.accept(this.source, newCube);
      this.source = newCube;
      if (this.clonedFlag) {
         this.recloneDownStream();
      } else if (this.splitAxis != null) {
         this.resizeDownStream();
      }
   }

   @Nullable
   private Axis findBestAxisLocal(Vector3fc wantedMin, Vector3fc wantedMax) {
      Vector3f deltaMin = new Vector3f();
      Vector3f deltaMax = new Vector3f();
      wantedMin.sub(this.originalWantedMin, deltaMin);
      wantedMax.sub(this.originalWantedMax, deltaMax);
      Vector3f thisSize = new Vector3f();
      this.source.getMax().sub(this.source.getMin(), thisSize);
      Vector3f originalWantedSize = new Vector3f();
      this.originalWantedMax.sub(this.originalWantedMin, originalWantedSize);
      Vector3f wantedSize = new Vector3f();
      wantedMax.sub(wantedMin, wantedSize);
      Vector3f movement = new Vector3f();
      deltaMax.add(deltaMin, movement).absolute();
      float thisXZRatio = thisSize.z <= 0.001F ? -1.0F : thisSize.x() / thisSize.z();
      float thisYXRatio = thisSize.x <= 0.001F ? -1.0F : thisSize.y() / thisSize.x();
      float thisYZRatio = thisSize.z <= 0.001F ? -1.0F : thisSize.y() / thisSize.z();
      float wantedXZRatio = wantedSize.z <= 0.001F ? -1.0F : wantedSize.x() / wantedSize.z();
      float wantedYXRatio = wantedSize.x <= 0.001F ? -1.0F : wantedSize.y() / wantedSize.x();
      float wantedYZRatio = wantedSize.z <= 0.001F ? -1.0F : wantedSize.y() / wantedSize.z();
      float originalWantedXZSize = originalWantedSize.x() * originalWantedSize.z();
      float originalWantedYXSize = originalWantedSize.y() * originalWantedSize.x();
      float originalWantedYZSize = originalWantedSize.y() * originalWantedSize.z();
      float wantedXZSize = wantedSize.x() * wantedSize.z();
      float wantedYXSize = wantedSize.y() * wantedSize.x();
      float wantedYZSize = wantedSize.y() * wantedSize.z();
      float sizeXZRatio = Math.min(originalWantedXZSize, wantedXZSize) / Math.max(originalWantedXZSize, wantedXZSize);
      float sizeYXRatio = Math.min(originalWantedYXSize, wantedYXSize) / Math.max(originalWantedYXSize, wantedYXSize);
      float sizeYZRatio = Math.min(originalWantedYZSize, wantedYZSize) / Math.max(originalWantedYZSize, wantedYZSize);
      if (movement.y > movement.x * 2.0F
         && movement.y > movement.z * 2.0F
         && wantedXZRatio > 0.0F
         && thisXZRatio > 0.0F
         && sizeXZRatio > 0.6F
         && Mth.abs(wantedXZRatio - thisXZRatio) < 0.35F) {
         return Axis.Y;
      } else if (movement.z > movement.x * 2.0F
         && movement.z > movement.y * 2.0F
         && wantedYXRatio > 0.0F
         && thisYXRatio > 0.0F
         && sizeYXRatio > 0.6F
         && Mth.abs(wantedYXRatio - thisYXRatio) < 0.35F) {
         return Axis.Z;
      } else {
         return movement.x > movement.y * 2.0F
               && movement.x > movement.z * 2.0F
               && wantedYZRatio > 0.0F
               && thisYZRatio > 0.0F
               && sizeYZRatio > 0.6F
               && Mth.abs(wantedYZRatio - thisYZRatio) < 0.35F
            ? Axis.X
            : null;
      }
   }

   public EntityGeometry.Cube splitFor(Vector3fc wantedMin, Vector3fc wantedMax, BiConsumer<EntityGeometry.Cube, EntityGeometry.Cube> resizeConsumer) {
      if (this.isLeaf()) {
         if (this.unclaimed) {
            return this.cloneFor(wantedMin, wantedMax, resizeConsumer);
         } else {
            Axis axis = this.findBestAxisLocal(wantedMin, wantedMax);
            if (axis == null) {
               return this.cloneFor(wantedMin, wantedMax, resizeConsumer);
            } else {
               this.splitAxis = axis;
               this.sources = new ArrayList<>(2);
               this.sources.add(shallowCopy(this));
               this.resizeConsumer = DONT_CARE;
               return this.resizeFor(wantedMin, wantedMax, resizeConsumer);
            }
         }
      } else {
         float mostWantedValue = Float.MAX_VALUE;
         SplittingSource mostWanted = null;

         for (SplittingSource source : this.sources) {
            float value = source.rateSplitDesire(wantedMin, wantedMax);
            if (value < mostWantedValue || mostWanted == null) {
               mostWanted = source;
               mostWantedValue = value;
            }
         }

         if (!(this.rateSplitDesire(wantedMin, wantedMax) < mostWantedValue) && mostWanted != null) {
            return mostWanted.splitFor(wantedMin, wantedMax, resizeConsumer);
         } else {
            return this.clonedFlag ? this.cloneFor(wantedMin, wantedMax, resizeConsumer) : this.resizeFor(wantedMin, wantedMax, resizeConsumer);
         }
      }
   }

   protected float rateSplitDesireLocal(Vector3fc wantedMin, Vector3fc wantedMax) {
      if (this.parentCube && !this.unclaimed) {
         return Float.MAX_VALUE;
      } else if (this.source == null) {
         return Float.MAX_VALUE;
      } else {
         float bonus = 0.0F;
         if (this.splitAxis != null && this.findBestAxisLocal(wantedMin, wantedMax) == this.splitAxis) {
            bonus -= 10.0F;
         }

         Vector3f wantedSize = new Vector3f();
         Vector3f wantedCenter = new Vector3f();
         wantedMax.sub(wantedMin, wantedSize);
         wantedMax.add(wantedMin, wantedCenter).mul(0.5F);
         Vector3f thisMin = this.source.getMin();
         Vector3f thisMax = this.source.getMax();
         Vector3f thisSize = new Vector3f();
         Vector3f thisCenter = new Vector3f();
         thisMax.sub(thisMin, thisSize);
         thisMax.add(thisMin, thisCenter).mul(0.5F);
         float lowest = Float.MAX_VALUE;

         for (Direction normal : Direction.values()) {
            Vector3f wantedSurfaceCenter = new Vector3f(wantedCenter).add(normal.step().mul(wantedSize).mul(0.5F));
            Vector3f thisSurfaceCenter = new Vector3f(thisCenter).add(normal.step().mul(thisSize).mul(0.5F));
            float distance = thisSurfaceCenter.distance(wantedSurfaceCenter);
            if (distance < lowest) {
               lowest = distance;
            }
         }

         return bonus + lowest;
      }
   }

   public float rateSplitDesire(Vector3fc wantedMin, Vector3fc wantedMax) {
      if (this.isLeaf()) {
         return this.rateSplitDesireLocal(wantedMin, wantedMax);
      } else {
         float lowest = Float.MAX_VALUE;

         for (SplittingSource source : this.sources) {
            float value = source.rateSplitDesire(wantedMin, wantedMax);
            if (value < lowest) {
               lowest = value;
            }
         }

         if (this.clonedFlag) {
            float local = this.rateSplitDesireLocal(wantedMin, wantedMax);
            if (local < lowest) {
               return local;
            }
         } else if (this.splitAxis != null) {
            float local = this.rateSplitDesireLocal(wantedMin, wantedMax);
            if (local < lowest) {
               return local;
            }
         }

         return lowest;
      }
   }

   public float getMass() {
      if (this.isLeaf()) {
         Vector3f max = this.source.getMax();
         Vector3f min = this.source.getMin();
         max.sub(min);
         return max.x * max.y * max.z;
      } else if (this.clonedFlag) {
         return this.sources.get(0).getMass();
      } else {
         float ttl = 0.0F;

         for (SplittingSource source : this.sources) {
            ttl += source.getMass();
         }

         return ttl;
      }
   }

   public float getMass(Axis axis) {
      if (this.isLeaf()) {
         Vector3f max = this.source.getMax();
         Vector3f min = this.source.getMin();
         max.sub(min);
         return (float)axis.choose((double)max.x, (double)max.y, (double)max.z);
      } else if (this.clonedFlag) {
         return this.sources.get(0).getMass(axis);
      } else {
         float ttl = 0.0F;

         for (SplittingSource source : this.sources) {
            ttl += source.getMass(axis);
         }

         return ttl;
      }
   }

   public float getWantedMass() {
      Vector3f size = new Vector3f();
      this.originalWantedMax.sub(this.originalWantedMin, size);
      return size.x * size.y * size.z;
   }

   private Vector3f getWantedCenter() {
      Vector3f center = new Vector3f();
      this.originalWantedMax.add(this.originalWantedMin, center).mul(0.5F);
      return center;
   }

   private static class Empty extends SplittingSource {
      private Empty() {
         super(null, new Vector3f(0.0F, 0.0F, 0.0F), new Vector3f(0.0F, 0.0F, 0.0F));
      }

      @Override
      protected float rateSplitDesireLocal(Vector3fc wantedMin, Vector3fc wantedMax) {
         return Float.MAX_VALUE;
      }

      @Override
      public float rateSplitDesire(Vector3fc wantedMin, Vector3fc wantedMax) {
         return Float.MAX_VALUE;
      }

      @Override
      public boolean isEmpty() {
         return true;
      }

      @Override
      public EntityGeometry.Cube splitFor(Vector3fc wantedMin, Vector3fc wantedMax, BiConsumer<EntityGeometry.Cube, EntityGeometry.Cube> resizeConsumer) {
         throw new IllegalStateException("Attempting to split an empty source");
      }
   }
}
