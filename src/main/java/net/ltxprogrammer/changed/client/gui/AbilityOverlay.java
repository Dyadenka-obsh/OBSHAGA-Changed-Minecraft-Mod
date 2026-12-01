package net.ltxprogrammer.changed.client.gui;

import com.mojang.blaze3d.platform.GlStateManager.DestFactor;
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor;
import com.mojang.blaze3d.systems.RenderSystem;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.ability.AbstractAbility;
import net.ltxprogrammer.changed.ability.AbstractAbilityInstance;
import net.ltxprogrammer.changed.client.ChangedClient;
import net.ltxprogrammer.changed.entity.variant.TransfurVariantInstance;
import net.ltxprogrammer.changed.init.ChangedTags;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.ltxprogrammer.changed.util.EntityUtil;
import net.ltxprogrammer.changed.util.Transition;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class AbilityOverlay {
   private static final ResourceLocation ABILITY_BACKGROUNDS = Changed.modResource("textures/gui/ability_backgrounds.png");

   public static void renderBackground(
      int x,
      int y,
      GuiGraphics graphics,
      AbstractRadialScreen.ColorScheme scheme,
      Player player,
      TransfurVariantInstance<?> variant,
      AbstractAbilityInstance selected
   ) {
      RenderSystem.setShaderTexture(0, ABILITY_BACKGROUNDS);
      RenderSystem.enableDepthTest();
      graphics.setColor(scheme.background().red(), scheme.background().green(), scheme.background().blue(), 1.0F);
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      RenderSystem.blendFunc(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA);
      AbstractAbility.Controller controller = selected.getController();
      int cool = selected.canUse() ? (int)(controller.coolDownPercent() * 32.0F) : 0;
      int active = cool >= 32 ? (int)(controller.getProgressActive() * 32.0F) : 0;
      int gooOrNot = variant.getParent().getEntityType().is(ChangedTags.EntityTypes.LATEX) ? 0 : 32;
      graphics.blit(ABILITY_BACKGROUNDS, x, y, (float)gooOrNot, 0.0F, 32, 32, 64, 96);
      if (cool > 0) {
         graphics.blit(ABILITY_BACKGROUNDS, x, y + (32 - cool), (float)gooOrNot, (float)(32 + (32 - cool)), 32, cool, 64, 96);
      }

      if (active > 0) {
         graphics.setColor(scheme.foreground().red(), scheme.foreground().green(), scheme.foreground().blue(), 1.0F);
         graphics.blit(ABILITY_BACKGROUNDS, x, y + (32 - active), (float)gooOrNot, (float)(64 + (32 - active)), 32, active, 64, 96);
      }
      graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
   }

   public static void renderForeground(
      int x,
      int y,
      GuiGraphics graphics,
      AbstractRadialScreen.ColorScheme scheme,
      Player player,
      TransfurVariantInstance<?> variant,
      AbstractAbilityInstance selected
   ) {
      ChangedClient.abilityRenderer.getOrThrow().renderAndDecorateAbility(graphics, player, selected, x, y, 32, 1.0F, true, 0);
   }

   public static void renderSelectedAbility(Gui gui, GuiGraphics graphics, float partialTick, int screenWidth, int screenHeight) {
      ProcessTransfur.ifPlayerTransfurred(
         EntityUtil.playerOrNull(Minecraft.getInstance().cameraEntity),
         (player, variant) -> {
            AbstractAbilityInstance ability = variant.getSelectedAbility();
            if (ability != null && ability.getUseType() != AbstractAbility.UseType.MENU) {
               if (!variant.isTemporaryFromSuit()) {
                  if (variant.shouldApplyAbilities()) {
                     int offset = (int)(
                        Transition.easeInOutSine(
                              Mth.clamp(
                                 Mth.map((float)variant.getTicksSinceLastAbilityActivity() + partialTick, 100.0F, 130.0F, 0.0F, 1.0F), 0.0F, 1.0F
                              )
                           )
                           * 40.0F
                     );
                     if (offset < 39) {
                        AbstractRadialScreen.ColorScheme color = AbstractRadialScreen.getColors(variant).setForegroundToBright();
                        renderBackground(10 - offset, screenHeight - 42 + offset, graphics, color, player, variant, ability);
                        renderForeground(15 - offset, screenHeight - 47 + offset, graphics, color, player, variant, ability);
                     }
                  }
               }
            }
         }
      );
   }
}
