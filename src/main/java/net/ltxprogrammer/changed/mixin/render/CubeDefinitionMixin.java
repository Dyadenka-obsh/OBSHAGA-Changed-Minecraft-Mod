package net.ltxprogrammer.changed.mixin.render;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.datafixers.util.Pair;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.ltxprogrammer.changed.client.CubeDefinitionExtender;
import net.ltxprogrammer.changed.client.CubeExtender;
import net.minecraft.client.model.geom.ModelPart.Cube;
import net.minecraft.client.model.geom.builders.CubeDefinition;
import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin({CubeDefinition.class})
public abstract class CubeDefinitionMixin implements CubeDefinitionExtender {
   @Unique
   private Set<Pair<Direction, Direction>> copyUVStarts = null;
   @Unique
   private Map<Direction, Pair<Integer, Integer>> overrideFaceTexOffs = null;
   @Mutable
   @Shadow
   @Final
   private Set<Direction> visibleFaces;
   @Shadow
   @Final
   private UVPair texScale;

   @Override
   public void removeFaces(Direction... directions) {
      HashSet<Direction> newFaceSet = new HashSet<>(this.visibleFaces);

      for (Direction face : directions) {
         newFaceSet.remove(face.getAxis() == Axis.Y ? face.getOpposite() : face);
      }

      this.visibleFaces = newFaceSet;
   }

   @Override
   public void copyFaceUVStart(Direction from, Direction to) {
      if (from != to) {
         if (this.copyUVStarts == null) {
            this.copyUVStarts = new HashSet<>();
         }

         this.copyUVStarts.add(Pair.of(from, to));
      }
   }

   @Override
   public void overrideFaceTexOffs(Direction face, int xOffset, int yOffset) {
      if (this.overrideFaceTexOffs == null) {
         this.overrideFaceTexOffs = new HashMap<>();
      }

      this.overrideFaceTexOffs.put(face, Pair.of(xOffset, yOffset));
   }

   @Nullable
   @Override
   public Map<Direction, Pair<Integer, Integer>> getOverrideFaceTexOffs() {
      return this.overrideFaceTexOffs;
   }

   @WrapMethod(
      method = {"bake"}
   )
   public Cube bakeWithExtra(int texWidth, int texHeight, Operation<Cube> original) {
      Cube cube = (Cube)original.call(new Object[]{texWidth, texHeight});
      if (this.copyUVStarts != null) {
         CubeExtender cubeExtender = (CubeExtender)cube;
         cubeExtender.copyUVStarts(this.copyUVStarts);
      }

      if (this.overrideFaceTexOffs != null) {
         CubeExtender cubeExtender = (CubeExtender)cube;
         cubeExtender.overrideFaceTexOffs(this.overrideFaceTexOffs, (float)texWidth * this.texScale.u(), (float)texHeight * this.texScale.v());
      }

      return cube;
   }
}
