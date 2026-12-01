package net.ltxprogrammer.changed.client.gui;

import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.ability.GrabEntityAbility;
import net.ltxprogrammer.changed.client.tfanimations.TransfurAnimator;
import net.ltxprogrammer.changed.entity.variant.TransfurVariantInstance;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.ltxprogrammer.changed.util.Color3;
import net.ltxprogrammer.changed.util.EntityUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class TransfurProgressOverlay {
   private static final ResourceLocation DANGER_INDICATOR = Changed.modResource("textures/gui/danger.png");

   public static boolean getBlink(float danger, float morph) {
      if (danger < 0.5F) {
         return false;
      } else if (danger < 0.8F) {
         return System.currentTimeMillis() / 250L % 2L == 0L;
      } else {
         return morph <= 0.0F ? System.currentTimeMillis() / 100L % 2L == 0L : true;
      }
   }

   public static void renderDangerOverlay(Gui gui, GuiGraphics graphics, float partialTick, int screenWidth, int screenHeight) {
      Player player = EntityUtil.playerOrNull(Minecraft.getInstance().getCameraEntity());
      if (player != null) {
         float dangerLevel = (float)((double)ProcessTransfur.getPlayerTransfurProgress(player) / ProcessTransfur.getEntityTransfurTolerance(player));
         float coverProgress = 0.0F;
         Color3 morphColor = Color3.WHITE;
         TransfurVariantInstance<?> variant = ProcessTransfur.getPlayerTransfurVariant(player);
         if (variant != null) {
            dangerLevel = 1.0F;
            coverProgress = TransfurAnimator.getCoverProgression(variant.getTransfurProgression(partialTick));
            morphColor = variant.getTransfurColor();
            if (variant.getTransfurProgression(partialTick) >= 1.0F && !variant.isTemporaryFromSuit()) {
               return;
            }

            if (variant.isTemporaryFromSuit() && GrabEntityAbility.getControllingEntity(player) == player) {
               return;
            }
         }

         if (!(dangerLevel <= 0.1F) || !(coverProgress <= 0.0F)) {
            dangerLevel = Mth.clamp(dangerLevel, 0.0F, 1.0F);
            coverProgress = Mth.clamp(coverProgress, 0.0F, 1.0F);
            graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
            TransfurProgressOverlay.Position position = TransfurProgressOverlay.Position.values()[Changed.config.client.transfurMeterPosition.get().ordinal()];
            int x = position.getX((float)screenWidth, player);
            int y = position.getY((float)screenHeight);
            graphics.blit(DANGER_INDICATOR, x, y, 0.0F, 0.0F, 8, 32, 48, 32);
            graphics.blit(
               DANGER_INDICATOR,
               x,
               y + Mth.ceil((1.0F - dangerLevel) * 32.0F),
               8.0F,
               (float)Mth.ceil((1.0F - dangerLevel) * 32.0F),
               8,
               Mth.floor(dangerLevel * 32.0F),
               48,
               32
            );
            if (coverProgress > 0.0F) {
               graphics.setColor(morphColor.red(), morphColor.green(), morphColor.blue(), 1.0F);
               graphics.blit(DANGER_INDICATOR, x - 4, y, 32.0F, 0.0F, 16, Mth.floor(coverProgress * 32.0F), 48, 32);
               graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
            }

            if (getBlink(dangerLevel, coverProgress)) {
               graphics.blit(DANGER_INDICATOR, x - 4, y, 16.0F, 0.0F, 16, 32, 48, 32);
            }
         }
      }
   }

   public static enum Position {
      BOTTOM_LEFT(0.0F, 10, 1.0F, -40, 0, 0),
      HOTBAR_LEFT(0.5F, -110, 1.0F, -40, -29, 0),
      HOTBAR_RIGHT(0.5F, 100, 1.0F, -40, 0, 29);

      private final float xScale;
      private final int xOffset;
      private final float yScale;
      private final int yOffset;
      private final int offhandOffsetLeft;
      private final int offhandOffsetRight;

      private Position(float xScale, int xOffset, float yScale, int yOffset, int offhandOffsetLeft, int offhandOffsetRight) {
         this.xScale = xScale;
         this.xOffset = xOffset;
         this.yScale = yScale;
         this.yOffset = yOffset;
         this.offhandOffsetLeft = offhandOffsetLeft;
         this.offhandOffsetRight = offhandOffsetRight;
      }

      public int getX(float screenWidth, LivingEntity livingEntity) {
         int offset;
         if (livingEntity.getOffhandItem().isEmpty()) {
            offset = 0;
         } else if (livingEntity.getMainArm().getOpposite() == HumanoidArm.LEFT) {
            offset = this.offhandOffsetLeft;
         } else {
            offset = this.offhandOffsetRight;
         }

         return Mth.floor(screenWidth * this.xScale) + this.xOffset + offset;
      }

      public int getY(float screenHeight) {
         return Mth.floor(screenHeight * this.yScale) + this.yOffset;
      }
   }
}
