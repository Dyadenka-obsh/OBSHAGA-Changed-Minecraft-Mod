package net.ltxprogrammer.changed.network.packet;

import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.ability.AbstractAbility;
import net.ltxprogrammer.changed.ability.AbstractAbilityInstance;
import net.ltxprogrammer.changed.ability.GrabEntityAbilityInstance;
import net.ltxprogrammer.changed.ability.IAbstractChangedEntity;
import net.ltxprogrammer.changed.entity.LivingEntityDataExtension;
import net.ltxprogrammer.changed.init.ChangedAbilities;
import net.ltxprogrammer.changed.init.ChangedSounds;
import net.ltxprogrammer.changed.init.ChangedTags;
import net.ltxprogrammer.changed.network.ChangedPackets;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.fml.LogicalSide;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public class GrabEntityPacket implements ChangedPacket {
    public static final CustomPacketPayload.Type<GrabEntityPacket> TYPE = new CustomPacketPayload.Type<>(Changed.modResource("grab_entity"));
    public final int sourceEntity;
    public final int targetEntity;
    public final GrabEntityPacket.GrabType type;

    public GrabEntityPacket(LivingEntity source, LivingEntity target, GrabEntityPacket.GrabType type) {
        this.sourceEntity = source.getId();
        this.targetEntity = target.getId();
        this.type = type;
    }

    public GrabEntityPacket(RegistryFriendlyByteBuf buffer) {
        this.sourceEntity = buffer.readInt();
        this.targetEntity = buffer.readInt();
        this.type = GrabEntityPacket.GrabType.values()[buffer.readInt()];
    }

    @NotNull
    @Override
    public CustomPacketPayload.Type<GrabEntityPacket> type() {
        return TYPE;
    }

    @Override
    public void write(RegistryFriendlyByteBuf buffer) {
        buffer.writeInt(this.sourceEntity);
        buffer.writeInt(this.targetEntity);
        buffer.writeInt(this.type.ordinal());
    }

    @SuppressWarnings("unchecked")
    @Override
    public CompletableFuture<Void> handle(IPayloadContext context, CompletableFuture<Level> levelFuture, Executor sidedExecutor) {
        if (context.flow().getReceptionSide() == LogicalSide.CLIENT) {
            return levelFuture.thenAccept(level -> {
                Entity source = level.getEntity(this.sourceEntity);
                Entity target = level.getEntity(this.targetEntity);
                if (source instanceof LivingEntity livingSource && target instanceof LivingEntity livingTarget) {
                    IAbstractChangedEntity latexSource = IAbstractChangedEntity.forEither(livingSource);
                    if (latexSource != null) {
                        latexSource.<GrabEntityAbilityInstance>getAbilityInstanceSafe(
                            (AbstractAbility<GrabEntityAbilityInstance>) ChangedAbilities.GRAB_ENTITY_ABILITY.get()
                        ).ifPresent(ability -> {
                            switch (this.type) {
                                case RELEASE -> ability.releaseEntity(false);
                                case SUIT -> ability.suitEntity(livingTarget);
                                case ARMS -> ability.grabEntity(livingTarget);
                                case REPLACE -> ability.replaceEntityReference(livingTarget);
                            }
                        });
                    }
                }
            });
        } else {
            if (this.type == GrabEntityPacket.GrabType.REPLACE) {
                return CompletableFuture.failedFuture(new IllegalArgumentException("GrabType.REPLACE invalid on client-to-server"));
            }
            return levelFuture.thenAccept(level -> {
                if (!(context.player() instanceof ServerPlayer sender)) {
                    return;
                }
                Entity target = level.getEntity(this.targetEntity);
                if (target instanceof LivingEntity livingTarget
                    && (target.getType().is(ChangedTags.EntityTypes.HUMANOIDS) || target instanceof Player)
                    && sender.getId() == this.sourceEntity
                    && !ProcessTransfur.isPlayerNotLatex(sender)) {
                    ProcessTransfur.ifPlayerTransfurred(sender, variant -> {
                        GrabEntityAbilityInstance ability = variant.getAbilityInstance(
                            (AbstractAbility<GrabEntityAbilityInstance>) ChangedAbilities.GRAB_ENTITY_ABILITY.get()
                        );
                        if (ability != null) {
                            switch (this.type) {
                                case RELEASE -> {
                                    boolean wasSuited = ability.suited;
                                    ability.releaseEntity(true);
                                    ChangedSounds.broadcastSound(
                                        sender, wasSuited ? ChangedSounds.LATEX_UNSUIT_ENTITY : ChangedSounds.LATEX_UNGRAB_ENTITY, 1.0F, 1.0F
                                    );
                                }
                                case SUIT -> {
                                    if (livingTarget instanceof Player && !Changed.config.server.isGrabEnabled.get()) {
                                        return;
                                    }
                                    ChangedSounds.broadcastSound(sender, ChangedSounds.LATEX_SUIT_ENTITY, 1.0F, 1.0F);
                                    ability.suitEntity(livingTarget);
                                }
                                case ARMS -> {
                                    if (livingTarget instanceof Player && !Changed.config.server.isGrabEnabled.get()) {
                                        return;
                                    }
                                    boolean wasSuited = ability.suited;
                                    ability.grabEntity(livingTarget);
                                    ChangedSounds.broadcastSound(
                                        sender, wasSuited ? ChangedSounds.LATEX_UNSUIT_ENTITY : ChangedSounds.LATEX_GRAB_ENTITY, 1.0F, 1.0F
                                    );
                                }
                                default -> {}
                            }
                        }
                    });
                    ChangedPackets.sendToPlayersTrackingEntity(sender, this);
                }
            });
        }
    }

    public static GrabEntityPacket release(Player latexPlayer, LivingEntity entity) {
        return new GrabEntityPacket(latexPlayer, entity, GrabEntityPacket.GrabType.RELEASE);
    }

    public static GrabEntityPacket initialGrab(Player latexPlayer, LivingEntity entity) {
        return new GrabEntityPacket(latexPlayer, entity, GrabEntityPacket.GrabType.ARMS);
    }

    public static GrabEntityPacket suitGrab(Player latexPlayer, LivingEntity entity) {
        return new GrabEntityPacket(latexPlayer, entity, GrabEntityPacket.GrabType.SUIT);
    }

    public static GrabEntityPacket.GrabKeyState keyState(Player player, boolean attack, boolean use) {
        return new GrabEntityPacket.GrabKeyState(player, attack, use);
    }

    public static class AnnounceEscapeSeed implements ChangedPacket {
        public static final CustomPacketPayload.Type<AnnounceEscapeSeed> TYPE = new CustomPacketPayload.Type<>(Changed.modResource("grab_announce_escape_seed"));
        private final int id;
        private final long seed;

        public AnnounceEscapeSeed(Player player, long seed) {
            this.id = player.getId();
            this.seed = seed;
        }

        public AnnounceEscapeSeed(RegistryFriendlyByteBuf buffer) {
            this.id = buffer.readVarInt();
            this.seed = buffer.readLong();
        }

        @NotNull
        @Override
        public CustomPacketPayload.Type<AnnounceEscapeSeed> type() {
            return TYPE;
        }

        @Override
        public void write(RegistryFriendlyByteBuf buffer) {
            buffer.writeVarInt(this.id);
            buffer.writeLong(this.seed);
        }

        @SuppressWarnings("unchecked")
        @Override
        public CompletableFuture<Void> handle(IPayloadContext context, CompletableFuture<Level> levelFuture, Executor sidedExecutor) {
            if (context.flow().getReceptionSide() == LogicalSide.CLIENT) {
                return levelFuture.thenAccept(level -> {
                    if (level.getEntity(this.id) instanceof LivingEntityDataExtension ext && ext.getGrabbedBy() != null) {
                        GrabEntityAbilityInstance ability = AbstractAbility.getAbilityInstance(
                            ext.getGrabbedBy(), (AbstractAbility<GrabEntityAbilityInstance>) ChangedAbilities.GRAB_ENTITY_ABILITY.get()
                        );
                        if (ability != null) {
                            ability.initializeEscape(this.seed);
                            return;
                        }
                        throw new IllegalStateException("Grabber does not have grab ability");
                    }
                    throw new IllegalStateException("Player is not grabbed");
                });
            } else {
                return CompletableFuture.failedFuture(this.makeIllegalSideException(context.flow().getReceptionSide(), LogicalSide.CLIENT));
            }
        }
    }

    public static class EscapeKeyState implements ChangedPacket {
        public static final CustomPacketPayload.Type<EscapeKeyState> TYPE = new CustomPacketPayload.Type<>(Changed.modResource("grab_escape_key_state"));
        private final int id;
        private final boolean keyForward;
        private final boolean keyBackward;
        private final boolean keyLeft;
        private final boolean keyRight;

        public EscapeKeyState(Player player, boolean keyForward, boolean keyBackward, boolean keyLeft, boolean keyRight) {
            this.id = player.getId();
            this.keyForward = keyForward;
            this.keyBackward = keyBackward;
            this.keyLeft = keyLeft;
            this.keyRight = keyRight;
        }

        public EscapeKeyState(RegistryFriendlyByteBuf buffer) {
            this.id = buffer.readVarInt();
            this.keyForward = buffer.readBoolean();
            this.keyBackward = buffer.readBoolean();
            this.keyLeft = buffer.readBoolean();
            this.keyRight = buffer.readBoolean();
        }

        @NotNull
        @Override
        public CustomPacketPayload.Type<EscapeKeyState> type() {
            return TYPE;
        }

        @Override
        public void write(RegistryFriendlyByteBuf buffer) {
            buffer.writeVarInt(this.id);
            buffer.writeBoolean(this.keyForward);
            buffer.writeBoolean(this.keyBackward);
            buffer.writeBoolean(this.keyLeft);
            buffer.writeBoolean(this.keyRight);
        }

        @SuppressWarnings("unchecked")
        @Override
        public CompletableFuture<Void> handle(IPayloadContext context, CompletableFuture<Level> levelFuture, Executor sidedExecutor) {
            if (context.flow().getReceptionSide() == LogicalSide.CLIENT) {
                return levelFuture.thenAccept(level -> {
                    if (level.getEntity(this.id) instanceof LivingEntityDataExtension ext && ext.getGrabbedBy() != null) {
                        GrabEntityAbilityInstance ability = AbstractAbility.getAbilityInstance(
                            ext.getGrabbedBy(), (AbstractAbility<GrabEntityAbilityInstance>) ChangedAbilities.GRAB_ENTITY_ABILITY.get()
                        );
                        if (ability != null) {
                            ability.escapeKeys.queueKeyState(AbstractAbilityInstance.KeyReference.MOVE_FORWARD, this.keyForward);
                            ability.escapeKeys.queueKeyState(AbstractAbilityInstance.KeyReference.MOVE_BACKWARD, this.keyBackward);
                            ability.escapeKeys.queueKeyState(AbstractAbilityInstance.KeyReference.MOVE_LEFT, this.keyLeft);
                            ability.escapeKeys.queueKeyState(AbstractAbilityInstance.KeyReference.MOVE_RIGHT, this.keyRight);
                            return;
                        }
                        throw new IllegalStateException("Grabber does not have grab ability");
                    }
                    throw new IllegalStateException("Player is not grabbed");
                });
            } else {
                return levelFuture.thenAccept(level -> {
                    if (context.player() instanceof ServerPlayer entity && entity instanceof LivingEntityDataExtension ext && ext.getGrabbedBy() != null) {
                        GrabEntityAbilityInstance ability = AbstractAbility.getAbilityInstance(
                            ext.getGrabbedBy(), (AbstractAbility<GrabEntityAbilityInstance>) ChangedAbilities.GRAB_ENTITY_ABILITY.get()
                        );
                        if (ability != null) {
                            ability.escapeKeys.queueKeyState(AbstractAbilityInstance.KeyReference.MOVE_FORWARD, this.keyForward);
                            ability.escapeKeys.queueKeyState(AbstractAbilityInstance.KeyReference.MOVE_BACKWARD, this.keyBackward);
                            ability.escapeKeys.queueKeyState(AbstractAbilityInstance.KeyReference.MOVE_LEFT, this.keyLeft);
                            ability.escapeKeys.queueKeyState(AbstractAbilityInstance.KeyReference.MOVE_RIGHT, this.keyRight);
                            ChangedPackets.sendToPlayersTrackingEntity(
                                entity,
                                new GrabEntityPacket.EscapeKeyState(entity, this.keyForward, this.keyBackward, this.keyLeft, this.keyRight)
                            );
                            return;
                        }
                        throw new IllegalStateException("Grabber does not have grab ability");
                    }
                    throw new IllegalStateException("Player is not grabbed");
                });
            }
        }
    }

    public static class GrabKeyState implements ChangedPacket {
        public static final CustomPacketPayload.Type<GrabKeyState> TYPE = new CustomPacketPayload.Type<>(Changed.modResource("grab_key_state"));
        private final int id;
        private final boolean attackKey;
        private final boolean useKey;

        public GrabKeyState(Player player, boolean attackKey, boolean useKey) {
            this.id = player.getId();
            this.attackKey = attackKey;
            this.useKey = useKey;
        }

        public GrabKeyState(RegistryFriendlyByteBuf buffer) {
            this.id = buffer.readVarInt();
            this.attackKey = buffer.readBoolean();
            this.useKey = buffer.readBoolean();
        }

        @NotNull
        @Override
        public CustomPacketPayload.Type<GrabKeyState> type() {
            return TYPE;
        }

        @Override
        public void write(RegistryFriendlyByteBuf buffer) {
            buffer.writeVarInt(this.id);
            buffer.writeBoolean(this.attackKey);
            buffer.writeBoolean(this.useKey);
        }

        @SuppressWarnings("unchecked")
        @Override
        public CompletableFuture<Void> handle(IPayloadContext context, CompletableFuture<Level> levelFuture, Executor sidedExecutor) {
            if (context.flow().getReceptionSide() == LogicalSide.CLIENT) {
                return levelFuture.thenAccept(level -> {
                    if (level.getEntity(this.id) instanceof Player player) {
                        ProcessTransfur.ifPlayerTransfurred(
                            player,
                            variant -> {
                                variant.ifHasAbility((AbstractAbility<GrabEntityAbilityInstance>) ChangedAbilities.GRAB_ENTITY_ABILITY.get(), instance -> {
                                    instance.attackDown = this.attackKey;
                                    instance.useDown = this.useKey;
                                });
                            }
                        );
                    } else {
                        throw new IllegalArgumentException("Cannot get player of id " + this.id);
                    }
                });
            } else {
                return levelFuture.thenAccept(level -> {
                    if (context.player() instanceof ServerPlayer sender) {
                        ProcessTransfur.ifPlayerTransfurred(
                            sender,
                            variant -> {
                                variant.ifHasAbility((AbstractAbility<GrabEntityAbilityInstance>) ChangedAbilities.GRAB_ENTITY_ABILITY.get(), instance -> {
                                    instance.attackDown = this.attackKey;
                                    instance.useDown = this.useKey;
                                    ChangedPackets.sendToPlayersTrackingEntity(sender, this);
                                });
                            }
                        );
                    }
                });
            }
        }
    }

    public enum GrabType {
        RELEASE,
        ARMS,
        SUIT,
        REPLACE
    }

    public static class SyncGrabStrength implements ChangedPacket {
        public static final CustomPacketPayload.Type<SyncGrabStrength> TYPE = new CustomPacketPayload.Type<>(Changed.modResource("grab_sync_strength"));
        private final int grabberId;
        private final float grabStrength;
        private final float grabStrengthO;
        private final float suitTransition;
        private final float suitTransitionO;

        public SyncGrabStrength(LivingEntity grabber, float grabStrength, float grabStrengthO, float suitTransition, float suitTransitionO) {
            this.grabberId = grabber.getId();
            this.grabStrength = grabStrength;
            this.grabStrengthO = grabStrengthO;
            this.suitTransition = suitTransition;
            this.suitTransitionO = suitTransitionO;
        }

        public SyncGrabStrength(RegistryFriendlyByteBuf buffer) {
            this.grabberId = buffer.readVarInt();
            this.grabStrength = buffer.readFloat();
            this.grabStrengthO = buffer.readFloat();
            this.suitTransition = buffer.readFloat();
            this.suitTransitionO = buffer.readFloat();
        }

        @NotNull
        @Override
        public CustomPacketPayload.Type<SyncGrabStrength> type() {
            return TYPE;
        }

        @Override
        public void write(RegistryFriendlyByteBuf buffer) {
            buffer.writeVarInt(this.grabberId);
            buffer.writeFloat(this.grabStrength);
            buffer.writeFloat(this.grabStrengthO);
            buffer.writeFloat(this.suitTransition);
            buffer.writeFloat(this.suitTransitionO);
        }

        @SuppressWarnings("unchecked")
        @Override
        public CompletableFuture<Void> handle(IPayloadContext context, CompletableFuture<Level> levelFuture, Executor sidedExecutor) {
            if (context.flow().getReceptionSide() == LogicalSide.CLIENT) {
                return levelFuture.thenAccept(level -> {
                    Optional<IAbstractChangedEntity> grabber = IAbstractChangedEntity.forEitherSafe(level.getEntity(this.grabberId));
                    GrabEntityAbilityInstance ability = grabber.<GrabEntityAbilityInstance>flatMap(
                        entity -> entity.getAbilityInstanceSafe(
                            (AbstractAbility<? extends GrabEntityAbilityInstance>) ChangedAbilities.GRAB_ENTITY_ABILITY.get()
                        )
                    ).orElseThrow(() -> new IllegalStateException("No grab ability for entity"));
                    ability.grabStrength = this.grabStrength;
                    ability.grabStrengthO = this.grabStrengthO;
                    ability.suitTransition = this.suitTransition;
                    ability.suitTransitionO = this.suitTransitionO;
                });
            } else {
                return CompletableFuture.failedFuture(this.makeIllegalSideException(context.flow().getReceptionSide(), LogicalSide.CLIENT));
            }
        }
    }
}
