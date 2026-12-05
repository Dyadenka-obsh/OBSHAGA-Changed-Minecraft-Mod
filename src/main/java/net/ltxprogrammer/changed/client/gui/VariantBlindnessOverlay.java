package net.ltxprogrammer.changed.client.gui;

import com.mojang.blaze3d.platform.GlStateManager.DestFactor;
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import net.ltxprogrammer.changed.entity.VisionType;
import net.ltxprogrammer.changed.entity.variant.TransfurVariantInstance;
import net.ltxprogrammer.changed.init.ChangedLatexTypes;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.ltxprogrammer.changed.util.Color3;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public class VariantBlindnessOverlay {
   private static final ResourceLocation TEXTURE = ResourceLocation.parse("textures/misc/white.png");
   private static final float ALPHA = 0.45F;
   private static float alphaO = 0.0F;

   public static void render(Gui gui, GuiGraphics graphics, float partialTicks, int screenWidth, int screenHeight) {
      Player player = Minecraft.getInstance().player;
      if (ProcessTransfur.isPlayerTransfurred(player)) {
         TransfurVariantInstance<?> variant = ProcessTransfur.getPlayerTransfurVariant(player);
         if (variant != null) {
            if (!player.hasEffect(MobEffects.NIGHT_VISION)) {
               if (variant.visionType == VisionType.REDUCED) {
                  Color3 color = (Color3)variant.getColors().getFirst();
                  Vec3 eyePosition = player.getEyePosition(partialTicks);
                  float darkness = (float)(
                        15
                           - player.level()
                              .getRawBrightness(
                                 new BlockPos(Mth.floor(eyePosition.x), Mth.floor(eyePosition.y), Mth.floor(eyePosition.z)), 0
                              )
                     )
                     / 15.0F;
                  float alpha;
                  if (variant.getLatexType() == ChangedLatexTypes.DARK_LATEX.get()) {
                     alpha = Mth.lerp(0.65F, alphaO, darkness * 0.45F);
                  } else {
                     alpha = 0.45F * ((Double)Minecraft.getInstance().options.screenEffectScale().get()).floatValue();
                  }

                  alphaO = alpha;
                  RenderSystem.disableDepthTest();
                  RenderSystem.depthMask(false);
                  RenderSystem.enableBlend();
                  RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
                  RenderSystem.setShaderTexture(0, TEXTURE);
                  RenderSystem.enableBlend();
                  RenderSystem.blendFunc(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA);
                  graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
                  org.joml.Matrix4f pose = graphics.pose().last().pose();
                  BufferBuilder bufferbuilder = Tesselator.getInstance().begin(Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
                  bufferbuilder.addVertex(pose, 0.0F, (float)screenHeight, 0.0F)
                     .setUv(0.0F, 1.0F)
                     .setColor(color.red(), color.green(), color.blue(), alpha);
                  bufferbuilder.addVertex(pose, (float)screenWidth, (float)screenHeight, 0.0F)
                     .setUv(1.0F, 1.0F)
                     .setColor(color.red(), color.green(), color.blue(), alpha);
                  bufferbuilder.addVertex(pose, (float)screenWidth, 0.0F, 0.0F)
                     .setUv(1.0F, 0.0F)
                     .setColor(color.red(), color.green(), color.blue(), alpha);
                  bufferbuilder.addVertex(pose, 0.0F, 0.0F, 0.0F).setUv(0.0F, 0.0F).setColor(color.red(), color.green(), color.blue(), alpha);
                  com.mojang.blaze3d.vertex.BufferUploader.drawWithShader(bufferbuilder.buildOrThrow());
                  RenderSystem.depthMask(true);
                  RenderSystem.defaultBlendFunc();
                  RenderSystem.enableDepthTest();
                  RenderSystem.disableBlend();
                  graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
               }
            }
         }
      }
   }
}
