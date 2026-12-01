package net.ltxprogrammer.changed.client.gui;

import com.mojang.blaze3d.platform.GlStateManager.DestFactor;
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor;
import com.mojang.blaze3d.systems.RenderSystem;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.network.ChangedPackets;
import net.ltxprogrammer.changed.entity.variant.TransfurVariant;
import net.ltxprogrammer.changed.item.Syringe;
import net.ltxprogrammer.changed.network.packet.SyncSwitchPacket;
import net.ltxprogrammer.changed.world.inventory.InfuserMenu;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeUpdateListener;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.RecipeBookMenu;
import org.jetbrains.annotations.NotNull;

public class InfuserScreen extends AbstractContainerScreen<InfuserMenu> implements RecipeUpdateListener {
   private static final ResourceLocation RECIPE_BUTTON_LOCATION = ResourceLocation.parse("textures/gui/recipe_button.png");
   private static final ResourceLocation GENDER_SWITCH_LOCATION = Changed.modResource("textures/gui/gender_switch.png");
   private final RecipeBookComponent recipeBookComponent = new RecipeBookComponent();
   private boolean widthTooNarrow;
   private InfuserScreen.Switch maleFemaleSwitch;
   private static final ResourceLocation texture = Changed.modResource("textures/gui/infuser.png");

   public InfuserScreen(InfuserMenu container, Inventory inventory, Component text) {
      super(container, inventory, text);
      this.imageWidth = 176;
      this.imageHeight = 166;
   }

   protected void init() {
      super.init();
      this.widthTooNarrow = this.width < 379;
      // TODO(stage-7): restore RecipeBookComponent once InfuserMenu extends RecipeBookMenu & INFUSER_BOOK enumExtension is configured
      this.titleLabelX = 5;
      this.titleLabelY = 5;
      this.maleFemaleSwitch = new InfuserScreen.Switch(
         this, Changed.modResource("male_female_switch"), this.leftPos + 135, this.topPos + 61, 20, 10, Component.empty(), false, GENDER_SWITCH_LOCATION
      );
      this.addRenderableWidget(this.maleFemaleSwitch);
   }

   public void render(@NotNull GuiGraphics graphics, int p_98480_, int p_98481_, float p_98482_) {
      TransfurVariant<?> variant = Syringe.getVariant(((InfuserMenu)this.menu).getResultSlot().getItem());
      this.maleFemaleSwitch.disabled = variant != null && !variant.isGendered();
      super.render(graphics, p_98480_, p_98481_, p_98482_);

      this.renderTooltip(graphics, p_98480_, p_98481_);
   }

   protected void renderBg(GuiGraphics graphics, float partialTicks, int gx, int gy) {
      graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      graphics.blit(texture, this.leftPos, this.topPos, 0.0F, 0.0F, this.imageWidth, this.imageHeight, this.imageWidth, this.imageHeight);
      RenderSystem.disableBlend();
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
      // TODO(stage-7): restore once recipeBookComponent is initialized
   }

   public void recipesUpdated() {
      // TODO(stage-7): restore once recipeBookComponent is initialized
   }

   @NotNull
   public RecipeBookComponent getRecipeBookComponent() {
      return this.recipeBookComponent;
   }

   public static class Switch extends AbstractButton {
      private static final int TEXT_COLOR = 14737632;
      public boolean disabled;
      private boolean toggle;
      private final boolean showLabel;
      public final AbstractContainerScreen<?> containerScreen;
      private final ResourceLocation name;
      private final ResourceLocation sheet;

      public void onPress() {
         if (!this.disabled) {
            this.toggle = !this.toggle;
            ChangedPackets.sendToServer(SyncSwitchPacket.of(this));
         }
      }

      public boolean selected() {
         return this.toggle;
      }

      public Switch(
         AbstractContainerScreen<?> container,
         ResourceLocation name,
         int p_93826_,
         int p_93827_,
         int p_93828_,
         int p_93829_,
         Component p_93830_,
         boolean p_93831_,
         ResourceLocation sheet
      ) {
         super(p_93826_, p_93827_, p_93828_, p_93829_, p_93830_);
         this.name = name;
         this.containerScreen = container;
         this.sheet = sheet;
         this.toggle = p_93831_;
         this.showLabel = true;
      }

      public void renderWidget(GuiGraphics graphics, int p_93844_, int p_93845_, float p_93846_) {
         super.renderWidget(graphics, p_93844_, p_93845_, p_93846_);
         Minecraft minecraft = Minecraft.getInstance();
         Font font = minecraft.font;
         graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
         RenderSystem.enableBlend();
         RenderSystem.defaultBlendFunc();
         RenderSystem.enableDepthTest();
         RenderSystem.blendFunc(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA);
         int switchX = this.isHoveredOrFocused() ? this.width : 0;
         int switchY = this.disabled ? this.height * 2 : (this.toggle ? this.height : 0);
         graphics.blit(
            this.sheet, this.getX(), this.getY(), (float)switchX, (float)switchY, this.width, this.height, this.width * 2, this.height * 3
         );
      }

      protected void updateWidgetNarration(@NotNull NarrationElementOutput p_259858_) {
         this.defaultButtonNarrationText(p_259858_);
      }

      public ResourceLocation getName() {
         return this.name;
      }
   }
}
