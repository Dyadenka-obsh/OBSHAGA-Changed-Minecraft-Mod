package net.ltxprogrammer.changed.mixin.compatibility.Sodium;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import java.util.Map;
import java.util.Map.Entry;
import net.caffeinemc.mods.sodium.client.render.immediate.model.EntityRenderer;
import net.caffeinemc.mods.sodium.client.render.immediate.model.ModelCuboid;
import net.ltxprogrammer.changed.extension.sodium.ModelCuboidExtender;
import net.minecraft.core.Direction;
import org.joml.Vector2f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(
   value = {EntityRenderer.class},
   remap = false
)
public abstract class EntityRendererMixin {
   @Shadow
   @Final
   private static Vector2f[][] VERTEX_TEXTURES;

   @Shadow
   private static void buildVertexTexCoord(Vector2f[] uvs, float u1, float v1, float u2, float v2) {
   }

   @WrapMethod(
      method = {"prepareVertices(Lcom/mojang/blaze3d/vertex/PoseStack$Pose;Lme/jellysquid/mods/sodium/client/render/immediate/model/ModelCuboid;)V"}
   )
   private static void applyCubeModifications(Pose matrices, ModelCuboid cuboid, Operation<Void> original) {
      original.call(new Object[]{matrices, cuboid});
      Map<Direction, ModelCuboidExtender.UVSet> overrides = ((ModelCuboidExtender)cuboid).getOverrideFaceTexOffs();
      if (overrides != null) {
         for (Entry<Direction, ModelCuboidExtender.UVSet> entry : overrides.entrySet()) {
            Direction faceDir = entry.getKey();
            ModelCuboidExtender.UVSet uvSet = entry.getValue();
            buildVertexTexCoord(VERTEX_TEXTURES[faceDir.get3DDataValue()], uvSet.u0(), uvSet.v0(), uvSet.u1(), uvSet.v1());
         }
      }
   }
}
