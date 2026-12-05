package net.ltxprogrammer.changed.mixin.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.client.gui.AbstractRadialScreen;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.EffectRenderingInventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@OnlyIn(Dist.CLIENT)
@Mixin({EffectRenderingInventoryScreen.class})
public abstract class EffectRenderingInventoryScreenMixin<T extends AbstractContainerMenu> extends AbstractContainerScreen<T> {
   @Unique
   private static final ResourceLocation LATEX_INVENTORY_LOCATION = Changed.modResource("textures/gui/latex_inventory.png");

   public EffectRenderingInventoryScreenMixin(T menu, Inventory inv, Component title) {
      super(menu, inv, title);
   }

   @Inject(
      method = {"renderBackgrounds"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void renderBackgrounds(GuiGraphics graphics, int x, int height, Iterable<MobEffectInstance> effects, boolean wide, CallbackInfo callback) {
      if ((Boolean)Changed.config.client.useGoopyInventory.get()) {
         ProcessTransfur.ifPlayerTransfurred(this.minecraft.player, variant -> {
            if (!ProcessTransfur.isPlayerNotLatex(this.minecraft.player)) {
               AbstractRadialScreen.ColorScheme colorPair = AbstractRadialScreen.getColors(variant);
               RenderSystem.enableBlend();
               RenderSystem.setShaderTexture(0, LATEX_INVENTORY_LOCATION);
               int i = this.topPos;

               for (MobEffectInstance effect : effects) {
                  graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
                  if (wide) {
                     graphics.blit(LATEX_INVENTORY_LOCATION, x, i, 512.0F, 166.0F, 120, 32, 768, 256);
                  } else {
                     graphics.blit(LATEX_INVENTORY_LOCATION, x, i, 512.0F, 198.0F, 32, 32, 768, 256);
                  }

                  graphics.setColor(colorPair.background().red(), colorPair.background().green(), colorPair.background().blue(), 1.0F);
                  if (wide) {
                     graphics.blit(LATEX_INVENTORY_LOCATION, x, i, 0.0F, 166.0F, 120, 32, 768, 256);
                  } else {
                     graphics.blit(LATEX_INVENTORY_LOCATION, x, i, 0.0F, 198.0F, 32, 32, 768, 256);
                  }

                  i += height;
               }

               graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
               RenderSystem.disableBlend();
               callback.cancel();
            }
         });
      }
   }
}
