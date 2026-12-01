package net.ltxprogrammer.changed.client.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Map.Entry;
import java.util.concurrent.atomic.AtomicInteger;
import javax.annotation.Nullable;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.entity.ModifiableEntity;
import net.ltxprogrammer.changed.entity.ModificationVector;
import net.ltxprogrammer.changed.init.ChangedTransfurVariants;
import net.ltxprogrammer.changed.world.inventory.StasisChamberMenu;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.nbt.ByteTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.level.material.Fluid;

public class StasisChamberScreen extends AbstractContainerScreen<StasisChamberMenu> {
   private final StasisChamberMenu menu;
   @Nullable
   private Runnable toolTip = null;
   private static final ResourceLocation texture = Changed.modResource("textures/gui/stasis_chamber.png");
   private static final ResourceLocation GENDER_SWITCH_LOCATION = Changed.modResource("textures/gui/gender_switch.png");
   private StasisChamberScreen.ButtonScope buttonScope = StasisChamberScreen.ButtonScope.DEFAULT;
   private StasisChamberScreen.ModifyType modifyType = StasisChamberScreen.ModifyType.INTERFACE;
   private boolean initialized = false;
   private Button programsButton;
   private Button modifyButton;
   private Button openDoorButton;
   private Button closeDoorButton;
   private List<AbstractWidget> programWidgets = new ArrayList<>();
   private AbstractSliderButton waitDurationSlider;
   private ModifiableEntity lastSeenEntityForModification = null;
   private List<StasisChamberScreen.PaginatedWidget> modificationWidgets = new ArrayList<>();
   private int modificationsPageIndex = 0;
   private int modificationsPageCount = 1;
   private Button genderButton;

   public StasisChamberScreen(StasisChamberMenu menu, Inventory inventory, Component text) {
      super(menu, inventory, text);
      this.menu = menu;
      this.imageWidth = 285;
      this.imageHeight = 166;
      menu.requestUpdate();
   }

   public void setToolTip(Runnable fn) {
      this.toolTip = fn;
   }

   public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
      this.menu.hideSlots = this.buttonScope != StasisChamberScreen.ButtonScope.DEFAULT;
      super.render(graphics, mouseX, mouseY, partialTicks);
      int textLeftMargin = this.leftPos + 176;
      int textRightMargin = this.leftPos + 278;
      int textTopMargin = this.topPos + 6;
      int commandsTopMargin = this.topPos + 24;
      int commandsBottomMargin = this.topPos + 136;
      if (this.buttonScope == StasisChamberScreen.ButtonScope.PROGRAMS) {
         this.menu
            .getChamberedEntity()
            .ifPresent(entity -> graphics.drawCenteredString(this.font, entity.getDisplayName(), (textLeftMargin + textRightMargin) / 2, textTopMargin, 16777215));
         AtomicInteger yOffset = new AtomicInteger(0);
         this.menu
            .getCurrentCommand()
            .ifPresent(
               command -> graphics.drawString(this.font, command.getActiveDisplayText(), textLeftMargin, commandsTopMargin + yOffset.getAndAdd(12), 2162464)
            );
         this.menu
            .getScheduledCommands()
            .forEach(
               command -> graphics.drawString(this.font, command.getDisplayText(), textLeftMargin, commandsTopMargin + yOffset.getAndAdd(12), 16777215)
            );
      } else {
         this.menu
            .getChamberedEntity()
            .ifPresent(
               entity -> {
                  graphics.drawCenteredString(this.font, entity.getDisplayName(), (textLeftMargin + textRightMargin) / 2, textTopMargin, 16777215);
                  int entityX = (textLeftMargin + textRightMargin) / 2;
                  int entityY = commandsBottomMargin - 5;
                  InventoryScreen.renderEntityInInventoryFollowsMouse(
                     graphics,
                     entityX - 25,
                     entityY - 80,
                     entityX + 25,
                     entityY,
                     40,
                     0.0625F,
                     (float)mouseX,
                     (float)mouseY,
                     entity
                  );
               }
            );
      }

      this.renderTooltip(graphics, mouseX, mouseY);
      if (this.hoveredSlot != null && !this.hoveredSlot.hasItem()) {
         if (this.menu.getCustomSlot(0) == this.hoveredSlot) {
            this.setToolTip(() -> graphics.renderTooltip(this.font, Component.translatable("changed.stasis.slot.variant.tooltip"), mouseX, mouseY));
         } else if (this.menu.getCustomSlot(1) == this.hoveredSlot) {
            this.setToolTip(() -> graphics.renderTooltip(this.font, Component.translatable("changed.stasis.slot.fluid.tooltip"), mouseX, mouseY));
         }
      }

      if (this.toolTip != null) {
         if (this.menu.getCarried().isEmpty()) {
            this.toolTip.run();
         }

         this.toolTip = null;
      }
   }

   protected void renderBg(GuiGraphics graphics, float partialTicks, int gx, int gy) {
      graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      graphics.blit(texture, this.leftPos, this.topPos, 0.0F, 0.0F, this.imageWidth, this.imageHeight, this.imageWidth + 18, this.imageHeight);
      this.menu
         .slots
         .forEach(
            slot -> {
               if (slot.isActive()) {
                  graphics.blit(
                     texture,
                     this.leftPos + slot.x - 1,
                     this.topPos + slot.y - 1,
                     (float)this.imageWidth,
                     0.0F,
                     18,
                     18,
                     this.imageWidth + 18,
                     this.imageHeight
                  );
               }
            }
         );
      graphics.blit(Changed.modResource("textures/gui/progress_bar_back.png"), this.leftPos + 217, this.topPos + 144, 0.0F, 0.0F, 48, 12, 48, 12);
      float progress = this.menu.getFluidLevel(partialTicks);
      graphics.blit(
         Changed.modResource("textures/gui/progress_bar_front.png"), this.leftPos + 217, this.topPos + 144, 0.0F, 0.0F, (int)(48.0F * progress), 12, 48, 12
      );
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
      this.checkButtonStates();
   }

   private void checkButtonStates() {
      if (this.initialized) {
         boolean open = this.menu.isChamberOpen();
         float fillLevel = this.menu.getChamberFillLevel(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true));
         Optional<Fluid> fillFluid = this.menu.getChamberFillFluid();
         Optional<LivingEntity> chamberedEntity = this.menu.getChamberedEntity();
         this.programsButton.active = true;
         this.modifyButton.active = true;
         this.openDoorButton.active = !open && fillLevel <= 0.0F;
         this.openDoorButton.visible = this.buttonScope == StasisChamberScreen.ButtonScope.DEFAULT;
         this.closeDoorButton.active = open;
         this.closeDoorButton.visible = this.buttonScope == StasisChamberScreen.ButtonScope.DEFAULT;
         this.modifyType = this.menu
            .getChamberedLatex()
            .map(
               entity -> {
                  if (entity.getChangedEntity() instanceof ModifiableEntity modifiable) {
                     if (this.lastSeenEntityForModification != modifiable) {
                        this.modificationWidgets.forEach(entry -> this.removeWidget(entry.widget));
                        this.modificationWidgets.clear();
                        this.createModificationWidgets(modifiable);
                     }

                     return StasisChamberScreen.ModifyType.INTERFACE;
                  } else {
                     return ChangedTransfurVariants.Gendered.getOpposite(entity.getSelfVariant()).isPresent()
                        ? StasisChamberScreen.ModifyType.GENDERED
                        : StasisChamberScreen.ModifyType.NONE;
                  }
               }
            )
            .orElse(StasisChamberScreen.ModifyType.NONE);
         this.programWidgets.forEach(button -> button.visible = this.buttonScope == StasisChamberScreen.ButtonScope.PROGRAMS);
         this.genderButton.visible = this.buttonScope == StasisChamberScreen.ButtonScope.MODIFICATIONS
            && this.modifyType == StasisChamberScreen.ModifyType.GENDERED;
         this.modificationWidgets
            .forEach(
               entry -> entry.widget.visible = this.buttonScope == StasisChamberScreen.ButtonScope.MODIFICATIONS
                     && this.modifyType == StasisChamberScreen.ModifyType.INTERFACE
                     && this.modificationsPageIndex == entry.pageIndex
            );
      }
   }

   protected void createModificationWidgets(ModifiableEntity entity) {
      this.lastSeenEntityForModification = entity;
      int leftMargin = this.leftPos + 7;
      int topMargin = this.topPos + 7;
      int buttonWidth = 79;
      int buttonHeight = 20;
      int buttonHeightSpacing = buttonHeight + 4;
      int buttonWidthSpacing = buttonWidth + 4;
      int buttonWidthLong = buttonWidth + buttonWidthSpacing;
      Map<String, ModificationVector.EnumVector> enumVectors = new HashMap<>();
      Map<String, ModificationVector.LinearVector> linearVectors = new HashMap<>();
      Map<String, ModificationVector.BooleanVector> booleanVectors = new HashMap<>();
      entity.getModificationVectors().forEach((keyx, vectorx) -> {
         if (vectorx instanceof ModificationVector.EnumVector enumVector) {
            enumVectors.put(keyx, enumVector);
         }

         if (vectorx instanceof ModificationVector.LinearVector linearVector) {
            linearVectors.put(keyx, linearVector);
         }

         if (vectorx instanceof ModificationVector.BooleanVector booleanVector) {
            booleanVectors.put(keyx, booleanVector);
         }
      });
      AtomicInteger widgetIndex = new AtomicInteger(2);
      AtomicInteger pageIndex = new AtomicInteger(0);
      Runnable createNewPage = () -> {
         widgetIndex.set(2);
         int nextPage = pageIndex.get() + 1;
         int prevPage = pageIndex.get();
         this.modificationWidgets
            .add(
               new StasisChamberScreen.PaginatedWidget(
                  prevPage,
                  (AbstractWidget)this.addRenderableWidget(
                     Button.builder(Component.literal(">"), button -> this.modificationsPageIndex = nextPage)
                        .bounds(
                           leftMargin + buttonWidthSpacing + buttonWidth - buttonHeight,
                           topMargin + buttonHeightSpacing * 5 + buttonHeight / 2,
                           buttonHeight,
                           buttonHeight
                        )
                        .build()
                  )
               )
            );
         this.modificationWidgets
            .add(
               new StasisChamberScreen.PaginatedWidget(
                  nextPage,
                  (AbstractWidget)this.addRenderableWidget(
                     Button.builder(Component.literal("<"), button -> this.modificationsPageIndex = prevPage)
                        .bounds(leftMargin, topMargin + buttonHeightSpacing * 5 + buttonHeight / 2, buttonHeight, buttonHeight)
                        .build()
                  )
               )
            );
         pageIndex.incrementAndGet();
      };

      for (Entry<String, ModificationVector.EnumVector> entry : enumVectors.entrySet()) {
         if (widgetIndex.get() >= 10) {
            createNewPage.run();
         }

         String key = entry.getKey();
         ModificationVector.EnumVector vector = entry.getValue();
         Component tooltip = vector.getTooltipText();
         this.modificationWidgets
            .add(
               new StasisChamberScreen.PaginatedWidget(
                  pageIndex.get(),
                  (AbstractWidget)this.addRenderableWidget(
                     Button.builder(vector.getDisplayText(), button -> {
                           vector.cycleForward();
                           this.menu.inputModification(key, vector.writeAsTag());
                           button.setMessage(vector.getDisplayText());
                        })
                        .bounds(
                           leftMargin + (widgetIndex.get() % 2 == 1 ? buttonWidthSpacing : 0),
                           topMargin + buttonHeightSpacing * (widgetIndex.get() / 2),
                           buttonWidth,
                           buttonHeight
                        )
                        .tooltip(tooltip == null ? null : Tooltip.create(tooltip))
                        .build()
                  )
               )
            );
         widgetIndex.addAndGet(1);
      }

      for (Entry<String, ModificationVector.LinearVector> entry : linearVectors.entrySet()) {
         widgetIndex.addAndGet(widgetIndex.get() % 2);
         if (widgetIndex.get() >= 10) {
            createNewPage.run();
         }

         final String key = entry.getKey();
         final ModificationVector.LinearVector vector = entry.getValue();
         Component tooltip = vector.getTooltipText();
         var slider = new AbstractSliderButton(
            leftMargin, topMargin + buttonHeightSpacing * (widgetIndex.get() / 2), buttonWidthLong, buttonHeight, vector.getDisplayText(), vector.getValue()
         ) {
            protected void updateMessage() {
               this.setMessage(vector.getDisplayText());
            }

            protected void applyValue() {
               vector.acceptValue(this.value);
               StasisChamberScreen.this.menu.inputModification(key, vector.writeAsTag());
            }

            public void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
               if (!this.isHoveredOrFocused() || !StasisChamberScreen.this.minecraft.mouseHandler.isLeftPressed()) {
                  double last = this.value;
                  this.value = vector.getValue();
                  if (last != this.value) {
                     this.updateMessage();
                  }
               }

               super.renderWidget(graphics, mouseX, mouseY, partialTicks);
            }
         };
         slider.setTooltip(tooltip == null ? null : Tooltip.create(tooltip));
         this.modificationWidgets.add(new StasisChamberScreen.PaginatedWidget(pageIndex.get(), (AbstractWidget)this.addRenderableWidget(slider)));
         widgetIndex.addAndGet(2);
      }

      for (Entry<String, ModificationVector.BooleanVector> entry : booleanVectors.entrySet()) {
         widgetIndex.addAndGet(widgetIndex.get() % 2);
         if (widgetIndex.get() >= 10) {
            createNewPage.run();
         }

         final String key = entry.getKey();
         final ModificationVector.BooleanVector vector = entry.getValue();
         Component tooltip = vector.getTooltipText();
         var checkbox = Checkbox.builder(vector.getDisplayText(), this.font)
            .pos(leftMargin, topMargin + buttonHeightSpacing * (widgetIndex.get() / 2))
            .selected(vector.getState())
            .onValueChange((box, selected) -> {
               vector.acceptState(selected);
               StasisChamberScreen.this.menu.inputModification(key, vector.writeAsTag());
            })
            .build();
         checkbox.setTooltip(tooltip == null ? null : Tooltip.create(tooltip));
         this.modificationWidgets.add(new StasisChamberScreen.PaginatedWidget(pageIndex.get(), (AbstractWidget)this.addRenderableWidget(checkbox)));
         widgetIndex.addAndGet(2);
      }
   }

   public void init() {
      super.init();
      int leftMargin = this.leftPos + 7;
      int topMargin = this.topPos + 7;
      int buttonWidth = 79;
      int buttonHeight = 20;
      int buttonHeightSpacing = buttonHeight + 4;
      int buttonWidthSpacing = buttonWidth + 4;
      int buttonWidthLong = buttonWidth + buttonWidthSpacing;
      this.programsButton = (Button)this.addRenderableWidget(
         Button.builder(Component.translatable("changed.stasis.programs"), button -> {
               this.buttonScope = this.buttonScope.toggleScope(StasisChamberScreen.ButtonScope.PROGRAMS);
               this.checkButtonStates();
            })
            .bounds(leftMargin, topMargin, buttonWidth, buttonHeight)
            .tooltip(Tooltip.create(Component.translatable("changed.stasis.programs.tooltip")))
            .build()
      );
      this.modifyButton = (Button)this.addRenderableWidget(
         Button.builder(Component.translatable("changed.stasis.modify"), button -> {
               this.buttonScope = this.buttonScope.toggleScope(StasisChamberScreen.ButtonScope.MODIFICATIONS);
               this.checkButtonStates();
            })
            .bounds(leftMargin + buttonWidthSpacing, topMargin, buttonWidth, buttonHeight)
            .tooltip(Tooltip.create(Component.translatable("changed.stasis.modify.tooltip")))
            .build()
      );
      this.openDoorButton = (Button)this.addRenderableWidget(
         Button.builder(Component.translatable("changed.stasis.open"), button -> this.menu.sendSimpleCommand(StasisChamberMenu.Command.OPEN_DOOR))
            .bounds(leftMargin, topMargin + buttonHeightSpacing, buttonWidth, buttonHeight)
            .tooltip(Tooltip.create(Component.translatable("changed.stasis.open.tooltip")))
            .build()
      );
      this.closeDoorButton = (Button)this.addRenderableWidget(
         Button.builder(Component.translatable("changed.stasis.close"), button -> this.menu.sendSimpleCommand(StasisChamberMenu.Command.CLOSE_DOOR))
            .bounds(leftMargin + buttonWidthSpacing, topMargin + buttonHeightSpacing, buttonWidth, buttonHeight)
            .tooltip(Tooltip.create(Component.translatable("changed.stasis.close.tooltip")))
            .build()
      );
      this.programWidgets
         .add(
            (AbstractWidget)this.addRenderableWidget(
               Button.builder(Component.translatable("changed.stasis.program.transfur"), button -> this.menu.inputProgram("transfur"))
                  .bounds(leftMargin, topMargin + buttonHeightSpacing, buttonWidth, buttonHeight)
                  .tooltip(Tooltip.create(Component.translatable("changed.stasis.program.transfur.tooltip")))
                  .build()
            )
         );
      this.programWidgets
         .add(
            (AbstractWidget)this.addRenderableWidget(
               Button.builder(Component.translatable("changed.stasis.program.modify"), button -> this.menu.inputProgram("modify"))
                  .bounds(leftMargin + buttonWidthSpacing, topMargin + buttonHeightSpacing, buttonWidth, buttonHeight)
                  .tooltip(Tooltip.create(Component.translatable("changed.stasis.program.modify.tooltip")))
                  .build()
            )
         );
      this.programWidgets
         .add(
            (AbstractWidget)this.addRenderableWidget(
               Button.builder(Component.translatable("changed.stasis.program.capture_next"), button -> this.menu.inputProgram("captureNextEntity"))
                  .bounds(leftMargin, topMargin + buttonHeightSpacing * 2, buttonWidth, buttonHeight)
                  .tooltip(Tooltip.create(Component.translatable("changed.stasis.program.capture_next.tooltip")))
                  .build()
            )
         );
      this.programWidgets
         .add(
            (AbstractWidget)this.addRenderableWidget(
               Button.builder(Component.translatable("changed.stasis.program.toggle_stasis"), button -> this.menu.inputProgram("toggleStasis"))
                  .bounds(leftMargin + buttonWidthSpacing, topMargin + buttonHeightSpacing * 2, buttonWidth, buttonHeight)
                  .tooltip(Tooltip.create(Component.translatable("changed.stasis.program.toggle_stasis.tooltip")))
                  .build()
            )
         );
      this.programWidgets
         .add(
            (AbstractWidget)this.addRenderableWidget(
               Button.builder(Component.translatable("changed.stasis.program.create_entity"), button -> this.menu.inputProgram("createEntity"))
                  .bounds(leftMargin, topMargin + buttonHeightSpacing * 3, buttonWidth, buttonHeight)
                  .tooltip(Tooltip.create(Component.translatable("changed.stasis.program.create_entity.tooltip")))
                  .build()
            )
         );
      this.programWidgets
         .add(
            (AbstractWidget)this.addRenderableWidget(
               Button.builder(Component.translatable("changed.stasis.program.discard_entity"), button -> this.menu.inputProgram("discardEntity"))
                  .bounds(leftMargin + buttonWidthSpacing, topMargin + buttonHeightSpacing * 3, buttonWidth, buttonHeight)
                  .tooltip(Tooltip.create(Component.translatable("changed.stasis.program.discard_entity.tooltip")))
                  .build()
            )
         );
      this.programWidgets
         .add(
            (AbstractWidget)this.addRenderableWidget(
               Button.builder(Component.translatable("changed.stasis.program.abort"), button -> this.menu.inputProgram("abort"))
                  .bounds(leftMargin, topMargin + buttonHeightSpacing * 4, buttonWidth, buttonHeight)
                  .tooltip(Tooltip.create(Component.translatable("changed.stasis.program.abort.tooltip")))
                  .build()
            )
         );
      this.waitDurationSlider = (AbstractSliderButton)this.addRenderableWidget(
         new AbstractSliderButton(
            leftMargin,
            topMargin + buttonHeightSpacing * 5,
            buttonWidthLong,
            buttonHeight,
            Component.translatable("changed.stasis.program.wait_duration", new Object[]{this.menu.getWaitDurationSeconds(this.menu.getWaitDurationPercent())}),
            this.menu.getWaitDurationPercent()
         ) {
            protected void updateMessage() {
               this.setMessage(
                  Component.translatable("changed.stasis.program.wait_duration", new Object[]{StasisChamberScreen.this.menu.getWaitDurationSeconds(this.value)})
               );
            }

            protected void applyValue() {
               StasisChamberScreen.this.menu.inputWaitDuration(this.value);
            }

            public void renderWidget(GuiGraphics graphics, int p_93677_, int p_93678_, float p_93679_) {
               if (!this.isHoveredOrFocused() || !StasisChamberScreen.this.minecraft.mouseHandler.isLeftPressed()) {
                  double last = this.value;
                  this.value = StasisChamberScreen.this.menu.getWaitDurationPercent();
                  if (last != this.value) {
                     this.updateMessage();
                  }
               }

               super.renderWidget(graphics, p_93677_, p_93678_, p_93679_);
            }
         }
      );
      this.programWidgets.add(this.waitDurationSlider);
      this.genderButton = (Button)this.addRenderableWidget(
         Button.builder(Component.translatable("changed.stasis.modify.gender"), button -> this.menu.inputModification("gender", ByteTag.valueOf(true)))
            .bounds(leftMargin, topMargin + buttonHeightSpacing, buttonWidthLong, buttonHeight)
            .tooltip(Tooltip.create(Component.translatable("changed.stasis.modify.gender.tooltip")))
            .build()
      );
      this.initialized = true;
      if (this.menu.startOnModificationsScreen) {
         this.buttonScope = StasisChamberScreen.ButtonScope.MODIFICATIONS;
      }

      this.checkButtonStates();
   }

   public boolean mouseDragged(double x, double y, int button, double p_97755_, double p_97756_) {
      if (this.buttonScope == StasisChamberScreen.ButtonScope.DEFAULT) {
         return super.mouseDragged(x, y, button, p_97755_, p_97756_);
      } else {
         return this.getFocused() != null && this.isDragging() && button == 0 ? this.getFocused().mouseDragged(x, y, button, p_97755_, p_97756_) : false;
      }
   }

   protected void renderLabels(GuiGraphics p_281635_, int p_282681_, int p_283686_) {
   }

   public static enum ButtonScope {
      DEFAULT,
      PROGRAMS,
      MODIFICATIONS;

      public StasisChamberScreen.ButtonScope toggleScope(StasisChamberScreen.ButtonScope intendedScope) {
         if (this == DEFAULT) {
            return intendedScope;
         } else {
            return this == intendedScope ? DEFAULT : intendedScope;
         }
      }
   }

   public static enum ModifyType {
      NONE,
      INTERFACE,
      GENDERED;
   }

   public static record PaginatedWidget(int pageIndex, AbstractWidget widget) {
   }
}
