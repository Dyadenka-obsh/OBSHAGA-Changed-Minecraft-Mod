package net.ltxprogrammer.changed.item;

import java.util.List;
import java.util.function.Predicate;
import net.ltxprogrammer.changed.data.AccessorySlotContext;
import net.ltxprogrammer.changed.data.AccessorySlotType;
import net.ltxprogrammer.changed.data.AccessorySlots;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.phys.AABB;

public interface AccessoryItem {
    DispenseItemBehavior DISPENSE_ITEM_BEHAVIOR = new DefaultDispenseItemBehavior() {
        @Override
        protected ItemStack execute(BlockSource source, ItemStack itemStack) {
            return AccessoryItem.dispenseAccessory(source, itemStack) ? itemStack : super.execute(source, itemStack);
        }
    };

    static Predicate<Entity> hasSlotAvailable(ItemStack itemStack) {
        return entity -> entity instanceof LivingEntity livingEntity
            && AccessorySlots.getForEntity(livingEntity).map(slots -> slots.hasSpaceFor(itemStack)).orElse(false);
    }

    static boolean dispenseAccessory(BlockSource source, ItemStack itemStack) {
        BlockPos blockpos = source.pos().relative((Direction) source.state().getValue(DispenserBlock.FACING));
        List<LivingEntity> list = source.level().getEntitiesOfClass(LivingEntity.class, new AABB(blockpos), EntitySelector.NO_SPECTATORS.and(hasSlotAvailable(itemStack)));
        if (list.isEmpty()) {
            return false;
        }
        LivingEntity livingentity = list.get(0);
        return AccessorySlots.getForEntity(livingentity).map(slots -> {
            ItemStack copy = itemStack.copy();
            if (slots.quickMoveStack(itemStack)) {
                AccessorySlots.equipEventAndSound(livingentity, copy);
                return true;
            }
            return false;
        }).orElse(false);
    }

    static boolean isEmptyHanded(AccessorySlotContext<?> slotContext, InteractionHand hand) {
        return slotContext.wearer().getItemInHand(hand).isEmpty();
    }

    default boolean allowedInSlot(ItemStack itemStack, LivingEntity wearer, AccessorySlotType slot) {
        return true;
    }

    default boolean allowedWith(ItemStack itemStack, ItemStack otherStack, LivingEntity wearer, AccessorySlotType slot, AccessorySlotType otherSlot) {
        return true;
    }

    default boolean shouldDisableSlot(AccessorySlotContext<?> slotContext, AccessorySlotType otherSlot) {
        return false;
    }

    default boolean isConsideredByEnchantment(AccessorySlotContext<?> slotContext, Holder<Enchantment> enchantment) {
        return false;
    }

    default void accessoryEquipped(AccessorySlotContext<?> slotContext) {
    }

    default void accessoryRemoved(AccessorySlotContext<?> slotContext) {
    }

    default void accessoryBreak(AccessorySlotContext<?> slotContext) {
    }

    default void accessoryInteract(AccessorySlotContext<?> slotContext) {
    }

    default void accessoryTick(AccessorySlotContext<?> slotContext) {
    }

    default void accessorySwing(AccessorySlotContext<?> slotContext, InteractionHand hand) {
    }

    default void accessoryAttack(AccessorySlotContext<?> slotContext, InteractionHand hand, Entity target) {
    }

    default float accessoryHurt(AccessorySlotContext<?> slotContext, DamageSource source, float amount) {
        return amount;
    }
}
