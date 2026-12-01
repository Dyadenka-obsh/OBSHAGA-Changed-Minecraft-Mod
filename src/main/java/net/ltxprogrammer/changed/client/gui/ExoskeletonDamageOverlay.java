package net.ltxprogrammer.changed.client.gui;

import com.mojang.blaze3d.platform.GlStateManager.DestFactor;
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import com.mojang.datafixers.util.Pair;
import java.util.Optional;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.entity.robot.Exoskeleton;
import net.ltxprogrammer.changed.item.ExoskeletonItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

@EventBusSubscriber(modid = Changed.MODID, value = {Dist.CLIENT})
public class ExoskeletonDamageOverlay {
   private static final ResourceLocation TEXTURE = Changed.modResource("textures/misc/exoskeleton_damage_outline.png");

   @SubscribeEvent(
      priority = EventPriority.NORMAL
   )
   public static void eventHandler(RenderGuiLayerEvent.Pre event) {
      if (!event.getName().equals(VanillaGuiLayers.CAMERA_OVERLAYS)) {
         return;
      }

      if (Minecraft.getInstance().getCameraEntity() instanceof LivingEntity wearer) {
         Optional<Pair<ItemStack, ExoskeletonItem<?>>> exoOpt = Exoskeleton.getEntityExoskeleton(wearer);
         if (exoOpt.isEmpty()) {
            return;
         }

         float width = Mth.clamp(
            ((float)(wearer.hurtTime - 1) + (1.0F - event.getPartialTick().getGameTimeDeltaPartialTick(true))) / (float)wearer.hurtDuration,
            0.0F,
            1.0F
         );
         if (width <= 0.0F) {
            return;
         }

         RenderSystem.disableDepthTest();
         RenderSystem.depthMask(false);
         RenderSystem.enableBlend();
         RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
         RenderSystem.setShaderTexture(0, TEXTURE);
         RenderSystem.enableBlend();
         RenderSystem.blendFunc(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA);
         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
         int screenWidth = Minecraft.getInstance().getWindow().getGuiScaledWidth();
         int screenHeight = Minecraft.getInstance().getWindow().getGuiScaledHeight();
         BufferBuilder bufferbuilder = Tesselator.getInstance().begin(Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
         float uvXLeft = width * 0.5F;
         float uvXRight = 1.0F - width * 0.5F;
         bufferbuilder.addVertex(0.0F, (float)screenHeight, -90.0F).setUv(0.0F, 1.0F).setColor(1.0F, 1.0F, 1.0F, 1.0F);
         bufferbuilder.addVertex((float)(screenWidth * uvXLeft), (float)screenHeight, -90.0F).setUv(uvXLeft, 1.0F).setColor(1.0F, 1.0F, 1.0F, 1.0F);
         bufferbuilder.addVertex((float)(screenWidth * uvXLeft), 0.0F, -90.0F).setUv(uvXLeft, 0.0F).setColor(1.0F, 1.0F, 1.0F, 1.0F);
         bufferbuilder.addVertex(0.0F, 0.0F, -90.0F).setUv(0.0F, 0.0F).setColor(1.0F, 1.0F, 1.0F, 1.0F);
         bufferbuilder.addVertex((float)(screenWidth * uvXRight), (float)screenHeight, -90.0F).setUv(uvXRight, 1.0F).setColor(1.0F, 1.0F, 1.0F, 1.0F);
         bufferbuilder.addVertex((float)screenWidth, (float)screenHeight, -90.0F).setUv(1.0F, 1.0F).setColor(1.0F, 1.0F, 1.0F, 1.0F);
         bufferbuilder.addVertex((float)screenWidth, 0.0F, -90.0F).setUv(1.0F, 0.0F).setColor(1.0F, 1.0F, 1.0F, 1.0F);
         bufferbuilder.addVertex((float)(screenWidth * uvXRight), 0.0F, -90.0F).setUv(uvXRight, 0.0F).setColor(1.0F, 1.0F, 1.0F, 1.0F);
         BufferUploader.drawWithShader(bufferbuilder.buildOrThrow());
         RenderSystem.depthMask(true);
         RenderSystem.defaultBlendFunc();
         RenderSystem.enableDepthTest();
         RenderSystem.disableBlend();
         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
      }
   }
}
