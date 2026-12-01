package net.ltxprogrammer.changed.mixin.render;

import net.minecraft.client.renderer.ItemBlockRenderTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(
   value = {ItemBlockRenderTypes.class},
   remap = false,
   priority = 500
)
public abstract class ItemBlockRenderTypesMixin {
   @Unique
   private static boolean recurseFlag = false;
}
