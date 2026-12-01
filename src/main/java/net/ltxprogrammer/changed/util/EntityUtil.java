package net.ltxprogrammer.changed.util;

import javax.annotation.Nullable;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.entity.LivingEntityDataExtension;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class EntityUtil {
    public static Player playerOrNull(Entity entity) {
        return entity instanceof Player player ? player : null;
    }

    public static LivingEntity maybeGetUnderlying(LivingEntity entity) {
        return entity instanceof ChangedEntity changedEntity ? changedEntity.maybeGetUnderlying() : entity;
    }

    public static LivingEntity maybeGetOverlaying(LivingEntity entity) {
        return ProcessTransfur.getPlayerTransfurVariantSafe(playerOrNull(entity))
            .<LivingEntity>map(instance -> instance.getChangedEntity())
            .orElse(entity);
    }

    public static float getFrictionOnBlock(BlockState instance, float originalFriction, LevelReader level, BlockPos pos, @Nullable Entity entity) {
        if (instance.is(BlockTags.ICE) && entity instanceof LivingEntity livingEntity) {
            return ProcessTransfur.getEntityVariant(livingEntity)
                .map(variant -> livingEntity.getAttributeValue(Attributes.MOVEMENT_SPEED) > 0.1F ? 0.6F : originalFriction)
                .orElse(originalFriction);
        }
        return originalFriction;
    }

    public static BlockPos getEyeBlock(Entity entity) {
        Vec3 eyePos = entity.getEyePosition();
        return new BlockPos(Mth.floor(eyePos.x), Mth.floor(eyePos.y), Mth.floor(eyePos.z));
    }

    public static BlockPos getBlock(Vec3 pos) {
        return new BlockPos(Mth.floor(pos.x), Mth.floor(pos.y), Mth.floor(pos.z));
    }

    public static BlockPos getBlock(double x, double y, double z) {
        return new BlockPos(Mth.floor(x), Mth.floor(y), Mth.floor(z));
    }

    public static void setNoControlTicks(LivingEntity entity, int ticks) {
        if (entity instanceof LivingEntityDataExtension ext) {
            ext.setNoControlTicks(ticks);
        }
    }

    public static int getNoControlTicks(LivingEntity entity) {
        return entity instanceof LivingEntityDataExtension ext ? ext.getNoControlTicks() : 0;
    }

    public static void setInvertControlTicks(LivingEntity entity, int ticks) {
        if (entity instanceof LivingEntityDataExtension ext) {
            ext.setInvertControlTicks(ticks);
        }
    }

    public static int getInvertControlTicks(LivingEntity entity) {
        return entity instanceof LivingEntityDataExtension ext ? ext.getInvertControlTicks() : 0;
    }
}
