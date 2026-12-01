package net.ltxprogrammer.changed.client.renderer;

import net.ltxprogrammer.changed.entity.SeatEntity;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class SeatEntityRenderer extends EntityRenderer<SeatEntity> {
   public SeatEntityRenderer(Context context) {
      super(context);
   }

   public ResourceLocation getTextureLocation(SeatEntity entity) {
      return null;
   }
}
