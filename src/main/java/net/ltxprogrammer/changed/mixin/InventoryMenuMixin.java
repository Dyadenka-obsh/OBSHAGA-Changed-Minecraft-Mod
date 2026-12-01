package net.ltxprogrammer.changed.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlot.Type;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.RecipeBookMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({InventoryMenu.class})
public abstract class InventoryMenuMixin extends RecipeBookMenu<net.minecraft.world.item.crafting.CraftingInput, net.minecraft.world.item.crafting.CraftingRecipe> {
   @Shadow
   @Final
   public Player owner;

   public InventoryMenuMixin(MenuType<?> type, int id) {
      super(type, id);
   }

   @WrapOperation(
      method = {"quickMoveStack"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/entity/player/Player;getEquipmentSlotForItem(Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/world/entity/EquipmentSlot;"
      )},
      require = 0
   )
   public EquipmentSlot denyInvalidArmorSlot(Player instance, ItemStack itemStack, Operation<EquipmentSlot> original) {
      EquipmentSlot slot = (EquipmentSlot)original.call(new Object[]{instance, itemStack});
      return slot.getType() != Type.HUMANOID_ARMOR
         ? slot
         : ProcessTransfur.ifPlayerTransfurred(
            this.owner, variant -> variant.canWear(this.owner, itemStack, slot) ? slot : EquipmentSlot.MAINHAND, () -> slot
         );
   }
}
