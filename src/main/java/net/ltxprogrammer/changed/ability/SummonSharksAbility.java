package net.ltxprogrammer.changed.ability;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;
import net.ltxprogrammer.changed.entity.beast.FeralShark;
import net.ltxprogrammer.changed.init.ChangedEntities;
import net.ltxprogrammer.changed.init.ChangedSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;

public class SummonSharksAbility extends SimpleAbility {
    private static final Collection<Component> DESCRIPTION = Collections.singleton(Component.translatable("ability.changed.summon_sharks.desc"));

    @Override
    public boolean canUse(IAbstractChangedEntity entity) {
        return entity.isInWaterOrBubble();
    }

    protected Stream<BlockPos> findWaterNearby(BlockGetter level, BlockPos near) {
        return BlockPos.betweenClosedStream(near.offset(-4, -2, -4), near.offset(4, 2, 4)).filter(pos -> level.getFluidState(pos).is(FluidTags.WATER));
    }

    @Override
    public void startUsing(IAbstractChangedEntity entity) {
        Level level = entity.getLevel();
        List<BlockPos> list = this.findWaterNearby(level, entity.getBlockPosition()).map(BlockPos::immutable).toList();
        int attempts = Math.min(list.size(), 2);
        if (attempts == 0) {
            entity.getAbilityInstanceSafe(this).map(AbstractAbilityInstance::getController).ifPresent(controller -> controller.forceCooldown(20));
        } else if (!level.isClientSide) {
            while (attempts > 0) {
                BlockPos blockPos = list.get(level.random.nextInt(list.size()));
                FeralShark shark = ChangedEntities.FERAL_LATEX_SHARK.get().create(level);
                if (shark != null) {
                    level.addFreshEntity(shark);
                    shark.setTarget(entity.getEntity().getLastHurtByMob());
                    shark.moveTo(blockPos, shark.getYRot(), shark.getXRot());
                }
                attempts--;
            }

            ChangedSounds.broadcastSound(entity.getEntity(), ChangedSounds.TIGER_SHARK_ROAR, 1.0F, 1.0F);
        }
    }

    @Override
    public AbstractAbility.UseType getUseType(IAbstractChangedEntity entity) {
        return AbstractAbility.UseType.CHARGE_TIME;
    }

    @Override
    public int getChargeTime(IAbstractChangedEntity entity) {
        return 40;
    }

    @Override
    public int getCoolDown(IAbstractChangedEntity entity) {
        return 2400;
    }

    @Override
    public Collection<Component> getAbilityDescription(IAbstractChangedEntity entity) {
        return DESCRIPTION;
    }
}
