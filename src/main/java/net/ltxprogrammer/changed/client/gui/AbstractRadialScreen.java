package net.ltxprogrammer.changed.client.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.datafixers.util.Pair;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.entity.variant.TransfurVariantInstance;
import net.ltxprogrammer.changed.util.Color3;
import net.ltxprogrammer.changed.util.SingleRunnable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.neoforged.neoforge.client.event.ContainerScreenEvent.Render.Background;
import net.neoforged.neoforge.client.event.ContainerScreenEvent.Render.Foreground;

public abstract class AbstractRadialScreen<T extends AbstractContainerMenu> extends AbstractContainerScreen<T> {
   static final ResourceLocation ICON_OVERLAY_LOCATION = ResourceLocation.parse("textures/gui/resource_packs.png");
   public final T menu;
   private int tickCount = 0;
   private int viewOffsetO = 0;
   private int viewOffset = 0;
   private int viewTransitionTicksLeft = 0;
   private static final int VIEW_TRANSITION_LENGTH = 8;
   private final Color3 primaryColor;
   private final Color3 secondaryColor;
   public final LivingEntity centerEntity;
   private static final double RADIAL_DISTANCE = 90.0;

   private float getViewOffset() {
      return Mth.lerp((float)this.viewTransitionTicksLeft / 8.0F, (float)this.viewOffset, (float)this.viewOffsetO);
   }

   public AbstractRadialScreen(T menu, Inventory inventory, Component text, Color3 primary, Color3 secondary) {
      this(menu, inventory, text, primary, secondary, Minecraft.getInstance().player);
   }

   public AbstractRadialScreen(T menu, Inventory inventory, Component text, Color3 primary, Color3 secondary, LivingEntity centerEntity) {
      super(menu, inventory, text);
      this.menu = menu;
      this.primaryColor = primary;
      this.secondaryColor = secondary;
      this.centerEntity = centerEntity;
   }

   protected void init() {
      super.init();
      this.imageWidth = this.width;
      this.imageHeight = this.height;
      this.leftPos = this.width / 2;
      this.topPos = this.height / 2;
   }

   public abstract int getCount();

   public static AbstractRadialScreen.ColorScheme getColors(@Nullable TransfurVariantInstance<?> variant) {
      if (variant == null) {
         return new AbstractRadialScreen.ColorScheme(Color3.WHITE, Color3.GRAY);
      } else {
         Pair<Color3, Color3> colors = variant.getColors();
         return new AbstractRadialScreen.ColorScheme((Color3)colors.getFirst(), (Color3)colors.getSecond());
      }
   }

   private static double calcOffset(int section) {
      return section % 2 == 0 ? 0.04 : -0.04;
   }

   public Optional<Integer> getSectionAt(int mouseX, int mouseY) {
      double off = (double)this.getViewOffset();
      int offFloor = (int)Math.floor((double)this.getViewOffset());
      int offCiel = (int)Math.ceil((double)this.getViewOffset());
      double offFrac = Mth.frac(off);

      for (int sect = offFloor; sect < 8 + offCiel && sect < this.getCount() && sect <= this.tickCount; sect++) {
         double dbl = ((double)sect - offFrac + 0.5 + calcOffset(sect - offFloor) - (double)offFloor) / 8.0;
         double anim;
         if (sect < offCiel) {
            anim = 1.0 + (off - (double)sect);
            dbl = 0.0625;
         } else if (sect >= 8 + offFloor) {
            anim = 1.0 + (1.0 - (8.0 + off - (double)sect));
            dbl = 0.9375;
         } else {
            anim = 1.0;
         }

         int x = (int)(Math.sin(dbl * Math.PI * 2.0) * 90.0);
         int y = -((int)(Math.cos(dbl * Math.PI * 2.0) * 90.0 * anim));
         int minX = x - 24 + this.leftPos;
         int maxX = minX + 48;
         int minY = y - 24 + this.topPos;
         int maxY = minY + 48;
         if (mouseX >= minX && mouseX <= maxX && mouseY >= minY && mouseY <= maxY) {
            return Optional.of(sect);
         }
      }

      return Optional.empty();
   }

   @Nullable
   public abstract List<Component> tooltipsFor(int var1);

   public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
      net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new Background(this, graphics, mouseX, mouseY));
      this.renderBackground(graphics, mouseX, mouseY, partialTicks);
      net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new Foreground(this, graphics, mouseX, mouseY));
      this.renderBg(graphics, partialTicks, mouseX, mouseY);
      graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
      this.getSectionAt(mouseX, mouseY).ifPresent(section -> {
         List<Component> toolTips = this.tooltipsFor(section);
         if (toolTips != null) {
            graphics.renderTooltip(this.font, toolTips, Optional.empty(), mouseX, mouseY);
         }
      });
   }

   public abstract void renderSectionBackground(
      GuiGraphics var1, int var2, double var3, double var5, float var7, int var8, int var9, float var10, float var11, float var12
   );

   public abstract void renderSectionForeground(
      GuiGraphics var1, int var2, double var3, double var5, float var7, int var8, int var9, float var10, float var11, float var12, float var13
   );

   protected void renderBg(GuiGraphics graphics, float partialTicks, int gx, int gy) {
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();

      for (int sect = 0; sect < 8 && sect <= this.tickCount; sect++) {
         double dbl = ((double)sect + 0.5 + calcOffset(sect)) / 8.0;
         int x = (int)(Math.sin(dbl * Math.PI * 2.0) * 90.0);
         int y = -((int)(Math.cos(dbl * Math.PI * 2.0) * 90.0));
         this.renderSectionBackground(
            graphics, sect, (double)x, (double)y, partialTicks, gx, gy, this.primaryColor.red(), this.primaryColor.green(), this.primaryColor.blue()
         );
      }

      double off = (double)this.getViewOffset();
      int offFloor = (int)Math.floor((double)this.getViewOffset());
      int offCiel = (int)Math.ceil((double)this.getViewOffset());
      double offFrac = Mth.frac(off);

      for (int sect = offFloor; sect < 8 + offCiel && sect < this.getCount() && sect <= this.tickCount; sect++) {
         double dbl = ((double)sect - offFrac + 0.5 + calcOffset(sect - offFloor) - (double)offFloor) / 8.0;
         double anim;
         if (sect < offCiel) {
            anim = 1.0 + (off - (double)sect);
            dbl = 0.0625;
         } else if (sect >= 8 + offFloor) {
            anim = 1.0 + (1.0 - (8.0 + off - (double)sect));
            dbl = 0.9375;
         } else {
            anim = 1.0;
         }

         int x = (int)(Math.sin(dbl * Math.PI * 2.0) * 90.0);
         int y = -((int)(Math.cos(dbl * Math.PI * 2.0) * 90.0 * anim));
         this.renderSectionForeground(
            graphics,
            sect,
            (double)x,
            (double)y,
            partialTicks,
            gx,
            gy,
            this.secondaryColor.red(),
            this.secondaryColor.green(),
            this.secondaryColor.blue(),
            (float)anim
         );
      }

      graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
      InventoryScreen.renderEntityInInventoryFollowsMouse(
         graphics, this.leftPos - 30, this.topPos - 30, this.leftPos + 30, this.topPos + 60, 38, 0.0625F, (float)gx, (float)gy, this.centerEntity
      );
      RenderSystem.disableBlend();
   }

   public abstract boolean handleClicked(int var1, SingleRunnable var2);

   public void scrollDown() {
      if (this.viewOffset + 8 < this.getCount()) {
         this.viewOffsetO = this.viewOffset++;
         this.viewTransitionTicksLeft = 8;
      }
   }

   public void scrollUp() {
      if (this.viewOffset > 0) {
         this.viewOffsetO = this.viewOffset--;
         this.viewTransitionTicksLeft = 8;
      }
   }

   public boolean mouseScrolled(double scrollX, double scrollY, double scrollDelta) {
      if (scrollDelta < 0.01 && this.viewTransitionTicksLeft <= 0) {
         this.scrollDown();
      } else if (scrollDelta > 0.01 && this.viewTransitionTicksLeft <= 0) {
         this.scrollUp();
      }

      return true;
   }

   public boolean mouseClicked(double p_97748_, double p_97749_, int p_97750_) {
      Optional<Integer> section = this.getSectionAt((int)p_97748_, (int)p_97749_);
      if (section.isPresent()) {
         SingleRunnable single = new SingleRunnable(this.minecraft.player::closeContainer);
         if (this.handleClicked(section.get(), single)) {
            Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
            single.run();
            return true;
         }
      }

      return false;
   }

   public boolean keyPressed(int key, int b, int c) {
      if (key == 256) {
         this.minecraft.player.closeContainer();
         return true;
      } else {
         if (key >= 49 && key <= 57) {
            int idx = key - 49 + this.viewOffset;
            SingleRunnable single = new SingleRunnable(this.minecraft.player::closeContainer);
            if (idx < this.getCount() && this.handleClicked(idx, single)) {
               single.run();
               return true;
            }
         }

         if (key == 262) {
            this.scrollDown();
         }

         if (key == 263) {
            this.scrollUp();
         }

         return super.keyPressed(key, b, c);
      }
   }

   public void containerTick() {
      super.containerTick();
      this.tickCount++;
      if (this.viewTransitionTicksLeft > 0) {
         this.viewTransitionTicksLeft--;
      }
   }

   public static record ColorScheme(Color3 background, Color3 foreground) {
      public AbstractRadialScreen.ColorScheme setForegroundToBright() {
         Color3 newBack = this.background;
         Color3 newFore = this.foreground;
         if (this.background.brightness() > this.foreground.brightness()) {
            newBack = this.foreground;
            newFore = this.background;
         }

         if (newBack.brightness() < 0.0625F) {
            newBack = newBack.add(0.0625F).clamp();
         }

         if (newFore.brightness() - newBack.brightness() < 0.125F) {
            newFore = newFore.add(0.125F).clamp();
         }

         return new AbstractRadialScreen.ColorScheme(newBack, newFore);
      }
   }
}
