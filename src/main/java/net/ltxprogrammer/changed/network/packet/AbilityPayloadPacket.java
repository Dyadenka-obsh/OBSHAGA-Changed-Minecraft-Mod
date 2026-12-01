package net.ltxprogrammer.changed.network.packet;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.ability.AbstractAbility;
import net.ltxprogrammer.changed.ability.AbstractAbilityInstance;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.entity.variant.TransfurVariantInstance;
import net.ltxprogrammer.changed.init.ChangedRegistry;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.fml.LogicalSide;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public class AbilityPayloadPacket implements ChangedPacket {
    public static final CustomPacketPayload.Type<AbilityPayloadPacket> TYPE = new CustomPacketPayload.Type<>(Changed.modResource("ability_payload"));
    private final int entityId;
    private final AbstractAbility<?> ability;
    private final CompoundTag tag;

    public AbilityPayloadPacket(int entityId, AbstractAbility<?> ability, CompoundTag tag) {
        this.entityId = entityId;
        this.ability = ability;
        this.tag = tag;
    }

    public AbilityPayloadPacket(RegistryFriendlyByteBuf buffer) {
        this.entityId = buffer.readVarInt();
        this.ability = ChangedRegistry.ABILITY.readRegistryObject(buffer);
        this.tag = (CompoundTag) buffer.readNbt(NbtAccounter.unlimitedHeap());
    }

    @NotNull
    @Override
    public CustomPacketPayload.Type<AbilityPayloadPacket> type() {
        return TYPE;
    }

    @Override
    public void write(RegistryFriendlyByteBuf buffer) {
        buffer.writeVarInt(this.entityId);
        ChangedRegistry.ABILITY.writeRegistryObject(buffer, this.ability);
        buffer.writeNbt(this.tag);
    }

    @SuppressWarnings("unchecked")
    @Override
    public CompletableFuture<Void> handle(IPayloadContext context, CompletableFuture<Level> levelFuture, Executor sidedExecutor) {
        if (context.flow().getReceptionSide() == LogicalSide.CLIENT) {
            return levelFuture.thenAccept(level -> {
                Entity entity = level.getEntity(this.entityId);
                AbstractAbilityInstance abilityInstance = null;
                if (entity instanceof ChangedEntity changedEntity) {
                    abilityInstance = changedEntity.getAbilityInstance((AbstractAbility<AbstractAbilityInstance>) this.ability);
                } else if (entity instanceof Player player) {
                    TransfurVariantInstance<?> variant = ProcessTransfur.getPlayerTransfurVariant(player);
                    if (variant != null) {
                        abilityInstance = variant.getAbilityInstance((AbstractAbility<AbstractAbilityInstance>) this.ability);
                    }
                }

                if (abilityInstance == null) {
                    throw new IllegalStateException("Ability instance not present on entity: " + entity);
                } else {
                    abilityInstance.acceptPayload(this.tag);
                }
            });
        } else {
            return CompletableFuture.failedFuture(this.makeIllegalSideException(context.flow().getReceptionSide(), LogicalSide.CLIENT));
        }
    }
}
