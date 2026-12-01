package net.ltxprogrammer.changed.client.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.world.inventory.TamedDarkLatexInventoryMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class TamedDarkLatexInventoryScreen extends AbstractContainerScreen<TamedDarkLatexInventoryMenu> {
   private final TamedDarkLatexInventoryMenu menu;
   private float xMouse;
   private float yMouse;
   private static final ResourceLocation texture = Changed.modResource("textures/gui/tamed_dl_inventory.png");

   public TamedDarkLatexInventoryScreen(TamedDarkLatexInventoryMenu menu, Inventory inventory, Component text) {
      super(menu, inventory, text);
      this.menu = menu;
      this.imageWidth = 212;
      this.imageHeight = 166;
   }

   public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
      super.render(graphics, mouseX, mouseY, partialTicks);
      this.xMouse = (float)mouseX;
      this.yMouse = (float)mouseY;
      this.renderTooltip(graphics, mouseX, mouseY);
   }

   protected void renderLabels(GuiGraphics graphics, int gx, int gy) {
   }

   protected void renderBg(GuiGraphics graphics, float partialTicks, int gx, int gy) {
      graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      graphics.blit(texture, this.leftPos, this.topPos, 0.0F, 0.0F, this.imageWidth, this.imageHeight, this.imageWidth, this.imageHeight);
      RenderSystem.disableBlend();
      int i = this.leftPos;
      int j = this.topPos;
      InventoryScreen.renderEntityInInventoryFollowsMouse(graphics, i + 26, j + 8, i + 75, j + 78, 30, 0.0625F, this.xMouse, this.yMouse, this.menu.tamedDarkLatex);
   }

   public boolean keyPressed(int key, int b, int c) {
      if (key == 256) {
         this.minecraft.player.closeContainer();
         return true;
      } else {
         return super.keyPressed(key, b, c);
      }
   }

   public void containerTick() {
      super.containerTick();
   }
}
