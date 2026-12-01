package net.ltxprogrammer.changed.ability;

import javax.annotation.Nullable;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.entity.variant.TransfurVariant;
import net.ltxprogrammer.changed.init.ChangedEffects;
import net.ltxprogrammer.changed.init.ChangedSounds;
import net.ltxprogrammer.changed.init.ChangedTags;
import net.ltxprogrammer.changed.util.EntityUtil;
import net.ltxprogrammer.changed.util.LevelUtil;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.common.NeoForgeMod;
import org.jetbrains.annotations.NotNull;

public class SirenSingAbilityInstance extends AbstractAbilityInstance {
    private int lastSingTick = 0;

    public SirenSingAbilityInstance(AbstractAbility<?> ability, IAbstractChangedEntity entity) {
        super(ability, entity);
    }

    @Override
    public boolean canUse() {
        return this.entity.getEntity().isEyeInFluidType(NeoForgeMod.EMPTY_TYPE.value());
    }

    @Override
    public boolean canKeepUsing() {
        return this.lastSingTick >= this.entity.getEntity().tickCount && this.canUse();
    }

    @Override
    public void startUsing() {
        LivingEntity self = this.entity.getEntity();
        self.playSound(ChangedSounds.SIREN_SING.get(), 1.0F, 1.0F);
        this.lastSingTick = this.entity.getEntity().tickCount + 160 + 10;
    }

    public void applyConfusionEffect(@Nullable LivingEntity target, float scale) {
        if (!(scale <= 0.0F) && target != null) {
            if (!(target instanceof Player) || Changed.config.server.playerControllingAbilities.get()) {
                int seed = target.getId() * 131313 + (target.getId() + target.tickCount) / 30;
                RandomSource random = RandomSource.create((long) seed);
                random.nextInt();
                random.nextInt();
                float value = random.nextFloat();
                if (value < 0.5F * scale && !target.hasEffect(ChangedEffects.CONFUSION)) {
                    target.addEffect(new MobEffectInstance(ChangedEffects.CONFUSION, 30));
                }
            }
        }
    }

    protected float computeEffectScale(@NotNull LivingEntity target) {
        if (target instanceof Player && !Changed.config.server.playerControllingAbilities.get()) {
            return 0.0F;
        } else {
            float effectScale = 1.0F;
            Level level = this.entity.getLevel();
            boolean worldOcclusion = LevelUtil.getBlocksInLine(EntityUtil.getEyeBlock(this.entity.getEntity()), EntityUtil.getEyeBlock(target), 0.25F)
                .anyMatch(blockPos -> level.getBlockState(blockPos).isCollisionShapeFullBlock(level, blockPos));
            if (worldOcclusion) {
                effectScale *= 0.25F;
            }
            return effectScale * Mth.map(this.entity.getEntity().distanceTo(target), 0.0F, 24.0F, 1.0F, 0.6F);
        }
    }

    protected boolean shouldAffectEntity(@NotNull LivingEntity livingEntity) {
        return TransfurVariant.getEntityVariant(livingEntity) != null ? false : livingEntity.getType().is(ChangedTags.EntityTypes.HUMANOIDS);
    }

    @Override
    public void tick() {
        LivingEntity self = this.entity.getEntity();
        Level level = this.entity.getLevel();
        self.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 10, 1, false, false, false));
        level.getNearbyEntities(LivingEntity.class, TargetingConditions.DEFAULT, self, new AABB(self.blockPosition()).inflate(16.0))
            .forEach(livingEntity -> {
                if (this.shouldAffectEntity(livingEntity)) {
                    float scale = this.computeEffectScale(livingEntity);
                    if (!(scale <= 0.0F)) {
                        this.applyConfusionEffect(livingEntity, scale);
                    }
                }
            });
    }

    @Override
    public void stopUsing() {
    }
}
