package net.ltxprogrammer.changed.mixin.client;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.vertex.PoseStack;
import net.ltxprogrammer.changed.client.ChangedClient;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.debug.DebugRenderer;
import org.spongepowered.asm.mixin.Mixin;

@Mixin({DebugRenderer.class})
public abstract class DebugRendererMixin {
   @WrapMethod(
      method = {"clear"}
   )
   public void clearChangedDebugRenderers(Operation<Void> original) {
      original.call(new Object[0]);
      ChangedClient.debugRenderer.get().clear();
   }

   @WrapMethod(
      method = {"render"}
   )
   public void renderChangedDebugRenderers(PoseStack poseStack, BufferSource bufferSource, double camX, double camY, double camZ, Operation<Void> original) {
      original.call(new Object[]{poseStack, bufferSource, camX, camY, camZ});
      ChangedClient.debugRenderer.get().render(poseStack, bufferSource, camX, camY, camZ);
   }
}
