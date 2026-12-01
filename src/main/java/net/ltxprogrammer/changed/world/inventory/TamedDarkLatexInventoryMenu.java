package net.ltxprogrammer.changed.world.inventory;

import com.mojang.datafixers.util.Pair;
import java.util.HashMap;
import java.util.Map;
import net.ltxprogrammer.changed.data.AccessorySlots;
import net.ltxprogrammer.changed.entity.ai.DarkLatexInventory;
import net.ltxprogrammer.changed.entity.beast.AbstractDarkLatexEntity;
import net.ltxprogrammer.changed.entity.variant.ClothingShape;
import net.ltxprogrammer.changed.entity.variant.EntityShape;
import net.ltxprogrammer.changed.init.ChangedMenus;
import net.ltxprogrammer.changed.item.ExtendedItemProperties;
import net.ltxprogrammer.changed.world.enchantments.FormFittingEnchantment;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

public class TamedDarkLatexInventoryMenu extends AbstractContainerMenu {
   static final ResourceLocation[] TEXTURE_EMPTY_SLOTS = new ResourceLocation[]{
      InventoryMenu.EMPTY_ARMOR_SLOT_BOOTS, InventoryMenu.EMPTY_ARMOR_SLOT_LEGGINGS, InventoryMenu.EMPTY_ARMOR_SLOT_CHESTPLATE, InventoryMenu.EMPTY_ARMOR_SLOT_HELMET
   };
   private static final EquipmentSlot[] SLOT_IDS = new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
   public final Player owner;
   public final AbstractDarkLatexEntity tamedDarkLatex;
   public final Inventory inventory;
   public final DarkLatexInventory dlInventory;
   public final AccessorySlots accessorySlots;
   private final Map<Integer, Slot> customSlots = new HashMap<>();

   public TamedDarkLatexInventoryMenu(int id, Player owner, AbstractDarkLatexEntity tamedDarkLatex) {
      super((MenuType)ChangedMenus.TAMED_DARK_LATEX_INVENTORY.get(), id);
      this.owner = owner;
      this.tamedDarkLatex = tamedDarkLatex;
      this.inventory = owner.getInventory();
      this.dlInventory = tamedDarkLatex.getInventory();
      this.accessorySlots = AccessorySlots.getForEntity(owner).orElseGet(AccessorySlots::new);
      this.createSlots(this.inventory, tamedDarkLatex.getInventory());
   }

   public TamedDarkLatexInventoryMenu(int id, Inventory inventory, FriendlyByteBuf extra) {
      this(id, inventory.player, (AbstractDarkLatexEntity)inventory.player.level().getEntity(extra.readInt()));
   }

   public boolean canWear(ItemStack itemStack, EquipmentSlot slot) {
      if (slot == EquipmentSlot.MAINHAND) {
         return true;
      } else if (itemStack.isEmpty()) {
         return true;
      } else {
         itemStack = FormFittingEnchantment.getFormFitted(this.tamedDarkLatex, itemStack, slot);
         if (itemStack.getItem() instanceof ExtendedItemProperties wearableItem) {
            if (!wearableItem.allowedInSlot(itemStack, this.tamedDarkLatex, slot)) {
               return false;
            }
         } else {
            EntityShape entityShape = this.tamedDarkLatex.getEntityShape();

            boolean shapeFits = switch (slot) {
               case HEAD -> entityShape.getHeadShape() == ClothingShape.Head.ANTHRO;
               case CHEST -> entityShape.getTorsoShape() == ClothingShape.Torso.ANTHRO;
               case LEGS -> entityShape.getLegsShape() == ClothingShape.Legs.BIPEDAL;
               case FEET -> entityShape.getFeetShape() == ClothingShape.Feet.BIPEDAL;
               default -> true;
            };
            if (!shapeFits) {
               return false;
            }
         }

         return this.tamedDarkLatex.isItemAllowedInSlot(itemStack, slot);
      }
   }

   protected void createSlots(Inventory inv, DarkLatexInventory dlInventory) {
      for (int si = 0; si < 4; si++) {
         final EquipmentSlot equipmentSlot = SLOT_IDS[si];
         this.addSlot(
            new Slot(dlInventory, 27 - si, 8, 8 + si * 18) {
               public int getMaxStackSize() {
                  return 1;
               }

               public boolean mayPlace(ItemStack stack) {
                  return stack.canEquip(equipmentSlot, TamedDarkLatexInventoryMenu.this.tamedDarkLatex)
                     && TamedDarkLatexInventoryMenu.this.canWear(stack, equipmentSlot);
               }

               public boolean mayPickup(Player player) {
                  ItemStack itemstack = this.getItem();
                  return (itemstack.isEmpty() || player.isCreative() || !EnchantmentHelper.has(itemstack, net.minecraft.world.item.enchantment.EnchantmentEffectComponents.PREVENT_ARMOR_CHANGE)) && super.mayPickup(player);
               }

               public Pair<ResourceLocation, ResourceLocation> getNoItemIcon() {
                  return Pair.of(InventoryMenu.BLOCK_ATLAS, TamedDarkLatexInventoryMenu.TEXTURE_EMPTY_SLOTS[equipmentSlot.getIndex()]);
               }
            }
         );
      }

      for (int si = 0; si < 3; si++) {
         for (int sj = 0; sj < 9; sj++) {
            this.addSlot(new Slot(inv, sj + (si + 1) * 9, 26 + sj * 18, 84 + si * 18));
         }
      }

      for (int si = 0; si < 9; si++) {
         this.addSlot(new Slot(inv, si, 26 + si * 18, 142));
      }

      this.addSlot(new Slot(dlInventory, 28, 77, 62));

      for (int si = 0; si < 4; si++) {
         for (int sj = 0; sj < 6; sj++) {
            this.addSlot(new Slot(dlInventory, sj + si * 6, 98 + sj * 18, 8 + si * 18));
         }
      }
   }

   public boolean stillValid(Player player) {
      return !this.tamedDarkLatex.isDeadOrDying() && !this.tamedDarkLatex.isRemoved() && this.tamedDarkLatex.getOwner() == player;
   }

   protected boolean canTamedDLWear(ItemStack itemStack, EquipmentSlot slot) {
      if (slot == EquipmentSlot.MAINHAND) {
         return true;
      } else {
         itemStack = FormFittingEnchantment.getFormFitted(this.tamedDarkLatex, itemStack, slot);
         if (itemStack.getItem() instanceof ExtendedItemProperties wearableItem) {
            if (!wearableItem.allowedInSlot(itemStack, this.tamedDarkLatex, slot)) {
               return false;
            }
         } else {
            boolean shapeFits = switch (slot) {
               case HEAD -> this.tamedDarkLatex.getEntityShape().getHeadShape() == ClothingShape.Head.ANTHRO;
               case CHEST -> this.tamedDarkLatex.getEntityShape().getTorsoShape() == ClothingShape.Torso.ANTHRO;
               case LEGS -> this.tamedDarkLatex.getEntityShape().getLegsShape() == ClothingShape.Legs.BIPEDAL;
               case FEET -> this.tamedDarkLatex.getEntityShape().getFeetShape() == ClothingShape.Feet.BIPEDAL;
               default -> true;
            };
            if (!shapeFits) {
               return false;
            }
         }

         return this.tamedDarkLatex.isItemAllowedInSlot(itemStack, slot);
      }
   }

   public EquipmentSlot denyInvalidArmorSlot(ItemStack itemStack) {
      EquipmentSlot slot = this.tamedDarkLatex.getEquipmentSlotForItem(itemStack);
      if (!slot.isArmor()) {
         return slot;
      } else {
         return this.canTamedDLWear(itemStack, slot) ? slot : EquipmentSlot.MAINHAND;
      }
   }

   protected boolean moveItemStackTo(ItemStack stack, int slotRangeStart, int slotRangeEnd, boolean reversed) {
      return super.moveItemStackTo(stack, slotRangeStart, slotRangeEnd, reversed);
   }

   public ItemStack quickMoveStack(Player player, int slotId) {
      ItemStack stack = ItemStack.EMPTY;
      Slot slot = (Slot)this.slots.get(slotId);
      if (slot != null && slot.hasItem()) {
         ItemStack oldStack = slot.getItem();
         stack = oldStack.copy();
         EquipmentSlot equipmentslot = this.denyInvalidArmorSlot(stack);
         if (slotId < 4) {
            if (!this.moveItemStackTo(oldStack, 41, this.slots.size(), false) && !this.moveItemStackTo(oldStack, 4, 40, false)) {
               return ItemStack.EMPTY;
            }
         } else if (slotId >= 41) {
            if (!this.moveItemStackTo(oldStack, 0, 4, false) && !this.moveItemStackTo(oldStack, 4, 40, false)) {
               return ItemStack.EMPTY;
            }
         } else if (equipmentslot.isArmor() && !((Slot)this.slots.get(3 - equipmentslot.getIndex())).hasItem()) {
            int armorSlot = 3 - equipmentslot.getIndex();
            if (!this.moveItemStackTo(oldStack, armorSlot, armorSlot + 1, false)) {
               return ItemStack.EMPTY;
            }
         } else if (!this.moveItemStackTo(oldStack, 41, this.slots.size(), false)) {
            return ItemStack.EMPTY;
         }

         if (oldStack.isEmpty()) {
            slot.set(ItemStack.EMPTY);
         } else {
            slot.setChanged();
         }

         if (oldStack.getCount() == stack.getCount()) {
            return ItemStack.EMPTY;
         }

         slot.onTake(player, oldStack);
         if (slotId == 0) {
            player.drop(oldStack, false);
         }
      }

      return stack;
   }

   public Slot getCustomSlot(int id) {
      return this.customSlots.get(id);
   }
}
