package net.ltxprogrammer.changed.util;

import com.mojang.datafixers.util.Either;
import java.util.Arrays;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.ltxprogrammer.changed.data.AccessorySlotType;
import net.ltxprogrammer.changed.data.AccessorySlots;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlot.Type;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class ItemUtil {
    public static boolean tryEquipAccessory(LivingEntity entity, ItemStack stack, AccessorySlotType slotType) {
        return AccessorySlots.getForEntity(entity).map(slots -> slots.moveToSlot(slotType, stack)).orElse(false);
    }

    public static Optional<ItemUtil.SlottedItem> isWearingItem(LivingEntity entity, Item item) {
        return isWearingItem(entity, (Predicate<ItemStack>) (stack -> stack.is(item)));
    }

    public static Optional<ItemUtil.SlottedItem> isWearingItem(LivingEntity entity, Predicate<ItemStack> filter) {
        return getWearingItems(entity, filter).findFirst();
    }

    public static Stream<ItemUtil.SlottedItem> getWearingItems(LivingEntity entity) {
        return Stream.concat(
            Arrays.stream(EquipmentSlot.values())
                .filter(slot -> slot.getType() == Type.HUMANOID_ARMOR)
                .map(slot -> new ItemUtil.SlottedItem(slot, entity.getItemBySlot(slot))),
            AccessorySlots.getForEntity(entity).stream().flatMap(slots -> slots.getMergedStream(ItemUtil.SlottedItem::new))
        );
    }

    public static Stream<ItemUtil.SlottedItem> getWearingItems(LivingEntity entity, Predicate<ItemStack> filter) {
        return getWearingItems(entity).filter(slottedItem -> filter.test(slottedItem.itemStack));
    }

    public static Stream<ItemUtil.SlottedItem> getWearingItems(LivingEntity entity, TagKey<Item> tag) {
        return getWearingItems(entity, (Predicate<ItemStack>) (itemStack -> itemStack.is(tag)));
    }

    public record SlottedItem(Either<EquipmentSlot, AccessorySlotType> slot, ItemStack itemStack) {
        public SlottedItem(EquipmentSlot slot, ItemStack stack) {
            this(Either.left(slot), stack);
        }

        public SlottedItem(AccessorySlotType slot, ItemStack stack) {
            this(Either.right(slot), stack);
        }
    }
}
