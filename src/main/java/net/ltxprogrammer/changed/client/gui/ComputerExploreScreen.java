package net.ltxprogrammer.changed.client.gui;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.computers.File;
import net.ltxprogrammer.changed.world.inventory.ComputerMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class ComputerExploreScreen extends Screen implements MenuAccess<ComputerMenu> {
   protected final ComputerMenu menu;
   protected int imageWidth;
   protected int imageHeight;
   protected int leftPos;
   protected int topPos;
   protected Inventory inventory;
   protected List<GuiEventListener> foldersAndFiles = new ArrayList<>();

   public ComputerExploreScreen(ComputerMenu container, Inventory inventory, Component text) {
      super(text);
      this.menu = container;
      this.inventory = inventory;
   }

   public ComputerMenu getMenu() {
      return this.menu;
   }

   protected void createElements() {
      this.foldersAndFiles.forEach(x$0 -> this.removeWidget(x$0));
      this.foldersAndFiles.clear();
      int x = this.leftPos;
      int y = this.topPos;
      AtomicInteger yOffset = new AtomicInteger(0);
      this.menu
         .getData()
         .getFolderSafe(this.menu.getWorkingDir())
         .ifPresent(
            cwd -> {
               if (!this.menu.getWorkingDir().toString().isEmpty()) {
                  this.foldersAndFiles.add(this.addRenderableWidget(Button.builder(Component.literal(".."), self -> {
                     this.menu.setWorkingDir(this.menu.getWorkingDir().getParent());
                     this.createElements();
                  }).bounds(x, y + yOffset.getAndAdd(23), 200, 20).build()));
               }

               cwd.folders.forEach((name, folder) -> this.foldersAndFiles.add(this.addRenderableWidget(Button.builder(Component.literal("Open Text Doc"), self -> {
                     this.menu.setWorkingDir(this.menu.getWorkingDir().getParent());
                     this.createElements();
                  }).bounds(x, y + yOffset.getAndAdd(23), 200, 20).build())));
               cwd.files
                  .forEach(
                     (name, folder) -> this.foldersAndFiles
                           .add(
                              this.addRenderableWidget(
                                 Button.builder(Component.literal("Open Text Doc"), self -> this.openFile(this.menu.getWorkingDir().resolve(name)))
                                    .bounds(x, y + yOffset.getAndAdd(23), 200, 20)
                                    .build()
                              )
                           )
                  );
            }
         );
   }

   protected void init() {
      super.init();
      this.leftPos = (this.width - this.imageWidth) / 2;
      this.topPos = (this.height - this.imageHeight) / 2;
      this.createElements();
   }

   public ResourceLocation getBackground() {
      return Changed.modResource("textures/gui/computer/desktop.png");
   }

   @Override
   public void renderBackground(GuiGraphics graphics, int cursorX, int cursorY, float partialTicks) {
      super.renderBackground(graphics, cursorX, cursorY, partialTicks);
      graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
      graphics.blit(this.getBackground(), this.leftPos, this.topPos, 0.0F, 0.0F, this.imageWidth, this.imageHeight, this.imageWidth, this.imageHeight);
   }

   @Override
   public void render(GuiGraphics graphics, int cursorX, int cursorY, float partialTicks) {
      super.render(graphics, cursorX, cursorY, partialTicks);
   }

   public void openFile(Path fullPath) {
      File file = this.menu.getData().getFile(fullPath);
      if (file != null) {
         switch (file.type) {
            case PICTURE:
            default:
               break;
            case TEXT:
               this.minecraft.setScreen(new ComputerTextScreen(this.menu, this.inventory, ComputerTextScreen.TITLE));
               break;
            case RECIPE:
               this.menu.setDirty(this.menu.requestRecipe(fullPath));
         }
      }
   }
}
