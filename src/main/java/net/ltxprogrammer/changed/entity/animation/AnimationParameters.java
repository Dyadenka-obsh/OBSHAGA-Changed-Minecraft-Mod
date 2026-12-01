package net.ltxprogrammer.changed.entity.animation;

import net.minecraft.world.entity.LivingEntity;

public interface AnimationParameters {
    AnimationAssociation.Match matchesAssociation(AnimationAssociation var1);

    default boolean shouldEndAnimation(LivingEntity livingEntity, float totalTime) {
        return false;
    }

    default boolean shouldLoop(LivingEntity livingEntity, float totalTime) {
        return false;
    }

    default float getPlaybackSpeed(LivingEntity livingEntity, float totalTime) {
        return 1.0F;
    }
}
