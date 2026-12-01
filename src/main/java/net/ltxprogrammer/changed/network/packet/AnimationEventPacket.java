package net.ltxprogrammer.changed.network.packet;

import com.mojang.serialization.DataResult;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import javax.annotation.Nullable;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.entity.animation.AnimationCategory;
import net.ltxprogrammer.changed.entity.animation.AnimationEvent;
import net.ltxprogrammer.changed.entity.animation.AnimationParameters;
import net.ltxprogrammer.changed.init.ChangedRegistry;
import net.ltxprogrammer.changed.util.UniversalDist;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.fml.LogicalSide;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public class AnimationEventPacket<T extends AnimationParameters> implements ChangedPacket {
    public static final CustomPacketPayload.Type<AnimationEventPacket<?>> TYPE = new CustomPacketPayload.Type<>(Changed.modResource("animation_event"));
    private final int targetId;
    private final AnimationEvent<T> event;
    @Nullable
    private final AnimationCategory category;
    @Nullable
    private final T parameters;
    private final IntList propEntityIds;
    private final List<ItemStack> propItemStacks;

    public AnimationEventPacket(
        int targetId,
        AnimationEvent<T> event,
        @Nullable AnimationCategory category,
        @Nullable T parameters,
        IntList propEntityIds,
        List<ItemStack> propItemStacks
    ) {
        this.targetId = targetId;
        this.event = event;
        this.category = category;
        this.parameters = parameters;
        this.propEntityIds = propEntityIds;
        this.propItemStacks = propItemStacks;
    }

    @SuppressWarnings("unchecked")
    public AnimationEventPacket(RegistryFriendlyByteBuf buffer) {
        this.targetId = buffer.readInt();
        this.event = (AnimationEvent<T>) ChangedRegistry.ANIMATION_EVENTS.readRegistryObject(buffer);
        this.category = buffer.readOptional(FriendlyByteBuf::readUtf)
            .map(AnimationCategory::fromSerial)
            .flatMap(DataResult::result)
            .orElse(null);
        this.parameters = buffer.readOptional(buf -> (CompoundTag) buf.readNbt(NbtAccounter.unlimitedHeap()))
            .map(nbt -> this.event.getCodec().parse(NbtOps.INSTANCE, nbt).getOrThrow())
            .orElse(null);
        this.propEntityIds = buffer.readIntIdList();
        int itemCount = buffer.readVarInt();
        List<ItemStack> stacks = new ArrayList<>(itemCount);
        for (int i = 0; i < itemCount; i++) {
            stacks.add(ItemStack.OPTIONAL_STREAM_CODEC.decode(buffer));
        }
        this.propItemStacks = stacks;
    }

    @NotNull
    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    @Override
    public void write(RegistryFriendlyByteBuf buffer) {
        buffer.writeInt(this.targetId);
        ChangedRegistry.ANIMATION_EVENTS.writeRegistryObject(buffer, this.event);
        buffer.writeOptional(Optional.ofNullable(this.category), (buf, cat) -> buf.writeUtf(cat.getSerializedName()));
        buffer.writeOptional(
            Optional.ofNullable(this.parameters),
            (buf, param) -> buf.writeNbt((CompoundTag) this.event.getCodec().encodeStart(NbtOps.INSTANCE, param).getOrThrow())
        );
        buffer.writeIntIdList(this.propEntityIds);
        buffer.writeVarInt(this.propItemStacks.size());
        for (ItemStack stack : this.propItemStacks) {
            ItemStack.OPTIONAL_STREAM_CODEC.encode(buffer, stack);
        }
    }

    @Override
    public CompletableFuture<Void> handle(IPayloadContext context, CompletableFuture<Level> levelFuture, Executor sidedExecutor) {
        if (context.flow().getReceptionSide() == LogicalSide.CLIENT) {
            return levelFuture.thenAccept(level -> {
                List<LivingEntity> entities = this.propEntityIds
                    .intStream()
                    .mapToObj(level::getEntity)
                    .map(entity -> entity instanceof LivingEntity le ? le : null)
                    .toList();
                if (level.getEntity(this.targetId) instanceof LivingEntity livingEntity) {
                    UniversalDist.dispatchAnimation(livingEntity, this.event, this.category, this.parameters, entities, this.propItemStacks);
                }
            });
        } else {
            return CompletableFuture.failedFuture(this.makeIllegalSideException(context.flow().getReceptionSide(), LogicalSide.CLIENT));
        }
    }

    public static class Builder<T extends AnimationParameters> {
        private final int targetId;
        private final AnimationEvent<T> event;
        @Nullable
        private final AnimationCategory category;
        @Nullable
        private final T parameters;
        private final IntList propEntities = new IntArrayList();
        private final List<ItemStack> propItems = new ArrayList<>();

        private Builder(int targetId, AnimationEvent<T> event, @Nullable AnimationCategory category, @Nullable T parameters) {
            this.targetId = targetId;
            this.event = event;
            this.category = category;
            this.parameters = parameters;
        }

        public static <T extends AnimationParameters> AnimationEventPacket.Builder<T> of(LivingEntity target, AnimationEvent<T> event) {
            return new AnimationEventPacket.Builder<>(target.getId(), event, null, null);
        }

        public static <T extends AnimationParameters> AnimationEventPacket.Builder<T> of(LivingEntity target, AnimationEvent<T> event, @Nullable T parameters) {
            return new AnimationEventPacket.Builder<>(target.getId(), event, null, parameters);
        }

        public static <T extends AnimationParameters> AnimationEventPacket.Builder<T> of(
            LivingEntity target, AnimationEvent<T> event, @Nullable AnimationCategory category, @Nullable T parameters
        ) {
            return new AnimationEventPacket.Builder<>(target.getId(), event, category, parameters);
        }

        public AnimationEventPacket.Builder<T> addEntity(LivingEntity entity) {
            this.propEntities.add(entity.getId());
            return this;
        }

        public AnimationEventPacket.Builder<T> addItem(ItemStack itemStack) {
            this.propItems.add(itemStack);
            return this;
        }

        public AnimationEventPacket<T> build() {
            return new AnimationEventPacket<>(this.targetId, this.event, this.category, this.parameters, this.propEntities, this.propItems);
        }
    }
}
