package net.ltxprogrammer.changed.client;

import com.mojang.blaze3d.platform.GlStateManager.DestFactor;
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.client.gui.AbilityOverlay;
import net.ltxprogrammer.changed.client.gui.GrabOverlay;
import net.ltxprogrammer.changed.client.gui.TransfurProgressOverlay;
import net.ltxprogrammer.changed.client.gui.VariantBlindnessOverlay;
import net.ltxprogrammer.changed.entity.LivingEntityDataExtension;
import net.ltxprogrammer.changed.fluid.Gas;
import net.ltxprogrammer.changed.fluid.TransfurGas;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

@OnlyIn(Dist.CLIENT)
public class ChangedOverlays {
   protected static final ResourceLocation VIGNETTE_LOCATION = ResourceLocation.parse("textures/misc/vignette.png");
   public static final ResourceLocation DANGER_OVERLAY = Changed.modResource("danger");
   public static final ResourceLocation ABILITY_OVERLAY = Changed.modResource("ability");
   public static final ResourceLocation GRABBED_OVERLAY = Changed.modResource("grabbed");
   public static final ResourceLocation GAS_VFX_OVERLAY = Changed.modResource("gas_vfx");
   public static final ResourceLocation VARIANT_BLINDNESS_OVERLAY = Changed.modResource("variant_blindness");

   public static void registerOverlays(RegisterGuiLayersEvent event) {
      event.registerAboveAll(DANGER_OVERLAY, (graphics, deltaTracker) -> {
         Minecraft mc = Minecraft.getInstance();
         RenderSystem.enableBlend();
         RenderSystem.defaultBlendFunc();
         RenderSystem.disableDepthTest();
         TransfurProgressOverlay.renderDangerOverlay(
            mc.gui, graphics, deltaTracker.getGameTimeDeltaPartialTick(true), graphics.guiWidth(), graphics.guiHeight()
         );
         RenderSystem.enableDepthTest();
         RenderSystem.disableBlend();
      });
      event.registerAbove(DANGER_OVERLAY, ABILITY_OVERLAY, (graphics, deltaTracker) -> {
         Minecraft mc = Minecraft.getInstance();
         RenderSystem.enableBlend();
         RenderSystem.defaultBlendFunc();
         RenderSystem.disableDepthTest();
         AbilityOverlay.renderSelectedAbility(
            mc.gui, graphics, deltaTracker.getGameTimeDeltaPartialTick(true), graphics.guiWidth(), graphics.guiHeight()
         );
         RenderSystem.enableDepthTest();
         RenderSystem.disableBlend();
      });
      event.registerAbove(VanillaGuiLayers.EXPERIENCE_BAR, GRABBED_OVERLAY, (graphics, deltaTracker) -> {
         Minecraft mc = Minecraft.getInstance();
         GrabOverlay.renderProgressBars(
            mc.gui, graphics, deltaTracker.getGameTimeDeltaPartialTick(true), graphics.guiWidth(), graphics.guiHeight()
         );
      });
      event.registerAbove(VanillaGuiLayers.CAMERA_OVERLAYS, GAS_VFX_OVERLAY, (graphics, deltaTracker) -> {
         if (Minecraft.getInstance().cameraEntity instanceof LivingEntityDataExtension ext) {
            ext.isEyeInGas(TransfurGas.class).map(Gas::getColor).ifPresent(color -> {
               int screenWidth = graphics.guiWidth();
               int screenHeight = graphics.guiHeight();
               org.joml.Matrix4f pose = graphics.pose().last().pose();
               RenderSystem.disableDepthTest();
               RenderSystem.depthMask(false);
               RenderSystem.enableBlend();
               RenderSystem.blendFunc(SourceFactor.SRC_ALPHA, DestFactor.ONE);
               graphics.setColor(color.red(), color.green(), color.blue(), 1.0F);
               RenderSystem.setShader(GameRenderer::getPositionTexShader);
               RenderSystem.setShaderTexture(0, VIGNETTE_LOCATION);
               BufferBuilder bufferbuilder = Tesselator.getInstance().begin(Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
               bufferbuilder.addVertex(pose, 0.0F, (float)screenHeight, 0.0F).setUv(0.0F, 1.0F);
               bufferbuilder.addVertex(pose, (float)screenWidth, (float)screenHeight, 0.0F).setUv(1.0F, 1.0F);
               bufferbuilder.addVertex(pose, (float)screenWidth, 0.0F, 0.0F).setUv(1.0F, 0.0F);
               bufferbuilder.addVertex(pose, 0.0F, 0.0F, 0.0F).setUv(0.0F, 0.0F);
               BufferUploader.drawWithShader(bufferbuilder.buildOrThrow());
               RenderSystem.depthMask(true);
               RenderSystem.enableDepthTest();
               graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
               RenderSystem.disableBlend();
               RenderSystem.defaultBlendFunc();
            });
         }
      });
      event.registerBelowAll(VARIANT_BLINDNESS_OVERLAY, (graphics, deltaTracker) -> {
         Minecraft mc = Minecraft.getInstance();
         VariantBlindnessOverlay.render(
            mc.gui, graphics, deltaTracker.getGameTimeDeltaPartialTick(true), graphics.guiWidth(), graphics.guiHeight()
         );
      });
   }
}
