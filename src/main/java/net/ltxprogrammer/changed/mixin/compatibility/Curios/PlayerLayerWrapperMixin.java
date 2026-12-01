package net.ltxprogrammer.changed.mixin.compatibility.Curios;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.ltxprogrammer.changed.client.renderer.layers.PlayerLayerWrapper;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import org.spongepowered.asm.mixin.Mixin;
import top.theillusivec4.curios.client.render.CuriosLayer;

@Mixin(
   value = {PlayerLayerWrapper.class},
   remap = false
)
public abstract class PlayerLayerWrapperMixin {
   @WrapMethod(
      method = {"isWrappable"}
   )
   private static boolean curios$isWrappable(RenderLayer<?, ?> layer, Operation<Boolean> original) {
      return layer instanceof CuriosLayer ? false : (Boolean)original.call(new Object[]{layer});
   }
}
