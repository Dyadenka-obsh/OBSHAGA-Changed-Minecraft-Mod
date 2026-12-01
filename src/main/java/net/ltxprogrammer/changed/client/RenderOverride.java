package net.ltxprogrammer.changed.client;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.block.DuctBlock;
import net.ltxprogrammer.changed.client.renderer.model.DuctPlayerModel;
import net.ltxprogrammer.changed.entity.PlayerDataExtension;
import net.ltxprogrammer.changed.entity.PlayerMover;
import net.ltxprogrammer.changed.entity.variant.TransfurVariantInstance;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public abstract class RenderOverride {
   private static int EXPECTED_SIZE = 0;
   private static final List<Function<EntityModelSet, RenderOverride.Override>> OVERRIDES_PRE_INIT = new ArrayList<>();
   private static List<RenderOverride.Override> OVERRIDES = null;

   public static void registerOverride(Function<EntityModelSet, RenderOverride.Override> fn) {
      OVERRIDES_PRE_INIT.add(fn);
      EXPECTED_SIZE = 0;
   }

   protected static void checkOverrides() {
      if (EXPECTED_SIZE != OVERRIDES_PRE_INIT.size()) {
         EntityModelSet modelSet = Minecraft.getInstance().getEntityModels();
         OVERRIDES = OVERRIDES_PRE_INIT.stream().map(fn -> fn.apply(modelSet)).collect(Collectors.toList());
         EXPECTED_SIZE = OVERRIDES_PRE_INIT.size();
      }
   }

   public static boolean renderOverrides(
      Player player, @Nullable TransfurVariantInstance<?> variant, PoseStack stack, MultiBufferSource buffer, int packedLight, float partialTick
   ) {
      checkOverrides();

      for (RenderOverride.Override override : OVERRIDES) {
         if (override.requireVariant() != (variant == null) && override.wantToOverride(player, variant)) {
            override.render(player, variant, stack, buffer, packedLight, partialTick);
            return true;
         }
      }

      return false;
   }

   public static class DuctPlayerOverride implements Override {
      public static final Function<Direction, ResourceLocation> TEXTURE = Util.memoize(
         direction -> Changed.modResource("textures/block/duct_player_" + direction.toString().toLowerCase() + ".png")
      );
      public static final Function<Direction, RenderType> RENDER_TYPE = Util.memoize(direction -> RenderType.entityCutout(TEXTURE.apply(direction)));
      private final DuctPlayerModel playerModel;

      public DuctPlayerOverride(EntityModelSet modelSet) {
         this.playerModel = new DuctPlayerModel(modelSet.bakeLayer(DuctPlayerModel.LAYER_LOCATION));
      }

      @java.lang.Override
      public boolean requireVariant() {
         return true;
      }

      @java.lang.Override
      public boolean wantToOverride(Player player, TransfurVariantInstance<?> variant) {
         return player instanceof PlayerDataExtension ext
            && ext.getPlayerMover() != null
            && ext.getPlayerMover().is(PlayerMover.DUCT_MOVER.get());
      }

      @java.lang.Override
      public void render(
         Player player, @Nullable TransfurVariantInstance<?> variant, PoseStack pose, MultiBufferSource buffer, int packedLight, float partialTick
      ) {
         Direction look = DuctBlock.DuctMover.DuctMoverInstance.getClosestDirection(player.getLookAngle());
         pose.pushPose();
         pose.translate(0.0, -1.0, 0.0);
         this.playerModel.renderToBuffer(pose, buffer.getBuffer(RENDER_TYPE.apply(look)), packedLight, LivingEntityRenderer.getOverlayCoords(player, 0.0F), -1);
         pose.popPose();
      }
   }

   static {
      registerOverride(DuctPlayerOverride::new);
   }

   public interface Override {
      boolean requireVariant();

      boolean wantToOverride(Player var1, TransfurVariantInstance<?> var2);

      void render(Player var1, @Nullable TransfurVariantInstance<?> var2, PoseStack var3, MultiBufferSource var4, int var5, float var6);
   }
}
