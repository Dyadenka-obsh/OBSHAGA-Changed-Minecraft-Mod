package net.ltxprogrammer.changed.block;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.network.packet.ChangedPacket;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Fallable;
import net.neoforged.fml.LogicalSide;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public interface CustomFallable extends Fallable {
    ResourceLocation getModelName();

    static CustomFallable.UpdateFallingBlockEntityData updateBlockData(FallingBlockEntity entity) {
        return new CustomFallable.UpdateFallingBlockEntityData(entity);
    }

    class UpdateFallingBlockEntityData implements ChangedPacket {
        public static final CustomPacketPayload.Type<UpdateFallingBlockEntityData> TYPE = new CustomPacketPayload.Type<>(
            Changed.modResource("update_falling_block_entity_data")
        );
        private final int entityId;
        private final CompoundTag blockData;

        protected UpdateFallingBlockEntityData(FallingBlockEntity entity) {
            this.entityId = entity.getId();
            this.blockData = entity.blockData;
        }

        public UpdateFallingBlockEntityData(RegistryFriendlyByteBuf buffer) {
            this.entityId = buffer.readInt();
            this.blockData = buffer.readNbt();
        }

        @NotNull
        @Override
        public CustomPacketPayload.Type<UpdateFallingBlockEntityData> type() {
            return TYPE;
        }

        @Override
        public void write(RegistryFriendlyByteBuf buffer) {
            buffer.writeInt(this.entityId);
            buffer.writeNbt(this.blockData);
        }

        @Override
        public CompletableFuture<Void> handle(IPayloadContext context, CompletableFuture<Level> levelFuture, Executor sidedExecutor) {
            if (context.flow().getReceptionSide() == LogicalSide.CLIENT) {
                return levelFuture.thenAccept(level -> {
                    if (level.getEntity(this.entityId) instanceof FallingBlockEntity blockEntity) {
                        blockEntity.blockData = this.blockData;
                    }
                });
            } else {
                return CompletableFuture.failedFuture(this.makeIllegalSideException(context.flow().getReceptionSide(), LogicalSide.CLIENT));
            }
        }
    }
}
