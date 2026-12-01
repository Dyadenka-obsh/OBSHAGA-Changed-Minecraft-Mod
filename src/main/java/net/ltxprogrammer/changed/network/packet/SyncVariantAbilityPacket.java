package net.ltxprogrammer.changed.network.packet;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.ability.AbstractAbility;
import net.ltxprogrammer.changed.ability.AbstractAbilityInstance;
import net.ltxprogrammer.changed.init.ChangedRegistry;
import net.ltxprogrammer.changed.network.ChangedPackets;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.ltxprogrammer.changed.util.EntityUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.neoforged.fml.LogicalSide;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public class SyncVariantAbilityPacket implements ChangedPacket {
    public static final CustomPacketPayload.Type<SyncVariantAbilityPacket> TYPE = new CustomPacketPayload.Type<>(Changed.modResource("sync_variant_ability"));
    private final AbstractAbility<?> ability;
    private final CompoundTag data;
    private final int playerID;

    public SyncVariantAbilityPacket(AbstractAbility<?> ability, CompoundTag data) {
        this.ability = ability;
        this.data = data;
        this.playerID = -1;
    }

    public SyncVariantAbilityPacket(AbstractAbility<?> ability, CompoundTag data, int id) {
        this.ability = ability;
        this.data = data;
        this.playerID = id;
    }

    public SyncVariantAbilityPacket(RegistryFriendlyByteBuf buffer) {
        this.ability = ChangedRegistry.ABILITY.readRegistryObject(buffer);
        this.data = buffer.readNbt();
        this.playerID = buffer.readVarInt();
    }

    @NotNull
    @Override
    public CustomPacketPayload.Type<SyncVariantAbilityPacket> type() {
        return TYPE;
    }

    @Override
    public void write(RegistryFriendlyByteBuf buffer) {
        ChangedRegistry.ABILITY.writeRegistryObject(buffer, this.ability);
        buffer.writeNbt(this.data);
        buffer.writeVarInt(this.playerID);
    }

    @Override
    public CompletableFuture<Void> handle(IPayloadContext context, CompletableFuture<Level> levelFuture, Executor sidedExecutor) {
        if (context.flow().getReceptionSide() == LogicalSide.CLIENT) {
            return levelFuture.thenAccept(level -> ProcessTransfur.ifPlayerTransfurred(EntityUtil.playerOrNull(level.getEntity(this.playerID)), variant -> {
                if (variant.abilityInstances.containsKey(this.ability)) {
                    variant.abilityInstances.get(this.ability).readData(this.data);
                }
            }));
        } else {
            if (context.player() instanceof ServerPlayer sender) {
                ProcessTransfur.ifPlayerTransfurred(sender, variant -> {
                    ChangedPackets.sendToAllPlayers(new SyncVariantAbilityPacket(this.ability, this.data, sender.getId()));
                    if (variant.abilityInstances.containsKey(this.ability)) {
                        variant.abilityInstances.get(this.ability).readData(this.data);
                    }
                });
            }
            return CompletableFuture.completedFuture(null);
        }
    }
}
