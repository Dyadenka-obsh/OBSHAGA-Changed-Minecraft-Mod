package net.ltxprogrammer.changed.item;

import net.ltxprogrammer.changed.Changed;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.component.ItemAttributeModifiers;

public class TscVestItem extends ClothingItem {
    public TscVestItem() {
        super(new Properties().durability(5).attributes(createDefaultModifiers()));
    }

    public static ItemAttributeModifiers createDefaultModifiers() {
        return ItemAttributeModifiers.builder()
                .add(
                        Attributes.ARMOR,
                        new AttributeModifier(Changed.modResource("tsc_vest_armor"), 2.0, Operation.ADD_VALUE),
                        EquipmentSlotGroup.CHEST
                )
                .build();
    }
}
