package net.ltxprogrammer.changed.client.gui;

import java.util.Optional;
import javax.annotation.Nullable;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.entity.variant.TransfurVariant;
import net.ltxprogrammer.changed.entity.variant.TransfurVariantInstance;
import net.ltxprogrammer.changed.init.ChangedTags;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;

public abstract class VariantRadialScreen<T extends AbstractContainerMenu> extends AbstractRadialScreen<T> {
   private static final String PATH_ORGANIC = "textures/gui/radial/organic/";
   private static final String PATH_GOO = "textures/gui/radial/goo/";
   private static final String PATH_ORGANIC_SELECTED = "textures/gui/radial/organic_selected/";
   private static final String PATH_GOO_SELECTED = "textures/gui/radial/goo_selected/";

   public VariantRadialScreen(T menu, Inventory inventory, Component text, TransfurVariantInstance<?> variant) {
      super(
         menu,
         inventory,
         text,
         getColors(variant).setForegroundToBright().background(),
         getColors(variant).setForegroundToBright().foreground(),
         variant.getHost()
      );
   }

   public abstract boolean isSelected(int var1);

   protected ResourceLocation getTextureForSection(@Nullable TransfurVariant<?> variant, int section, boolean thisHovered, boolean anyHovered) {
      boolean renderSelected = thisHovered || !anyHovered && this.isSelected(section);
      return variant != null && !variant.getEntityType().is(ChangedTags.EntityTypes.LATEX)
         ? Changed.modResource((renderSelected ? "textures/gui/radial/organic_selected/" : "textures/gui/radial/organic/") + section + ".png")
         : Changed.modResource((renderSelected ? "textures/gui/radial/goo_selected/" : "textures/gui/radial/goo/") + section + ".png");
   }

   @Override
   public void renderSectionBackground(
      GuiGraphics graphics, int section, double x, double y, float partialTicks, int mouseX, int mouseY, float red, float green, float blue
   ) {
      Optional<Integer> hovered = this.getSectionAt(mouseX, mouseY);
      boolean anyHovered = hovered.isPresent();
      boolean thisHovered = anyHovered && hovered.get() == section;
      graphics.setColor(red, green, blue, 1.0F);
      graphics.blit(
         this.getTextureForSection(TransfurVariant.getEntityVariant((LivingEntity)Minecraft.getInstance().getCameraEntity()), section, thisHovered, anyHovered),
         (int)x - 32 + this.leftPos,
         (int)y - 32 + this.topPos,
         0.0F,
         0.0F,
         64,
         64,
         64,
         64
      );
   }
}
