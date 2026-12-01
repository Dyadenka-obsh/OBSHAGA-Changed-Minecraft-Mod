package net.ltxprogrammer.changed.world.inventory;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableList.Builder;
import com.mojang.datafixers.util.Pair;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import net.ltxprogrammer.changed.data.AccessorySlotType;
import net.ltxprogrammer.changed.data.AccessorySlots;
import net.ltxprogrammer.changed.init.ChangedMenus;
import net.ltxprogrammer.changed.init.ChangedRegistry;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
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

import org.jetbrains.annotations.Nullable;

public class AccessoryAccessMenu extends AbstractContainerMenu {
   static final ResourceLocation[] TEXTURE_EMPTY_SLOTS = new ResourceLocation[]{
      InventoryMenu.EMPTY_ARMOR_SLOT_BOOTS, InventoryMenu.EMPTY_ARMOR_SLOT_LEGGINGS, InventoryMenu.EMPTY_ARMOR_SLOT_CHESTPLATE, InventoryMenu.EMPTY_ARMOR_SLOT_HELMET
   };
   private static final EquipmentSlot[] SLOT_IDS = new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
   public final Player owner;
   public final Inventory inventory;
   public final AccessorySlots accessorySlots;
   private ImmutableList<AccessorySlotType> builtSlots;
   private final Map<Integer, Slot> customSlots = new HashMap<>();

   private AccessoryAccessMenu(int id, Player owner, List<AccessorySlotType> slotTypes, ItemStack carried) {
      super((MenuType)ChangedMenus.ACCESSORY_ACCESS.get(), id);
      this.owner = owner;
      this.inventory = owner.getInventory();
      this.accessorySlots = AccessorySlots.getForEntity(owner).orElseGet(AccessorySlots::new);
      this.createSlots(this.inventory, slotTypes);
      this.setCarried(carried);
   }

   public AccessoryAccessMenu(int id, Player owner) {
      this(id, owner, AccessorySlots.getForEntity(owner).orElseGet(AccessorySlots::new).getOrderedSlots(), ItemStack.EMPTY);
   }

   public AccessoryAccessMenu(int id, Inventory inventory, FriendlyByteBuf extra) {
      this(id, inventory.player, readSlotTypes(extra), ItemStack.EMPTY);
   }

   public static void openForPlayer(ServerPlayer player, ItemStack carryRequest) {
      AccessorySlots slots = AccessorySlots.getForEntity(player).orElseGet(AccessorySlots::new);
      if (!player.getAbilities().instabuild) {
         carryRequest = player.inventoryMenu.getCarried();
         player.inventoryMenu.setCarried(ItemStack.EMPTY);
      }

      ItemStack resolvedCarryRequest = carryRequest;
      player.openMenu(
         new SimpleMenuProvider(
            (id, inv, accessor) -> new AccessoryAccessMenu(id, accessor, slots.getOrderedSlots(), resolvedCarryRequest), Component.empty()
         ),
         extra -> extra.writeCollection(slots.getOrderedSlots(), ChangedRegistry.ACCESSORY_SLOTS::writeRegistryObject)
      );
   }

   private static List<AccessorySlotType> readSlotTypes(@Nullable FriendlyByteBuf buffer) {
      return buffer == null ? List.of() : buffer.readList(ChangedRegistry.ACCESSORY_SLOTS::readRegistryObject);
   }

   protected void makeAccessorySlots(List<AccessorySlotType> slotTypes) {
      Builder<AccessorySlotType> builder = ImmutableList.builder();

      for (int si = 0; si < slotTypes.size(); si++) {
         final AccessorySlotType slotType = slotTypes.get(si);
         this.customSlots.put(si, this.addSlot(new Slot(this.accessorySlots, si, 77 + si % 5 * 18, 8 + si / 5 * 18) {
            @Nullable
            public Pair<ResourceLocation, ResourceLocation> getNoItemIcon() {
               return Pair.of(InventoryMenu.BLOCK_ATLAS, slotType.getNoItemIcon());
            }

            public boolean mayPickup(Player player) {
               ItemStack itemstack = this.getItem();
               return (itemstack.isEmpty() || player.isCreative() || !EnchantmentHelper.has(itemstack, net.minecraft.world.item.enchantment.EnchantmentEffectComponents.PREVENT_ARMOR_CHANGE)) && super.mayPickup(player);
            }

            public boolean mayPlace(ItemStack stack) {
               return super.mayPlace(stack) && AccessoryAccessMenu.this.accessorySlots.isItemAllowedWithOthers(slotType, stack);
            }
         }));
         builder.add(slotType);
      }

      this.builtSlots = builder.build();
   }

   protected void createSlots(Inventory inv, List<AccessorySlotType> slotTypes) {
      for (int si = 0; si < 4; si++) {
         final EquipmentSlot equipmentSlot = SLOT_IDS[si];
         this.addSlot(new Slot(inv, 39 - si, 8, 8 + si * 18) {
            public int getMaxStackSize() {
               return 1;
            }

            public boolean mayPlace(ItemStack stack) {
               return stack.canEquip(equipmentSlot, AccessoryAccessMenu.this.owner);
            }

            public boolean mayPickup(Player player) {
               ItemStack itemstack = this.getItem();
               return (itemstack.isEmpty() || player.isCreative() || !EnchantmentHelper.has(itemstack, net.minecraft.world.item.enchantment.EnchantmentEffectComponents.PREVENT_ARMOR_CHANGE)) && super.mayPickup(player);
            }

            public Pair<ResourceLocation, ResourceLocation> getNoItemIcon() {
               return Pair.of(InventoryMenu.BLOCK_ATLAS, AccessoryAccessMenu.TEXTURE_EMPTY_SLOTS[equipmentSlot.getIndex()]);
            }
         });
      }

      for (int si = 0; si < 3; si++) {
         for (int sj = 0; sj < 9; sj++) {
            this.addSlot(new Slot(inv, sj + (si + 1) * 9, 8 + sj * 18, 84 + si * 18));
         }
      }

      for (int si = 0; si < 9; si++) {
         this.addSlot(new Slot(inv, si, 8 + si * 18, 142));
      }

      this.makeAccessorySlots(slotTypes);
   }

   public boolean stillValid(Player player) {
      Set<AccessorySlotType> currentSlots = this.accessorySlots.getSlotTypes().collect(Collectors.toSet());
      return currentSlots.containsAll(this.builtSlots) && this.builtSlots.containsAll(currentSlots);
   }

   public List<AccessorySlotType> getBuiltSlots() {
      return this.builtSlots;
   }

   public EquipmentSlot denyInvalidArmorSlot(ItemStack itemStack) {
      EquipmentSlot slot = this.owner.getEquipmentSlotForItem(itemStack);
      return !slot.isArmor()
         ? slot
         : ProcessTransfur.ifPlayerTransfurred(this.owner, variant -> variant.canWear(this.owner, itemStack, slot) ? slot : EquipmentSlot.MAINHAND, () -> slot);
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
         Set<Integer> accessorySlotIndices = IntStream.range(0, this.builtSlots.size())
            .filter(index -> ((AccessorySlotType)this.builtSlots.get(index)).canHoldItem(oldStack, player))
            .map(i -> i + 40)
            .collect(HashSet::new, Set::add, Set::addAll);
         if (slotId < 4) {
            if (!this.moveItemStackTo(oldStack, 4, 40, false)) {
               return ItemStack.EMPTY;
            }
         } else if (slotId >= 40) {
            if (!this.moveItemStackTo(oldStack, 4, 40, false)) {
               return ItemStack.EMPTY;
            }
         } else if (equipmentslot.isArmor() && !((Slot)this.slots.get(3 - equipmentslot.getIndex())).hasItem()) {
            int armorSlot = 3 - equipmentslot.getIndex();
            if (!this.moveItemStackTo(oldStack, armorSlot, armorSlot + 1, false)) {
               return ItemStack.EMPTY;
            }
         } else if (!accessorySlotIndices.stream().map(this.slots::get).allMatch(Slot::hasItem)) {
            for (Integer slotIndex : accessorySlotIndices) {
               if (!((Slot)this.slots.get(slotIndex)).hasItem() && !this.moveItemStackTo(oldStack, slotIndex, slotIndex + 1, false)) {
                  return ItemStack.EMPTY;
               }
            }
         } else if (slotId >= 4 && slotId < 30) {
            if (!this.moveItemStackTo(oldStack, 31, 40, false)) {
               return ItemStack.EMPTY;
            }
         } else if (slotId >= 31 && slotId < 40) {
            if (!this.moveItemStackTo(oldStack, 4, 30, false)) {
               return ItemStack.EMPTY;
            }
         } else if (!this.moveItemStackTo(oldStack, 4, 30, false)) {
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
