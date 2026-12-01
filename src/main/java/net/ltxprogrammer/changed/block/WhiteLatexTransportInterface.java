package net.ltxprogrammer.changed.block;

import java.util.Optional;
import net.ltxprogrammer.changed.ability.AbstractAbility;
import net.ltxprogrammer.changed.ability.GrabEntityAbilityInstance;
import net.ltxprogrammer.changed.entity.PlayerDataExtension;
import net.ltxprogrammer.changed.entity.PlayerMover;
import net.ltxprogrammer.changed.entity.TransfurCause;
import net.ltxprogrammer.changed.entity.TransfurContext;
import net.ltxprogrammer.changed.entity.ai.LatexAssimilationDecision;
import net.ltxprogrammer.changed.entity.variant.TransfurVariant;
import net.ltxprogrammer.changed.init.ChangedAbilities;
import net.ltxprogrammer.changed.init.ChangedDamageSources;
import net.ltxprogrammer.changed.init.ChangedLatexTypes;
import net.ltxprogrammer.changed.init.ChangedSounds;
import net.ltxprogrammer.changed.init.ChangedTags;
import net.ltxprogrammer.changed.init.ChangedTransfurVariants;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.ltxprogrammer.changed.util.UniversalDist;
import net.ltxprogrammer.changed.world.LatexCoverState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

public interface WhiteLatexTransportInterface {
    static boolean isEntityInWhiteLatex(LivingEntity entity) {
        return entity instanceof PlayerDataExtension ext
            && ext.getPlayerMover() != null
            && ext.getPlayerMover().is(PlayerMover.LATEX_SWIM.get());
    }

    default boolean allowTransport(BlockState blockState) {
        return true;
    }

    static void entityEnterLatex(LivingEntity entity, BlockPos pos) {
        if (entity.level().isClientSide) {
            return;
        }
        TransfurVariant<?> existing = TransfurVariant.getEntityVariant(entity);
        if (existing != null && !existing.getEntityType().is(ChangedTags.EntityTypes.WHITE_LATEX_SWIMMING)) {
            return;
        }
        if (isEntityInWhiteLatex(entity) || entity.isDeadOrDying()) {
            return;
        }
        if (entity instanceof Player player && player.isSpectator()) {
            return;
        }
        boolean isHoldingNonSuited = AbstractAbility.getAbilityInstanceSafe(entity, ChangedAbilities.GRAB_ENTITY_ABILITY.get())
            .map(grabAbility -> !grabAbility.suited && grabAbility.grabbedEntity != null)
            .orElse(false);
        if (isHoldingNonSuited) {
            return;
        }

        ProcessTransfur.progressTransfur(
            entity,
            LatexAssimilationDecision.strong(
                LatexAssimilationDecision.Method.ABSORPTION,
                ChangedTransfurVariants.PURE_WHITE_LATEX_WOLF.get(),
                TransfurContext.hazard(TransfurCause.WHITE_LATEX),
                8.0F
            )
        );
        if (entity instanceof PlayerDataExtension ext && (!entity.level().isClientSide || UniversalDist.isLocalPlayer(entity))) {
            ext.setPlayerMoverType(PlayerMover.LATEX_SWIM.get());
        } else {
            entity.refreshDimensions();
            entity.setInvulnerable(true);
            entity.playSound(ChangedSounds.ENTITY_ENTER_LATEX.get(), 1.0F, 1.0F);
        }

        Vec3 center = new Vec3(0.5, 0.5, 0.5);
        Vec3 surface = LatexCoverState.getAt(entity.level(), pos).findClosestSurface(center, null);
        Vec3 delta = surface.subtract(center);
        Direction closestDirection = center.equals(surface) ? null : Direction.getNearest(delta.x, delta.y, delta.z);
        Vec3 surfaceNormal = closestDirection == null
            ? null
            : new Vec3(
                closestDirection.getNormal().getX(),
                closestDirection.getNormal().getY(),
                closestDirection.getNormal().getZ()
            ).multiply(-1.0, -1.0, -1.0);
        if (closestDirection != null) {
            switch (closestDirection) {
                case NORTH, SOUTH, EAST, WEST -> surface = surface.add(surfaceNormal.multiply(0.125, 0.125, 0.125));
                case UP -> surface = surface.add(surfaceNormal.multiply(0.25, 0.25, 0.25));
                default -> {}
            }
        }

        entity.teleportTo(pos.getX() + surface.x, pos.getY() + surface.y, pos.getZ() + surface.z);
    }

    static Optional<BlockPos> isBoundingBoxInWhiteLatex(LivingEntity entity) {
        AABB testHitbox = entity.getBoundingBox().inflate(-0.15);
        return BlockPos.betweenClosedStream(testHitbox).filter(blockPos -> {
            BlockState blockState = entity.level().getBlockState(blockPos);
            return blockState.getBlock() instanceof WhiteLatexTransportInterface transportInterface && transportInterface.allowTransport(blockState);
        }).findFirst();
    }

    static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (isEntityInWhiteLatex(player)) {
            return;
        }
        isBoundingBoxInWhiteLatex(player).ifPresent(latexPosition -> ProcessTransfur.ifPlayerTransfurred(
            player,
            variant -> {
                if (variant.getLatexType() == ChangedLatexTypes.WHITE_LATEX.get()) {
                    entityEnterLatex(player, latexPosition);
                } else if (ChangedLatexTypes.WHITE_LATEX.get().isHostileTo(variant.getLatexType())) {
                    player.hurt(ChangedDamageSources.WHITE_LATEX.source(player.level().registryAccess()), 2.0F);
                }
            },
            () -> ProcessTransfur.progressTransfur(
                player,
                LatexAssimilationDecision.fromBlockOrItem(
                    ChangedTransfurVariants.PURE_WHITE_LATEX_WOLF.get(),
                    TransfurContext.hazard(TransfurCause.WHITE_LATEX),
                    4.8F,
                    newEntity -> entityEnterLatex(newEntity.getEntity(), latexPosition)
                )
            )
        ));
    }
}
