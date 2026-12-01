package net.ltxprogrammer.changed.mixin.gui;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.data.AccessorySlots;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.EffectRenderingInventoryScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen.ItemPickerMenu;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.CreativeModeTab.Type;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({CreativeModeInventoryScreen.class})
public abstract class CreativeModeInventoryScreenMixin extends EffectRenderingInventoryScreen<ItemPickerMenu> {
   @Shadow
   private static CreativeModeTab selectedTab;
   @Unique
   private static final ResourceLocation ACCESSORY_ICON = Changed.modResource("textures/gui/basic_player_info.png");
   @Unique
   private boolean buttonClicked;
   @Unique
   private Button accessoryButton;

   public CreativeModeInventoryScreenMixin(ItemPickerMenu menu, Inventory inv, Component title) {
      super(menu, inv, title);
   }

   @Inject(
      method = {"init"},
      at = {@At("RETURN")}
   )
   protected void addAccessoryButton(CallbackInfo ci) {
      this.accessoryButton = (Button)this.addRenderableWidget(
         new ImageButton(this.leftPos - 24, this.height / 2 - 22, 20, 20, new net.minecraft.client.gui.components.WidgetSprites(ACCESSORY_ICON, ACCESSORY_ICON), button -> {
            if (((ItemPickerMenu)this.menu).inventoryMenu instanceof InventoryMenu invMenu) {
               AccessorySlots.openAccessoriesMenu(invMenu.owner, ((ItemPickerMenu)this.menu).getCarried());
               ((ItemPickerMenu)this.menu).setCarried(ItemStack.EMPTY);
               this.buttonClicked = true;
            }
         })
      );
      this.accessoryButton.visible = selectedTab != null && selectedTab.getType() == Type.INVENTORY;
   }

   @WrapMethod(
      method = {"mouseReleased"}
   )
   protected boolean preventItemThrow(double x, double y, int button, Operation<Boolean> original) {
      if (this.buttonClicked) {
         this.buttonClicked = false;
         return true;
      } else {
         return (Boolean)original.call(new Object[]{x, y, button});
      }
   }

   @Inject(
      method = {"selectTab"},
      at = {@At("RETURN")}
   )
   protected void updateAccessoryButtonVisibility(CreativeModeTab tab, CallbackInfo ci) {
      if (tab != null) {
         if (this.accessoryButton != null) {
            this.accessoryButton.visible = selectedTab != null && selectedTab.getType() == Type.INVENTORY;
         }
      }
   }
}
