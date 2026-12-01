package net.ltxprogrammer.changed.ability;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import javax.annotation.Nullable;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.entity.LivingEntityDataExtension;
import net.ltxprogrammer.changed.entity.PlayerDataExtension;
import net.ltxprogrammer.changed.entity.TransfurCause;
import net.ltxprogrammer.changed.entity.TransfurContext;
import net.ltxprogrammer.changed.entity.ai.LatexAssimilationDecision;
import net.ltxprogrammer.changed.entity.variant.TransfurVariantInstance;
import net.ltxprogrammer.changed.init.ChangedAbilities;
import net.ltxprogrammer.changed.init.ChangedAttributes;
import net.ltxprogrammer.changed.init.ChangedDamageSources;
import net.ltxprogrammer.changed.init.ChangedTags;
import net.ltxprogrammer.changed.network.ChangedPackets;
import net.ltxprogrammer.changed.network.packet.GrabEntityPacket;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.ltxprogrammer.changed.util.KeyStatesTracker;
import net.ltxprogrammer.changed.util.UniversalDist;
import net.minecraft.Util;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

public class GrabEntityAbilityInstance extends AbstractAbilityInstance {
    @Nullable
    public LivingEntity grabbedEntity = null;
    public boolean grabbedHasControl = false;
    public boolean suited = false;
    public float grabStrength = 0.0F;
    public float grabStrengthO = 0.0F;
    public float suitTransition = 0.0F;
    public float suitTransitionO = 0.0F;
    public static final float SUIT_TRANSITION_MAX = 3.0F;
    public static final float GRAB_STRENGTH_DECAY = 0.005F;
    public static final float GRAB_STRENGTH_DECAY_SUITED = 4.9999997E-4F;
    public static final float GRAB_STRENGTH_DECAY_PLAYER = 0.21F;
    public static final float GRAB_STRENGTH_DECAY_PLAYER_SUITED = 0.12F;
    public static final float GRAB_STRENGTH_DECAY_PENALTY = 0.2F;
    private static final int GRAB_ESCAPE_TRUST = 5;
    int instructionTicks = 0;
    public boolean attackDown = false;
    public boolean useDown = false;
    public final KeyStatesTracker<AbstractAbilityInstance.KeyReference> escapeKeys = new KeyStatesTracker<>(
        Set.of(
            AbstractAbilityInstance.KeyReference.MOVE_FORWARD,
            AbstractAbilityInstance.KeyReference.MOVE_BACKWARD,
            AbstractAbilityInstance.KeyReference.MOVE_LEFT,
            AbstractAbilityInstance.KeyReference.MOVE_RIGHT
        )
    );
    public int ticksUnpressed = 0;
    public AbstractAbilityInstance.KeyReference lastEscapeKey = null;
    public AbstractAbilityInstance.KeyReference currentEscapeKey = null;
    public RandomSource escapeKeyRandom = null;
    public int ticksGrabbed = 0;
    private static final List<AbstractAbilityInstance.KeyReference> ORDERED_KEYS = List.of(
        AbstractAbilityInstance.KeyReference.MOVE_FORWARD,
        AbstractAbilityInstance.KeyReference.MOVE_BACKWARD,
        AbstractAbilityInstance.KeyReference.MOVE_LEFT,
        AbstractAbilityInstance.KeyReference.MOVE_RIGHT
    );

    public boolean shouldRenderLatex() {
        return !this.shouldRenderGrabbedEntity();
    }

    public boolean shouldRenderGrabbedEntity() {
        return this.grabbedHasControl && this.grabbedEntity != null;
    }

    public boolean shouldAnimateArms() {
        return this.grabbedEntity != null && !this.suited;
    }

    public boolean canGrabbedEntityBeStolen() {
        return this.grabbedEntity != null && !this.suited;
    }

    public float getGrabStrength(float partialTicks) {
        return Mth.lerp(partialTicks, this.grabStrengthO, this.grabStrength);
    }

    public float getSuitTransitionProgress(float partialTicks) {
        return Mth.lerp(partialTicks, this.suitTransitionO, this.suitTransition) / 3.0F;
    }

    public LivingEntity getHoveredEntity(IAbstractChangedEntity entity) {
        if (entity.getEntity() instanceof Player player) {
            if (!UniversalDist.isLocalPlayer(player)) {
                return null;
            }
            if (UniversalDist.getLocalHitResult() instanceof EntityHitResult entityHitResult
                && entityHitResult.getEntity() instanceof LivingEntity livingEntity) {
                if (livingEntity instanceof Player targetPlayer && ProcessTransfur.isPlayerTransfurred(targetPlayer)) {
                    return null;
                }
                if (livingEntity.getType().is(ChangedTags.EntityTypes.HUMANOIDS) || livingEntity instanceof Player) {
                    return livingEntity;
                }
            }
            return null;
        }
        return null;
    }

    public GrabEntityAbilityInstance(AbstractAbility<?> ability, IAbstractChangedEntity entity) {
        super(ability, entity);
    }

    @Override
    public AbstractAbility.UseType getUseType() {
        return AbstractAbility.UseType.HOLD;
    }

    @Override
    public void onSelected() {
        if (this.entity.getLevel().isClientSide) {
            this.entity.displayClientMessage(
                Component.translatable(
                    "ability.changed.grab_entity.how_to_grab",
                    AbstractAbilityInstance.KeyReference.ABILITY.getName(this.entity.getLevel())
                ),
                true
            );
        }
    }

    @Override
    public boolean canUse() {
        return true;
    }

    @Override
    public boolean canKeepUsing() {
        return true;
    }

    public void applyReleaseDebuff(float scale, @Nullable LivingEntity grabbed) {
        if (!this.entity.getEntity().level().isClientSide) {
            this.getController().forceCooldown(Mth.lerpInt(scale, 40, 160));
            this.ability.setDirty(this.entity);
            this.entity.getEntity().addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, Mth.lerpInt(scale, 0, 100), 1));
            this.entity.getEntity().addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, Mth.lerpInt(scale, 0, 60), 7));
            this.entity
                .getEntity()
                .hurt(ChangedDamageSources.GRAB_ESCAPE.source(this.entity.getEntity().level().registryAccess(), grabbed), Mth.lerp(scale, 0.0F, 6.0F));
        }
    }

    public void releaseEntity(boolean applyDebuffs) {
        float debuffStrength = 1.0F - this.grabStrength;
        this.grabbedHasControl = false;
        this.grabStrength = 0.0F;
        this.suitTransition = 0.0F;
        this.ticksGrabbed = 0;
        this.currentEscapeKey = null;
        this.escapeKeyRandom = null;
        this.lastEscapeKey = null;
        this.escapeKeys.reset(false);
        if (this.grabbedEntity != null) {
            if (this.grabbedEntity instanceof LivingEntityDataExtension ext) {
                ext.setGrabbedBy(null);
            }

            if (this.entity.getEntity() instanceof Player player && player == UniversalDist.getLocalPlayer()) {
                ChangedPackets.sendToServer(GrabEntityPacket.release(player, this.grabbedEntity));
            }

            if (this.entity.getEntity() instanceof Player player) {
                this.grabbedEntity.setDeltaMovement(Vec3.ZERO);
                if (ProcessTransfur.isPlayerTransfurred(player)) {
                    ProcessTransfur.ifPlayerTransfurred(player, variant -> {
                        if (variant.isTemporaryFromSuit()) {
                            ProcessTransfur.removePlayerTransfurVariant(player);
                        }
                    });
                }
            }

            if (!(this.grabbedEntity instanceof Player)) {
                debuffStrength *= 0.25F;
            }

            this.grabbedEntity.noPhysics = false;
            this.grabbedEntity.resetFallDistance();
            this.entity.getEntity().noPhysics = false;
            LivingEntity lastGrabbed = this.grabbedEntity;
            this.grabbedEntity = null;
            this.suited = false;
            this.attackDown = false;
            this.useDown = false;
            if (applyDebuffs) {
                this.applyReleaseDebuff(debuffStrength, lastGrabbed);
            }
        }
    }

    public void replaceEntityReference(LivingEntity newEntity) {
        if (newEntity != this.grabbedEntity) {
            if (this.grabbedEntity instanceof LivingEntityDataExtension ext) {
                ext.setGrabbedBy(null);
            }
            if (newEntity instanceof LivingEntityDataExtension ext) {
                ext.setGrabbedBy(this.entity.getEntity());
            }
            this.grabbedEntity = newEntity;
            if (!this.entity.getLevel().isClientSide) {
                ChangedPackets.sendToPlayersTrackingEntityAndSelf(
                    this.entity.getEntity(),
                    new GrabEntityPacket(this.entity.getEntity(), newEntity, GrabEntityPacket.GrabType.REPLACE)
                );
            }
        }
    }

    public boolean suitEntity(LivingEntity entity) {
        Optional<GrabEntityAbilityInstance> prevGrabber = GrabEntityAbility.getGrabberSafe(entity)
            .flatMap(current -> current.getAbilityInstanceSafe(ChangedAbilities.GRAB_ENTITY_ABILITY.get()))
            .filter(current -> current != this);
        if (prevGrabber.map(ability -> !ability.canGrabbedEntityBeStolen()).orElse(false)) {
            return false;
        }
        this.getController().resetHoldTicks();
        ProcessTransfur.forceNearbyToRetarget(entity.level(), entity);
        if (this.grabbedEntity != entity) {
            this.releaseEntity(true);
        }
        this.grabbedEntity = entity;
        this.suited = true;
        this.grabStrength = 1.0F;
        if (entity instanceof Player player && !ProcessTransfur.isPlayerTransfurred(player)) {
            ProcessTransfur.setPlayerTransfurVariant(
                player,
                this.entity.getSelfVariant(),
                TransfurContext.latexHazard(this.entity, TransfurCause.GRAB_REPLICATE),
                1.0F,
                true,
                preApplyVariant -> this.entity.getChangedEntity().onSuitOther(IAbstractChangedEntity.forPlayerWithVariant(player, preApplyVariant))
            );
        }
        prevGrabber.ifPresent(this::stealGrabFrom);
        return true;
    }

    public boolean grabEntity(LivingEntity entity) {
        Optional<GrabEntityAbilityInstance> prevGrabber = GrabEntityAbility.getGrabberSafe(entity)
            .flatMap(current -> current.getAbilityInstanceSafe(ChangedAbilities.GRAB_ENTITY_ABILITY.get()))
            .filter(current -> current != this);
        if (prevGrabber.map(ability -> !ability.canGrabbedEntityBeStolen()).orElse(false)) {
            return false;
        }
        this.getController().resetHoldTicks();
        if (entity instanceof Player player && ProcessTransfur.isPlayerTransfurred(player)) {
            ProcessTransfur.ifPlayerTransfurred(player, variant -> {
                if (variant.isTemporaryFromSuit()) {
                    ProcessTransfur.removePlayerTransfurVariant(player);
                }
            });
        }
        if (this.grabbedEntity == entity) {
            this.suited = false;
            this.grabbedHasControl = false;
            return true;
        }
        this.releaseEntity(true);
        this.grabbedEntity = entity;
        this.grabStrength = 1.0F;
        prevGrabber.ifPresent(this::stealGrabFrom);
        return true;
    }

    protected void stealGrabFrom(GrabEntityAbilityInstance other) {
        if (other != this) {
            this.grabStrength = other.grabStrength;
            this.grabStrengthO = other.grabStrengthO;
            this.escapeKeys.copyFrom(other.escapeKeys);
            this.ticksUnpressed = other.ticksUnpressed;
            this.lastEscapeKey = other.lastEscapeKey;
            this.currentEscapeKey = other.currentEscapeKey;
            this.ticksGrabbed = other.ticksGrabbed;
            other.releaseEntity(false);
        }
    }

    @Override
    public void onRemove() {
        this.releaseEntity(false);
    }

    void handleInstructions(Level level) {
        if (level.isClientSide) {
            if (this.instructionTicks == 180) {
                this.entity.displayClientMessage(
                    Component.translatable("ability.changed.grab_entity.how_to_release", AbstractAbilityInstance.KeyReference.ABILITY.getName(level)),
                    true
                );
            } else if (this.instructionTicks == 120) {
                this.entity.displayClientMessage(
                    Component.translatable("ability.changed.grab_entity.how_to_transfur", AbstractAbilityInstance.KeyReference.ATTACK.getName(level)),
                    true
                );
            } else if (this.instructionTicks == 60) {
                this.entity.displayClientMessage(
                    Component.translatable("ability.changed.grab_entity.how_to_suit", AbstractAbilityInstance.KeyReference.USE.getName(level)),
                    true
                );
            }
            if (this.instructionTicks > 0) {
                this.instructionTicks--;
            }
            if (this.instructionTicks == -180) {
                this.entity.displayClientMessage(
                    Component.translatable("ability.changed.grab_entity.how_to_release", AbstractAbilityInstance.KeyReference.ABILITY.getName(level)),
                    true
                );
            } else if (this.instructionTicks == -120) {
                this.entity.displayClientMessage(
                    Component.translatable(
                        "ability.changed.grab_entity.how_to_absorb",
                        AbstractAbilityInstance.KeyReference.ATTACK.getName(level),
                        AbstractAbilityInstance.KeyReference.USE.getName(level)
                    ),
                    true
                );
            } else if (this.instructionTicks == -60 && this.grabbedEntity instanceof Player) {
                this.entity.displayClientMessage(
                    Component.translatable("ability.changed.grab_entity.how_to_toggle_control", AbstractAbilityInstance.KeyReference.ABILITY.getName(level)),
                    true
                );
            }
            if (this.instructionTicks < 0) {
                this.instructionTicks++;
            }
        }
    }

    protected AbstractAbilityInstance.KeyReference getNextEscapeKey() {
        return Util.getRandom(ORDERED_KEYS, this.escapeKeyRandom);
    }

    public void initializeEscape(long seed) {
        this.escapeKeyRandom = RandomSource.create(seed);
        this.currentEscapeKey = this.getNextEscapeKey();
        this.lastEscapeKey = null;
    }

    public void handleEscape() {
        this.ticksGrabbed++;
        float entityGrabStrengthDecay = this.suited ? GRAB_STRENGTH_DECAY_SUITED : GRAB_STRENGTH_DECAY;
        if (this.grabbedEntity != null) {
            AttributeInstance grabbedEntityAttribute = this.grabbedEntity.getAttribute(ChangedAttributes.GRAB_STRUGGLE_STRENGTH);
            if (grabbedEntityAttribute != null) {
                if (this.grabbedEntity instanceof Player) {
                    entityGrabStrengthDecay = (float) grabbedEntityAttribute.getValue() * (this.suited ? 0.5714F : 1.0F);
                } else {
                    entityGrabStrengthDecay = (float) grabbedEntityAttribute.getValue() * (this.suited ? 0.1F : 1.0F);
                }
            }
        }

        if (this.grabbedEntity instanceof Player player) {
            if (this.ticksGrabbed < 10) {
                return;
            }
            if (player == UniversalDist.getLocalPlayer()) {
                boolean stateChanged = false;
                if (this.escapeKeys.queueKeyState(
                    AbstractAbilityInstance.KeyReference.MOVE_FORWARD, AbstractAbilityInstance.KeyReference.MOVE_FORWARD.isDown(player.level())
                )) {
                    stateChanged = true;
                }
                if (this.escapeKeys.queueKeyState(
                    AbstractAbilityInstance.KeyReference.MOVE_BACKWARD, AbstractAbilityInstance.KeyReference.MOVE_BACKWARD.isDown(player.level())
                )) {
                    stateChanged = true;
                }
                if (this.escapeKeys.queueKeyState(
                    AbstractAbilityInstance.KeyReference.MOVE_LEFT, AbstractAbilityInstance.KeyReference.MOVE_LEFT.isDown(player.level())
                )) {
                    stateChanged = true;
                }
                if (this.escapeKeys.queueKeyState(
                    AbstractAbilityInstance.KeyReference.MOVE_RIGHT, AbstractAbilityInstance.KeyReference.MOVE_RIGHT.isDown(player.level())
                )) {
                    stateChanged = true;
                }
                if (stateChanged) {
                    ChangedPackets.sendToServer(
                        new GrabEntityPacket.EscapeKeyState(
                            player,
                            this.escapeKeys.isEffectivelyDown(AbstractAbilityInstance.KeyReference.MOVE_FORWARD),
                            this.escapeKeys.isEffectivelyDown(AbstractAbilityInstance.KeyReference.MOVE_BACKWARD),
                            this.escapeKeys.isEffectivelyDown(AbstractAbilityInstance.KeyReference.MOVE_LEFT),
                            this.escapeKeys.isEffectivelyDown(AbstractAbilityInstance.KeyReference.MOVE_RIGHT)
                        )
                    );
                }
            }

            if (this.currentEscapeKey == null && !player.level().isClientSide) {
                long seed = this.entity.getEntity().getRandom().nextLong();
                this.initializeEscape(seed);
                ChangedPackets.sendToPlayersTrackingEntityAndSelf(player, new GrabEntityPacket.AnnounceEscapeSeed(player, seed));
            }

            float resolvedDecay = entityGrabStrengthDecay;
            AtomicBoolean keysUnpressed = new AtomicBoolean(true);
            this.escapeKeys.handleStateUpdates((keyRef, isDown, wasDown, unique) -> {
                if (this.currentEscapeKey != null && isDown && !wasDown) {
                    keysUnpressed.set(false);
                    if (keyRef == this.currentEscapeKey) {
                        float trustStrength = Mth.clamp((float) this.ticksUnpressed / GRAB_ESCAPE_TRUST, 0.0F, 1.0F);
                        float keyStrength = resolvedDecay * trustStrength;
                        if (!player.level().isClientSide) {
                            this.grabStrength -= keyStrength;
                            this.suitTransition = Mth.clamp(this.suitTransition - keyStrength * 0.5F, 0.0F, SUIT_TRANSITION_MAX);
                            ChangedPackets.sendToPlayersTrackingEntityAndSelf(
                                this.entity.getEntity(),
                                new GrabEntityPacket.SyncGrabStrength(
                                    this.entity.getEntity(), this.grabStrength, this.grabStrengthO, this.suitTransition, this.suitTransitionO
                                )
                            );
                        }
                    } else if (!player.level().isClientSide) {
                        this.grabStrength = Mth.clamp(this.grabStrength + GRAB_STRENGTH_DECAY_PENALTY, 0.0F, 1.0F);
                        ChangedPackets.sendToPlayersTrackingEntityAndSelf(
                            this.entity.getEntity(),
                            new GrabEntityPacket.SyncGrabStrength(
                                this.entity.getEntity(), this.grabStrength, this.grabStrengthO, this.suitTransition, this.suitTransitionO
                            )
                        );
                    }
                    this.lastEscapeKey = this.currentEscapeKey;
                    this.currentEscapeKey = this.getNextEscapeKey();
                    this.ticksUnpressed = 0;
                }
            });
            if (keysUnpressed.getAcquire()) {
                this.ticksUnpressed++;
            }
        } else {
            this.grabStrength -= entityGrabStrengthDecay;
        }
    }

    public boolean isGrabbedInvalid() {
        if (this.grabbedEntity == null) {
            return false;
        }
        if (this.entity.getEntity() instanceof Player player && (player.isDeadOrDying() || player.isRemoved() || player.isSpectator())) {
            return true;
        }
        if (this.grabbedEntity instanceof Player player && player.isSpectator()) {
            return true;
        }
        if (this.grabbedEntity instanceof Player player && ProcessTransfur.isPlayerTransfurred(player)) {
            TransfurVariantInstance<?> variant = ProcessTransfur.getPlayerTransfurVariant(player);
            if (!variant.isTemporaryFromSuit()) {
                return true;
            }
        }
        return this.grabbedEntity.isDeadOrDying() || this.grabbedEntity.isRemoved();
    }

    @Nullable
    protected LatexAssimilationDecision<?> makeAssimilationDecision() {
        return this.entity.makeLatexAssimilationDecision(this.suited ? TransfurCause.GRAB_ABSORB : TransfurCause.GRAB_REPLICATE, this.grabbedEntity);
    }

    @Override
    public void tickIdle() {
        this.grabStrengthO = this.grabStrength;
        this.suitTransitionO = this.suitTransition;
        if (this.grabbedEntity != null) {
            if (this.grabbedEntity instanceof Mob mob) {
                mob.goalSelector.getAvailableGoals().stream().filter(WrappedGoal::isRunning).forEach(WrappedGoal::stop);
                mob.targetSelector.getAvailableGoals().stream().filter(WrappedGoal::isRunning).forEach(WrappedGoal::stop);
                mob.setTarget(null);
            }

            Level level = this.entity.getLevel();
            this.handleInstructions(level);
            if (this.grabbedEntity instanceof LivingEntityDataExtension ext) {
                ext.setGrabbedBy(this.entity.getEntity());
            }

            if (!this.grabbedHasControl) {
                this.handleEscape();
                this.grabbedEntity.noPhysics = true;
                this.entity.getEntity().noPhysics = false;
                TransfurVariantInstance.syncEntityPosRotWithEntity(this.grabbedEntity, this.entity.getEntity());
            } else {
                this.grabbedEntity.noPhysics = false;
                this.entity.getEntity().noPhysics = true;
                TransfurVariantInstance.syncEntityPosRotWithEntity(this.entity.getEntity(), this.grabbedEntity);
            }

            if (this.suited) {
                this.suitTransition = SUIT_TRANSITION_MAX;
            }
            if (this.suited && !(this.grabbedEntity instanceof Player)) {
                this.grabbedEntity.setAirSupply(this.entity.getEntity().getAirSupply());
                this.grabbedEntity.resetFallDistance();
            }
            if (this.isGrabbedInvalid()) {
                this.releaseEntity(false);
                return;
            }
            if (this.grabStrength <= 0.0F) {
                this.releaseEntity(true);
                return;
            }

            if (UniversalDist.getLocalPlayer() == this.entity.getEntity()) {
                boolean attackKeyDown = AbstractAbilityInstance.KeyReference.ATTACK.isDown(level);
                boolean useKeyDown = AbstractAbilityInstance.KeyReference.USE.isDown(level);
                if (attackKeyDown != this.attackDown || useKeyDown != this.useDown) {
                    ChangedPackets.sendToServer(GrabEntityPacket.keyState(UniversalDist.getLocalPlayer(), attackKeyDown, useKeyDown));
                }
                this.attackDown = attackKeyDown;
                this.useDown = useKeyDown;
            }

            if (!this.entity.getLevel().isClientSide) {
                LatexAssimilationDecision<?> assimilationDecision = this.makeAssimilationDecision();
                if (assimilationDecision != null
                    && this.attackDown
                    && this.useDown
                    && this.suited
                    && ProcessTransfur.progressTransfur(
                        this.grabbedEntity, assimilationDecision.withTransfurProgress(assimilationDecision.transfurProgress() * 1.5F)
                    )) {
                    this.releaseEntity(false);
                }
                if (assimilationDecision != null && this.attackDown && !this.suited && ProcessTransfur.progressTransfur(this.grabbedEntity, assimilationDecision)) {
                    this.releaseEntity(false);
                }
            } else if (this.useDown) {
                this.suitTransition += 0.075F;
            }

            if (this.suitTransition > 0.0F && !this.suited) {
                this.suitTransition = Math.max(0.0F, this.suitTransition - 0.025F);
                if (this.suitTransition > SUIT_TRANSITION_MAX) {
                    this.suited = true;
                    this.suitTransition = SUIT_TRANSITION_MAX;
                    if (this.entity.getEntity() instanceof Player player && player.level().isClientSide) {
                        ChangedPackets.sendToServer(GrabEntityPacket.suitGrab(player, this.grabbedEntity));
                        this.instructionTicks = -180;
                        this.grabStrength = 1.0F;
                    }
                }
            }
        }
    }

    @Override
    public void startUsing() {
    }

    @Override
    public void tick() {
        if (this.grabbedEntity != null) {
            if (this.grabbedEntity instanceof Player && !Changed.config.server.isGrabEnabled.get()) {
                this.releaseEntity(false);
            } else if (this.getController().getHoldTicks() >= 40) {
                if (this.suited) {
                    this.grabEntity(this.grabbedEntity);
                    if (this.entity.getLevel().isClientSide) {
                        ChangedPackets.sendToServer(GrabEntityPacket.initialGrab((Player) this.entity.getEntity(), this.grabbedEntity));
                    }
                    this.suitTransition = 0.0F;
                } else {
                    this.releaseEntity(true);
                }
                this.getController().resetHoldTicks();
            } else if (this.suited) {
                this.suitTransition = (1.0F - (float) this.getController().getHoldTicks() / 40.0F) * SUIT_TRANSITION_MAX;
            }
        } else {
            LivingEntity grabbedEntity = this.getHoveredEntity(this.entity);
            if (grabbedEntity != null && this.entity.getLevel().isClientSide && this.entity.getEntity() instanceof PlayerDataExtension) {
                if (!this.entity.getEntity().getBoundingBox().inflate(0.5, 0.0, 0.5).intersects(grabbedEntity.getBoundingBox())) {
                    return;
                }
                if (grabbedEntity instanceof Player && !Changed.config.server.isGrabEnabled.get()) {
                    return;
                }
                if (!this.grabEntity(grabbedEntity)) {
                    return;
                }
                ChangedPackets.sendToServer(GrabEntityPacket.initialGrab((Player) this.entity.getEntity(), grabbedEntity));
                this.instructionTicks = 180;
            }
        }
    }

    @Override
    public void stopUsing() {
        if (this.grabbedEntity != null && this.suited && this.getController().getHoldTicks() < 40 && this.grabbedEntity instanceof Player) {
            this.grabbedHasControl = !this.grabbedHasControl;
            this.grabbedEntity.noPhysics = !this.grabbedHasControl;
            this.entity.getEntity().noPhysics = this.grabbedHasControl;
            if (this.grabbedHasControl) {
                this.grabbedEntity.setDeltaMovement(Vec3.ZERO);
            } else {
                this.entity.getEntity().setDeltaMovement(Vec3.ZERO);
            }
        }
    }

    @Override
    public void saveData(CompoundTag tag) {
        super.saveData(tag);
        if (this.grabbedEntity != null) {
            tag.putUUID("GrabbedEntity", this.grabbedEntity.getUUID());
        }
        tag.putBoolean("GrabbedHasControl", this.grabbedHasControl);
        tag.putBoolean("Suited", this.suited);
        tag.putFloat("GrabStrength", this.grabStrength);
        tag.putFloat("SuitTransition", this.suitTransition);
        tag.putInt("TicksGrabbed", this.ticksGrabbed);
    }

    @Override
    public void readData(CompoundTag tag) {
        super.readData(tag);
        if (tag.contains("GrabbedEntity")) {
            UUID entityUUID = tag.getUUID("GrabbedEntity");
            this.entity.getLevel().getEntities(this.entity.getEntity(), this.entity.getEntity().getBoundingBox().inflate(1.0)).forEach(foundEntity -> {
                if (foundEntity instanceof LivingEntity livingEntity && livingEntity.getUUID().equals(entityUUID)) {
                    this.grabbedEntity = livingEntity;
                }
            });
        }
        if (this.grabbedEntity != null) {
            this.grabbedHasControl = tag.getBoolean("GrabbedHasControl");
            this.suited = tag.getBoolean("Suited");
            this.grabStrength = tag.getFloat("GrabStrength");
            this.suitTransition = tag.getFloat("SuitTransition");
            this.ticksGrabbed = tag.getInt("TicksGrabbed");
        }
    }
}
