package net.ltxprogrammer.changed.mixin.gui;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.util.Pair;
import java.util.Map;
import javax.annotation.Nullable;
import net.ltxprogrammer.changed.entity.variant.EntityShape;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.ltxprogrammer.changed.world.inventory.SlotWrapper;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({AbstractContainerScreen.class})
public abstract class AbstractContainerScreenMixin<T extends AbstractContainerMenu> extends Screen implements MenuAccess<T> {
   @Unique
   private static final Map<ResourceLocation, EquipmentSlot> REVERSE_MAP = ImmutableMap.of(
      InventoryMenu.EMPTY_ARMOR_SLOT_HELMET,
      EquipmentSlot.HEAD,
      InventoryMenu.EMPTY_ARMOR_SLOT_CHESTPLATE,
      EquipmentSlot.CHEST,
      InventoryMenu.EMPTY_ARMOR_SLOT_LEGGINGS,
      EquipmentSlot.LEGS,
      InventoryMenu.EMPTY_ARMOR_SLOT_BOOTS,
      EquipmentSlot.FEET
   );

   @Shadow
   protected abstract void renderSlot(GuiGraphics var1, Slot var2);

   @Unique
   @Nullable
   private static Pair<ResourceLocation, ResourceLocation> createMaterialFrom(@Nullable ResourceLocation texture) {
      return texture == null ? null : Pair.of(InventoryMenu.BLOCK_ATLAS, texture);
   }

   protected AbstractContainerScreenMixin(Component title) {
      super(title);
   }

   @Inject(
      method = {"renderSlot"},
      at = {@At("HEAD")},
      cancellable = true
   )
   public void renderSlot(GuiGraphics graphics, Slot slot, CallbackInfo callback) {
      if (!(slot instanceof SlotWrapper)) {
         if (slot.container instanceof Inventory inventory) {
            ProcessTransfur.ifPlayerTransfurred(inventory.player, variant -> {
               Pair<ResourceLocation, ResourceLocation> material = slot.getNoItemIcon();
               if (material != null) {
                  EntityShape entityShape = variant.getChangedEntity().getEntityShape();
                  if (REVERSE_MAP.containsKey(material.getSecond())) {
                     material = switch ((EquipmentSlot)REVERSE_MAP.get(material.getSecond())) {
                        case HEAD -> createMaterialFrom(entityShape.getHeadShape().getEmptyArmorSlot());
                        case CHEST -> createMaterialFrom(entityShape.getTorsoShape().getEmptyArmorSlot());
                        case LEGS -> createMaterialFrom(entityShape.getLegsShape().getEmptyArmorSlot());
                        case FEET -> createMaterialFrom(entityShape.getFeetShape().getEmptyArmorSlot());
                        default -> null;
                     };
                     if (material != null) {
                        callback.cancel();
                        this.renderSlot(graphics, new SlotWrapper(slot, slot.getSlotIndex(), slot.x, slot.y, material));
                     }
                  }
               }
            });
         }
      }
   }
}
