package net.ltxprogrammer.changed.mixin.gui;

import com.google.common.collect.Lists;
import com.google.common.collect.Ordering;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Collection;
import java.util.List;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.client.gui.AbstractRadialScreen;
import net.ltxprogrammer.changed.client.gui.VariantRadialScreen;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.ltxprogrammer.changed.util.Color3;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.Gui.HeartType;
import net.minecraft.client.gui.screens.inventory.EffectRenderingInventoryScreen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.MobEffectTextureManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientMobEffectExtensions;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Gui.class})
public abstract class GuiMixin {
   @Final
   @Shadow
   protected Minecraft minecraft;
   @Unique
   private static final ResourceLocation HOTBAR_SPRITE = ResourceLocation.withDefaultNamespace("hud/hotbar");
   @Unique
   private static final ResourceLocation GUI_LATEX_HEARTS = Changed.modResource("textures/gui/latex_hearts.png");
   @Unique
   private static final ResourceLocation LATEX_INVENTORY_LOCATION = Changed.modResource("textures/gui/latex_inventory.png");

   @Shadow
   protected abstract Player getCameraPlayer();

   @Shadow
   protected abstract void renderSlot(GuiGraphics var1, int var2, int var3, DeltaTracker var4, Player var5, ItemStack var6, int var7);

   @Inject(
      method = {"renderHeart"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void renderHeart(GuiGraphics graphics, HeartType type, int x, int y, boolean hardcore, boolean blinking, boolean half, CallbackInfo callback) {
      if ((Boolean)Changed.config.client.useGoopyHearts.get()) {
         if (type == HeartType.CONTAINER || type == HeartType.NORMAL) {
            if (Minecraft.getInstance().getCameraEntity() instanceof Player player) {
               if (ProcessTransfur.isPlayerNotLatex(player)) {
                  return;
               }

               ProcessTransfur.ifPlayerTransfurred(player, variant -> {
                  var colors = VariantRadialScreen.getColors(variant);
                  var color = type == HeartType.NORMAL ? colors.background() : colors.foreground();
                  int u;
                  if (type == HeartType.CONTAINER) {
                     u = 16 + (blinking ? 9 : 0);
                  } else {
                     u = 16 + (4 + (half ? 1 : 0) + (blinking ? 2 : 0)) * 9;
                  }
                  int v = hardcore ? 45 : 0;
                  RenderSystem.enableBlend();
                  graphics.setColor(color.red(), color.green(), color.blue(), 1.0F);
                  graphics.blit(GUI_LATEX_HEARTS, x, y, u, v, 9, 9);
                  graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
                  graphics.blit(GUI_LATEX_HEARTS, x, y, u, v + 9, 9, 9);
                  RenderSystem.disableBlend();
                  callback.cancel();
               });
            }
         }
      }
   }

   @Inject(
      method = {"renderEffects"},
      at = {@At("HEAD")},
      cancellable = true
   )
   protected void renderEffects(GuiGraphics graphics, DeltaTracker deltaTracker, CallbackInfo callback) {
      if ((Boolean)Changed.config.client.useGoopyInventory.get()) {
         ProcessTransfur.ifPlayerTransfurred(
            this.minecraft.player,
            variant -> {
               if (!ProcessTransfur.isPlayerNotLatex(this.minecraft.player)) {
                  AbstractRadialScreen.ColorScheme colorPair = AbstractRadialScreen.getColors(variant);
                  Collection<MobEffectInstance> collection = this.minecraft.player.getActiveEffects();
                  if (!collection.isEmpty()) {
                     if (this.minecraft.screen instanceof EffectRenderingInventoryScreen effectrenderinginventoryscreen
                        && effectrenderinginventoryscreen.canSeeEffects()) {
                        return;
                     }

                     RenderSystem.enableBlend();
                     int j1 = 0;
                     int k1 = 0;
                     MobEffectTextureManager mobeffecttexturemanager = this.minecraft.getMobEffectTextures();
                     List<Runnable> list = Lists.newArrayListWithExpectedSize(collection.size());

                     for (MobEffectInstance mobeffectinstance : Ordering.natural().reverse().sortedCopy(collection)) {
                        net.minecraft.core.Holder<MobEffect> mobeffect = mobeffectinstance.getEffect();
                        IClientMobEffectExtensions renderer = IClientMobEffectExtensions.of(mobeffectinstance);
                        if (renderer.isVisibleInGui(mobeffectinstance) && mobeffectinstance.showIcon()) {
                           int i = graphics.guiWidth();
                           int j = 1;
                           if (this.minecraft.isDemo()) {
                              j += 15;
                           }

                           if (mobeffect.value().isBeneficial()) {
                              j1++;
                              i -= 25 * j1;
                           } else {
                              k1++;
                              i -= 25 * k1;
                              j += 26;
                           }

                           graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
                           float f = 1.0F;
                           if (mobeffectinstance.isAmbient()) {
                              graphics.blit(LATEX_INVENTORY_LOCATION, i, j, 677.0F, 166.0F, 24, 24, 768, 256);
                              graphics.setColor(colorPair.background().red(), colorPair.background().green(), colorPair.background().blue(), 1.0F);
                              graphics.blit(LATEX_INVENTORY_LOCATION, i, j, 165.0F, 166.0F, 24, 24, 768, 256);
                           } else {
                              graphics.blit(LATEX_INVENTORY_LOCATION, i, j, 653.0F, 166.0F, 24, 24, 768, 256);
                              graphics.setColor(colorPair.background().red(), colorPair.background().green(), colorPair.background().blue(), 1.0F);
                              graphics.blit(LATEX_INVENTORY_LOCATION, i, j, 141.0F, 166.0F, 24, 24, 768, 256);
                              if (mobeffectinstance.getDuration() <= 200) {
                                 int k = 10 - mobeffectinstance.getDuration() / 20;
                                 f = Mth.clamp((float)mobeffectinstance.getDuration() / 10.0F / 5.0F * 0.5F, 0.0F, 0.5F)
                                    + Mth.cos((float)mobeffectinstance.getDuration() * (float) Math.PI / 5.0F)
                                       * Mth.clamp((float)k / 10.0F * 0.25F, 0.0F, 0.25F);
                              }
                           }

                           graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
                           TextureAtlasSprite textureatlassprite = mobeffecttexturemanager.get(mobeffect);
                           int l = i;
                           int i1 = j;
                           float f1 = f;
                           list.add(() -> {
                              graphics.setColor(1.0F, 1.0F, 1.0F, f1);
                              graphics.blit(l + 3, i1 + 3, 0, 18, 18, textureatlassprite);
                           });
                           renderer.renderGuiIcon(mobeffectinstance, (Gui)(Object)this, graphics, i, j, 0.0F, f);
                        }
                     }

                     list.forEach(Runnable::run);
                     graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
                  }

                  callback.cancel();
               }
            }
         );
      }
   }

   @Inject(
      method = {"renderHotbar"},
      at = {@At("HEAD")},
      cancellable = true
   )
   protected void renderHotbar(GuiGraphics graphics, DeltaTracker deltaTracker, CallbackInfo callback) {
      ProcessTransfur.ifPlayerTransfurred(this.minecraft.player, variant -> {
         if (!variant.getItemUseMode().showHotbar) {
            callback.cancel();
            Player player = this.getCameraPlayer();
            if (player != null) {
               RenderSystem.enableBlend();
               graphics.setColor(1.0F, 1.0F, 1.0F, 0.25F);
               graphics.blitSprite(HOTBAR_SPRITE, graphics.guiWidth() / 2 - 91, graphics.guiHeight() - 22, 182, 22);
               graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
               RenderSystem.disableBlend();
            }
         }
      });
   }

   @Inject(
      method = {"renderSelectedItemName(Lnet/minecraft/client/gui/GuiGraphics;I)V"},
      at = {@At("HEAD")},
      cancellable = true,
      remap = false
   )
   public void renderSelectedItemName(GuiGraphics graphics, int yShift, CallbackInfo callback) {
      ProcessTransfur.ifPlayerTransfurred(this.minecraft.player, variant -> {
         if (!variant.getItemUseMode().showHotbar) {
            callback.cancel();
         }
      });
   }
}
