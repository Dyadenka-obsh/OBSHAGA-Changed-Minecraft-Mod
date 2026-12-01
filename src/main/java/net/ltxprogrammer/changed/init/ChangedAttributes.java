package net.ltxprogrammer.changed.init;

import net.ltxprogrammer.changed.Changed;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ChangedAttributes {
    public static final DeferredRegister<Attribute> REGISTRY = DeferredRegister.create(Registries.ATTRIBUTE, Changed.MODID);

    public static final DeferredHolder<Attribute, Attribute> TRANSFUR_TOLERANCE = REGISTRY.register(
        "transfur_tolerance", () -> new RangedAttribute("attribute.name.changed.transfur_tolerance", 20.0, 1.0, 1024.0).setSyncable(true)
    );
    public static final DeferredHolder<Attribute, Attribute> TRANSFUR_DAMAGE = REGISTRY.register(
        "transfur_damage", () -> new RangedAttribute("attribute.name.changed.transfur_damage", 3.0, 0.0, 2048.0)
    );
    public static final DeferredHolder<Attribute, Attribute> GRAB_STRUGGLE_STRENGTH = REGISTRY.register(
        "grab_struggle_strength", () -> new RangedAttribute("attribute.name.changed.grab_struggle_strength", 0.005F, 0.0, 2048.0).setSyncable(true)
    );
    public static final DeferredHolder<Attribute, Attribute> SPRINT_SPEED = REGISTRY.register(
        "sprint_speed", () -> new RangedAttribute("attribute.name.changed.sprint_speed", 1.0, 0.0, 512.0).setSyncable(true)
    );
    public static final DeferredHolder<Attribute, Attribute> SNEAK_SPEED = REGISTRY.register(
        "sneak_speed", () -> new RangedAttribute("attribute.name.changed.sneak_speed", 1.0, 0.0, 512.0).setSyncable(true)
    );
    public static final DeferredHolder<Attribute, Attribute> AIR_CAPACITY = REGISTRY.register(
        "air_capacity", () -> new RangedAttribute("attribute.name.changed.air_capacity", 15.0, 0.0, 1024.0).setSyncable(true)
    );
    public static final DeferredHolder<Attribute, Attribute> JUMP_STRENGTH = REGISTRY.register(
        "jump_strength", () -> new RangedAttribute("attribute.name.changed.jump_strength", 1.0, 0.0, 256.0).setSyncable(true)
    );
    public static final DeferredHolder<Attribute, Attribute> FALL_RESISTANCE = REGISTRY.register(
        "fall_resistance", () -> new RangedAttribute("attribute.name.changed.fall_resistance", 1.0, 0.5, 1024.0).setSyncable(true)
    );

    public static void modifyEntityAttributes(EntityAttributeModificationEvent event) {
        event.getTypes().forEach(entityType -> {
            event.add(entityType, TRANSFUR_TOLERANCE);
            event.add(entityType, GRAB_STRUGGLE_STRENGTH, 0.005F);
        });
        event.add(EntityType.PLAYER, TRANSFUR_TOLERANCE);
        event.add(EntityType.PLAYER, TRANSFUR_DAMAGE, 3.0);
        event.add(EntityType.PLAYER, GRAB_STRUGGLE_STRENGTH, 0.21F);
        event.add(EntityType.PLAYER, SPRINT_SPEED, 1.0);
        event.add(EntityType.PLAYER, SNEAK_SPEED, 1.0);
        event.add(EntityType.PLAYER, AIR_CAPACITY, 15.0);
        event.add(EntityType.PLAYER, JUMP_STRENGTH, 1.0);
        event.add(EntityType.PLAYER, FALL_RESISTANCE, 1.0);
    }
}
