package net.ltxprogrammer.changed.entity;

import net.ltxprogrammer.changed.init.ChangedAttributes;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.neoforge.common.NeoForgeMod;

public abstract class AttributePresets {
    public static void playerLike(AttributeMap map) {
        setBase(map.getInstance(Attributes.MOVEMENT_SPEED), 1.0);
        setBase(map.getInstance(NeoForgeMod.SWIM_SPEED), 1.0);
        setBase(map.getInstance(Attributes.MAX_HEALTH), 20.0);
        setBase(map.getInstance(Attributes.STEP_HEIGHT), 0.6);
    }

    public static void wolfLike(AttributeMap map) {
        setBase(map.getInstance(Attributes.MOVEMENT_SPEED), 1.075);
        setBase(map.getInstance(NeoForgeMod.SWIM_SPEED), 0.95);
        setBase(map.getInstance(Attributes.MAX_HEALTH), 24.0);
    }

    public static void catLike(AttributeMap map) {
        setBase(map.getInstance(Attributes.MOVEMENT_SPEED), 1.15);
        setBase(map.getInstance(NeoForgeMod.SWIM_SPEED), 0.9);
        setBase(map.getInstance(Attributes.MAX_HEALTH), 22.0);
        setBase(map.getInstance(ChangedAttributes.AIR_CAPACITY), 7.5);
        setBase(map.getInstance(ChangedAttributes.JUMP_STRENGTH), 1.25);
        setBase(map.getInstance(ChangedAttributes.FALL_RESISTANCE), 2.5);
    }

    public static void sharkLike(AttributeMap map) {
        setBase(map.getInstance(Attributes.MOVEMENT_SPEED), 0.875);
        setBase(map.getInstance(NeoForgeMod.SWIM_SPEED), 1.48);
        setBase(map.getInstance(Attributes.MAX_HEALTH), 24.0);
    }

    public static void dragonLike(AttributeMap map) {
        setBase(map.getInstance(Attributes.MOVEMENT_SPEED), 1.0);
        setBase(map.getInstance(NeoForgeMod.SWIM_SPEED), 0.85);
        setBase(map.getInstance(Attributes.MAX_HEALTH), 24.0);
    }

    private static void setBase(AttributeInstance instance, double value) {
        if (instance != null) {
            instance.setBaseValue(value);
        }
    }
}
