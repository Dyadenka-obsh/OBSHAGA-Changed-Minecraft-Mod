package net.ltxprogrammer.changed.mixin.compatibility.Sodium;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.datafixers.util.Pair;
import java.lang.reflect.Field;
import java.util.Map;
import net.ltxprogrammer.changed.client.CubeDefinitionExtender;
import net.ltxprogrammer.changed.extension.sodium.ModelCuboidExtender;
import net.minecraft.client.model.geom.ModelPart.Cube;
import net.minecraft.client.model.geom.builders.CubeDefinition;
import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.core.Direction;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin({CubeDefinition.class})
public abstract class CubeDefinitionMixin implements CubeDefinitionExtender {
   @Unique
   private static final Field SODIUM_CUBOID_FIELD;

   static {
      Field field = null;
      try {
         field = Cube.class.getDeclaredField("sodium$cuboid");
         field.setAccessible(true);
      } catch (ReflectiveOperationException ignored) {
      }
      SODIUM_CUBOID_FIELD = field;
   }

   @Shadow
   @Final
   private Vector3f dimensions;
   @Shadow
   @Final
   private UVPair texScale;

   @WrapMethod(
      method = {"bake"}
   )
   public Cube bakeWithExtraSodium(int texWidth, int texHeight, Operation<Cube> original) {
      Cube cube = (Cube)original.call(new Object[]{texWidth, texHeight});
      Map<Direction, Pair<Integer, Integer>> overrideFaceTexOffs = this.getOverrideFaceTexOffs();
      if (overrideFaceTexOffs != null && SODIUM_CUBOID_FIELD != null) {
         try {
            if (SODIUM_CUBOID_FIELD.get(cube) instanceof ModelCuboidExtender cubeExtender) {
               cubeExtender.overrideFaceTexOffs(
                  overrideFaceTexOffs,
                  (float)texWidth * this.texScale.u(),
                  (float)texHeight * this.texScale.v(),
                  this.dimensions.x,
                  this.dimensions.y,
                  this.dimensions.z
               );
            }
         } catch (IllegalAccessException ignored) {
         }
      }

      return cube;
   }
}
