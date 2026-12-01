package net.ltxprogrammer.changed.client.gui;

import com.mojang.blaze3d.platform.GlStateManager.DestFactor;
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.datafixers.util.Pair;
import java.util.Locale;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.ability.AbstractAbility;
import net.ltxprogrammer.changed.ability.AbstractAbilityInstance;
import net.ltxprogrammer.changed.ability.GrabEntityAbilityInstance;
import net.ltxprogrammer.changed.entity.LivingEntityDataExtension;
import net.ltxprogrammer.changed.entity.variant.TransfurVariant;
import net.ltxprogrammer.changed.init.ChangedAbilities;
import net.ltxprogrammer.changed.init.ChangedEntities;
import net.ltxprogrammer.changed.util.Color3;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class GrabOverlay {
   private static final ResourceLocation GRAB_PROGRESS_BAR_PLAYER = Changed.modResource("textures/gui/grab_progress_bar_player.png");
   private static final ResourceLocation GRAB_PROGRESS_BAR_LATEX = Changed.modResource("textures/gui/grab_progress_bar_latex.png");
   private static final ResourceLocation GRAB_ESCAPE_KEYS = Changed.modResource("textures/gui/grab_escape_keys.png");
   private static final int BAR_WIDTH_PLAYER = 200;
   private static final int BAR_HEIGHT_PLAYER = 32;
   private static final int BAR_WIDTH_LATEX = 182;
   private static final int BAR_HEIGHT_LATEX = 10;
   private static final int KEY_SIZE = 16;

   public static void blit(
      GuiGraphics graphics, ResourceLocation texture, int left, int up, int u0, int v0, int width, int height, int textureWidth, int textureHeight
   ) {
      graphics.blit(texture, left, up, (float)u0, (float)v0, width, height, textureWidth, textureHeight);
   }

   public static void renderBackground(GuiGraphics graphics, ResourceLocation texture, int x, int y, int width, int height, Color3 barColor) {
      graphics.setColor(barColor.red(), barColor.green(), barColor.blue(), 1.0F);
      blit(graphics, texture, x, y, 0, 0, width, height, width, height * 3);
   }

   public static void renderForeground(GuiGraphics graphics, ResourceLocation texture, int x, int y, int width, int height, float progress, Color3 barColor) {
      graphics.setColor(barColor.red(), barColor.green(), barColor.blue(), 1.0F);
      blit(graphics, texture, x, y, 0, height, (int)(progress * (float)width), height, width, height * 3);
   }

   public static void renderSuit(GuiGraphics graphics, ResourceLocation texture, int x, int y, int width, int height, float progress, Color3 barColor) {
      graphics.setColor(barColor.red(), barColor.green(), barColor.blue(), 1.0F);
      float halfWidth = progress * (float)width * 0.5F;
      if (progress >= 1.0F) {
         blit(graphics, texture, x, y, 0, height * 2, width, height, width, height * 3);
      } else {
         int rightOffset = (int)((float)width * 0.5F + (1.0F - progress) * (float)width * 0.5F) + 1;
         blit(graphics, texture, x, y, 0, height * 2, (int)halfWidth, height, width, height * 3);
         blit(graphics, texture, x + rightOffset, y, rightOffset, height * 2, (int)halfWidth, height, width, height * 3);
      }
   }

   private static Color3 getBrightVariantColor(Pair<Color3, Color3> pair) {
      return new AbstractRadialScreen.ColorScheme((Color3)pair.getFirst(), (Color3)pair.getSecond()).setForegroundToBright().foreground();
   }

   public static void renderProgressBarPlayer(GuiGraphics graphics, float partialTicks, int screenWidth, int screenHeight) {
      int x = screenWidth / 2 - 100;
      int y = screenHeight / 2 + 35;
      if (Minecraft.getInstance().cameraEntity instanceof LivingEntityDataExtension ext && ext.getGrabbedBy() != null) {
         GrabEntityAbilityInstance grabAbility = AbstractAbility.getAbilityInstance(
            ext.getGrabbedBy(), (AbstractAbility<GrabEntityAbilityInstance>)ChangedAbilities.GRAB_ENTITY_ABILITY.get()
         );
         if (grabAbility == null) {
            return;
         }

         if (grabAbility.grabbedHasControl) {
            return;
         }

         TransfurVariant<?> tfVariant = grabAbility.entity.getSelfVariant();
         Color3 barColor;
         if (tfVariant != null) {
            barColor = getBrightVariantColor(tfVariant.getColors());
         } else {
            barColor = Color3.WHITE;
         }

         renderBackground(graphics, GRAB_PROGRESS_BAR_PLAYER, x, y, 200, 32, Color3.WHITE);
         renderForeground(graphics, GRAB_PROGRESS_BAR_PLAYER, x, y, 200, 32, grabAbility.getGrabStrength(partialTicks), barColor);
         renderSuit(graphics, GRAB_PROGRESS_BAR_PLAYER, x, y, 200, 32, grabAbility.getSuitTransitionProgress(partialTicks), barColor);
      }
   }

   public static void renderProgressBarLatex(GuiGraphics graphics, float partialTicks, int screenWidth, int screenHeight) {
      int x = screenWidth / 2 - 91;
      int y = screenHeight - 29;
      if (Minecraft.getInstance().cameraEntity instanceof LivingEntity livingCameraEntity) {
         GrabEntityAbilityInstance grabAbility = AbstractAbility.getAbilityInstance(
            livingCameraEntity, (AbstractAbility<GrabEntityAbilityInstance>)ChangedAbilities.GRAB_ENTITY_ABILITY.get()
         );
         if (grabAbility != null) {
            if (grabAbility.grabbedEntity != null) {
               if (!grabAbility.grabbedHasControl) {
                  Color3 barColor = getBrightVariantColor(ChangedEntities.getEntityColor(grabAbility.entity.getChangedEntity()));
                  renderBackground(graphics, GRAB_PROGRESS_BAR_LATEX, x, y, 182, 10, Color3.WHITE);
                  renderForeground(graphics, GRAB_PROGRESS_BAR_LATEX, x, y, 182, 10, grabAbility.getGrabStrength(partialTicks), barColor);
                  renderSuit(graphics, GRAB_PROGRESS_BAR_LATEX, x, y, 182, 10, grabAbility.getSuitTransitionProgress(partialTicks), barColor);
               }
            }
         }
      }
   }

   public static void renderEscapeKeyAt(Gui gui, GuiGraphics graphics, int x, int y, AbstractAbilityInstance.KeyReference key, float alpha) {
      if (!(alpha <= 0.05F)) {
         graphics.setColor(1.0F, 1.0F, 1.0F, alpha);
         int keyX;
         int keyY;
         switch (key) {
            case MOVE_FORWARD:
               keyX = 0;
               keyY = 0;
               break;
            case MOVE_RIGHT:
               keyX = 16;
               keyY = 0;
               break;
            case MOVE_BACKWARD:
               keyX = 16;
               keyY = 16;
               break;
            case MOVE_LEFT:
               keyX = 0;
               keyY = 16;
               break;
            default:
               keyX = 0;
               keyY = 0;
         }

         RenderSystem.setShaderTexture(0, GRAB_ESCAPE_KEYS);
         graphics.blit(GRAB_ESCAPE_KEYS, x, y, (float)keyX, (float)keyY, 16, 16, 32, 32);
         String keyName = key.getName(Minecraft.getInstance().level).getString().toUpperCase(Locale.ROOT);
         Font font = gui.getFont();
         int keyWidth = font.width(keyName);
         int alphaComponent = (int)(alpha * 255.0F) << 24;
         graphics.drawString(font, keyName, x + 8 - keyWidth / 2, y + 5, 16777215 | alphaComponent);
      }
   }

   private static int animateKeySuccess(float ticksUnpressed) {
      float verticalLerp = 1.0F - Mth.clamp(Mth.map(ticksUnpressed, 0.0F, 15.0F, 0.0F, 1.0F), 0.0F, 1.0F);
      float verticalBounce = Mth.map(verticalLerp * verticalLerp * verticalLerp, 1.0F, 0.0F, -25.0F, 25.0F);
      return (int)verticalBounce;
   }

   private static int animateKeyFail(float ticksUnpressed) {
      return 0;
   }

   public static void renderEscapeKeys(Gui gui, GuiGraphics graphics, float partialTicks, int screenWidth, int screenHeight, GrabEntityAbilityInstance ability) {
      graphics.pose().pushPose();
      AbstractAbilityInstance.KeyReference key = ability.currentEscapeKey;
      AbstractAbilityInstance.KeyReference lastKey = ability.lastEscapeKey;
      float ticksUnpressed = (float)ability.ticksUnpressed + partialTicks;
      int x = screenWidth / 2 - 8;
      int y = screenHeight / 2 + 20;
      if (lastKey != null) {
         renderEscapeKeyAt(
            gui, graphics, x, y + animateKeySuccess(ticksUnpressed), lastKey, Mth.clamp(Mth.map(ticksUnpressed, 5.0F, 12.0F, 1.0F, 0.0F), 0.0F, 1.0F)
         );
      }

      if (key != null) {
         renderEscapeKeyAt(gui, graphics, x, y - 25, key, 1.0F);
      }

      graphics.pose().popPose();
   }

   public static void renderEscapeKeys(Gui gui, GuiGraphics graphics, float partialTicks, int screenWidth, int screenHeight) {
      if (Minecraft.getInstance().cameraEntity instanceof LivingEntityDataExtension ext && ext.getGrabbedBy() != null) {
         GrabEntityAbilityInstance grabAbility = AbstractAbility.getAbilityInstance(
            ext.getGrabbedBy(), (AbstractAbility<GrabEntityAbilityInstance>)ChangedAbilities.GRAB_ENTITY_ABILITY.get()
         );
         if (grabAbility == null) {
            return;
         }

         if (grabAbility.grabbedHasControl) {
            return;
         }

         renderEscapeKeys(gui, graphics, partialTicks, screenWidth, screenHeight, grabAbility);
      }
   }

   public static void renderProgressBars(Gui gui, GuiGraphics graphics, float partialTicks, int screenWidth, int screenHeight) {
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      RenderSystem.blendFunc(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA);
      PoseStack stack = graphics.pose();
      stack.pushPose();
      stack.translate(0.5, 0.0, 0.0);
      renderProgressBarPlayer(graphics, partialTicks, screenWidth, screenHeight);
      renderEscapeKeys(gui, graphics, partialTicks, screenWidth, screenHeight);
      stack.popPose();
      renderProgressBarLatex(graphics, partialTicks, screenWidth, screenHeight);
   }
}
