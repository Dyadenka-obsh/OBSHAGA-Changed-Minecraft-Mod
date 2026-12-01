package net.ltxprogrammer.changed.client.gui;

import java.util.ArrayList;
import java.util.List;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.init.ChangedSounds;
import net.ltxprogrammer.changed.world.inventory.KeypadMenu;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Range;

public class KeypadScreen extends AbstractContainerScreen<KeypadMenu> {
   private static final ResourceLocation BACKGROUND = Changed.modResource("textures/gui/keypad.png");
   private static final ResourceLocation NUMERALS = Changed.modResource("textures/gui/numerals.png");
   private final List<Byte> attemptedCode = new ArrayList<>();
   private final Player player;

   public KeypadScreen(KeypadMenu menu, Inventory inventory, Component title) {
      super(menu, inventory, title);
      this.imageWidth = 233;
      this.imageHeight = 61;
      this.player = inventory.player;
   }

   private void renderNumeral(GuiGraphics graphics, @Range(from = 0L,to = 10L) byte numeral, int x, int y) {
      if (numeral != 10 || this.player.tickCount % 10 < 5) {
         int numX;
         int numY;
         if (numeral >= 1 && numeral < 8) {
            numX = 22 * (numeral - 1);
            numY = 0;
         } else if (numeral >= 8 && numeral < 10) {
            numX = 22 * (numeral - 8);
            numY = 30;
         } else if (numeral == 0) {
            numX = 44;
            numY = 30;
         } else {
            numX = 66;
            numY = 30;
         }

         graphics.blit(NUMERALS, x, y, (float)numX, (float)numY, 22, 30, 158, 64);
      }
   }

   protected void renderBg(GuiGraphics graphics, float partialTicks, int x, int y) {
      graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
      graphics.blit(BACKGROUND, this.leftPos, this.topPos, 0.0F, 0.0F, this.imageWidth, this.imageHeight, this.imageWidth, this.imageHeight);

      for (int idx = 0; idx < 8; idx++) {
         int numX = this.leftPos + 8 + idx * 28;
         int numY = this.topPos + 22;
         if (idx < this.attemptedCode.size()) {
            this.renderNumeral(graphics, this.attemptedCode.get(idx), numX, numY);
         } else {
            if (idx != this.attemptedCode.size()) {
               break;
            }

            this.renderNumeral(graphics, (byte)10, numX, numY);
         }
      }
   }

   protected void renderLabels(GuiGraphics graphics, int x, int y) {
      graphics.drawString(this.font, this.title, this.titleLabelX, this.titleLabelY, 4210752, false);
   }

   public boolean keyPressed(int key, int b, int c) {
      if (key == 257 || key == 335) {
         ((KeypadMenu)this.menu).useCode(this.attemptedCode);
         this.player.closeContainer();
         return true;
      } else if (!this.attemptedCode.isEmpty() && key == 259) {
         Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI((SoundEvent)ChangedSounds.KEYPAD_CLICK.get(), 1.0F));
         this.attemptedCode.remove(this.attemptedCode.size() - 1);
         return true;
      } else if (this.attemptedCode.size() >= 8) {
         return super.keyPressed(key, b, c);
      } else if (key >= 48 && key <= 57) {
         Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI((SoundEvent)ChangedSounds.KEYPAD_CLICK.get(), 1.0F));
         this.attemptedCode.add((byte)(key - 48));
         return true;
      } else if (key >= 320 && key <= 329) {
         Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI((SoundEvent)ChangedSounds.KEYPAD_CLICK.get(), 1.0F));
         this.attemptedCode.add((byte)(key - 320));
         return true;
      } else {
         return super.keyPressed(key, b, c);
      }
   }
}
