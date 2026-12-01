package net.ltxprogrammer.changed.client.renderer;

import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.client.renderer.model.BehemothHeadModel;
import net.ltxprogrammer.changed.entity.beast.boss.BehemothHead;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class BehemothHeadRenderer extends MobRenderer<BehemothHead, BehemothHeadModel> {
   public static final ResourceLocation DEFAULT_SKIN_LOCATION = Changed.modResource("textures/behemoth_head.png");

   public BehemothHeadRenderer(Context context) {
      super(context, new BehemothHeadModel(context.bakeLayer(BehemothHeadModel.LAYER_LOCATION)), 3.0F);
   }

   public ResourceLocation getTextureLocation(BehemothHead entity) {
      return DEFAULT_SKIN_LOCATION;
   }
}
