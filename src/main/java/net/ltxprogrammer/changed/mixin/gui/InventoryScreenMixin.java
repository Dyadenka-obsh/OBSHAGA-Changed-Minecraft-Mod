package net.ltxprogrammer.changed.mixin.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.client.gui.AbstractRadialScreen;
import net.ltxprogrammer.changed.data.AccessorySlots;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.ltxprogrammer.changed.util.Color3;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.screens.inventory.EffectRenderingInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeUpdateListener;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.InventoryMenu;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@OnlyIn(Dist.CLIENT)
@Mixin({InventoryScreen.class})
public abstract class InventoryScreenMixin extends EffectRenderingInventoryScreen<InventoryMenu> implements RecipeUpdateListener {
   @Shadow
   private float xMouse;
   @Shadow
   private float yMouse;
   @Unique
   private static final ResourceLocation LATEX_INVENTORY_LOCATION = Changed.modResource("textures/gui/latex_inventory.png");
   @Unique
   private static final ResourceLocation ACCESSORY_ICON = Changed.modResource("textures/gui/basic_player_info.png");

   public InventoryScreenMixin(InventoryMenu menu, Inventory inv, Component title) {
      super(menu, inv, title);
   }

   @Inject(
      method = {"init"},
      at = {@At("RETURN")}
   )
   protected void addAccessoryButton(CallbackInfo ci) {
      this.addRenderableWidget(
         new ImageButton(
            this.leftPos - 24,
            this.height / 2 - 22,
            20,
            20,
            new net.minecraft.client.gui.components.WidgetSprites(ACCESSORY_ICON, ACCESSORY_ICON),
            button -> AccessorySlots.openAccessoriesMenu(((InventoryMenu)this.menu).owner, ((InventoryMenu)this.menu).getCarried())
         )
      );
   }

   @Inject(
      method = {"renderLabels"},
      at = {@At("HEAD")},
      cancellable = true
   )
   protected void renderLabels(GuiGraphics graphics, int p_98890_, int p_98891_, CallbackInfo callback) {
      if (this.minecraft != null) {
         if ((Boolean)Changed.config.client.useGoopyInventory.get()) {
            ProcessTransfur.ifPlayerTransfurred(this.minecraft.player, variant -> {
               if (!ProcessTransfur.isPlayerNotLatex(this.minecraft.player)) {
                  AbstractRadialScreen.ColorScheme colorPair = AbstractRadialScreen.getColors(variant);
                  Color3 primary = colorPair.background();
                  Color3 secondary = colorPair.foreground();
                  int textColor = primary.brightness() > 0.5F ? 0 : 16777215;
                  if (Mth.abs(secondary.brightness() - primary.brightness()) > 0.1F) {
                     textColor = secondary.toInt();
                  }

                  graphics.drawString(this.font, this.title, this.titleLabelX, this.titleLabelY, textColor, false);
                  callback.cancel();
               }
            });
         }
      }
   }

   @Inject(
      method = {"renderBg"},
      at = {@At("HEAD")},
      cancellable = true
   )
   protected void renderBg(GuiGraphics graphics, float p_98871_, int p_98872_, int p_98873_, CallbackInfo callback) {
      if (this.minecraft != null) {
         if ((Boolean)Changed.config.client.useGoopyInventory.get()) {
            ProcessTransfur.ifPlayerTransfurred(
               this.minecraft.player,
               variant -> {
                  if (!ProcessTransfur.isPlayerNotLatex(this.minecraft.player)) {
                     int i = this.leftPos;
                     int j = this.topPos;
                     AbstractRadialScreen.ColorScheme colorPair = AbstractRadialScreen.getColors(variant);
                     Color3 primary = colorPair.background();
                     Color3 secondary = colorPair.foreground();
                     RenderSystem.setShader(GameRenderer::getPositionTexShader);
                     RenderSystem.setShaderTexture(0, LATEX_INVENTORY_LOCATION);
                     graphics.setColor(secondary.red(), secondary.green(), secondary.blue(), 1.0F);
                     graphics.blit(LATEX_INVENTORY_LOCATION, i, j, 256.0F, 0.0F, this.imageWidth, this.imageHeight, 768, 256);
                     graphics.setColor(primary.red(), primary.green(), primary.blue(), 1.0F);
                     graphics.blit(LATEX_INVENTORY_LOCATION, i, j, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 768, 256);
                     graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
                     InventoryScreen.renderEntityInInventoryFollowsMouse(
                        graphics, i + 26, j + 8, i + 75, j + 78, 30, 0.0625F, this.xMouse, this.yMouse, this.minecraft.player
                     );
                     callback.cancel();
                  }
               }
            );
         }
      }
   }
}
